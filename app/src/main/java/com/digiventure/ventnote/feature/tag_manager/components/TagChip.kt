package com.digiventure.ventnote.feature.tag_manager.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.digiventure.ventnote.data.persistence.TagModel
import com.digiventure.ventnote.ui.theme.components.TagFallbackNeutral

/**
 * Reusable editorial tag chip composable with WCAG AA contrast.
 * Uses the user's tag color as a crisp dot and selection accent while keeping
 * label text on semantic [MaterialTheme.colorScheme.onSurface] so bright hues
 * (e.g., yellow/lime) remain legible in both Light and Dark modes.
 */
@Composable
fun TagChip(
    tag: TagModel,
    isSelected: Boolean = false,
    onClick: (() -> Unit)? = null,
    onRemove: (() -> Unit)? = null,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val tagColor = remember(tag.colorHex) { parseColor(tag.colorHex) }
    val chipShape = CircleShape

    val containerColor by animateColorAsState(
        targetValue = if (isSelected) {
            tagColor.copy(alpha = 0.16f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        animationSpec = tween(180),
        label = "tag_chip_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) {
            tagColor
        } else {
            MaterialTheme.colorScheme.outlineVariant
        },
        animationSpec = tween(180),
        label = "tag_chip_border"
    )

    val minHeight = if (compact) 28.dp else 36.dp
    val horizontalEnd = if (onRemove != null) 6.dp else 12.dp

    Surface(
        shape = chipShape,
        color = containerColor,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = borderColor
        ),
        modifier = modifier
            .heightIn(min = minHeight)
            .clip(chipShape)
            .semantics { testTag = "tag_chip_${tag.name}" }
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick)
                else Modifier
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(
                start = if (compact) 8.dp else 12.dp,
                end = if (compact && onRemove == null) 10.dp else horizontalEnd,
                top = 4.dp,
                bottom = 4.dp
            )
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(tagColor)
            )

            Spacer(modifier = Modifier.width(6.dp))

            Text(
                text = tag.name,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                )
            )

            if (onRemove != null) {
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onRemove)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Remove tag ${tag.name}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

/**
 * Parse a hex color string (e.g. "#EF5350" or "EF5350") to [Color].
 * Falls back to [TagFallbackNeutral] if the string is malformed.
 */
fun parseColor(hex: String): Color {
    return try {
        val cleaned = hex.trimStart('#')
        val colorLong = cleaned.toLong(16)
        val color = if (cleaned.length == 6) 0xFF000000L or colorLong else colorLong
        Color(color)
    } catch (_: Exception) {
        TagFallbackNeutral
    }
}
