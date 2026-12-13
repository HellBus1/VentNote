package com.digiventure.ventnote.feature.widget

import com.digiventure.ventnote.commons.ColorPalletName
import com.digiventure.ventnote.commons.ColorSchemeName
import com.digiventure.ventnote.ui.ColorSchemeChoice
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VentNoteWidgetColorsTest {

    @Test
    fun from_resolvesAllFourPalettesInLightAndDarkMode() {
        val palettes = listOf(
            ColorPalletName.PURPLE,
            ColorPalletName.CRIMSON,
            ColorPalletName.CADMIUM_GREEN,
            ColorPalletName.COBALT_BLUE
        )
        val modes = listOf(ColorSchemeName.LIGHT_MODE, ColorSchemeName.DARK_MODE)

        for (mode in modes) {
            for (palette in palettes) {
                val expected = ColorSchemeChoice.getColorScheme(mode, palette)
                val widgetColors = VentNoteWidgetColors.from(
                    WidgetThemeConfig(colorSchemeName = mode, colorPalletName = palette)
                )

                assertEquals(expected.background, widgetColors.widgetBackground)
                assertEquals(expected.surfaceContainerLowest, widgetColors.canvasBackground)
                assertEquals(expected.surfaceContainerLow, widgetColors.cardBackground)
                assertEquals(expected.surfaceContainer, widgetColors.headerBackground)
                assertEquals(expected.surfaceContainerHigh, widgetColors.chipBackground)
                assertEquals(expected.primary, widgetColors.primary)
                assertEquals(expected.onPrimary, widgetColors.onPrimary)
                assertEquals(expected.primaryContainer, widgetColors.primaryContainer)
                assertEquals(expected.onPrimaryContainer, widgetColors.onPrimaryContainer)
                assertEquals(expected.onSurface, widgetColors.onSurface)
                assertEquals(expected.onSurfaceVariant, widgetColors.onSurfaceVariant)
                assertEquals(expected.outlineVariant, widgetColors.outlineVariant)
            }
        }
    }

    @Test
    fun from_emptyPreferences_defaultsToLightPurple() {
        val expected = ColorSchemeChoice.getColorScheme(
            ColorSchemeName.LIGHT_MODE,
            ColorPalletName.PURPLE
        )
        val widgetColors = VentNoteWidgetColors.from(
            WidgetThemeConfig(colorSchemeName = "", colorPalletName = "")
        )

        assertEquals(expected.primary, widgetColors.primary)
        assertEquals(expected.background, widgetColors.widgetBackground)
        assertEquals(expected.surfaceContainerLow, widgetColors.cardBackground)
    }

    @Test
    fun widgetThemeConfig_isDarkReflectsSchemeName() {
        assertTrue(WidgetThemeConfig(colorSchemeName = ColorSchemeName.DARK_MODE).isDark)
        assertFalse(WidgetThemeConfig(colorSchemeName = ColorSchemeName.LIGHT_MODE).isDark)
        assertFalse(WidgetThemeConfig(colorSchemeName = "").isDark)
    }

    @Test
    fun from_unknownPreferences_fallsBackWithoutCrashing() {
        val fallbackExpected = ColorSchemeChoice.getColorScheme("unknown_scheme", "unknown_palette")
        val resolved = VentNoteWidgetColors.from(
            WidgetThemeConfig(colorSchemeName = "unknown_scheme", colorPalletName = "unknown_palette")
        )

        assertEquals(fallbackExpected.background, resolved.widgetBackground)
        assertEquals(fallbackExpected.primary, resolved.primary)
    }
}
