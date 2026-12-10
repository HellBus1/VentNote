package com.digiventure.ventnote.ui.theme.components

import android.content.Context
import android.content.ContextWrapper
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalView
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.digiventure.ventnote.commons.ColorPalletName
import com.digiventure.ventnote.commons.ColorSchemeName
import com.digiventure.ventnote.ui.ColorSchemeChoice
import com.digiventure.ventnote.ui.theme.viewmodel.ThemeBaseVM
import com.digiventure.ventnote.ui.theme.viewmodel.ThemeVM

@Composable
fun VentNoteTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themeVM: ThemeBaseVM = hiltViewModel<ThemeVM>(),
    content: @Composable () -> Unit
) {
    val colorScheme by themeVM.currentColorScheme
    val currentColorSchemeName by themeVM.currentColorSchemeName
    val isDarkTheme = if (currentColorSchemeName.isNotEmpty()) {
        currentColorSchemeName == ColorSchemeName.DARK_MODE
    } else {
        darkTheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context.findComponentActivity() ?: return@SideEffect
            val barStyle = if (isDarkTheme) {
                SystemBarStyle.dark(Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            }
            activity.enableEdgeToEdge(
                statusBarStyle = barStyle,
                navigationBarStyle = barStyle
            )
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}

/**
 * Lightweight preview wrapper that renders VentNote's real Material 3 tokens
 * in Light or Dark mode without requiring Hilt injection.
 */
@Composable
fun VentNotePreviewTheme(
    darkTheme: Boolean = false,
    colorPallet: String = ColorPalletName.PURPLE,
    content: @Composable () -> Unit
) {
    val schemeName = if (darkTheme) ColorSchemeName.DARK_MODE else ColorSchemeName.LIGHT_MODE
    val colorScheme = ColorSchemeChoice.getColorScheme(schemeName, colorPallet)
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}

private tailrec fun Context.findComponentActivity(): ComponentActivity? = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findComponentActivity()
    else -> null
}
