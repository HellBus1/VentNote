package com.digiventure.ventnote.feature.widget

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.view.View
import android.widget.RemoteViews
import androidx.compose.ui.graphics.toArgb
import androidx.core.widget.RemoteViewsCompat
import com.digiventure.ventnote.MainActivity
import com.digiventure.ventnote.R

/**
 * Builds flat, zero-ViewStub Material 3 [RemoteViews] pushed directly to
 * [android.appwidget.AppWidgetManager] on API 24-32.
 *
 * Keeps the [RemoteViews] at the top level of the `AppWidgetHostView` so
 * `SetRemoteViewsAdapterIntent` (used by `RemoteViewsCompat` on API 24-31) binds cleanly,
 * avoids nested ViewStub ID reuse on OEM Android 11/12 ROMs, and delivers exact
 * [VentNoteWidgetColors] parity across all 4 palettes and Light/Dark modes.
 */
internal object WidgetRemoteViewsBuilder {

    fun buildRecentNotesRemoteViews(
        context: Context,
        appWidgetId: Int,
        state: NotesListWidgetUiState
    ): RemoteViews {
        val colors = VentNoteWidgetColors.from(state.themeConfig)
        val rv = RemoteViews(context.packageName, R.layout.widget_recent_notes_layout)

        rv.tintImage(R.id.recent_widget_bg, colors.widgetBackground.toArgb())
        rv.tintImage(R.id.recent_header_bg, colors.headerBackground.toArgb())

        rv.setTextViewText(R.id.recent_header_title, context.getString(R.string.app_name))
        rv.setTextColor(R.id.recent_header_title, colors.primary.toArgb())

        rv.tintImage(R.id.recent_add_bg, colors.primaryContainer.toArgb())
        rv.tintImage(R.id.recent_add_icon, colors.onPrimaryContainer.toArgb())

        val addPendingIntent = activityPendingIntent(
            context = context,
            requestCode = 30_000 + appWidgetId,
            intent = NotesListGlanceWidget.addNoteIntent(context)
        )
        rv.setOnClickPendingIntent(R.id.recent_add_btn, addPendingIntent)

        if (state.notes.isEmpty()) {
            rv.setViewVisibility(R.id.recent_notes_list, View.GONE)
            rv.setViewVisibility(R.id.recent_empty_text, View.VISIBLE)
            rv.setTextViewText(R.id.recent_empty_text, context.getString(R.string.no_notes_found))
            rv.setTextColor(R.id.recent_empty_text, colors.onSurfaceVariant.toArgb())
            return rv
        }

        rv.setViewVisibility(R.id.recent_notes_list, View.VISIBLE)
        rv.setViewVisibility(R.id.recent_empty_text, View.GONE)

        val templateIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val templateFlags = PendingIntent.FLAG_UPDATE_CURRENT or
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
        val templatePendingIntent = PendingIntent.getActivity(
            context,
            40_000 + appWidgetId,
            templateIntent,
            templateFlags
        )
        rv.setPendingIntentTemplate(R.id.recent_notes_list, templatePendingIntent)

        val untitledLabel = context.getString(R.string.untitled)
        val itemsBuilder = RemoteViewsCompat.RemoteCollectionItems.Builder()
            .setHasStableIds(true)
            .setViewTypeCount(1)

        state.notes.forEach { note ->
            val itemRv = buildRecentNoteRowRemoteViews(
                context = context,
                note = note,
                colors = colors,
                untitledLabel = untitledLabel
            )
            itemsBuilder.addItem(note.id.toLong(), itemRv)
        }

        RemoteViewsCompat.setRemoteAdapter(
            context,
            rv,
            appWidgetId,
            R.id.recent_notes_list,
            itemsBuilder.build()
        )

        return rv
    }

    internal fun buildRecentNoteRowRemoteViews(
        context: Context,
        note: WidgetNoteItem,
        colors: VentNoteWidgetColors,
        untitledLabel: String = context.getString(R.string.untitled)
    ): RemoteViews {
        val itemRv = RemoteViews(context.packageName, R.layout.widget_recent_note_row)
        itemRv.tintImage(R.id.recent_row_bg, colors.cardBackground.toArgb())
        itemRv.setTextViewText(R.id.recent_row_title, note.title.ifBlank { untitledLabel })
        itemRv.setTextColor(R.id.recent_row_title, colors.onSurface.toArgb())

        itemRv.setViewVisibility(R.id.recent_row_pin, if (note.isPinned) View.VISIBLE else View.GONE)
        itemRv.tintImage(R.id.recent_row_pin, colors.primary.toArgb())

        if (note.bodyPreview.isNotBlank()) {
            itemRv.setViewVisibility(R.id.recent_row_body, View.VISIBLE)
            itemRv.setTextViewText(R.id.recent_row_body, note.bodyPreview)
            itemRv.setTextColor(R.id.recent_row_body, colors.onSurfaceVariant.toArgb())
        } else {
            itemRv.setViewVisibility(R.id.recent_row_body, View.GONE)
        }

        val fillInIntent = Intent().apply {
            putExtra("noteId", note.id.toString())
        }
        itemRv.setOnClickFillInIntent(R.id.recent_row_root, fillInIntent)

        return itemRv
    }

    private fun RemoteViews.tintImage(viewId: Int, colorInt: Int) {
        setInt(viewId, "setColorFilter", colorInt)
    }

    private fun activityPendingIntent(
        context: Context,
        requestCode: Int,
        intent: Intent
    ): PendingIntent {
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        return PendingIntent.getActivity(context, requestCode, intent, flags)
    }
}

