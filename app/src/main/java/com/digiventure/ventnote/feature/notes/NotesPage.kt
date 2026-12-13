package com.digiventure.ventnote.feature.notes

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.digiventure.ventnote.R
import com.digiventure.ventnote.commons.Constants
import com.digiventure.ventnote.commons.TestTags
import com.digiventure.ventnote.components.dialog.LoadingDialog
import com.digiventure.ventnote.components.dialog.TextDialog
import com.digiventure.ventnote.data.persistence.NoteModel
import com.digiventure.ventnote.feature.notes.components.TagChipBar
import com.digiventure.ventnote.feature.notes.components.item.NotesItem
import com.digiventure.ventnote.feature.notes.components.navbar.NotesAppBar
import com.digiventure.ventnote.feature.notes.components.searchbar.SearchBar
import com.digiventure.ventnote.feature.notes.components.sheets.FilterSheet
import com.digiventure.ventnote.feature.notes.viewmodel.NotesPageBaseVM
import com.digiventure.ventnote.feature.notes.viewmodel.NotesPageMockVM
import com.digiventure.ventnote.feature.notes.viewmodel.NotesPageVM
import com.digiventure.ventnote.navigation.PageNavigation
import com.digiventure.ventnote.ui.theme.components.VentNotePreviewTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesPage(
    navHostController: NavHostController,
    viewModel: NotesPageBaseVM = hiltViewModel<NotesPageVM>(),
    openDrawer: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    var searchBarHeightPx by remember { mutableFloatStateOf(0f) }

    val listState = rememberLazyListState()
    val staggeredGridState = rememberLazyStaggeredGridState()

    val navigationActions = remember(navHostController) {
        PageNavigation(navHostController)
    }

    // Observe states
    val noteListState by viewModel.noteList.observeAsState()
    val loadingState by viewModel.loader.observeAsState()
    val searchQuery by viewModel.searchedTitleText
    val isMarking by viewModel.isMarking
    val markedNoteList = viewModel.markedNoteList
    val selectedTagId by viewModel.selectedTagId
    val allTagsState by viewModel.allTags.observeAsState()
    val allTags = allTagsState?.getOrNull() ?: emptyList()
    val noteTagsMapState by viewModel.noteTagsMap.observeAsState()
    val noteTagsMap = noteTagsMapState ?: emptyMap()
    val currentViewMode = viewModel.noteViewMode.value

    // Debounced search query (initialized from current query so returning from detail never flashes unfiltered notes)
    var debouncedSearchQuery by remember { mutableStateOf(searchQuery) }

    LaunchedEffect(searchQuery) {
        if (debouncedSearchQuery != searchQuery) {
            kotlinx.coroutines.delay(300)
            debouncedSearchQuery = searchQuery
        }
    }

    val scope = rememberCoroutineScope()
    val snackBarHostState = remember { SnackbarHostState() }

    val filteredNotes by remember {
        derivedStateOf {
            val notes = noteListState?.getOrNull() ?: emptyList()
            if (debouncedSearchQuery.isBlank()) {
                notes
            } else {
                notes.filter { note ->
                    note.title.contains(debouncedSearchQuery, ignoreCase = true) ||
                        note.note.contains(debouncedSearchQuery, ignoreCase = true)
                }
            }
        }
    }

    val markedNoteIds by remember {
        derivedStateOf { markedNoteList.mapTo(HashSet()) { it.id } }
    }

    val isFabExpanded by remember(currentViewMode) {
        derivedStateOf {
            if (currentViewMode == Constants.VIEW_MODE_STAGGERED) {
                staggeredGridState.firstVisibleItemIndex == 0 &&
                    staggeredGridState.firstVisibleItemScrollOffset < 40
            } else {
                listState.firstVisibleItemIndex == 0 &&
                    listState.firstVisibleItemScrollOffset < 40
            }
        }
    }

    val isFilteredEmpty = debouncedSearchQuery.isNotBlank() || selectedTagId != null

    // Dialog & bottom sheet states
    var showLoadingDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var openBottomSheet by rememberSaveable { mutableStateOf(false) }
    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(Unit) {
        viewModel.observeNotes()
    }

    LaunchedEffect(noteListState) {
        noteListState?.onFailure { error ->
            snackBarHostState.showSnackbar(
                message = error.message.orEmpty(),
                withDismissAction = true
            )
        }
    }

    // Debounce modal loading dialog so fast local Room queries (category switches,
    // pin toggles, returning from detail) never flash a dim scrim across the screen.
    LaunchedEffect(loadingState) {
        if (loadingState == true && filteredNotes.isNotEmpty()) {
            kotlinx.coroutines.delay(250)
            showLoadingDialog = true
        } else {
            showLoadingDialog = false
        }
    }

    val noteIsDeletedText = stringResource(R.string.note_is_successfully_deleted)

    val deleteNoteList = remember {
        {
            scope.launch {
                viewModel.deleteNoteList()
                    .onSuccess {
                        showDeleteDialog = false
                        viewModel.unMarkAllNote()
                        viewModel.closeMarkingEvent()
                        snackBarHostState.showSnackbar(
                            message = noteIsDeletedText,
                            withDismissAction = true
                        )
                    }
                    .onFailure { error ->
                        showDeleteDialog = false
                        snackBarHostState.showSnackbar(
                            message = error.message.orEmpty(),
                            withDismissAction = true
                        )
                    }
            }
        }
    }

    val onNoteClick = remember(isMarking) {
        { note: NoteModel ->
            if (isMarking) {
                viewModel.addToMarkedNoteList(note)
            } else {
                viewModel.closeMarkingEvent()
                navigationActions.navigateToDetailPage(note.id)
            }
        }
    }

    val onNoteLongClick = remember(isMarking) {
        { note: NoteModel ->
            if (!isMarking) {
                viewModel.isMarking.value = true
            }
            viewModel.addToMarkedNoteList(note)
        }
    }

    val onNoteCheckClick = remember {
        { note: NoteModel ->
            viewModel.addToMarkedNoteList(note)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            NotesAppBar(
                isMarking = isMarking,
                markedNoteListSize = markedNoteList.size,
                noteViewMode = currentViewMode,
                viewModeCallback = {
                    val nextMode = when (currentViewMode) {
                        Constants.VIEW_MODE_LIST -> Constants.VIEW_MODE_STAGGERED
                        else -> Constants.VIEW_MODE_LIST
                    }
                    viewModel.setNoteViewMode(nextMode)
                },
                toggleDrawerCallback = {
                    focusManager.clearFocus()
                    openDrawer()
                },
                selectAllCallback = { viewModel.markAllNote(filteredNotes) },
                unSelectAllCallback = viewModel::unMarkAllNote,
                closeMarkingCallback = viewModel::closeMarkingEvent,
                sortCallback = { openBottomSheet = true },
                deleteCallback = { showDeleteDialog = true },
                totalNotesCount = filteredNotes.size
            )
        },
        snackbarHost = { SnackbarHost(snackBarHostState) },
        floatingActionButton = {
            if (!isMarking) {
                ExtendedFloatingActionButton(
                    onClick = {
                        viewModel.closeMarkingEvent()
                        navigationActions.navigateToCreatePage()
                    },
                    expanded = isFabExpanded,
                    modifier = Modifier.semantics { testTag = TestTags.ADD_NOTE_FAB },
                    text = {
                        Text(
                            text = stringResource(R.string.add),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.fab)
                        )
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    elevation = FloatingActionButtonDefaults.elevation(
                        defaultElevation = 2.dp,
                        pressedElevation = 4.dp,
                        focusedElevation = 2.dp,
                        hoveredElevation = 3.dp
                    ),
                    shape = MaterialTheme.shapes.medium
                )
            }
        },
        content = { contentPadding ->
            val topInset = contentPadding.calculateTopPadding()
            val bottomClearance = contentPadding.calculateBottomPadding() + 96.dp

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) {
                        focusManager.clearFocus()
                    }
                    .padding(top = topInset)
            ) {
                val listModifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .semantics { testTag = TestTags.NOTE_RV }

                AnimatedContent(
                    targetState = currentViewMode,
                    transitionSpec = {
                        fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                    },
                    label = "view_mode_transition"
                ) { mode ->
                    when (mode) {
                        Constants.VIEW_MODE_STAGGERED -> {
                            LazyVerticalStaggeredGrid(
                                columns = StaggeredGridCells.Adaptive(minSize = 168.dp),
                                state = staggeredGridState,
                                modifier = listModifier,
                                verticalItemSpacing = 12.dp,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(
                                    start = 16.dp,
                                    end = 16.dp,
                                    top = 8.dp,
                                    bottom = bottomClearance
                                )
                            ) {
                                item(key = "tag_chip_bar", span = StaggeredGridItemSpan.FullLine) {
                                    TagChipBar(
                                        tags = allTags,
                                        selectedTagId = selectedTagId,
                                        onTagSelected = { viewModel.selectedTagId.value = it },
                                        onAddTag = { navigationActions.navigateToTagManagerPage() },
                                        contentPadding = PaddingValues(0.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                item(key = "search_bar", span = StaggeredGridItemSpan.FullLine) {
                                    Box(
                                        modifier = Modifier
                                            .onGloballyPositioned { coords ->
                                                searchBarHeightPx = coords.size.height.toFloat()
                                                scrollBehavior.state.heightOffsetLimit = -searchBarHeightPx
                                            }
                                            .fillMaxWidth()
                                            .padding(bottom = 4.dp)
                                    ) {
                                        SearchBar(
                                            query = searchQuery,
                                            onQueryChange = { viewModel.searchedTitleText.value = it }
                                        )
                                    }
                                }

                                if (filteredNotes.isEmpty() && noteListState != null) {
                                    item(key = "empty_state", span = StaggeredGridItemSpan.FullLine) {
                                        EmptyNotesState(isFiltered = isFilteredEmpty)
                                    }
                                } else {
                                    items(
                                        items = filteredNotes,
                                        key = { note -> note.id }
                                    ) { note ->
                                        val noteTags = remember(noteTagsMap, note.id) {
                                            noteTagsMap[note.id] ?: emptyList()
                                        }
                                        Box(modifier = Modifier.animateItem()) {
                                            NotesItem(
                                                isMarking = isMarking,
                                                isMarked = note.id in markedNoteIds,
                                                data = note,
                                                tags = noteTags,
                                                noteViewMode = mode,
                                                onClick = { onNoteClick(note) },
                                                onLongClick = { onNoteLongClick(note) },
                                                onCheckClick = { onNoteCheckClick(note) },
                                                onPinClick = {
                                                    scope.launch {
                                                        viewModel.toggleNotePin(note.id, !note.isPinned)
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        else -> {
                            LazyColumn(
                                state = listState,
                                modifier = listModifier,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(top = 8.dp, bottom = bottomClearance)
                            ) {
                                item(key = "tag_chip_bar") {
                                    TagChipBar(
                                        tags = allTags,
                                        selectedTagId = selectedTagId,
                                        onTagSelected = { viewModel.selectedTagId.value = it },
                                        onAddTag = { navigationActions.navigateToTagManagerPage() },
                                        contentPadding = PaddingValues(horizontal = 16.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                item(key = "search_bar") {
                                    Box(
                                        modifier = Modifier
                                            .onGloballyPositioned { coords ->
                                                searchBarHeightPx = coords.size.height.toFloat()
                                                scrollBehavior.state.heightOffsetLimit = -searchBarHeightPx
                                            }
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp)
                                            .padding(bottom = 4.dp)
                                    ) {
                                        SearchBar(
                                            query = searchQuery,
                                            onQueryChange = { viewModel.searchedTitleText.value = it }
                                        )
                                    }
                                }

                                if (filteredNotes.isEmpty() && noteListState != null) {
                                    item(key = "empty_state") {
                                        EmptyNotesState(isFiltered = isFilteredEmpty)
                                    }
                                } else {
                                    items(
                                        items = filteredNotes,
                                        key = { note -> note.id }
                                    ) { note ->
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp)
                                                .animateItem()
                                        ) {
                                            val noteTags = remember(noteTagsMap, note.id) {
                                                noteTagsMap[note.id] ?: emptyList()
                                            }
                                            NotesItem(
                                                isMarking = isMarking,
                                                isMarked = note.id in markedNoteIds,
                                                data = note,
                                                tags = noteTags,
                                                noteViewMode = mode,
                                                onClick = { onNoteClick(note) },
                                                onLongClick = { onNoteLongClick(note) },
                                                onCheckClick = { onNoteCheckClick(note) },
                                                onPinClick = {
                                                    scope.launch {
                                                        viewModel.toggleNotePin(note.id, !note.isPinned)
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .windowInsetsBottomHeight(WindowInsets.navigationBars)
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.92f))
                )
            }
        },
        modifier = Modifier.semantics { testTag = TestTags.NOTES_PAGE }
    )

    if (showLoadingDialog) {
        LoadingDialog(
            isOpened = true,
            onDismissCallback = { showLoadingDialog = false },
            modifier = Modifier.semantics { testTag = TestTags.LOADING_DIALOG }
        )
    }

    if (showDeleteDialog) {
        TextDialog(
            isOpened = true,
            isDestructive = true,
            onDismissCallback = { showDeleteDialog = false },
            onConfirmCallback = { deleteNoteList() },
            modifier = Modifier.semantics { testTag = TestTags.CONFIRMATION_DIALOG }
        )
    }

    if (openBottomSheet) {
        FilterSheet(
            openBottomSheet = openBottomSheet,
            bottomSheetState = bottomSheetState,
            onDismiss = { openBottomSheet = false },
            sortAndOrderData = viewModel.sortAndOrderData.value
        ) { sortBy, orderBy ->
            viewModel.sortAndOrder(sortBy, orderBy)
        }
    }
}

@Composable
private fun EmptyNotesState(isFiltered: Boolean) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 64.dp)
    ) {
        Surface(
            modifier = Modifier.size(64.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isFiltered) Icons.Rounded.Search else Icons.Rounded.Edit,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(
                if (isFiltered) R.string.no_matching_notes_title else R.string.no_notes_yet_title
            ),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(
                if (isFiltered) R.string.no_matching_notes_subtitle else R.string.no_notes_yet_subtitle
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(name = "NotesPage Light")
@Composable
@SuppressLint("ViewModelConstructorInComposable")
fun NotesPageLightPreview() {
    VentNotePreviewTheme(darkTheme = false) {
        NotesPage(
            navHostController = rememberNavController(),
            viewModel = NotesPageMockVM()
        ) { }
    }
}

@Preview(name = "NotesPage Dark")
@Composable
@SuppressLint("ViewModelConstructorInComposable")
fun NotesPageDarkPreview() {
    VentNotePreviewTheme(darkTheme = true) {
        NotesPage(
            navHostController = rememberNavController(),
            viewModel = NotesPageMockVM()
        ) { }
    }
}
