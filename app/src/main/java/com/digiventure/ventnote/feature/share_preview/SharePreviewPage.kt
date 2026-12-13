package com.digiventure.ventnote.feature.share_preview

import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import com.digiventure.ventnote.ui.theme.components.VentNotePreviewTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.digiventure.ventnote.R
import com.digiventure.ventnote.commons.DateUtil
import com.digiventure.ventnote.commons.TestTags
import com.digiventure.ventnote.commons.richtext.MarkdownParser
import com.digiventure.ventnote.components.dialog.TextDialog
import com.digiventure.ventnote.data.persistence.NoteModel
import com.digiventure.ventnote.feature.share_preview.components.navbar.EnhancedBottomAppBar
import com.digiventure.ventnote.feature.share_preview.components.navbar.SharePreviewAppBar
import com.digiventure.ventnote.feature.share_preview.components.sheets.ShareSheet
import kotlinx.coroutines.launch
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SharePreviewPage(
    navHostController: NavHostController,
    note: NoteModel?
) {
    val appBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(appBarState)
    val rememberedScrollBehavior = remember { scrollBehavior }

    val shareNoteDialogState = remember { mutableStateOf(false) }
    val snackBarHostState = remember { SnackbarHostState() }

    val date = remember(note?.updatedAt, note?.createdAt) {
        DateUtil.formatNoteDate(note?.updatedAt ?: note?.createdAt ?: Date())
    }

    val untitledPlaceholder = stringResource(R.string.untitled)
    val emptyNotePlaceholder = stringResource(R.string.empty_note_placeholder)

    val rawTitle = note?.title?.takeIf { it.isNotBlank() } ?: untitledPlaceholder
    val rawText = note?.note?.takeIf { it.isNotBlank() } ?: emptyNotePlaceholder

    val parsedTitle = remember(rawTitle) {
        MarkdownParser.parseToAnnotatedString(rawTitle)
    }
    val parsedText = remember(rawText) {
        MarkdownParser.parseToAnnotatedString(rawText)
    }

    val joinedText = remember(date, parsedTitle, parsedText) {
        buildString {
            append(date)
            append("\n\n")
            append(parsedTitle.text)
            append("\n\n")
            append(parsedText.text)
        }
    }

    val openBottomSheet = rememberSaveable { mutableStateOf(false) }
    val bottomSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = false
    )

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val haptic = LocalHapticFeedback.current

    val handleShare = remember {
        {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)

            coroutineScope.launch {
                try {
                    shareText(joinedText, context)
                } catch (_: Exception) {
                    snackBarHostState.showSnackbar(
                        message = context.getString(R.string.failed_to_share_note),
                        duration = SnackbarDuration.Short
                    )
                } finally {
                    openBottomSheet.value = false
                }
            }
        }
    }

    Scaffold(
        topBar = {
            SharePreviewAppBar(
                onBackPressed = {
                    navHostController.navigateUp()
                },
                onHelpPressed = {
                    shareNoteDialogState.value = true
                },
                scrollBehavior = rememberedScrollBehavior
            )
        },
        snackbarHost = { SnackbarHost(snackBarHostState) },
        modifier = Modifier
            .semantics { testTag = TestTags.SHARE_PAGE }
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        content = { contentPadding ->
            Box(
                modifier = Modifier
                    .padding(contentPadding)
                    .fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(vertical = 16.dp)
                ) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.DateRange,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = date,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.semantics { testTag = TestTags.DATE_TEXT }
                                    )
                                }

                                SelectionContainer {
                                    Text(
                                        text = parsedTitle,
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            color = MaterialTheme.colorScheme.onSurface
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .semantics { testTag = TestTags.TITLE_TEXT }
                                    )
                                }

                                HorizontalDivider(
                                    thickness = 1.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                )

                                Spacer(modifier = Modifier.height(2.dp))

                                SelectionContainer {
                                    Text(
                                        text = parsedText,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            color = MaterialTheme.colorScheme.onSurface
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .semantics { testTag = TestTags.BODY_TEXT }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            EnhancedBottomAppBar(
                onCancelClick = { openBottomSheet.value = true },
            )
        }
    )

    if (shareNoteDialogState.value) {
        TextDialog(
            title = stringResource(R.string.information),
            description = stringResource(R.string.share_note_information),
            isOpened = true,
            onDismissCallback = { shareNoteDialogState.value = false },
            modifier = Modifier.semantics { testTag = TestTags.CONFIRMATION_DIALOG }
        )
    }

    if (openBottomSheet.value) {
        ShareSheet(
            isOpened = openBottomSheet.value,
            bottomSheetState = bottomSheetState,
            onDismissRequest = {
                openBottomSheet.value = false
            },
            onShareRequest = {
                handleShare()
            }
        )
    }

    BackHandler {
        navHostController.navigateUp()
    }
}

fun shareText(text: String, context: Context) {
    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, text)
        type = "text/plain"
    }

    val shareIntent = Intent.createChooser(sendIntent, context.getString(R.string.share_note))
    context.startActivity(shareIntent)
}

@Preview(name = "SharePreview Light")
@Composable
fun SharePreviewPageLightPreview() {
    VentNotePreviewTheme(darkTheme = false) {
        SharePreviewPage(
            navHostController = rememberNavController(),
            note = NoteModel(1, "Design Review", "Clean editorial card preview with comfortable prose line height.")
        )
    }
}

@Preview(name = "SharePreview Dark")
@Composable
fun SharePreviewPageDarkPreview() {
    VentNotePreviewTheme(darkTheme = true) {
        SharePreviewPage(
            navHostController = rememberNavController(),
            note = NoteModel(1, "Design Review", "Clean editorial card preview in Dark Mode.")
        )
    }
}