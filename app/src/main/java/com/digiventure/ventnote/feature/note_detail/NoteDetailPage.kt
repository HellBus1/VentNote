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

    LaunchedEffect(loadingState) {
        openLoadingDialog.value = loadingState == true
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(max = 800.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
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
                verticalArrangement = Arrangement.spacedBy(24.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                item {
                    TitleSection(
                        titleRichTextState = viewModel.titleRichTextState,
                        isEditingState = isEditingState,
                        titleTextField = strings["titleTextField"] ?: EMPTY_STRING,
                        titleInput = strings["titleInput"] ?: EMPTY_STRING,
                        onFocusChanged = { focused ->
                            if (focused) activeRichTextState.value = viewModel.titleRichTextState
                        }
                    )
                }

                item {
                    val currentTags = if (isEditingState) {
                        allTags.filter { it.id in selectedTagIds }
                    } else {
                        noteTags
                    }
                    if (currentTags.isNotEmpty() || isEditingState) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Tags",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (isEditingState) {
                                    val tintColor = MaterialTheme.colorScheme.primary
                                    val chipShape = androidx.compose.foundation.shape.RoundedCornerShape(50)
                                    Row(
                                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                                        modifier = Modifier
                                            .height(30.dp)
                                            .clip(chipShape)
                                            .background(tintColor.copy(alpha = 0.08f))
                                            .border(
                                                width = 1.dp,
                                                color = tintColor.copy(alpha = 0.4f),
                                                shape = chipShape
                                            )
                                            .clickable { showTagPicker = true }
                                            .padding(start = 10.dp, end = 10.dp, top = 5.dp, bottom = 5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = "Add tags",
                                            modifier = Modifier.size(12.dp),
                                            tint = tintColor
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (selectedTagIds.isEmpty()) "Add Tags" else "Edit",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = tintColor,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 12.sp
                                            )
                                        )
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
                    }
                }

                item {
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
        containerColor = MaterialTheme.colorScheme.surface,
    )

    // Dialogs
    val notePlaceholderText = stringResource(R.string.body_textField_input)

    val noteBodyText = viewModel.richTextState.toPlainText()
    val missingFieldName = remember(
        noteBodyText
    ) {
        if (noteBodyText.isEmpty()) notePlaceholderText else EMPTY_STRING
    }

    if (requiredDialogState.value) {
        TextDialog(
            title = stringResource(R.string.required_title),
            description = stringResource(R.string.required_confirmation_text, missingFieldName),
            isOpened = requiredDialogState.value,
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
@Preview
@Composable
fun NoteDetailPagePreview() {
    NoteDetailPage(
        navHostController = rememberNavController(),
        viewModel = NoteDetailPageMockVM(),
        id = "0"
    )
}