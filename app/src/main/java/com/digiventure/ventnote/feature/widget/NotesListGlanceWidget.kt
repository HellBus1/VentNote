package com.digiventure.ventnote.feature.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.digiventure.ventnote.MainActivity
import com.digiventure.ventnote.R
import dagger.hilt.android.EntryPointAccessors

class NotesListGlanceWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(DpSize(180.dp, 110.dp), DpSize(280.dp, 200.dp))
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            WidgetEntryPoint::class.java
        )
        val dataLoader = entryPoint.noteWidgetDataLoader()
        val initialState = dataLoader.loadNotesListState()

        provideContent {
            val uiState by dataLoader
                .observeNotesListState()
                .collectAsState(initial = initialState)

            val headerTitle = context.getString(R.string.app_name)
            val emptyLabel = context.getString(R.string.no_notes_found)
            val untitledLabel = context.getString(R.string.untitled)
            val addAction = actionStartActivity(addNoteIntent(context))

            VentNoteGlanceTheme(uiState.themeConfig) {
                NotesListWidgetContent(
                    state = uiState,
                    headerTitle = headerTitle,
                    emptyLabel = emptyLabel,
                    untitledLabel = untitledLabel,
                    addNoteAction = addAction,
                    openNoteActionFactory = { noteId ->
                        actionStartActivity(openNoteIntent(context, noteId))
                    }
                )
            }
        }
    }

    override suspend fun providePreview(context: Context, widgetCategory: Int) {
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            WidgetEntryPoint::class.java
        )
        val themeConfig = entryPoint.noteWidgetDataLoader().loadThemeConfig()
        val previewState = NotesListWidgetUiState(
            notes = listOf(
                WidgetNoteItem(
                    id = 1,
                    title = "Meeting Notes",
                    bodyPreview = "•  Finalize v1.5.0 widget release",
                    updatedAtFormatted = "Today",
                    isPinned = true
                ),
                WidgetNoteItem(
                    id = 2,
                    title = "Book List",
                    bodyPreview = "Designing Data-Intensive Applications",
                    updatedAtFormatted = "Yesterday",
                    isPinned = false
                )
            ),
            themeConfig = themeConfig
        )

        provideContent {
            VentNoteGlanceTheme(themeConfig) {
                NotesListWidgetContent(
                    state = previewState,
                    headerTitle = context.getString(R.string.app_name),
                    emptyLabel = context.getString(R.string.no_notes_found),
                    untitledLabel = context.getString(R.string.untitled),
                    addNoteAction = null,
                    openNoteActionFactory = { null }
                )
            }
        }
    }

    companion object {
        fun addNoteIntent(context: Context): Intent {
            return Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("action_create", true)
            }
        }

        fun openNoteIntent(context: Context, noteId: Int): Intent {
            return Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("noteId", noteId.toString())
            }
        }
    }
}

@Composable
internal fun NotesListWidgetContent(
    state: NotesListWidgetUiState,
    headerTitle: String,
    emptyLabel: String,
    untitledLabel: String,
    addNoteAction: Action?,
    openNoteActionFactory: (Int) -> Action?
) {
    val colors = LocalWidgetColors.current

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(colors.widgetBackground))
            .cornerRadius(20.dp)
            .padding(10.dp)
    ) {
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(ColorProvider(colors.headerBackground))
                .cornerRadius(14.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = headerTitle,
                maxLines = 1,
                style = TextStyle(
                    color = ColorProvider(colors.primary),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                ),
                modifier = GlanceModifier.defaultWeight()
            )

            Box(
                contentAlignment = Alignment.Center,
                modifier = GlanceModifier
                    .size(28.dp)
                    .background(ColorProvider(colors.primaryContainer))
                    .cornerRadius(10.dp)
                    .let { mod -> if (addNoteAction != null) mod.clickable(addNoteAction) else mod }
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_widget_add),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(ColorProvider(colors.onPrimaryContainer)),
                    modifier = GlanceModifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = GlanceModifier.height(8.dp))

        if (state.notes.isEmpty()) {
            Box(
                modifier = GlanceModifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = emptyLabel,
                    style = TextStyle(
                        color = ColorProvider(colors.onSurfaceVariant),
                        fontSize = 13.sp
                    )
                )
            }
        } else {
            LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
                items(state.notes, itemId = { it.id.toLong() }) { note ->
                    Column(modifier = GlanceModifier.fillMaxWidth().padding(bottom = 6.dp)) {
                        val rowAction = openNoteActionFactory(note.id)
                        Column(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .background(ColorProvider(colors.cardBackground))
                                .cornerRadius(14.dp)
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .let { mod -> if (rowAction != null) mod.clickable(rowAction) else mod }
                        ) {
                            Row(
                                modifier = GlanceModifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = note.title.ifBlank { untitledLabel },
                                    maxLines = 1,
                                    style = TextStyle(
                                        color = ColorProvider(colors.onSurface),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = GlanceModifier.defaultWeight()
                                )
                                if (note.isPinned) {
                                    Spacer(modifier = GlanceModifier.width(6.dp))
                                    Image(
                                        provider = ImageProvider(R.drawable.ic_widget_pin),
                                        contentDescription = null,
                                        colorFilter = ColorFilter.tint(ColorProvider(colors.primary)),
                                        modifier = GlanceModifier.size(13.dp)
                                    )
                                }
                            }
                            if (note.bodyPreview.isNotBlank()) {
                                Spacer(modifier = GlanceModifier.height(3.dp))
                                Text(
                                    text = note.bodyPreview,
                                    maxLines = 2,
                                    style = TextStyle(
                                        color = ColorProvider(colors.onSurfaceVariant),
                                        fontSize = 12.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
