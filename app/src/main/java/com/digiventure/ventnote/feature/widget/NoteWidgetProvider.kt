package com.digiventure.ventnote.feature.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.updateAll
import com.digiventure.ventnote.R
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Keeps the original receiver class name so existing VentNote 1.4.0 home screen
 * Recent Notes widgets upgrade seamlessly into the Material 3 widget.
 *
 * - API 33+: delegates to Jetpack Glance ([NotesListGlanceWidget]) with responsive sizing
 *   and generated previews.
 * - API 24-32: pushes top-level flat [android.widget.RemoteViews] directly to [AppWidgetManager]
 *   (avoiding both Glance's nested ViewStub reuse on OEM ROMs and AOSP's restriction that
 *   `SetRemoteViewsAdapterIntent` cannot run inside a nested `AndroidRemoteViews` container).
 */
class NoteWidgetProvider : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = NotesListGlanceWidget()

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            super.onUpdate(context, appWidgetManager, appWidgetIds)
        } else {
            val pendingResult = goAsync()
            widgetScope.launch {
                try {
                    runCatching { updateLegacyWidgets(context, appWidgetManager, appWidgetIds) }
                } finally {
                    pendingResult?.finish()
                }
            }
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        } else {
            val pendingResult = goAsync()
            widgetScope.launch {
                try {
                    runCatching {
                        updateLegacyWidgets(context, appWidgetManager, intArrayOf(appWidgetId))
                    }
                } finally {
                    pendingResult?.finish()
                }
            }
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            super.onDeleted(context, appWidgetIds)
        } else {
            runCatching { clearLegacyCompatEntries(context, appWidgetIds) }
        }
    }

    companion object {
        private val widgetScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        suspend fun updateAllWidgets(context: Context) {
            val appContext = context.applicationContext ?: context
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                NotesListGlanceWidget().updateAll(appContext)
            } else {
                updateLegacyWidgets(appContext)
            }
        }

        fun refreshWidgets(context: Context) {
            val appContext = context.applicationContext ?: context
            widgetScope.launch {
                runCatching { updateAllWidgets(appContext) }
            }
        }

        private fun clearLegacyCompatEntries(context: Context, appWidgetIds: IntArray) {
            val prefs = context.getSharedPreferences(
                "androidx.core.widget.prefs.RemoteViewsCompat",
                Context.MODE_PRIVATE
            )
            val editor = prefs.edit()
            for (id in appWidgetIds) {
                val prefix = "$id:"
                prefs.all.keys
                    .filter { it.startsWith(prefix) || it == id.toString() }
                    .forEach { editor.remove(it) }
            }
            editor.apply()
        }

        private suspend fun updateLegacyWidgets(
            context: Context,
            appWidgetManager: AppWidgetManager = AppWidgetManager.getInstance(context),
            specificIds: IntArray? = null
        ) {
            val appContext = context.applicationContext ?: context
            val widgetIds = specificIds
                ?: appWidgetManager.getAppWidgetIds(
                    ComponentName(appContext, NoteWidgetProvider::class.java)
                )
            if (widgetIds.isEmpty()) return

            val entryPoint = EntryPointAccessors.fromApplication(
                appContext,
                WidgetEntryPoint::class.java
            )
            val state = entryPoint.noteWidgetDataLoader().loadNotesListState()

            for (appWidgetId in widgetIds) {
                val rv = WidgetRemoteViewsBuilder.buildRecentNotesRemoteViews(
                    context = appContext,
                    appWidgetId = appWidgetId,
                    state = state
                )
                appWidgetManager.updateAppWidget(appWidgetId, rv)
                if (state.notes.isNotEmpty()) {
                    @Suppress("DEPRECATION")
                    appWidgetManager.notifyAppWidgetViewDataChanged(
                        appWidgetId,
                        R.id.recent_notes_list
                    )
                }
            }
        }
    }
}
