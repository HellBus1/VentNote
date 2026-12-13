package com.digiventure.ventnote

import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.digiventure.utils.BaseAcceptanceTest
import com.digiventure.ventnote.commons.TestTags
import com.digiventure.ventnote.data.persistence.NoteModel
import com.digiventure.ventnote.feature.widget.NotesListGlanceWidget
import com.digiventure.ventnote.module.proxy.DatabaseProxy
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class NoteWidgetDeepLinkFeature : BaseAcceptanceTest() {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createEmptyComposeRule()

    @Inject
    lateinit var databaseProxy: DatabaseProxy

    private lateinit var context: Context

    private val seededNote = NoteModel(
        id = 77,
        title = "Widget Linked Note",
        note = "Opened straight from home screen widget",
        isPinned = true
    )

    @Before
    fun setUp() {
        hiltRule.inject()
        context = ApplicationProvider.getApplicationContext()

        runBlocking {
            databaseProxy.tagDao().clearAllNoteTagCrossRefs()
            databaseProxy.tagDao().clearAllTags()
            val allNotes = databaseProxy.dao().getSyncNotes()
            if (allNotes.isNotEmpty()) {
                databaseProxy.dao().deleteNotes(*allNotes.toTypedArray())
            }
            databaseProxy.dao().upsertNotes(listOf(seededNote))
        }
    }

    @Test
    fun openNoteIntent_launchesMainActivityDirectlyIntoNoteDetailPage() {
        val intent = NotesListGlanceWidget.openNoteIntent(context, seededNote.id)
        ActivityScenario.launch<MainActivity>(intent).use {
            composeTestRule.waitUntil(10_000) {
                runCatching {
                    composeTestRule.onNodeWithTag(TestTags.NOTE_DETAIL_PAGE).assertIsDisplayed()
                    composeTestRule.onNodeWithText("Widget Linked Note").assertIsDisplayed()
                    true
                }.getOrDefault(false)
            }

            composeTestRule.onNodeWithTag(TestTags.NOTE_DETAIL_PAGE).assertIsDisplayed()
            composeTestRule.onNodeWithText("Widget Linked Note").assertIsDisplayed()
            composeTestRule.onNodeWithText("Opened straight from home screen widget").assertIsDisplayed()
        }
    }

    @Test
    fun addNoteIntent_launchesMainActivityDirectlyIntoNoteCreationPage() {
        val intent = NotesListGlanceWidget.addNoteIntent(context)
        ActivityScenario.launch<MainActivity>(intent).use {
            composeTestRule.waitUntil(10_000) {
                runCatching {
                    composeTestRule.onNodeWithTag(TestTags.NOTE_CREATION_PAGE).assertIsDisplayed()
                    true
                }.getOrDefault(false)
            }

            composeTestRule.onNodeWithTag(TestTags.NOTE_CREATION_PAGE).assertIsDisplayed()
        }
    }

    @Test
    fun onNewIntent_fromWidgetWhileDrawerIsOpen_closesDrawerAndNavigatesToCreationPage() {
        val launchIntent = Intent(context, MainActivity::class.java)
        ActivityScenario.launch<MainActivity>(launchIntent).use {
            composeTestRule.waitUntil(10_000) {
                runCatching {
                    composeTestRule.onNodeWithTag(TestTags.MENU_ICON_BUTTON).assertIsDisplayed()
                    true
                }.getOrDefault(false)
            }

            // Open the navigation drawer first
            composeTestRule.onNodeWithTag(TestTags.MENU_ICON_BUTTON).performClick()
            composeTestRule.waitUntil(5_000) {
                runCatching {
                    composeTestRule.onNodeWithTag(TestTags.THEME_TILE).assertIsDisplayed()
                    true
                }.getOrDefault(false)
            }

            // Deliver widget "+" deep-link while MainActivity is already warm with drawer open
            context.startActivity(NotesListGlanceWidget.addNoteIntent(context))

            composeTestRule.waitUntil(10_000) {
                runCatching {
                    composeTestRule.onNodeWithTag(TestTags.NOTE_CREATION_PAGE).assertIsDisplayed()
                    composeTestRule.onNodeWithTag(TestTags.TITLE_TEXT_FIELD).assertIsDisplayed()
                    true
                }.getOrDefault(false)
            }

            composeTestRule.onNodeWithTag(TestTags.NOTE_CREATION_PAGE).assertIsDisplayed()
            composeTestRule.onNodeWithTag(TestTags.TITLE_TEXT_FIELD).assertIsDisplayed()
        }
    }

    @Test
    fun malformedNoteIdIntent_doesNotCrash_andStaysOnNotesPage() {
        val maliciousIntent = Intent(context, MainActivity::class.java).apply {
            putExtra("noteId", "not_a_number")
        }
        ActivityScenario.launch<MainActivity>(maliciousIntent).use {
            composeTestRule.waitUntil(10_000) {
                runCatching {
                    composeTestRule.onNodeWithTag(TestTags.NOTES_PAGE).assertIsDisplayed()
                    true
                }.getOrDefault(false)
            }

            composeTestRule.onNodeWithTag(TestTags.NOTES_PAGE).assertIsDisplayed()
            composeTestRule.onNodeWithTag(TestTags.NOTE_DETAIL_PAGE).assertDoesNotExist()
        }
    }
}
