package com.digiventure.ventnote.feature.note_creation

import android.annotation.SuppressLint
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalFocusManager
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import com.digiventure.ventnote.ui.theme.components.VentNotePreviewTheme
import com.digiventure.ventnote.commons.Constants.EMPTY_STRING
import com.digiventure.ventnote.commons.TestTags
import com.digiventure.ventnote.components.dialog.TextDialog
import com.digiventure.ventnote.data.persistence.NoteModel
import com.digiventure.ventnote.feature.note_creation.components.navbar.EnhancedBottomAppBar
import com.digiventure.ventnote.feature.note_creation.components.navbar.NoteCreationAppBar
import com.digiventure.ventnote.feature.note_creation.components.section.NoteSection
import com.digiventure.ventnote.feature.note_creation.components.section.TitleSection
import com.digiventure.ventnote.feature.note_creation.viewmodel.NoteCreationPageBaseVM
import com.digiventure.ventnote.feature.note_creation.viewmodel.NoteCreationPageMockVM
import com.digiventure.ventnote.feature.note_creation.viewmodel.NoteCreationPageVM
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.livedata.observeAsState
import com.digiventure.ventnote.feature.tag_manager.components.TagChip
import com.digiventure.ventnote.feature.tag_manager.components.TagPickerBottomSheet

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NoteCreationPage(
    navHostController: NavHostController,
    viewModel: NoteCreationPageBaseVM = hiltViewModel<NoteCreationPageVM>()
) {
    val titleTextFieldText = stringResource(R.string.title_textField)
    val bodyTextFieldText = stringResource(R.string.body_textField)

    // String resources - optimized to avoid recomputation
    val titleTextField = remember { "${titleTextFieldText}-${TestTags.NOTE_CREATION_PAGE}" }
    val bodyTextField = remember { "${bodyTextFieldText}-${TestTags.NOTE_CREATION_PAGE}" }
    val titleInput = stringResource(R.string.title_textField_input)
    val bodyInput = stringResource(R.string.body_textField_input)

    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()

    // Track which field is focused for the formatting toolbar
    val activeRichTextState = remember { mutableStateOf(viewModel.richTextState) }

    // Optimized state management - using delegation for better performance
    val requiredDialogState = remember { mutableStateOf(false) }
    val cancelDialogState = remember { mutableStateOf(false) }
    val snackBarHostState = remember { SnackbarHostState() }

    val allTagsState by viewModel.allTags.observeAsState()
    val allTags = allTagsState?.getOrNull() ?: emptyList()
    var selectedTagIds by viewModel.selectedTagIds
    var showTagPicker by remember { mutableStateOf(false) }

    // Extracted and optimized addNote function
    val noteIsSuccessfullyAddedText = stringResource(R.string.successfully_added)
    fun addNote() {
        // Sync both richTextStates before saving
        viewModel.titleText.value = viewModel.titleRichTextState.toMarkdown()
        viewModel.descriptionText.value = viewModel.richTextState.toMarkdown()

        val titlePlain = viewModel.titleRichTextState.toPlainText()
        val bodyPlain = viewModel.richTextState.toPlainText()

        if (bodyPlain.isEmpty()) {
            requiredDialogState.value = true
        } else {
            scope.launch {
                viewModel.addNote(
                    NoteModel(
                        id = 0,
                        title = viewModel.titleText.value,
                        note = viewModel.descriptionText.value
                    )
                ).onSuccess {
                    withContext(Dispatchers.Main) {
                        navHostController.popBackStack()
                        snackBarHostState.showSnackbar(
                            message = noteIsSuccessfullyAddedText,
                            withDismissAction = true
                        )
                    }
                }.onFailure {
                    withContext(Dispatchers.Main) {
                        snackBarHostState.showSnackbar(
                            message = it.message ?: EMPTY_STRING,
                            withDismissAction = true
                        )
                    }
                }
            }
        }
    }

    // Optimized scroll behavior - remember to prevent recreation
    val appBarState = rememberTopAppBarState()
    val scrollBehaviorState = TopAppBarDefaults.enterAlwaysScrollBehavior(appBarState)
    val scrollBehavior = remember { scrollBehaviorState }

    val handleBackPress: () -> Unit = {
        val hasContent = viewModel.titleRichTextState.toPlainText().isNotBlank() ||
                viewModel.richTextState.toPlainText().isNotBlank() ||
                selectedTagIds.isNotEmpty()
        if (hasContent) {
            cancelDialogState.value = true
        } else {
            navHostController.popBackStack()
        }
    }

    BackHandler(onBack = handleBackPress)

    Scaffold(
        topBar = {
            NoteCreationAppBar(
                onBackPressed = handleBackPress,
                scrollBehavior = scrollBehavior
            )
        },
        snackbarHost = {
            SnackbarHost(
                hostState = snackBarHostState,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        },
        content = { contentPadding ->
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .padding(contentPadding)
                    .fillMaxSize(),
                contentAlignment = androidx.compose.ui.Alignment.TopCenter
            ) {
            Column(
                modifier = Modifier
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) {
                        focusManager.clearFocus()
                    }
                    .fillMaxHeight()
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                TitleSection(
                    titleRichTextState = viewModel.titleRichTextState,
                    titleTextField = titleTextField,
                    titleInput = titleInput,
                    onFocusChanged = { focused ->
                        if (focused) activeRichTextState.value = viewModel.titleRichTextState
                    }
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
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
                            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (selectedTagIds.isEmpty()) "Add Tags" else "Edit",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }

                    val selectedTags = allTags.filter { it.id in selectedTagIds }
                    selectedTags.forEach { tag ->
                        TagChip(
                            tag = tag,
                            onRemove = {
                                selectedTagIds = selectedTagIds - tag.id
                            }
                        )
                    }
                }

                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                )

                NoteSection(
                    richTextState = viewModel.richTextState,
                    bodyTextField = bodyTextField,
                    bodyInput = bodyInput,
                    onFocusChanged = { focused ->
                        if (focused) activeRichTextState.value = viewModel.richTextState
                    }
                )
            }
            }
        },
        bottomBar = {
            EnhancedBottomAppBar(
                richTextState = activeRichTextState.value,
                onSaveClick = { addNote() }
            )
        },
        modifier = Modifier
            .semantics { testTag = TestTags.NOTE_CREATION_PAGE }
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    )

    // Optimized missing field calculation
    val emptyNoteText = stringResource(R.string.empty_note_placeholder)
    val noteBodyText = viewModel.richTextState.toPlainText()
    val missingFieldName = remember(noteBodyText) {
        if (noteBodyText.isEmpty()) emptyNoteText else EMPTY_STRING
    }

    if (requiredDialogState.value) {
        TextDialog(
            title = stringResource(R.string.required_title),
            description = stringResource(R.string.required_confirmation_text, missingFieldName),
            isOpened = requiredDialogState.value,
            onDismissCallback = { requiredDialogState.value = false },
            onConfirmCallback = { requiredDialogState.value = false },
            modifier = Modifier.semantics { testTag = TestTags.CONFIRMATION_DIALOG })
    }

    if (cancelDialogState.value) {
        TextDialog(
            title = stringResource(R.string.cancel_title),
            description = stringResource(R.string.cancel_confirmation_text),
            isOpened = cancelDialogState.value,
            onDismissCallback = { cancelDialogState.value = false },
            onConfirmCallback = {
                navHostController.popBackStack()
                cancelDialogState.value = false
            },
            modifier = Modifier.semantics { testTag = TestTags.CONFIRMATION_DIALOG })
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

@Preview(name = "NoteCreation Light")
@Composable
@SuppressLint("ViewModelConstructorInComposable")
fun NoteCreationPageLightPreview() {
    VentNotePreviewTheme(darkTheme = false) {
        NoteCreationPage(
            navHostController = rememberNavController(),
            viewModel = NoteCreationPageMockVM()
        )
    }
}

@Preview(name = "NoteCreation Dark")
@Composable
@SuppressLint("ViewModelConstructorInComposable")
fun NoteCreationPageDarkPreview() {
    VentNotePreviewTheme(darkTheme = true) {
        NoteCreationPage(
            navHostController = rememberNavController(),
            viewModel = NoteCreationPageMockVM()
        )
    }
}