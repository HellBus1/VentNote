package com.digiventure.ventnote

import android.content.Context
import android.content.Intent
import android.os.Build
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.digiventure.utils.BaseAcceptanceTest
import com.digiventure.ventnote.commons.ColorPalletName
import com.digiventure.ventnote.commons.ColorSchemeName
import com.digiventure.ventnote.commons.Constants
import com.digiventure.ventnote.data.google_drive.BackupPayload
import com.digiventure.ventnote.data.google_drive.DateTypeAdapter
import com.digiventure.ventnote.data.local.NoteDataStore
import com.digiventure.ventnote.data.persistence.NoteModel
import com.digiventure.ventnote.data.persistence.NoteTagCrossRef
import com.digiventure.ventnote.data.persistence.TagModel
import com.digiventure.ventnote.feature.widget.NoteWidgetDataLoader
import com.digiventure.ventnote.feature.widget.NoteWidgetProvider
import com.digiventure.ventnote.feature.widget.NotesListGlanceWidget
import com.digiventure.ventnote.feature.widget.NotesListWidgetUiState
import com.digiventure.ventnote.feature.widget.VentNoteWidgetColors
import com.digiventure.ventnote.feature.widget.WidgetNoteItem
import com.digiventure.ventnote.feature.widget.WidgetRemoteViewsBuilder
import com.digiventure.ventnote.feature.widget.WidgetThemeConfig
import com.digiventure.ventnote.module.proxy.DatabaseProxy
import com.digiventure.ventnote.navigation.NoteModelParamType
import com.google.gson.GsonBuilder
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.util.Date
import javax.inject.Inject

@HiltAndroidTest
class NoteWidgetFeature : BaseAcceptanceTest() {

    @get:Rule
    val hiltRule = HiltAndroidRule(this)

    @Inject
    lateinit var databaseProxy: DatabaseProxy

    @Inject
    lateinit var dataStore: NoteDataStore

    @Inject
    lateinit var dataLoader: NoteWidgetDataLoader

    private lateinit var context: Context

    @Before
    fun setUp() {
        hiltRule.inject()
        context = ApplicationProvider.getApplicationContext()

        runBlocking {
            val allNotes = databaseProxy.dao().getSyncNotes()
            if (allNotes.isNotEmpty()) {
                databaseProxy.dao().deleteNotes(*allNotes.toTypedArray())
            }
        }
    }

    @Test
    fun notesListLoader_ordersPinnedNotesFirst_andReadsActiveTheme() = runBlocking {
        val olderDate = Date(1700000000000)
        val newerDate = Date(1700005000000)

        val unpinnedNewer = NoteModel(id = 10, title = "Newer Unpinned", note = "**Bold**", createdAt = newerDate, updatedAt = newerDate, isPinned = false)
        val pinnedOlder = NoteModel(id = 20, title = "", note = "*Italic*", createdAt = olderDate, updatedAt = olderDate, isPinned = true)
        databaseProxy.dao().upsertNotes(listOf(unpinnedNewer, pinnedOlder))
        dataStore.setStringData(Constants.COLOR_SCHEME, ColorSchemeName.DARK_MODE)
        dataStore.setStringData(Constants.COLOR_PALLET, ColorPalletName.COBALT_BLUE)

        val listState = dataLoader.loadNotesListState()

        assertEquals(2, listState.notes.size)
        assertEquals(20, listState.notes[0].id)
        assertEquals("", listState.notes[0].title)
        assertEquals("Italic", listState.notes[0].bodyPreview)
        assertEquals(10, listState.notes[1].id)
        assertEquals("Bold", listState.notes[1].bodyPreview)
        assertEquals(ColorSchemeName.DARK_MODE, listState.themeConfig.colorSchemeName)
        assertEquals(ColorPalletName.COBALT_BLUE, listState.themeConfig.colorPalletName)
    }

    @Test
    fun observeRecentNotes_ordersPinnedFirstThenNewest_enforcesLimit_andReactsToChanges() = runBlocking {
        val baseTime = 1700000000000L
        val notes = (1..25).map { idx ->
            val ts = Date(baseTime + idx * 1000L)
            NoteModel(
                id = idx,
                title = "Note $idx",
                note = "Body $idx",
                createdAt = ts,
                updatedAt = ts,
                isPinned = (idx == 2 || idx == 5)
            )
        }
        databaseProxy.dao().upsertNotes(notes)
        dataStore.setStringData(Constants.COLOR_SCHEME, ColorSchemeName.LIGHT_MODE)
        dataStore.setStringData(Constants.COLOR_PALLET, ColorPalletName.PURPLE)

        val observed = dataLoader.observeNotesListState(limit = 20).first()

        assertEquals(20, observed.notes.size)
        // Pinned notes come first, ordered newest created_at DESC (id=5 then id=2)
        assertEquals(5, observed.notes[0].id)
        assertTrue(observed.notes[0].isPinned)
        assertEquals(2, observed.notes[1].id)
        assertTrue(observed.notes[1].isPinned)
        // Followed by newest unpinned note (id=25)
        assertEquals(25, observed.notes[2].id)
        assertFalse(observed.notes[2].isPinned)
        assertEquals(ColorSchemeName.LIGHT_MODE, observed.themeConfig.colorSchemeName)

        // Mutate pin state + theme and verify reactive emission
        databaseProxy.dao().setPinned(25, true)
        dataStore.setStringData(Constants.COLOR_SCHEME, ColorSchemeName.DARK_MODE)
        dataStore.setStringData(Constants.COLOR_PALLET, ColorPalletName.CADMIUM_GREEN)

        val updated = dataLoader.observeNotesListState(limit = 20).first()
        assertEquals(25, updated.notes[0].id)
        assertTrue(updated.notes[0].isPinned)
        assertEquals(ColorSchemeName.DARK_MODE, updated.themeConfig.colorSchemeName)
        assertEquals(ColorPalletName.CADMIUM_GREEN, updated.themeConfig.colorPalletName)
    }

