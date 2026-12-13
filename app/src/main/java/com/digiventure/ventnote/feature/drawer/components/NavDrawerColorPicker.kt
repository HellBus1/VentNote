package com.digiventure.ventnote.feature.drawer.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.digiventure.ventnote.commons.ColorPalletName
import com.digiventure.ventnote.commons.Constants.EMPTY_STRING
import com.digiventure.ventnote.commons.TestTags
import com.digiventure.ventnote.ui.ColorSchemeChoice
import com.digiventure.ventnote.ui.theme.components.SwatchCheckDarkInk
import com.digiventure.ventnote.ui.theme.components.SwatchCheckLightInk

data class ColorPickerOption(
    val color: Color,
    val name: String,
    val tag: String
)

@Composable
fun NavDrawerColorPicker(
    leftIcon: ImageVector,
    title: String,
    selectedPallet: String = ColorPalletName.PURPLE,
    isDark: Boolean = false,
    testTagName: String = EMPTY_STRING,
    onColorPicked: (color: Pair<Color, String>) -> Unit
) {
    val colorList = listOf(
        ColorPickerOption(
            ColorSchemeChoice.getSwatchColor(ColorPalletName.PURPLE, isDark),
            ColorPalletName.PURPLE,
            TestTags.THEME_COLOR_PURPLE
        ),
        ColorPickerOption(
            ColorSchemeChoice.getSwatchColor(ColorPalletName.CRIMSON, isDark),
            ColorPalletName.CRIMSON,
            TestTags.THEME_COLOR_CRIMSON
        ),
        ColorPickerOption(
            ColorSchemeChoice.getSwatchColor(ColorPalletName.CADMIUM_GREEN, isDark),
            ColorPalletName.CADMIUM_GREEN,
            TestTags.THEME_COLOR_CADMIUM_GREEN
        ),
        ColorPickerOption(
            ColorSchemeChoice.getSwatchColor(ColorPalletName.COBALT_BLUE, isDark),
            ColorPalletName.COBALT_BLUE,
            TestTags.THEME_COLOR_COBALT_BLUE
        )
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .semantics { testTag = testTagName }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                modifier = Modifier.size(36.dp),
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = leftIcon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Text(
                text = title.replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.padding(start = 16.dp)
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 48.dp, top = 4.dp)
        ) {
            colorList.forEach { option ->
                val isSelected = selectedPallet == option.name
                val checkTint = if (option.color.luminance() > 0.5f) {
                    SwatchCheckDarkInk
                } else {
                    SwatchCheckLightInk
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .semantics { testTag = option.tag }
                        .clickable { onColorPicked(Pair(option.color, option.name)) }
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(option.color)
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
                        androidx.compose.animation.AnimatedVisibility(
                            visible = isSelected,
                            enter = fadeIn() + scaleIn(initialScale = 0.7f),
                            exit = fadeOut() + scaleOut(targetScale = 0.7f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected theme",
                                tint = checkTint,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
