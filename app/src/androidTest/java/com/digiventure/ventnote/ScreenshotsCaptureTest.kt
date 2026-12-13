package com.digiventure.ventnote

import android.content.Intent
import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ListView
import android.widget.TextView
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.navigation.compose.rememberNavController
import androidx.test.platform.app.InstrumentationRegistry
import com.digiventure.utils.BaseAcceptanceTest
import com.digiventure.ventnote.commons.TestTags
import com.digiventure.ventnote.commons.richtext.MarkdownToSpannable
import com.digiventure.ventnote.data.persistence.NoteModel
import com.digiventure.ventnote.data.persistence.NoteTagCrossRef
import com.digiventure.ventnote.data.persistence.TagModel
import com.digiventure.ventnote.feature.backup.BackupPage
import com.digiventure.ventnote.feature.backup.viewmodel.AuthBaseVM
import com.digiventure.ventnote.feature.backup.viewmodel.AuthVM
import com.digiventure.ventnote.feature.backup.viewmodel.BackupPageBaseVM
import com.digiventure.ventnote.feature.backup.viewmodel.BackupPageVM
import com.digiventure.ventnote.module.proxy.DatabaseProxy
import com.digiventure.ventnote.ui.theme.components.VentNoteTheme
import com.google.api.services.drive.model.File
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.FixMethodOrder
import org.junit.Rule
import org.junit.Test
import org.junit.runners.MethodSorters
import java.io.FileOutputStream
import java.util.Date
import javax.inject.Inject