    @Test
    fun widgetProvider_refreshAndUpdateAllWidgets_completeSafelyOnDevice() = runBlocking {
        NoteWidgetProvider.refreshWidgets(context)
        NoteWidgetProvider.updateAllWidgets(context)
    }

    @Test
    fun widgetRemoteViewsBuilder_usesTopLevelLayout_inflatesVisibleContent_andPersistsCompatItems() = runBlocking {
        val testWidgetId = 9_991
        val populatedState = NotesListWidgetUiState(
            notes = listOf(
                WidgetNoteItem(1, "Recent Note", "Snippet", "Today", true),
                WidgetNoteItem(2, "", "Second note", "Today", false)
            ),
            themeConfig = WidgetThemeConfig(ColorSchemeName.LIGHT_MODE, ColorPalletName.CADMIUM_GREEN)
        )
        val emptyState = NotesListWidgetUiState(
            notes = emptyList(),
            themeConfig = WidgetThemeConfig(ColorSchemeName.DARK_MODE, ColorPalletName.PURPLE)
        )

        val populatedRv = WidgetRemoteViewsBuilder.buildRecentNotesRemoteViews(context, testWidgetId, populatedState)
        val emptyRv = WidgetRemoteViewsBuilder.buildRecentNotesRemoteViews(context, testWidgetId + 1, emptyState)

        // Regression check: RemoteViews must stay top-level (not nested inside another layout)
        // so SetRemoteViewsAdapterIntent binds cleanly inside AppWidgetHostView on API 24-31.
        assertEquals(R.layout.widget_recent_notes_layout, populatedRv.layoutId)
        assertEquals(R.layout.widget_recent_notes_layout, emptyRv.layoutId)

        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S) {
            val compatPrefs = context.getSharedPreferences(
                "androidx.core.widget.prefs.RemoteViewsCompat",
                Context.MODE_PRIVATE
            )
            val savedEntries = compatPrefs.all.keys.filter { it.contains(testWidgetId.toString()) }
            assertTrue(
                "RemoteViewsCompat must persist serialized collection items for widgetId=$testWidgetId",
                savedEntries.isNotEmpty()
            )
        }

        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val parent = FrameLayout(context)

            val listViewRoot = populatedRv.apply(context, parent)
            listViewRoot.measure(
                View.MeasureSpec.makeMeasureSpec(600, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY)
            )
            listViewRoot.layout(0, 0, 600, 400)
            val headerTitle = listViewRoot.findViewById<TextView>(R.id.recent_header_title)
            val addBtn = listViewRoot.findViewById<View>(R.id.recent_add_btn)
            val listView = listViewRoot.findViewById<View>(R.id.recent_notes_list)
            val hiddenEmpty = listViewRoot.findViewById<View>(R.id.recent_empty_text)
            assertEquals(context.getString(R.string.app_name), headerTitle.text.toString())
            assertTrue("Recent header must have positive height", headerTitle.height > 0)
            assertTrue("Add button must have positive dimensions", addBtn.width > 0 && addBtn.height > 0)
            assertEquals(View.VISIBLE, listView.visibility)
            assertTrue("ListView must have positive height", listView.height > 0)
            assertEquals(View.GONE, hiddenEmpty.visibility)

