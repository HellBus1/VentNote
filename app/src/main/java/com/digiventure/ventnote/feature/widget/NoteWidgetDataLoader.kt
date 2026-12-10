package com.digiventure.ventnote.feature.widget

import com.digiventure.ventnote.commons.Constants
import com.digiventure.ventnote.commons.DateUtil
import com.digiventure.ventnote.commons.richtext.MarkdownParser
import com.digiventure.ventnote.data.local.NoteDataStore
import com.digiventure.ventnote.data.persistence.NoteModel
import com.digiventure.ventnote.module.proxy.DatabaseProxy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

data class WidgetNoteItem(
    val id: Int,
    val title: String,
    val bodyPreview: String,
    val updatedAtFormatted: String,
    val isPinned: Boolean
)

data class NotesListWidgetUiState(
    val notes: List<WidgetNoteItem> = emptyList(),
    val themeConfig: WidgetThemeConfig = WidgetThemeConfig()
)

@Singleton
class NoteWidgetDataLoader @Inject constructor(
    private val proxy: DatabaseProxy,
    private val dataStore: NoteDataStore
) {
    suspend fun loadThemeConfig(): WidgetThemeConfig {
        val scheme = dataStore.getStringData(Constants.COLOR_SCHEME).first()
        val pallet = dataStore.getStringData(Constants.COLOR_PALLET).first()
        return WidgetThemeConfig(colorSchemeName = scheme, colorPalletName = pallet)
    }

    fun observeThemeConfig(): Flow<WidgetThemeConfig> {
        return combine(
            dataStore.getStringData(Constants.COLOR_SCHEME),
            dataStore.getStringData(Constants.COLOR_PALLET)
        ) { scheme, pallet ->
            WidgetThemeConfig(colorSchemeName = scheme, colorPalletName = pallet)
        }
    }

    suspend fun loadNotesListState(limit: Int = 20): NotesListWidgetUiState =
        withContext(Dispatchers.IO) {
            val themeConfig = loadThemeConfig()
            val notes = proxy.dao().getSyncNotes().take(limit).map(::toWidgetNoteItem)
            NotesListWidgetUiState(notes = notes, themeConfig = themeConfig)
        }

    fun observeNotesListState(limit: Int = 20): Flow<NotesListWidgetUiState> {
        return combine(
            proxy.dao().observeRecentNotes(limit),
            observeThemeConfig()
        ) { notes, themeConfig ->
            NotesListWidgetUiState(
                notes = notes.map(::toWidgetNoteItem),
                themeConfig = themeConfig
            )
        }
    }

    private fun toWidgetNoteItem(note: NoteModel): WidgetNoteItem {
        return WidgetNoteItem(
            id = note.id,
            title = stripMarkdown(note.title),
            bodyPreview = stripMarkdown(note.note),
            updatedAtFormatted = DateUtil.formatNoteDate(note.updatedAt),
            isPinned = note.isPinned
        )
    }

    companion object {
        fun stripMarkdown(markdown: String): String {
            if (markdown.isEmpty()) return ""
            return MarkdownParser.parseToAnnotatedString(markdown).text
        }
    }
}
