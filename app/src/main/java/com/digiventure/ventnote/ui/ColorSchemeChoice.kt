package com.digiventure.ventnote.ui

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.digiventure.ventnote.commons.ColorPalletName
import com.digiventure.ventnote.commons.ColorSchemeName
import com.digiventure.ventnote.ui.theme.components.CadmiumGreenDarkOnPrimary
import com.digiventure.ventnote.ui.theme.components.CadmiumGreenDarkOnPrimaryContainer
import com.digiventure.ventnote.ui.theme.components.CadmiumGreenDarkOnSecondary
import com.digiventure.ventnote.ui.theme.components.CadmiumGreenDarkOnSecondaryContainer
import com.digiventure.ventnote.ui.theme.components.CadmiumGreenDarkOnTertiary
import com.digiventure.ventnote.ui.theme.components.CadmiumGreenDarkOnTertiaryContainer
import com.digiventure.ventnote.ui.theme.components.CadmiumGreenDarkPrimary
import com.digiventure.ventnote.ui.theme.components.CadmiumGreenDarkPrimaryContainer
import com.digiventure.ventnote.ui.theme.components.CadmiumGreenDarkSecondary
import com.digiventure.ventnote.ui.theme.components.CadmiumGreenDarkSecondaryContainer
import com.digiventure.ventnote.ui.theme.components.CadmiumGreenDarkTertiary
import com.digiventure.ventnote.ui.theme.components.CadmiumGreenDarkTertiaryContainer
import com.digiventure.ventnote.ui.theme.components.CadmiumGreenLightOnPrimary
import com.digiventure.ventnote.ui.theme.components.CadmiumGreenLightOnPrimaryContainer
import com.digiventure.ventnote.ui.theme.components.CadmiumGreenLightOnSecondary
import com.digiventure.ventnote.ui.theme.components.CadmiumGreenLightOnSecondaryContainer
import com.digiventure.ventnote.ui.theme.components.CadmiumGreenLightOnTertiary
import com.digiventure.ventnote.ui.theme.components.CadmiumGreenLightOnTertiaryContainer
import com.digiventure.ventnote.ui.theme.components.CadmiumGreenLightPrimary
import com.digiventure.ventnote.ui.theme.components.CadmiumGreenLightPrimaryContainer
import com.digiventure.ventnote.ui.theme.components.CadmiumGreenLightSecondary
import com.digiventure.ventnote.ui.theme.components.CadmiumGreenLightSecondaryContainer
import com.digiventure.ventnote.ui.theme.components.CadmiumGreenLightTertiary
import com.digiventure.ventnote.ui.theme.components.CadmiumGreenLightTertiaryContainer
import com.digiventure.ventnote.ui.theme.components.CobaltBlueDarkOnPrimary
import com.digiventure.ventnote.ui.theme.components.CobaltBlueDarkOnPrimaryContainer
import com.digiventure.ventnote.ui.theme.components.CobaltBlueDarkOnSecondary
import com.digiventure.ventnote.ui.theme.components.CobaltBlueDarkOnSecondaryContainer
import com.digiventure.ventnote.ui.theme.components.CobaltBlueDarkOnTertiary
import com.digiventure.ventnote.ui.theme.components.CobaltBlueDarkOnTertiaryContainer
import com.digiventure.ventnote.ui.theme.components.CobaltBlueDarkPrimary
import com.digiventure.ventnote.ui.theme.components.CobaltBlueDarkPrimaryContainer
import com.digiventure.ventnote.ui.theme.components.CobaltBlueDarkSecondary
import com.digiventure.ventnote.ui.theme.components.CobaltBlueDarkSecondaryContainer
import com.digiventure.ventnote.ui.theme.components.CobaltBlueDarkTertiary
import com.digiventure.ventnote.ui.theme.components.CobaltBlueDarkTertiaryContainer
import com.digiventure.ventnote.ui.theme.components.CobaltBlueLightOnPrimary
import com.digiventure.ventnote.ui.theme.components.CobaltBlueLightOnPrimaryContainer
import com.digiventure.ventnote.ui.theme.components.CobaltBlueLightOnSecondary
import com.digiventure.ventnote.ui.theme.components.CobaltBlueLightOnSecondaryContainer
import com.digiventure.ventnote.ui.theme.components.CobaltBlueLightOnTertiary
import com.digiventure.ventnote.ui.theme.components.CobaltBlueLightOnTertiaryContainer
import com.digiventure.ventnote.ui.theme.components.CobaltBlueLightPrimary
import com.digiventure.ventnote.ui.theme.components.CobaltBlueLightPrimaryContainer
import com.digiventure.ventnote.ui.theme.components.CobaltBlueLightSecondary
import com.digiventure.ventnote.ui.theme.components.CobaltBlueLightSecondaryContainer
import com.digiventure.ventnote.ui.theme.components.CobaltBlueLightTertiary
import com.digiventure.ventnote.ui.theme.components.CobaltBlueLightTertiaryContainer
import com.digiventure.ventnote.ui.theme.components.CrimsonDarkOnPrimary
import com.digiventure.ventnote.ui.theme.components.CrimsonDarkOnPrimaryContainer
import com.digiventure.ventnote.ui.theme.components.CrimsonDarkOnSecondary
import com.digiventure.ventnote.ui.theme.components.CrimsonDarkOnSecondaryContainer
import com.digiventure.ventnote.ui.theme.components.CrimsonDarkOnTertiary
import com.digiventure.ventnote.ui.theme.components.CrimsonDarkOnTertiaryContainer
import com.digiventure.ventnote.ui.theme.components.CrimsonDarkPrimary
import com.digiventure.ventnote.ui.theme.components.CrimsonDarkPrimaryContainer
import com.digiventure.ventnote.ui.theme.components.CrimsonDarkSecondary
import com.digiventure.ventnote.ui.theme.components.CrimsonDarkSecondaryContainer
import com.digiventure.ventnote.ui.theme.components.CrimsonDarkTertiary
import com.digiventure.ventnote.ui.theme.components.CrimsonDarkTertiaryContainer
import com.digiventure.ventnote.ui.theme.components.CrimsonLightOnPrimary
import com.digiventure.ventnote.ui.theme.components.CrimsonLightOnPrimaryContainer
import com.digiventure.ventnote.ui.theme.components.CrimsonLightOnSecondary
import com.digiventure.ventnote.ui.theme.components.CrimsonLightOnSecondaryContainer
import com.digiventure.ventnote.ui.theme.components.CrimsonLightOnTertiary
import com.digiventure.ventnote.ui.theme.components.CrimsonLightOnTertiaryContainer
import com.digiventure.ventnote.ui.theme.components.CrimsonLightPrimary
import com.digiventure.ventnote.ui.theme.components.CrimsonLightPrimaryContainer
import com.digiventure.ventnote.ui.theme.components.CrimsonLightSecondary
import com.digiventure.ventnote.ui.theme.components.CrimsonLightSecondaryContainer
import com.digiventure.ventnote.ui.theme.components.CrimsonLightTertiary
import com.digiventure.ventnote.ui.theme.components.CrimsonLightTertiaryContainer
import com.digiventure.ventnote.ui.theme.components.DarkBackground
import com.digiventure.ventnote.ui.theme.components.DarkError
import com.digiventure.ventnote.ui.theme.components.DarkErrorContainer
import com.digiventure.ventnote.ui.theme.components.DarkOnBackground
import com.digiventure.ventnote.ui.theme.components.DarkOnError
import com.digiventure.ventnote.ui.theme.components.DarkOnErrorContainer
import com.digiventure.ventnote.ui.theme.components.DarkOnSurface
import com.digiventure.ventnote.ui.theme.components.DarkOnSurfaceVariant
import com.digiventure.ventnote.ui.theme.components.DarkOutline
import com.digiventure.ventnote.ui.theme.components.DarkOutlineVariant
import com.digiventure.ventnote.ui.theme.components.DarkSurface
import com.digiventure.ventnote.ui.theme.components.DarkSurfaceContainer
import com.digiventure.ventnote.ui.theme.components.DarkSurfaceContainerHigh
import com.digiventure.ventnote.ui.theme.components.DarkSurfaceContainerHighest
import com.digiventure.ventnote.ui.theme.components.DarkSurfaceContainerLow
import com.digiventure.ventnote.ui.theme.components.DarkSurfaceContainerLowest
import com.digiventure.ventnote.ui.theme.components.DarkSurfaceVariant
import com.digiventure.ventnote.ui.theme.components.LightBackground
import com.digiventure.ventnote.ui.theme.components.LightError
import com.digiventure.ventnote.ui.theme.components.LightErrorContainer
import com.digiventure.ventnote.ui.theme.components.LightOnBackground
import com.digiventure.ventnote.ui.theme.components.LightOnError
import com.digiventure.ventnote.ui.theme.components.LightOnErrorContainer
import com.digiventure.ventnote.ui.theme.components.LightOnSurface
import com.digiventure.ventnote.ui.theme.components.LightOnSurfaceVariant
import com.digiventure.ventnote.ui.theme.components.LightOutline
import com.digiventure.ventnote.ui.theme.components.LightOutlineVariant
import com.digiventure.ventnote.ui.theme.components.LightSurface
import com.digiventure.ventnote.ui.theme.components.LightSurfaceContainer
import com.digiventure.ventnote.ui.theme.components.LightSurfaceContainerHigh
import com.digiventure.ventnote.ui.theme.components.LightSurfaceContainerHighest
import com.digiventure.ventnote.ui.theme.components.LightSurfaceContainerLow
import com.digiventure.ventnote.ui.theme.components.LightSurfaceContainerLowest
import com.digiventure.ventnote.ui.theme.components.LightSurfaceVariant
import com.digiventure.ventnote.ui.theme.components.PurpleDarkOnPrimary
import com.digiventure.ventnote.ui.theme.components.PurpleDarkOnPrimaryContainer
import com.digiventure.ventnote.ui.theme.components.PurpleDarkOnSecondary
import com.digiventure.ventnote.ui.theme.components.PurpleDarkOnSecondaryContainer
import com.digiventure.ventnote.ui.theme.components.PurpleDarkOnTertiary
import com.digiventure.ventnote.ui.theme.components.PurpleDarkOnTertiaryContainer
import com.digiventure.ventnote.ui.theme.components.PurpleDarkPrimary
import com.digiventure.ventnote.ui.theme.components.PurpleDarkPrimaryContainer
import com.digiventure.ventnote.ui.theme.components.PurpleDarkSecondary
import com.digiventure.ventnote.ui.theme.components.PurpleDarkSecondaryContainer
import com.digiventure.ventnote.ui.theme.components.PurpleDarkTertiary
import com.digiventure.ventnote.ui.theme.components.PurpleDarkTertiaryContainer
import com.digiventure.ventnote.ui.theme.components.PurpleLightOnPrimary
import com.digiventure.ventnote.ui.theme.components.PurpleLightOnPrimaryContainer
import com.digiventure.ventnote.ui.theme.components.PurpleLightOnSecondary
import com.digiventure.ventnote.ui.theme.components.PurpleLightOnSecondaryContainer
import com.digiventure.ventnote.ui.theme.components.PurpleLightOnTertiary
import com.digiventure.ventnote.ui.theme.components.PurpleLightOnTertiaryContainer
import com.digiventure.ventnote.ui.theme.components.PurpleLightPrimary
import com.digiventure.ventnote.ui.theme.components.PurpleLightPrimaryContainer
import com.digiventure.ventnote.ui.theme.components.PurpleLightSecondary
import com.digiventure.ventnote.ui.theme.components.PurpleLightSecondaryContainer
import com.digiventure.ventnote.ui.theme.components.PurpleLightTertiary
import com.digiventure.ventnote.ui.theme.components.PurpleLightTertiaryContainer

