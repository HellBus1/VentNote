package com.digiventure.ventnote.ui.theme.viewmodel

import android.app.Application
import com.digiventure.utils.BaseUnitTest
import com.digiventure.ventnote.commons.ColorPalletName
import com.digiventure.ventnote.commons.ColorSchemeName
import com.digiventure.ventnote.commons.Constants
import com.digiventure.ventnote.data.local.NoteDataStore
import com.digiventure.ventnote.feature.widget.WidgetRefresher
import com.digiventure.ventnote.ui.ColorSchemeChoice
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class ThemeVMShould : BaseUnitTest() {
    private val app: Application = mock()
    private val dataStore: NoteDataStore = mock()
    private val refresher: WidgetRefresher = mock()

    @Test
    fun syncColorSchemeName_whenColdStartedWithPersistedDarkMode() = runTest {
        whenever(dataStore.getStringData(Constants.COLOR_SCHEME))
            .thenReturn(flowOf(ColorSchemeName.DARK_MODE))
        whenever(dataStore.getStringData(Constants.COLOR_PALLET))
            .thenReturn(flowOf(ColorPalletName.COBALT_BLUE))

        val viewModel = ThemeVM(app, dataStore, refresher)

        assertEquals(ColorSchemeName.DARK_MODE, viewModel.currentColorSchemeName.value)
        assertEquals(
            ColorSchemeChoice.getColorScheme(ColorSchemeName.DARK_MODE, ColorPalletName.COBALT_BLUE),
            viewModel.currentColorScheme.value
        )
        verify(refresher, never()).refresh(any())
    }

    @Test
    fun persistDefaultLightPurplePreferences_whenDataStoreIsEmpty() = runTest {
        whenever(dataStore.getStringData(Constants.COLOR_SCHEME)).thenReturn(flowOf(""))
        whenever(dataStore.getStringData(Constants.COLOR_PALLET)).thenReturn(flowOf(""))

        val viewModel = ThemeVM(app, dataStore, refresher)

        assertEquals(ColorSchemeName.LIGHT_MODE, viewModel.currentColorSchemeName.value)
        assertEquals(
            ColorSchemeChoice.getColorScheme(ColorSchemeName.LIGHT_MODE, ColorPalletName.PURPLE),
            viewModel.currentColorScheme.value
        )
        verify(dataStore).setStringData(Constants.COLOR_SCHEME, ColorSchemeName.LIGHT_MODE)
        verify(dataStore).setStringData(Constants.COLOR_PALLET, ColorPalletName.PURPLE)
        verify(refresher, never()).refresh(any())
    }

    @Test
    fun persistAndRefreshWidgets_whenColorSchemeUpdated() = runTest {
        whenever(dataStore.getStringData(Constants.COLOR_SCHEME))
            .thenReturn(flowOf(ColorSchemeName.LIGHT_MODE))
        whenever(dataStore.getStringData(Constants.COLOR_PALLET))
            .thenReturn(flowOf(ColorPalletName.PURPLE))
        val viewModel = ThemeVM(app, dataStore, refresher)

        viewModel.updateColorScheme(ColorSchemeName.DARK_MODE)

        assertEquals(ColorSchemeName.DARK_MODE, viewModel.currentColorSchemeName.value)
        verify(dataStore).setStringData(Constants.COLOR_SCHEME, ColorSchemeName.DARK_MODE)
        verify(refresher, times(1)).refresh(app)
    }

    @Test
    fun persistAndRefreshWidgets_whenColorPalletUpdated() = runTest {
        whenever(dataStore.getStringData(Constants.COLOR_SCHEME))
            .thenReturn(flowOf(ColorSchemeName.LIGHT_MODE))
        whenever(dataStore.getStringData(Constants.COLOR_PALLET))
            .thenReturn(flowOf(ColorPalletName.PURPLE))
        val viewModel = ThemeVM(app, dataStore, refresher)

        viewModel.updateColorPallet(ColorPalletName.CRIMSON)

        verify(dataStore).setStringData(Constants.COLOR_PALLET, ColorPalletName.CRIMSON)
        verify(refresher, times(1)).refresh(app)
    }
}
