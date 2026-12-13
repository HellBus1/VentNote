package com.digiventure.ventnote.feature.widget

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.testing.unit.runGlanceAppWidgetUnitTest
import androidx.glance.testing.unit.hasText
import com.digiventure.ventnote.commons.ColorPalletName
import com.digiventure.ventnote.commons.ColorSchemeName
import org.junit.Test

class NotesListGlanceWidgetTest {

    @Test
    fun populatedList_displaysHeaderNotesAndUntitledFallback() = runGlanceAppWidgetUnitTest {
        setAppWidgetSize(DpSize(260.dp, 220.dp))

        val state = NotesListWidgetUiState(
            notes = listOf(
                WidgetNoteItem(
                    id = 1,
                    title = "Roadmap",
                    bodyPreview = "Ship Glance widgets",
                    updatedAtFormatted = "Dec 10",
                    isPinned = true
                ),
                WidgetNoteItem(
                    id = 2,
                    title = "",
                    bodyPreview = "Untagged quick capture",
                    updatedAtFormatted = "Dec 09",
                    isPinned = false
                )
            ),
            themeConfig = WidgetThemeConfig(ColorSchemeName.DARK_MODE, ColorPalletName.PURPLE)
        )

        provideComposable {
            VentNoteGlanceTheme(state.themeConfig) {
                NotesListWidgetContent(
                    state = state,
                    headerTitle = "VentNote",
                    emptyLabel = "No notes found",
                    untitledLabel = "Untitled",
                    addNoteAction = null,
                    openNoteActionFactory = { null }
                )
            }
        }

        onNode(hasText("VentNote")).assertExists()
        onNode(hasText("Roadmap")).assertExists()
        onNode(hasText("Ship Glance widgets")).assertExists()
        onNode(hasText("Untitled")).assertExists()
        onNode(hasText("Untagged quick capture")).assertExists()
    }

    @Test
    fun emptyList_displaysEmptyState() = runGlanceAppWidgetUnitTest {
        setAppWidgetSize(DpSize(260.dp, 220.dp))

        val state = NotesListWidgetUiState(
            notes = emptyList(),
            themeConfig = WidgetThemeConfig(ColorSchemeName.LIGHT_MODE, ColorPalletName.COBALT_BLUE)
        )

        provideComposable {
            VentNoteGlanceTheme(state.themeConfig) {
                NotesListWidgetContent(
                    state = state,
                    headerTitle = "VentNote",
                    emptyLabel = "No notes found",
                    untitledLabel = "Untitled",
                    addNoteAction = null,
                    openNoteActionFactory = { null }
                )
            }
        }

        onNode(hasText("VentNote")).assertExists()
        onNode(hasText("No notes found")).assertExists()
    }

    @Test
    fun populatedList_withBlankBody_rendersTitleWithoutBodyNode() = runGlanceAppWidgetUnitTest {
        setAppWidgetSize(DpSize(260.dp, 220.dp))

        val state = NotesListWidgetUiState(
            notes = listOf(
                WidgetNoteItem(
                    id = 5,
                    title = "Title Only Note",
                    bodyPreview = "",
                    updatedAtFormatted = "Today",
                    isPinned = false
                )
            ),
            themeConfig = WidgetThemeConfig(ColorSchemeName.LIGHT_MODE, ColorPalletName.CRIMSON)
        )

        provideComposable {
            VentNoteGlanceTheme(state.themeConfig) {
                NotesListWidgetContent(
                    state = state,
                    headerTitle = "VentNote",
                    emptyLabel = "No notes found",
                    untitledLabel = "Untitled",
                    addNoteAction = null,
                    openNoteActionFactory = { null }
                )
            }
        }

        onNode(hasText("VentNote")).assertExists()
        onNode(hasText("Title Only Note")).assertExists()
        onNode(hasText("No notes found")).assertDoesNotExist()
    }

    @Test
    fun populatedList_rendersMultiplePinnedAndUnpinnedItemsInDarkGreenTheme() = runGlanceAppWidgetUnitTest {
        setAppWidgetSize(DpSize(280.dp, 240.dp))

        val state = NotesListWidgetUiState(
            notes = listOf(
                WidgetNoteItem(1, "Pinned One", "First pinned", "Today", true),
                WidgetNoteItem(2, "Pinned Two", "Second pinned", "Today", true),
                WidgetNoteItem(3, "Regular Note", "Body snippet", "Yesterday", false)
            ),
            themeConfig = WidgetThemeConfig(ColorSchemeName.DARK_MODE, ColorPalletName.CADMIUM_GREEN)
        )

        provideComposable {
            VentNoteGlanceTheme(state.themeConfig) {
                NotesListWidgetContent(
                    state = state,
                    headerTitle = "VentNote",
                    emptyLabel = "No notes found",
                    untitledLabel = "Untitled",
                    addNoteAction = null,
                    openNoteActionFactory = { null }
                )
            }
        }

        onNode(hasText("VentNote")).assertExists()
        onNode(hasText("Pinned One")).assertExists()
        onNode(hasText("Pinned Two")).assertExists()
        onNode(hasText("Regular Note")).assertExists()
        onNode(hasText("Body snippet")).assertExists()
    }
}
