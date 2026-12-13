package com.digiventure.ventnote.feature.tag_manager.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.digiventure.ventnote.ui.theme.components.SwatchCheckDarkInk
import com.digiventure.ventnote.ui.theme.components.SwatchCheckLightInk

/** Fixed 12-color tag palette. */
val TAG_COLOR_PALETTE = listOf(
    "#EF5350" to "Red",
    "#EC407A" to "Pink",
    "#AB47BC" to "Purple",
    "#5C6BC0" to "Indigo",
    "#42A5F5" to "Blue",
    "#26C6DA" to "Cyan",
    "#26A69A" to "Teal",
    "#66BB6A" to "Green",
    "#D4E157" to "Lime",
    "#FFCA28" to "Yellow",
    "#FFA726" to "Orange",
    "#8D6E63" to "Brown"
)

/**
 * Adaptive swatch grid that reflows cleanly inside dialogs and bottom sheets
 * without unbounded LazyGrid crashes, with luminance-aware check contrast.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TagColorPicker(
    selectedHex: String,
    onColorSelected: (hex: String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Color",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            TAG_COLOR_PALETTE.forEach { (hex, name) ->
                val color = parseColor(hex)
                val isSelected = hex.equals(selectedHex, ignoreCase = true)
                ColorCircle(
                    color = color,
                    label = name,
                    isSelected = isSelected,
                    onClick = { onColorSelected(hex) }
                )
            }
        }
    }
}

@Composable
private fun ColorCircle(
    color: Color,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val checkTint = if (color.luminance() > 0.5f) SwatchCheckDarkInk else SwatchCheckLightInk

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .semantics { contentDescription = "Color: $label" }
            .clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(color)
                .then(
                    if (isSelected) {
                        Modifier.border(
                            width = 2.dp,
                            color = MaterialTheme.colorScheme.onSurface,
                            shape = CircleShape
                        )
                    } else {
                        Modifier.border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant,
                            shape = CircleShape
                        )
                    }
                )
        ) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Selected: $label",
                    tint = checkTint,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
