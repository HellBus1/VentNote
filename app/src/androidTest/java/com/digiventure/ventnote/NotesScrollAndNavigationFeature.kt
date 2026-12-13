package com.digiventure.ventnote

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.digiventure.utils.BaseAcceptanceTest
import com.digiventure.ventnote.commons.TestTags
import com.digiventure.ventnote.data.persistence.NoteModel
import com.digiventure.ventnote.data.persistence.NoteTagCrossRef
import com.digiventure.ventnote.data.persistence.TagModel
import com.digiventure.ventnote.module.proxy.DatabaseProxy
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.util.Date
import javax.inject.Inject

@HiltAndroidTest
class NotesScrollAndNavigationFeature : BaseAcceptanceTest() {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Inject
    lateinit var databaseProxy: DatabaseProxy

    @Before
    fun setUp() {
        hiltRule.inject()

        runBlocking {
            databaseProxy.tagDao().clearAllNoteTagCrossRefs()
            databaseProxy.tagDao().clearAllTags()
            val allNotes = databaseProxy.dao().getSyncNotes()
            if (allNotes.isNotEmpty()) {
                databaseProxy.dao().deleteNotes(*allNotes.toTypedArray())
            }

            val baseTime = 1700000000000L
            val seededNotes = (1..18).map { idx ->
                val ts = Date(baseTime + (19 - idx) * 60_000L)
                NoteModel(
                    id = idx,
                    title = "Scroll Test Note $idx",
                    note = "Line one of note $idx\nLine two with extra content for realistic card height",
                    createdAt = ts,
                    updatedAt = ts
                )
            }
            databaseProxy.dao().upsertNotes(seededNotes)
            databaseProxy.tagDao().upsertTags(
                listOf(
                    TagModel(id = 100, name = "Work", colorHex = "#90CAF9"),
                    TagModel(id = 101, name = "Personal", colorHex = "#A5D6A7")
                )
            )
            databaseProxy.tagDao().upsertNoteTagCrossRefs(
                listOf(
                    NoteTagCrossRef(noteId = 1, tagId = 100),
                    NoteTagCrossRef(noteId = 14, tagId = 100),
                    NoteTagCrossRef(noteId = 2, tagId = 101)
                )
            )
        }

        composeTestRule.waitUntil(10_000) {
            runCatching {
                composeTestRule.onNodeWithText("Scroll Test Note 1").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }
    }

    @Test
    fun returningFromNoteDetail_preservesNotesListScrollPosition() {
        // Scroll down to a note well below the fold
        composeTestRule.onNodeWithTag(TestTags.NOTE_RV, useUnmergedTree = true)
            .performScrollToNode(hasText("Scroll Test Note 14"))
        composeTestRule.onNodeWithText("Scroll Test Note 14").assertIsDisplayed()

        // Open Note Detail
        composeTestRule.onNodeWithText("Scroll Test Note 14").performClick()
        composeTestRule.waitUntil(10_000) {
            runCatching {
                composeTestRule.onNodeWithTag(TestTags.NOTE_DETAIL_PAGE).assertIsDisplayed()
                true
            }.getOrDefault(false)
        }

        // Go back via top-bar Back button
        composeTestRule.onNodeWithTag(TestTags.BACK_ICON_BUTTON).performClick()
        composeTestRule.waitUntil(10_000) {
            runCatching {
                composeTestRule.onNodeWithTag(TestTags.NOTES_PAGE).assertIsDisplayed()
                true
            }.getOrDefault(false)
        }

        // Scroll position must stay at Note 14 (not reset to top)
        composeTestRule.onNodeWithText("Scroll Test Note 14").assertIsDisplayed()
        composeTestRule.onNodeWithTag(TestTags.LOADING_DIALOG).assertDoesNotExist()
    }

    @Test
    fun selectingCategoryChip_filtersWithoutShowingModalLoadingDialog() {
        composeTestRule.onNodeWithTag("tag_chip_Work").performClick()

        composeTestRule.waitUntil(5_000) {
            runCatching {
                composeTestRule.onNodeWithText("Scroll Test Note 14").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }

        composeTestRule.onNodeWithTag(TestTags.LOADING_DIALOG).assertDoesNotExist()
        composeTestRule.onNodeWithText("Scroll Test Note 2").assertDoesNotExist()

        // Switch back to "All" chip and verify full list restores cleanly without modal flicker
        composeTestRule.onNodeWithText("All").performClick()
        composeTestRule.waitUntil(5_000) {
            runCatching {
                composeTestRule.onNodeWithText("Scroll Test Note 2").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }
        composeTestRule.onNodeWithTag(TestTags.LOADING_DIALOG).assertDoesNotExist()
    }
}
