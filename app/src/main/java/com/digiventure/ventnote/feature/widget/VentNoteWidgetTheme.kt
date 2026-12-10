package com.digiventure.ventnote.feature.widget

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.glance.GlanceTheme
import androidx.glance.material3.ColorProviders
import com.digiventure.ventnote.commons.ColorPalletName
import com.digiventure.ventnote.commons.ColorSchemeName
import com.digiventure.ventnote.ui.ColorSchemeChoice

data class WidgetThemeConfig(
    val colorSchemeName: String = ColorSchemeName.LIGHT_MODE,
    val colorPalletName: String = ColorPalletName.PURPLE
) {
    val effectiveSchemeName: String
        get() = colorSchemeName.ifEmpty { ColorSchemeName.LIGHT_MODE }

    val effectivePalletName: String
        get() = colorPalletName.ifEmpty { ColorPalletName.PURPLE }

    val isDark: Boolean
        get() = effectiveSchemeName == ColorSchemeName.DARK_MODE
}

/**
 * Semantic Material 3 color tokens for VentNote Glance widgets, derived strictly from
 * [ColorSchemeChoice] so widgets stay 100% aligned with VentNote's 4 palettes and Light/Dark modes.
 */
data class VentNoteWidgetColors(
    val widgetBackground: Color,
    val canvasBackground: Color,
    val cardBackground: Color,
    val headerBackground: Color,
    val chipBackground: Color,
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val outlineVariant: Color
) {
    companion object {
        fun from(config: WidgetThemeConfig): VentNoteWidgetColors {
            val scheme = ColorSchemeChoice.getColorScheme(
                config.effectiveSchemeName,
                config.effectivePalletName
            )
            return VentNoteWidgetColors(
                widgetBackground = scheme.background,
                canvasBackground = scheme.surfaceContainerLowest,
                cardBackground = scheme.surfaceContainerLow,
                headerBackground = scheme.surfaceContainer,
                chipBackground = scheme.surfaceContainerHigh,
                primary = scheme.primary,
                onPrimary = scheme.onPrimary,
                primaryContainer = scheme.primaryContainer,
                onPrimaryContainer = scheme.onPrimaryContainer,
                onSurface = scheme.onSurface,
                onSurfaceVariant = scheme.onSurfaceVariant,
                outlineVariant = scheme.outlineVariant
            )
        }
    }
}

val LocalWidgetColors = staticCompositionLocalOf {
    VentNoteWidgetColors.from(WidgetThemeConfig())
}

@Composable
fun VentNoteGlanceTheme(
    themeConfig: WidgetThemeConfig,
    content: @Composable () -> Unit
) {
    val activeScheme = ColorSchemeChoice.getColorScheme(
        themeConfig.effectiveSchemeName,
        themeConfig.effectivePalletName
    )
    val widgetColors = VentNoteWidgetColors.from(themeConfig)
    val providers = ColorProviders(
        light = activeScheme,
        dark = activeScheme
    )

    CompositionLocalProvider(LocalWidgetColors provides widgetColors) {
        GlanceTheme(colors = providers) {
            content()
        }
    }
}
