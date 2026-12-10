package com.digiventure.ventnote.feature.widget

import com.digiventure.utils.BaseUnitTest
import com.digiventure.ventnote.commons.ColorPalletName
import com.digiventure.ventnote.commons.ColorSchemeName
import com.digiventure.ventnote.commons.Constants
import com.digiventure.ventnote.commons.DateUtil
import com.digiventure.ventnote.data.local.NoteDataStore
import com.digiventure.ventnote.data.persistence.NoteDAO
import com.digiventure.ventnote.data.persistence.NoteModel
import com.digiventure.ventnote.module.proxy.DatabaseProxy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.util.Date

class NoteWidgetDataLoaderTest : BaseUnitTest() {
    private val proxy: DatabaseProxy = mock()
    private val dao: NoteDAO = mock()
    private val dataStore: NoteDataStore = mock()

    private lateinit var loader: NoteWidgetDataLoader

    @Before
    fun setUp() {
        whenever(proxy.dao()).thenReturn(dao)
        whenever(dataStore.getStringData(Constants.COLOR_SCHEME))
            .thenReturn(flowOf(ColorSchemeName.DARK_MODE))
        whenever(dataStore.getStringData(Constants.COLOR_PALLET))
            .thenReturn(flowOf(ColorPalletName.CADMIUM_GREEN))
        loader = NoteWidgetDataLoader(proxy, dataStore)
    }

    @Test
    fun loadNotesListState_loadsRecentNotesWithPlainTextAndTheme() = runTest {
        val updatedAt = Date(1700005000000L)
        val notes = listOf(
            NoteModel(
                id = 1,
                title = "Pinned",
                note = "**Important** item",
                updatedAt = updatedAt,
                isPinned = true
            ),
            NoteModel(id = 2, title = "", note = "- Buy coffee", isPinned = false)
        )
        whenever(dao.getSyncNotes()).thenReturn(notes)

        val state = loader.loadNotesListState()

        assertEquals(2, state.notes.size)
        assertEquals("Pinned", state.notes[0].title)
        assertEquals("Important item", state.notes[0].bodyPreview)
        assertEquals(DateUtil.formatNoteDate(updatedAt), state.notes[0].updatedAtFormatted)
        assertTrue(state.notes[0].isPinned)
        assertEquals("", state.notes[1].title)
        assertEquals("•  Buy coffee", state.notes[1].bodyPreview)
        assertFalse(state.notes[1].isPinned)
        assertEquals(ColorSchemeName.DARK_MODE, state.themeConfig.colorSchemeName)
        assertEquals(ColorPalletName.CADMIUM_GREEN, state.themeConfig.colorPalletName)
    }

    @Test
    fun loadNotesListState_whenEmpty_returnsEmptyListWithActiveTheme() = runTest {
        whenever(dao.getSyncNotes()).thenReturn(emptyList())

        val state = loader.loadNotesListState()

        assertTrue(state.notes.isEmpty())
        assertEquals(ColorSchemeName.DARK_MODE, state.themeConfig.colorSchemeName)
        assertEquals(ColorPalletName.CADMIUM_GREEN, state.themeConfig.colorPalletName)
    }

    @Test
    fun loadNotesListState_enforcesLimitCap() = runTest {
        val manyNotes = (1..25).map { idx ->
            NoteModel(id = idx, title = "Note $idx", note = "Body $idx")
        }
        whenever(dao.getSyncNotes()).thenReturn(manyNotes)

        val defaultCapped = loader.loadNotesListState()
        val customCapped = loader.loadNotesListState(limit = 5)

        assertEquals(20, defaultCapped.notes.size)
        assertEquals(1, defaultCapped.notes.first().id)
        assertEquals(20, defaultCapped.notes.last().id)
        assertEquals(5, customCapped.notes.size)
        assertEquals(5, customCapped.notes.last().id)
    }

    @Test
    fun observeNotesListState_combinesRoomAndThemeFlowsReactively() = runTest {
        val notesFlow = MutableStateFlow(
            listOf(NoteModel(id = 1, title = "Initial", note = "*Draft*", isPinned = false))
        )
        val schemeFlow = MutableStateFlow(ColorSchemeName.LIGHT_MODE)
        val paletteFlow = MutableStateFlow(ColorPalletName.PURPLE)

        whenever(dao.observeRecentNotes(20)).thenReturn(notesFlow)
        whenever(dataStore.getStringData(Constants.COLOR_SCHEME)).thenReturn(schemeFlow)
        whenever(dataStore.getStringData(Constants.COLOR_PALLET)).thenReturn(paletteFlow)

        val initial = loader.observeNotesListState().first()
        assertEquals(1, initial.notes.size)
        assertEquals("Draft", initial.notes[0].bodyPreview)
        assertEquals(ColorSchemeName.LIGHT_MODE, initial.themeConfig.colorSchemeName)
        assertEquals(ColorPalletName.PURPLE, initial.themeConfig.colorPalletName)

        notesFlow.value = listOf(
            NoteModel(id = 2, title = "Pinned New", note = "**Urgent**", isPinned = true),
            NoteModel(id = 1, title = "Initial", note = "*Draft*", isPinned = false)
        )
        schemeFlow.value = ColorSchemeName.DARK_MODE
        paletteFlow.value = ColorPalletName.CRIMSON

        val updated = loader.observeNotesListState().first()
        assertEquals(2, updated.notes.size)
        assertEquals(2, updated.notes[0].id)
        assertEquals("Urgent", updated.notes[0].bodyPreview)
        assertTrue(updated.notes[0].isPinned)
        assertEquals(ColorSchemeName.DARK_MODE, updated.themeConfig.colorSchemeName)
        assertEquals(ColorPalletName.CRIMSON, updated.themeConfig.colorPalletName)
    }

    @Test
    fun loadAndObserveThemeConfig_handleEmptyDefaultsSafely() = runTest {
        whenever(dataStore.getStringData(Constants.COLOR_SCHEME)).thenReturn(flowOf(""))
        whenever(dataStore.getStringData(Constants.COLOR_PALLET)).thenReturn(flowOf(""))

        val loaded = loader.loadThemeConfig()
        val observed = loader.observeThemeConfig().first()

        assertEquals(ColorSchemeName.LIGHT_MODE, loaded.effectiveSchemeName)
        assertEquals(ColorPalletName.PURPLE, loaded.effectivePalletName)
        assertFalse(loaded.isDark)
        assertEquals(loaded, observed)
    }

    @Test
    fun stripMarkdown_handlesEmptyPlainAndFormattedInputs() {
        assertEquals("", NoteWidgetDataLoader.stripMarkdown(""))
        assertEquals("Plain text", NoteWidgetDataLoader.stripMarkdown("Plain text"))
        assertEquals("Bold and Italic", NoteWidgetDataLoader.stripMarkdown("**Bold** and *Italic*"))
        assertEquals("Underlined", NoteWidgetDataLoader.stripMarkdown("__Underlined__"))
        assertEquals(
            "•  First item\n•  Second item",
            NoteWidgetDataLoader.stripMarkdown("- First item\n- Second item")
        )
    }
}
