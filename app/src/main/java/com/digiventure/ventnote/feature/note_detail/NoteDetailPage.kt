package com.digiventure.ventnote.feature.note_detail

import android.annotation.SuppressLint
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.digiventure.ventnote.R
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import com.digiventure.ventnote.commons.DateUtil
import com.digiventure.ventnote.ui.theme.components.VentNotePreviewTheme
import com.digiventure.ventnote.commons.Constants.EMPTY_STRING
import com.digiventure.ventnote.commons.TestTags
import com.digiventure.ventnote.components.dialog.LoadingDialog
import com.digiventure.ventnote.components.dialog.TextDialog
import com.digiventure.ventnote.feature.note_detail.components.navbar.EnhancedBottomAppBar
import com.digiventure.ventnote.feature.note_detail.components.navbar.NoteDetailAppBar
import com.digiventure.ventnote.feature.note_detail.components.section.NoteSection
import com.digiventure.ventnote.feature.note_detail.components.section.TitleSection
import com.digiventure.ventnote.feature.note_detail.viewmodel.NoteDetailPageBaseVM
import com.digiventure.ventnote.feature.note_detail.viewmodel.NoteDetailPageMockVM
import com.digiventure.ventnote.feature.note_detail.viewmodel.NoteDetailPageVM
import com.digiventure.ventnote.navigation.PageNavigation
import com.google.gson.Gson
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.runtime.setValue
import com.digiventure.ventnote.feature.tag_manager.components.TagChip
import com.digiventure.ventnote.feature.tag_manager.components.TagPickerBottomSheet

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NoteDetailPage(
    navHostController: NavHostController,
    viewModel: NoteDetailPageBaseVM = hiltViewModel<NoteDetailPageVM>(),
    id: String
) {
    val navigationActions = remember(navHostController) {
        PageNavigation(navHostController)
    }

    // String resources - memoized for better performance
    val titleTextFieldContentDescription = stringResource(R.string.title_textField)
    val bodyTextFieldContentDescription = stringResource(R.string.body_textField)
    val titleInputPlaceholder = stringResource(R.string.title_textField_input)
    val bodyInputPlaceholder = stringResource(R.string.body_textField_input)
    val successFullyUpdatedLabel = stringResource(R.string.successfully_updated)

    val strings = remember {
        mapOf(
            "titleTextField" to titleTextFieldContentDescription,
            "bodyTextField" to bodyTextFieldContentDescription,
            "titleInput" to titleInputPlaceholder,
            "bodyInput" to bodyInputPlaceholder,
            "successFullyUpdatedText" to successFullyUpdatedLabel
        )
    }

    // State observers
    val noteDetailState by viewModel.noteDetail.observeAsState()
    val data = noteDetailState?.getOrNull()
    val isEditingState by viewModel.isEditing
    val loadingState by viewModel.loader.observeAsState()

    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()

    // Track which field is focused for the formatting toolbar
    val activeRichTextState = remember { mutableStateOf(viewModel.richTextState) }

    // Dialog states - using derivedStateOf where appropriate
    val requiredDialogState = remember { mutableStateOf(false) }
    val deleteDialogState = remember { mutableStateOf(false) }
    val cancelDialogState = remember { mutableStateOf(false) }
    val openLoadingDialog = remember { mutableStateOf(false) }
    val snackBarHostState = remember { SnackbarHostState() }

    val allTagsState by viewModel.allTags.observeAsState()
    val allTags = allTagsState?.getOrNull() ?: emptyList()
    val noteTagsState by viewModel.noteTags.observeAsState()
    val noteTags = noteTagsState?.getOrNull() ?: emptyList()
    var selectedTagIds by viewModel.selectedTagIds
    var showTagPicker by remember { mutableStateOf(false) }

    // Memoized functions to prevent unnecessary recompositions
    val initData = {
        data?.let {
            viewModel.titleText.value = it.title
            viewModel.descriptionText.value = it.note
            viewModel.titleRichTextState.setFromMarkdown(it.title)
            viewModel.richTextState.setFromMarkdown(it.note)
            viewModel.selectedTagIds.value = noteTags.map { tag -> tag.id }.toSet()
        }
    }

    val deleteNote = remember(data, scope, snackBarHostState) {
        {
            data?.let { noteData ->
                scope.launch {
                    viewModel.deleteNoteList(noteData)
                        .onSuccess {
                            deleteDialogState.value = false
                            scope.launch(Dispatchers.Main) {
                                navigationActions.navigateToNotesPage()
                            }
                        }
                        .onFailure { error ->
                            deleteDialogState.value = false
                            snackBarHostState.showSnackbar(
                                message = error.message ?: "",
                                withDismissAction = true
                            )
                        }
                }
            }
        }
    }

    val updateNote = remember(
        data,
        scope,
        focusManager,
        snackBarHostState,
        strings["successFullyUpdatedText"],
        selectedTagIds
    ) {
        {
            // Sync both richTextStates before saving
            viewModel.titleText.value = viewModel.titleRichTextState.toMarkdown()
            viewModel.descriptionText.value = viewModel.richTextState.toMarkdown()

            val titleText = viewModel.titleText.value
            val descriptionText = viewModel.descriptionText.value
            val titlePlain = viewModel.titleRichTextState.toPlainText()
            val bodyPlain = viewModel.richTextState.toPlainText()

            if (bodyPlain.isEmpty()) {
                requiredDialogState.value = true
            } else {
                data?.let { noteData ->
                    focusManager.clearFocus()

                    scope.launch {
                        val updatedNote = noteData.copy(
                            title = titleText,
                            note = descriptionText
                        )
                        viewModel.updateNote(updatedNote)
                            .onSuccess {
                                scope.launch {
                                    viewModel.setTagsForNote(noteData.id, selectedTagIds.toList())
                                    viewModel.loadTagsForNote(noteData.id)
                                }
                                viewModel.isEditing.value = false
                                snackBarHostState.showSnackbar(
                                    message = strings["successFullyUpdatedText"] ?: "",
                                    withDismissAction = true
                                )
                            }
                            .onFailure { error ->
                                snackBarHostState.showSnackbar(
                                    message = error.message ?: "",
                                    withDismissAction = true
                                )
                            }
                    }
                }
            }
        }
    }

    val parsedNoteId = remember(id) { id.toIntOrNull() ?: 0 }

    // Effects
    LaunchedEffect(parsedNoteId) {
        viewModel.getNoteDetail(parsedNoteId)
    }

    LaunchedEffect(parsedNoteId) {
        viewModel.loadTagsForNote(parsedNoteId)
    }

    LaunchedEffect(noteDetailState) {
        initData()
    }

    LaunchedEffect(noteTags, isEditingState) {
        if (!isEditingState) {
            viewModel.selectedTagIds.value = noteTags.map { tag -> tag.id }.toSet()
        }
    }

    // Debounce modal loading dialog so opening a local Room note never flashes a dim scrim
    LaunchedEffect(loadingState) {
        if (loadingState == true) {
            kotlinx.coroutines.delay(250)
            openLoadingDialog.value = true
        } else {
            openLoadingDialog.value = false
        }
    }

    // Scroll behavior setup
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(
        rememberTopAppBarState()
    )

    val haptics = LocalHapticFeedback.current

    Scaffold(
        topBar = {
            NoteDetailAppBar(
                isEditing = isEditingState,
                onBackPressed = {
                    navigationActions.navigateToNotesPage()
                },
                scrollBehavior = scrollBehavior,
                onSharePressed = {
                    data?.let {
                        val json = Uri.encode(Gson().toJson(it))
                        navigationActions.navigateToSharePage(json)
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackBarHostState) },
        content = { contentPadding ->
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .padding(contentPadding)
                    .fillMaxSize(),
                contentAlignment = androidx.compose.ui.Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .widthIn(max = 720.dp)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(top = 12.dp, bottom = 32.dp)
                        .then(
                            if (isEditingState) {
                                Modifier.clickable(
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() }
                                ) {
                                    focusManager.clearFocus()
                                }
                            } else {
                                Modifier
                            }
                        ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    data?.updatedAt?.let { updatedAt ->
                        val formattedDate = remember(updatedAt) {
                            DateUtil.formatNoteDate(updatedAt)
                        }
                        Text(
                            text = formattedDate,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    TitleSection(
                        titleRichTextState = viewModel.titleRichTextState,
                        isEditingState = isEditingState,
                        titleTextField = strings["titleTextField"] ?: EMPTY_STRING,
                        titleInput = strings["titleInput"] ?: EMPTY_STRING,
                        onFocusChanged = { focused ->
                            if (focused) activeRichTextState.value = viewModel.titleRichTextState
                        }
                    )

                    val currentTags = if (isEditingState) {
                        allTags.filter { it.id in selectedTagIds }
                    } else {
                        noteTags
                    }
                    if (currentTags.isNotEmpty() || isEditingState) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (isEditingState) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 36.dp)
                                        .clip(CircleShape)
                                        .clickable { showTagPicker = true }
                                ) {
                                    Row(
                                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = "Add tags",
                                            modifier = Modifier.size(16.dp),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (selectedTagIds.isEmpty()) "Add Tags" else "Edit",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Medium
                                            )
                                        )
                                    }
                                }
                            }
                            currentTags.forEach { tag ->
                                TagChip(
                                    tag = tag,
                                    onRemove = if (isEditingState) {
                                        { selectedTagIds = selectedTagIds - tag.id }
                                    } else {
                                        null
                                    }
                                )
                            }
                        }
                    }

                    HorizontalDivider(
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                    )

                    NoteSection(
                        richTextState = viewModel.richTextState,
                        isEditingState = isEditingState,
                        bodyTextField = strings["bodyTextField"] ?: EMPTY_STRING,
                        bodyInput = strings["bodyInput"] ?: EMPTY_STRING,
                        onFocusChanged = { focused ->
                            if (focused) activeRichTextState.value = viewModel.richTextState
                        }
                    )
                }
            }
        },
        bottomBar = {
            EnhancedBottomAppBar(
                isEditing = isEditingState,
                richTextState = activeRichTextState.value,
                onEditClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.isEditing.value = true
                },
                onSaveClick = { updateNote() },
                onDeleteClick = { deleteDialogState.value = true },
                onCancelClick = { cancelDialogState.value = true }
            )
        },
        modifier = Modifier
            .semantics { testTag = TestTags.NOTE_DETAIL_PAGE }
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
    )

    // Dialogs
    if (requiredDialogState.value) {
        val notePlaceholderText = stringResource(R.string.empty_note_placeholder)
        val noteBodyText = viewModel.richTextState.toPlainText()
        val missingFieldName = if (noteBodyText.isEmpty()) notePlaceholderText else EMPTY_STRING
        TextDialog(
            title = stringResource(R.string.required_title),
            description = stringResource(R.string.required_confirmation_text, missingFieldName),
            isOpened = true,
            onDismissCallback = { requiredDialogState.value = false },
            onConfirmCallback = { requiredDialogState.value = false },
            modifier = Modifier.semantics { testTag = TestTags.CONFIRMATION_DIALOG }
        )
    }

    if (cancelDialogState.value) {
        TextDialog(
            title = stringResource(R.string.cancel_title),
            description = stringResource(R.string.cancel_confirmation_text),
            isOpened = cancelDialogState.value,
            onDismissCallback = { cancelDialogState.value = false },
            onConfirmCallback = {
                viewModel.isEditing.value = false
                cancelDialogState.value = false
                initData()
                scope.launch {
                    viewModel.loadTagsForNote(parsedNoteId)
                }
            },
            modifier = Modifier.semantics { testTag = TestTags.CONFIRMATION_DIALOG }
        )
    }

    if (deleteDialogState.value) {
        TextDialog(
            isOpened = deleteDialogState.value,
            isDestructive = true,
            onDismissCallback = { deleteDialogState.value = false },
            onConfirmCallback = { deleteNote() },
            modifier = Modifier.semantics { testTag = TestTags.CONFIRMATION_DIALOG }
        )
    }

    if (openLoadingDialog.value) {
        LoadingDialog(
            isOpened = openLoadingDialog.value,
            onDismissCallback = { openLoadingDialog.value = false },
            modifier = Modifier.semantics { testTag = TestTags.LOADING_DIALOG }
        )
    }

    BackHandler {
        if (viewModel.isEditing.value) {
            cancelDialogState.value = true
        } else {
            navHostController.navigateUp()
        }
    }

    if (showTagPicker) {
        TagPickerBottomSheet(
            allTags = allTags,
            selectedTagIds = selectedTagIds,
            onTagToggle = { tag ->
                selectedTagIds = if (tag.id in selectedTagIds) {
                    selectedTagIds - tag.id
                } else {
                    selectedTagIds + tag.id
                }
            },
            onDismiss = { showTagPicker = false }
        )
    }
}

@SuppressLint("ViewModelConstructorInComposable")
@Preview(name = "NoteDetail Light")
@Composable
fun NoteDetailPageLightPreview() {
    VentNotePreviewTheme(darkTheme = false) {
        NoteDetailPage(
            navHostController = rememberNavController(),
            viewModel = NoteDetailPageMockVM(),
            id = "0"
        )
    }
}

@SuppressLint("ViewModelConstructorInComposable")
@Preview(name = "NoteDetail Dark")
@Composable
fun NoteDetailPageDarkPreview() {
    VentNotePreviewTheme(darkTheme = true) {
        NoteDetailPage(
            navHostController = rememberNavController(),
            viewModel = NoteDetailPageMockVM(),
            id = "0"
        )
    }
}