@HiltAndroidTest
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class ScreenshotsCaptureTest : BaseAcceptanceTest() {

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
            val tags = listOf(
                TagModel(id = 1, name = "Work & Career", colorHex = "#90CAF9"),
                TagModel(id = 2, name = "Personal & Health", colorHex = "#A5D6A7"),
                TagModel(id = 3, name = "Finance & Money", colorHex = "#FFE082"),
                TagModel(id = 4, name = "Engineering & Code", colorHex = "#CE93D8"),
                TagModel(id = 9, name = "Urgent & Action", colorHex = "#EF9A9A")
            )
            val notes = listOf(
                NoteModel(
                    id = 1,
                    title = "Emergency Contacts & Medical Info",
                    note = "### Personal Details\n- Blood Type: **O Positive**\n- Allergies: Penicillin (Severe)",
                    createdAt = Date(1789016400000),
                    updatedAt = Date(1789020000000),
                    isPinned = true
                ),
                NoteModel(
                    id = 2,
                    title = "Financial Allocation & Budget Q4",
                    note = "Monthly Income Allocation Strategy (50/30/20 Rule):\n- **50% Fixed Essentials**",
                    createdAt = Date(1789621200000),
                    updatedAt = Date(1789628000000),
                    isPinned = false
                ),
                NoteModel(
                    id = 3,
                    title = "URGENT: Server SSL Certificate Renewal",
                    note = "## Action Required by EOD\n- Production SSL cert expires in 48 hours.",
                    createdAt = Date(1790226000000),
                    updatedAt = Date(1790233200000),
                    isPinned = true
                )
            )
            val crossRefs = listOf(
                NoteTagCrossRef(1, 2),
                NoteTagCrossRef(1, 9),
                NoteTagCrossRef(2, 3),
                NoteTagCrossRef(3, 1),
                NoteTagCrossRef(3, 4)
            )
            databaseProxy.tagDao().upsertTags(tags)
            databaseProxy.dao().upsertNotes(notes)
            databaseProxy.tagDao().upsertNoteTagCrossRefs(crossRefs)
        }

        composeTestRule.waitUntil(15000) {
            try {
                composeTestRule.onNodeWithTag(TestTags.NOTES_PAGE).assertIsDisplayed()
                true
            } catch (_: Throwable) {
                false
            }
        }
    }

    private fun saveScreenshot(fileName: String) {
        val bitmap = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        val dir = InstrumentationRegistry.getInstrumentation().targetContext.getExternalFilesDir(null)
        val file = java.io.File(dir, fileName)
        FileOutputStream(file).use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        try {
            val sdFile = java.io.File("/sdcard/Download", fileName)
            FileOutputStream(sdFile).use {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
        } catch (_: Exception) {}
    }

    @Test
    fun test1_captureFilterBottomSheet() {
        composeTestRule.onNodeWithTag(TestTags.SORT_ICON_BUTTON).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.waitUntil(5000) {
            try {
                composeTestRule.onNodeWithTag(TestTags.BOTTOM_SHEET).assertIsDisplayed()
                true
            } catch (_: Throwable) {
                false
            }
        }
        Thread.sleep(1200)
        saveScreenshot("01_filter_bottomsheet.png")
    }

    @Test
    fun test2_captureSideBarChangeTheme() {
        composeTestRule.onNodeWithTag(TestTags.MENU_ICON_BUTTON).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.waitUntil(5000) {
            try {
                composeTestRule.onNodeWithTag(TestTags.THEME_TILE).assertIsDisplayed()
                true
            } catch (_: Throwable) {
                false
            }
        }
        Thread.sleep(1200)
        saveScreenshot("02_sidebar_change_theme.png")
    }

    @Test
    fun test3_captureGoogleDriveList() {
        val dummyFiles = listOf(
            File().setId("1").setName("backup_2026-11-01 10:00:00.db"),
            File().setId("2").setName("backup_2026-10-31 18:30:00.db"),
            File().setId("3").setName("backup_2026-10-30 09:15:00.db"),
            File().setId("4").setName("backup_2026-10-29 14:45:00.db")
        )
        val mockVM = object : ViewModel(), BackupPageBaseVM {
            override val uiState: State<BackupPageVM.BackupPageState> = mutableStateOf(
                BackupPageVM.BackupPageState(
                    listOfBackupFileState = BackupPageVM.FileBackupListState.FileBackupListFinished
                )
            )
            override val driveBackupFileList: LiveData<List<File>> = MutableLiveData(dummyFiles)
            override fun backupDatabase() {}
            override fun restoreDatabase(fileId: String) {}
            override fun getBackupFileList() {}
            override fun deleteDatabase(fileId: String) {}
            override fun clearBackupFileList() {}
        }
        val mockAuthVM = object : ViewModel(), AuthBaseVM {
            override val uiState: State<AuthVM.AuthPageState> = mutableStateOf(
                AuthVM.AuthPageState(authState = AuthVM.AuthState.SignedIn)
            )
            override val eventFlow: SharedFlow<AuthVM.AuthState> = MutableSharedFlow()
            override fun signOut(onCompleteSignOutCallback: () -> Unit) {}
            override fun getSignInIntent(): Intent = Intent()
            override fun checkAuthState() {}
        }

        composeTestRule.activityRule.scenario.onActivity { activity ->
            activity.setContent {
                VentNoteTheme {
                    BackupPage(
                        navHostController = rememberNavController(),
                        authViewModel = mockAuthVM,
                        backupPageVM = mockVM
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        Thread.sleep(1200)
        saveScreenshot("03_google_drive_list.png")
    }

    @Test
    fun test6_captureGoogleDriveSignIn() {
        val mockVM = object : ViewModel(), BackupPageBaseVM {
            override val uiState: State<BackupPageVM.BackupPageState> = mutableStateOf(
                BackupPageVM.BackupPageState()
            )
            override val driveBackupFileList: LiveData<List<File>> = MutableLiveData(emptyList())
            override fun backupDatabase() {}
            override fun restoreDatabase(fileId: String) {}
            override fun getBackupFileList() {}
            override fun deleteDatabase(fileId: String) {}
            override fun clearBackupFileList() {}
        }
        val mockAuthVM = object : ViewModel(), AuthBaseVM {
            override val uiState: State<AuthVM.AuthPageState> = mutableStateOf(
                AuthVM.AuthPageState(authState = AuthVM.AuthState.SignedOut)
            )
            override val eventFlow: SharedFlow<AuthVM.AuthState> = MutableSharedFlow()
            override fun signOut(onCompleteSignOutCallback: () -> Unit) {}
            override fun getSignInIntent(): Intent = Intent()
            override fun checkAuthState() {}
        }

        composeTestRule.activityRule.scenario.onActivity { activity ->
            activity.setContent {
                VentNoteTheme {
                    BackupPage(
                        navHostController = rememberNavController(),
                        authViewModel = mockAuthVM,
                        backupPageVM = mockVM
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        Thread.sleep(1200)
        saveScreenshot("google_drive_backup_signin.png")
    }

    @Test
    fun test4_captureAddNoteUi() {
        composeTestRule.onNodeWithTag(TestTags.ADD_NOTE_FAB).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.waitUntil(5000) {
            try {
                composeTestRule.onNodeWithText("Add New Note").assertIsDisplayed()
                true
            } catch (_: Throwable) {
                false
            }
        }
        Thread.sleep(1200)
        saveScreenshot("add_note_ui.png")
    }

    @Test
    fun test5_captureWidgetPreview() {
        val notes = runBlocking {
            databaseProxy.dao().getSyncNotes()
        }

        composeTestRule.activityRule.scenario.onActivity { activity ->
            activity.setContent {
                VentNoteTheme {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF0F172A),
                                        Color(0xFF1E293B),
                                        Color(0xFF0F172A)
                                    )
                                )
                            )
                            .padding(horizontal = 20.dp, vertical = 24.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Spacer(modifier = Modifier.height(32.dp))

                            Text(
                                text = "09:41",
                                color = Color.White,
                                fontSize = 64.sp,
                                fontWeight = FontWeight.Light,
                                letterSpacing = (-1).sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Sunday, November 1  •  72°F",
                                color = Color(0xFF94A3B8),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Normal
                            )

                            Spacer(modifier = Modifier.height(36.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(440.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            ) {
                                AndroidView(
                                    factory = { ctx ->
                                        val view = LayoutInflater.from(ctx).inflate(R.layout.note_widget_layout, null)
                                        val listView = view.findViewById<ListView>(R.id.widget_list)
                                        listView.adapter = object : BaseAdapter() {
                                            override fun getCount(): Int = notes.size
                                            override fun getItem(position: Int): Any = notes[position]
                                            override fun getItemId(position: Int): Long = notes[position].id.toLong()
                                            override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
                                                val itemView = convertView ?: LayoutInflater.from(ctx).inflate(R.layout.note_widget_item, parent, false)
                                                val note = notes[position]
                                                val titleText = note.title.ifBlank { ctx.getString(R.string.untitled) }
                                                val titleView = itemView.findViewById<TextView>(R.id.widget_item_title)
                                                val contentView = itemView.findViewById<TextView>(R.id.widget_item_content)
                                                titleView.text = MarkdownToSpannable.convert(titleText)
                                                contentView.text = MarkdownToSpannable.convert(note.note)
                                                return itemView
                                            }
                                        }
                                        view
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            Spacer(modifier = Modifier.weight(1f))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 16.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val dockIcons = listOf(
                                    Icons.Rounded.Search to Color(0xFF38BDF8),
                                    Icons.Rounded.Edit to Color(0xFF4ADE80),
                                    Icons.Rounded.Share to Color(0xFFFBBF24),
                                    Icons.Rounded.Settings to Color(0xFFA78BFA)
                                )
                                dockIcons.forEach { (icon, tint) ->
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .background(Color(0xFF334155).copy(alpha = 0.7f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = tint,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        composeTestRule.waitForIdle()
        Thread.sleep(1500)
        saveScreenshot("widget_preview.png")
    }
}
