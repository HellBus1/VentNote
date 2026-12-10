package com.digiventure.ventnote.ui.theme.viewmodel

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.digiventure.ventnote.commons.ColorPalletName
import com.digiventure.ventnote.commons.ColorSchemeName
import com.digiventure.ventnote.commons.Constants.EMPTY_STRING
import com.digiventure.ventnote.ui.ColorSchemeChoice

class ThemeMockVM(
    isDark: Boolean = false,
    pallet: String = ColorPalletName.PURPLE
): ViewModel(), ThemeBaseVM {
    private val schemeName = if (isDark) ColorSchemeName.DARK_MODE else ColorSchemeName.LIGHT_MODE
    override val currentColorScheme: MutableState<ColorScheme> = mutableStateOf(
        ColorSchemeChoice.getColorScheme(schemeName, pallet)
    )
    override val currentColorSchemeName: MutableState<String> = mutableStateOf(schemeName)
    override val currentColorPalletName: MutableState<String> = mutableStateOf(pallet)

    override fun updateColorPallet(colorPallet: String) {

    }

    override fun updateColorScheme(colorSchemeName: String) {

    }
}