object ColorSchemeChoice {
    fun getColorScheme(colorScheme: String, colorPallet: String): ColorScheme {
        return when (colorScheme) {
            ColorSchemeName.DARK_MODE -> {
                when (colorPallet) {
                    ColorPalletName.CRIMSON -> DarkCrimsonScheme
                    ColorPalletName.CADMIUM_GREEN -> DarkCadmiumGreenScheme
                    ColorPalletName.COBALT_BLUE -> DarkCobaltBlueScheme
                    else -> DarkPurpleScheme
                }
            }
            else -> {
                when (colorPallet) {
                    ColorPalletName.CRIMSON -> LightCrimsonScheme
                    ColorPalletName.CADMIUM_GREEN -> LightCadmiumGreenScheme
                    ColorPalletName.COBALT_BLUE -> LightCobaltBlueScheme
                    else -> LightPurpleScheme
                }
            }
        }
    }

    fun getSwatchColor(colorPallet: String, isDark: Boolean): Color {
        val scheme = getColorScheme(
            if (isDark) ColorSchemeName.DARK_MODE else ColorSchemeName.LIGHT_MODE,
            colorPallet
        )
        return scheme.primary
    }

    private fun buildLightScheme(
        primary: Color,
        onPrimary: Color,
        primaryContainer: Color,
        onPrimaryContainer: Color,
        secondary: Color,
        onSecondary: Color,
        secondaryContainer: Color,
        onSecondaryContainer: Color,
        tertiary: Color,
        onTertiary: Color,
        tertiaryContainer: Color,
        onTertiaryContainer: Color
    ) = lightColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        tertiary = tertiary,
        onTertiary = onTertiary,
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        background = LightBackground,
        onBackground = LightOnBackground,
        surface = LightSurface,
        onSurface = LightOnSurface,
        surfaceVariant = LightSurfaceVariant,
        onSurfaceVariant = LightOnSurfaceVariant,
        surfaceContainerLowest = LightSurfaceContainerLowest,
        surfaceContainerLow = LightSurfaceContainerLow,
        surfaceContainer = LightSurfaceContainer,
        surfaceContainerHigh = LightSurfaceContainerHigh,
        surfaceContainerHighest = LightSurfaceContainerHighest,
        outline = LightOutline,
        outlineVariant = LightOutlineVariant,
        error = LightError,
        onError = LightOnError,
        errorContainer = LightErrorContainer,
        onErrorContainer = LightOnErrorContainer
    )

    private fun buildDarkScheme(
        primary: Color,
        onPrimary: Color,
        primaryContainer: Color,
        onPrimaryContainer: Color,
        secondary: Color,
        onSecondary: Color,
        secondaryContainer: Color,
        onSecondaryContainer: Color,
        tertiary: Color,
        onTertiary: Color,
        tertiaryContainer: Color,
        onTertiaryContainer: Color
    ) = darkColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        tertiary = tertiary,
        onTertiary = onTertiary,
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        background = DarkBackground,
        onBackground = DarkOnBackground,
        surface = DarkSurface,
        onSurface = DarkOnSurface,
        surfaceVariant = DarkSurfaceVariant,
        onSurfaceVariant = DarkOnSurfaceVariant,
        surfaceContainerLowest = DarkSurfaceContainerLowest,
        surfaceContainerLow = DarkSurfaceContainerLow,
        surfaceContainer = DarkSurfaceContainer,
        surfaceContainerHigh = DarkSurfaceContainerHigh,
        surfaceContainerHighest = DarkSurfaceContainerHighest,
        outline = DarkOutline,
        outlineVariant = DarkOutlineVariant,
        error = DarkError,
        onError = DarkOnError,
        errorContainer = DarkErrorContainer,
        onErrorContainer = DarkOnErrorContainer
    )

    private val DarkPurpleScheme = buildDarkScheme(
        primary = PurpleDarkPrimary,
        onPrimary = PurpleDarkOnPrimary,
        primaryContainer = PurpleDarkPrimaryContainer,
        onPrimaryContainer = PurpleDarkOnPrimaryContainer,
        secondary = PurpleDarkSecondary,
        onSecondary = PurpleDarkOnSecondary,
        secondaryContainer = PurpleDarkSecondaryContainer,
        onSecondaryContainer = PurpleDarkOnSecondaryContainer,
        tertiary = PurpleDarkTertiary,
        onTertiary = PurpleDarkOnTertiary,
        tertiaryContainer = PurpleDarkTertiaryContainer,
        onTertiaryContainer = PurpleDarkOnTertiaryContainer
    )

    private val LightPurpleScheme = buildLightScheme(
        primary = PurpleLightPrimary,
        onPrimary = PurpleLightOnPrimary,
        primaryContainer = PurpleLightPrimaryContainer,
        onPrimaryContainer = PurpleLightOnPrimaryContainer,
        secondary = PurpleLightSecondary,
        onSecondary = PurpleLightOnSecondary,
        secondaryContainer = PurpleLightSecondaryContainer,
        onSecondaryContainer = PurpleLightOnSecondaryContainer,
        tertiary = PurpleLightTertiary,
        onTertiary = PurpleLightOnTertiary,
        tertiaryContainer = PurpleLightTertiaryContainer,
        onTertiaryContainer = PurpleLightOnTertiaryContainer
    )

    private val DarkCrimsonScheme = buildDarkScheme(
        primary = CrimsonDarkPrimary,
        onPrimary = CrimsonDarkOnPrimary,
        primaryContainer = CrimsonDarkPrimaryContainer,
        onPrimaryContainer = CrimsonDarkOnPrimaryContainer,
        secondary = CrimsonDarkSecondary,
        onSecondary = CrimsonDarkOnSecondary,
        secondaryContainer = CrimsonDarkSecondaryContainer,
        onSecondaryContainer = CrimsonDarkOnSecondaryContainer,
        tertiary = CrimsonDarkTertiary,
        onTertiary = CrimsonDarkOnTertiary,
        tertiaryContainer = CrimsonDarkTertiaryContainer,
        onTertiaryContainer = CrimsonDarkOnTertiaryContainer
    )

    private val LightCrimsonScheme = buildLightScheme(
        primary = CrimsonLightPrimary,
        onPrimary = CrimsonLightOnPrimary,
        primaryContainer = CrimsonLightPrimaryContainer,
        onPrimaryContainer = CrimsonLightOnPrimaryContainer,
        secondary = CrimsonLightSecondary,
        onSecondary = CrimsonLightOnSecondary,
        secondaryContainer = CrimsonLightSecondaryContainer,
        onSecondaryContainer = CrimsonLightOnSecondaryContainer,
        tertiary = CrimsonLightTertiary,
        onTertiary = CrimsonLightOnTertiary,
        tertiaryContainer = CrimsonLightTertiaryContainer,
        onTertiaryContainer = CrimsonLightOnTertiaryContainer
    )

    private val DarkCadmiumGreenScheme = buildDarkScheme(
        primary = CadmiumGreenDarkPrimary,
        onPrimary = CadmiumGreenDarkOnPrimary,
        primaryContainer = CadmiumGreenDarkPrimaryContainer,
        onPrimaryContainer = CadmiumGreenDarkOnPrimaryContainer,
        secondary = CadmiumGreenDarkSecondary,
        onSecondary = CadmiumGreenDarkOnSecondary,
        secondaryContainer = CadmiumGreenDarkSecondaryContainer,
        onSecondaryContainer = CadmiumGreenDarkOnSecondaryContainer,
        tertiary = CadmiumGreenDarkTertiary,
        onTertiary = CadmiumGreenDarkOnTertiary,
        tertiaryContainer = CadmiumGreenDarkTertiaryContainer,
        onTertiaryContainer = CadmiumGreenDarkOnTertiaryContainer
    )

    private val LightCadmiumGreenScheme = buildLightScheme(
        primary = CadmiumGreenLightPrimary,
        onPrimary = CadmiumGreenLightOnPrimary,
        primaryContainer = CadmiumGreenLightPrimaryContainer,
        onPrimaryContainer = CadmiumGreenLightOnPrimaryContainer,
        secondary = CadmiumGreenLightSecondary,
        onSecondary = CadmiumGreenLightOnSecondary,
        secondaryContainer = CadmiumGreenLightSecondaryContainer,
        onSecondaryContainer = CadmiumGreenLightOnSecondaryContainer,
        tertiary = CadmiumGreenLightTertiary,
        onTertiary = CadmiumGreenLightOnTertiary,
        tertiaryContainer = CadmiumGreenLightTertiaryContainer,
        onTertiaryContainer = CadmiumGreenLightOnTertiaryContainer
    )

    private val DarkCobaltBlueScheme = buildDarkScheme(
        primary = CobaltBlueDarkPrimary,
        onPrimary = CobaltBlueDarkOnPrimary,
        primaryContainer = CobaltBlueDarkPrimaryContainer,
        onPrimaryContainer = CobaltBlueDarkOnPrimaryContainer,
        secondary = CobaltBlueDarkSecondary,
        onSecondary = CobaltBlueDarkOnSecondary,
        secondaryContainer = CobaltBlueDarkSecondaryContainer,
        onSecondaryContainer = CobaltBlueDarkOnSecondaryContainer,
        tertiary = CobaltBlueDarkTertiary,
        onTertiary = CobaltBlueDarkOnTertiary,
        tertiaryContainer = CobaltBlueDarkTertiaryContainer,
        onTertiaryContainer = CobaltBlueDarkOnTertiaryContainer
    )

    private val LightCobaltBlueScheme = buildLightScheme(
        primary = CobaltBlueLightPrimary,
        onPrimary = CobaltBlueLightOnPrimary,
        primaryContainer = CobaltBlueLightPrimaryContainer,
        onPrimaryContainer = CobaltBlueLightOnPrimaryContainer,
        secondary = CobaltBlueLightSecondary,
        onSecondary = CobaltBlueLightOnSecondary,
        secondaryContainer = CobaltBlueLightSecondaryContainer,
        onSecondaryContainer = CobaltBlueLightOnSecondaryContainer,
        tertiary = CobaltBlueLightTertiary,
        onTertiary = CobaltBlueLightOnTertiary,
        tertiaryContainer = CobaltBlueLightTertiaryContainer,
        onTertiaryContainer = CobaltBlueLightOnTertiaryContainer
    )
}