            val emptyRoot = emptyRv.apply(context, parent)
            emptyRoot.measure(
                View.MeasureSpec.makeMeasureSpec(600, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY)
            )
            emptyRoot.layout(0, 0, 600, 400)
            val emptyText = emptyRoot.findViewById<TextView>(R.id.recent_empty_text)
            val hiddenList = emptyRoot.findViewById<View>(R.id.recent_notes_list)
            assertEquals(View.VISIBLE, emptyText.visibility)
            assertEquals(View.GONE, hiddenList.visibility)
            assertEquals(context.getString(R.string.no_notes_found), emptyText.text.toString())
            assertTrue("Empty state text must have positive height", emptyText.height > 0)
        }
    }

    @Test
    fun widgetRemoteViewsBuilder_rowVariantsInflateWithPinUntitledAndEmptyBody() {
        val colors = VentNoteWidgetColors.from(
            WidgetThemeConfig(ColorSchemeName.DARK_MODE, ColorPalletName.CRIMSON)
        )
        val pinnedRowRv = WidgetRemoteViewsBuilder.buildRecentNoteRowRemoteViews(
            context = context,
            note = WidgetNoteItem(1, "Pinned Note", "Urgent action item", "Today", isPinned = true),
            colors = colors
        )
        val untitledRowRv = WidgetRemoteViewsBuilder.buildRecentNoteRowRemoteViews(
            context = context,
            note = WidgetNoteItem(2, "   ", "Body without title", "Today", isPinned = false),
            colors = colors
        )
        val bodylessRowRv = WidgetRemoteViewsBuilder.buildRecentNoteRowRemoteViews(
            context = context,
            note = WidgetNoteItem(3, "Title Only", "", "Today", isPinned = false),
            colors = colors
        )

        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val parent = FrameLayout(context)

            val pinnedView = pinnedRowRv.apply(context, parent)
            pinnedView.measure(
                View.MeasureSpec.makeMeasureSpec(584, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            )
            pinnedView.layout(0, 0, pinnedView.measuredWidth, pinnedView.measuredHeight)
            assertEquals("Pinned Note", pinnedView.findViewById<TextView>(R.id.recent_row_title).text.toString())
            assertEquals("Urgent action item", pinnedView.findViewById<TextView>(R.id.recent_row_body).text.toString())
            assertEquals(View.VISIBLE, pinnedView.findViewById<View>(R.id.recent_row_pin).visibility)
            assertEquals(View.VISIBLE, pinnedView.findViewById<View>(R.id.recent_row_body).visibility)
            assertTrue("Pinned row must have positive measured height", pinnedView.measuredHeight > 0)

            val untitledView = untitledRowRv.apply(context, parent)
            assertEquals(
                context.getString(R.string.untitled),
                untitledView.findViewById<TextView>(R.id.recent_row_title).text.toString()
            )
            assertEquals(View.GONE, untitledView.findViewById<View>(R.id.recent_row_pin).visibility)
            assertEquals(View.VISIBLE, untitledView.findViewById<View>(R.id.recent_row_body).visibility)

            val bodylessView = bodylessRowRv.apply(context, parent)
            assertEquals("Title Only", bodylessView.findViewById<TextView>(R.id.recent_row_title).text.toString())
            assertEquals(View.GONE, bodylessView.findViewById<View>(R.id.recent_row_pin).visibility)
            assertEquals(View.GONE, bodylessView.findViewById<View>(R.id.recent_row_body).visibility)
        }
    }

    @Test
    fun widgetDeepLinkIntents_haveExpectedTargetComponentFlagsAndExtras() {
        val addIntent = NotesListGlanceWidget.addNoteIntent(context)
        assertEquals(MainActivity::class.java.name, addIntent.component?.className)
        assertTrue(addIntent.getBooleanExtra("action_create", false))
        assertTrue(addIntent.flags and Intent.FLAG_ACTIVITY_NEW_TASK != 0)
        assertTrue(addIntent.flags and Intent.FLAG_ACTIVITY_CLEAR_TOP != 0)

        val openIntent = NotesListGlanceWidget.openNoteIntent(context, 42)
        assertEquals(MainActivity::class.java.name, openIntent.component?.className)
        assertEquals("42", openIntent.getStringExtra("noteId"))
        assertFalse(openIntent.getBooleanExtra("action_create", false))
        assertTrue(openIntent.flags and Intent.FLAG_ACTIVITY_NEW_TASK != 0)
        assertTrue(openIntent.flags and Intent.FLAG_ACTIVITY_CLEAR_TOP != 0)
    }

    @Test
    fun gsonAndLocaleResources_workAfterBuildOptimization() {
        assertEquals("Untitled", context.getString(R.string.untitled))
        assertTrue(context.getString(R.string.app_name).isNotBlank())

        val gson = GsonBuilder()
            .registerTypeAdapter(Date::class.java, DateTypeAdapter())
            .create()
        val fixedDate = Date(1700000000000)
        val note = NoteModel(id = 42, title = "Serialized Note", note = "Body", createdAt = fixedDate, updatedAt = fixedDate, isPinned = true)
        val parsedNavNote = NoteModelParamType().parseValue(gson.toJson(note))
        assertEquals(42, parsedNavNote.id)
        assertEquals("Serialized Note", parsedNavNote.title)

        val payload = BackupPayload(
            version = 1,
            notes = listOf(note),
            tags = listOf(TagModel(id = 1, name = "Work", colorHex = "#90CAF9")),
            noteTags = listOf(NoteTagCrossRef(noteId = 42, tagId = 1))
        )
        val roundTrip = gson.fromJson(gson.toJson(payload), BackupPayload::class.java)
        assertEquals(1, roundTrip.notes?.size)
        assertEquals(1, roundTrip.tags?.size)
        assertEquals(1, roundTrip.noteTags?.size)
    }
}
