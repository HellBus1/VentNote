package com.digiventure.ventnote.feature.notes.components.item

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.digiventure.ventnote.R
import com.digiventure.ventnote.commons.Constants
import com.digiventure.ventnote.commons.DateUtil
import com.digiventure.ventnote.commons.TestTags
import com.digiventure.ventnote.commons.richtext.MarkdownParser
import com.digiventure.ventnote.data.persistence.NoteModel
import com.digiventure.ventnote.data.persistence.TagModel
import com.digiventure.ventnote.feature.tag_manager.components.TagChip
import com.digiventure.ventnote.ui.theme.components.VentNotePreviewTheme
import java.util.Date

/** Pushpin vector icon drawn programmatically to avoid an extra drawable resource dependency. */
private val PinIcon: ImageVector = ImageVector.Builder(
    name = "PinIcon",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f
).apply {
    path(fill = SolidColor(Color.Black)) {
        moveTo(16f, 9f)
        verticalLineTo(4f)
        horizontalLineTo(17f)
        curveTo(17.55f, 4f, 18f, 3.55f, 18f, 3f)
        curveTo(18f, 2.45f, 17.55f, 2f, 17f, 2f)
        horizontalLineTo(7f)
        curveTo(6.45f, 2f, 6f, 2.45f, 6f, 3f)
        curveTo(6f, 3.55f, 6.45f, 4f, 7f, 4f)
        horizontalLineTo(8f)
        verticalLineTo(9f)
        curveTo(8f, 10.86f, 6.21f, 12f, 5f, 12f)
        verticalLineTo(14f)
        horizontalLineTo(11f)
        verticalLineTo(21f)
        lineTo(12f, 22f)
        lineTo(13f, 21f)
        verticalLineTo(14f)
        horizontalLineTo(19f)
        verticalLineTo(12f)
        curveTo(17.79f, 12f, 16f, 10.86f, 16f, 9f)
        close()
    }
}.build()

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NotesItem(
    isMarking: Boolean,
    isMarked: Boolean,
    data: NoteModel,
    tags: List<TagModel> = emptyList(),
    noteViewMode: String = Constants.VIEW_MODE_LIST,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onCheckClick: () -> Unit,
    onPinClick: () -> Unit = {}
) {
    val haptics = LocalHapticFeedback.current
    val cardShape = MaterialTheme.shapes.medium

    val containerColor by animateColorAsState(
        targetValue = if (isMarked) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        animationSpec = tween(durationMillis = 180),
        label = "card_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isMarked -> MaterialTheme.colorScheme.primary
            data.isPinned -> MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            else -> MaterialTheme.colorScheme.outlineVariant
        },
        animationSpec = tween(durationMillis = 180),
        label = "card_border"
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isMarked) 1.5.dp else 1.dp,
        animationSpec = tween(durationMillis = 180),
        label = "card_border_width"
    )
    val pinnedIconTint by animateColorAsState(
        targetValue = if (data.isPinned) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
        },
        animationSpec = tween(durationMillis = 180),
        label = "pin_tint"
    )

    val untitledText = stringResource(R.string.untitled)
    val titleText = if (data.title.isEmpty()) untitledText else data.title
    val parsedTitle = remember(titleText) {
        MarkdownParser.parseToAnnotatedString(titleText)
    }
    val parsedNote = remember(data.note) {
        // Cards show at most 3-6 lines; cap preview parsing so multi-KB notes never drop frames on scroll
        val previewSource = if (data.note.length > 400) data.note.take(400) else data.note
        MarkdownParser.parseToAnnotatedString(previewSource)
    }
    val formattedDate = remember(data.updatedAt) {
        DateUtil.formatNoteDate(data.updatedAt)
    }
    val descriptionMaxLines = if (noteViewMode == Constants.VIEW_MODE_STAGGERED) 6 else 3

    Surface(
        shape = cardShape,
        color = containerColor,
        border = BorderStroke(width = borderWidth, color = borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Note item ${data.id}" }
            .clip(cardShape)
            .combinedClickable(
                onClick = { if (isMarking) onCheckClick() else onClick() },
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick()
                }
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = parsedTitle,
                    maxLines = if (noteViewMode == Constants.VIEW_MODE_STAGGERED) 2 else 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    ),
                    modifier = Modifier.weight(1f)
                )

                if (isMarking) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clickable(onClick = onCheckClick)
                    ) {
                        if (isMarked) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = 1.5.dp,
                                        color = MaterialTheme.colorScheme.outline,
                                        shape = CircleShape
                                    )
                            )
                        }
                    }
                } else {
                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onPinClick()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .semantics { testTag = "${TestTags.PIN_ICON_BUTTON}_${data.id}" }
                    ) {
                        Icon(
                            imageVector = PinIcon,
                            contentDescription = if (data.isPinned) "Unpin note" else "Pin note",
                            tint = pinnedIconTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (data.note.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = parsedNote,
                    maxLines = descriptionMaxLines,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.padding(end = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = formattedDate,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                ),
                modifier = Modifier.padding(end = 8.dp)
            )

            if (tags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .horizontalScroll(rememberScrollState())
                ) {
                    tags.forEach { tag ->
                        TagChip(tag = tag, compact = true)
                    }
                }
            }
        }
    }
}

@Preview(name = "NoteItem Light Short")
@Composable
private fun NoteItemLightShortPreview() {
    VentNotePreviewTheme(darkTheme = false) {
        NotesItem(
            isMarking = false,
            isMarked = false,
            data = NoteModel(
                id = 1,
                title = "Weekend groceries",
                note = "- Oat milk\n- Sourdough bread\n- **Espresso beans**",
                updatedAt = Date(),
                isPinned = true
            ),
            tags = listOf(TagModel(1, "Personal", "#42A5F5"), TagModel(2, "Errands", "#FFCA28")),
            onClick = {},
            onLongClick = {},
            onCheckClick = {}
        )
    }
}

@Preview(name = "NoteItem Dark Long & Selected")
@Composable
private fun NoteItemDarkLongPreview() {
    VentNotePreviewTheme(darkTheme = true) {
        NotesItem(
            isMarking = true,
            isMarked = true,
            data = NoteModel(
                id = 2,
                title = "Quarterly architecture notes for offline sync and local storage optimization",
                note = "Keep SQLite migrations deterministic, preserve user timestamps across backup restores, and make sure every list item glides cleanly during filtering and sorting without visual jitter.",
                updatedAt = Date(),
                isPinned = false
            ),
            tags = listOf(TagModel(1, "Engineering", "#26A69A")),
            onClick = {},
            onLongClick = {},
            onCheckClick = {}
        )
    }
}
