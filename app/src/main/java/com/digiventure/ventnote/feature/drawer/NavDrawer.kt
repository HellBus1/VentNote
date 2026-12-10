package com.digiventure.ventnote.feature.drawer

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.DrawerDefaults
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.digiventure.ventnote.BuildConfig
import com.digiventure.ventnote.R
import com.digiventure.ventnote.commons.ColorSchemeName
import com.digiventure.ventnote.commons.TestTags
import com.digiventure.ventnote.feature.drawer.components.NavDrawerColorPicker
import com.digiventure.ventnote.feature.drawer.components.NavDrawerItem
import com.digiventure.ventnote.feature.drawer.components.NavDrawerItemColorSchemeSwitch
import com.digiventure.ventnote.feature.drawer.components.SectionTitle
import com.digiventure.ventnote.ui.theme.components.VentNotePreviewTheme
import com.digiventure.ventnote.ui.theme.viewmodel.ThemeBaseVM
import com.digiventure.ventnote.ui.theme.viewmodel.ThemeMockVM
import com.digiventure.ventnote.ui.theme.viewmodel.ThemeVM

private const val appPath = "https://play.google.com/store/apps/details?id=com.digiventure.ventnote"
private const val devPagePath = "https://play.google.com/store/apps/developer?id=Mattrmost"

private fun openPlayStore(context: Context, appURL: String, onError: (String) -> Unit) {
    val playIntent = Intent().apply {
        action = Intent.ACTION_VIEW
        data = appURL.toUri()
    }
    try {
        context.startActivity(playIntent)
    } catch (_: ActivityNotFoundException) {
        onError("Cannot open URL: Play Store not found or no app can handle this action.")
    } catch (_: Exception) {
        onError("Cannot open URL")
    }
}

@Composable
fun NavDrawer(
    drawerState: DrawerState,
    content: @Composable () -> Unit,
    onError: (String) -> Unit,
    onBackupPressed: () -> Unit,
    onTagsPressed: () -> Unit,
    onUpdateCheckPressed: () -> Unit,
    themeViewModel: ThemeBaseVM = hiltViewModel<ThemeVM>()
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current

    val screenWidth = configuration.screenWidthDp.dp
    val maxDrawerWidth = 320.dp

    val currentSchemeName by themeViewModel.currentColorSchemeName
    val currentPalletName by themeViewModel.currentColorPalletName
    val isDark = currentSchemeName == ColorSchemeName.DARK_MODE

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerShape = DrawerDefaults.shape,
                drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(max = maxDrawerWidth)
                    .width(screenWidth * 0.82f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 16.dp)
                ) {
                    // Editorial wordmark header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(id = R.string.app_name),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Surface(
                            shape = MaterialTheme.shapes.extraSmall,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = "v${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    SectionTitle(title = stringResource(id = R.string.preferences))

                    NavDrawerColorPicker(
                        leftIcon = Icons.Rounded.Edit,
                        title = stringResource(id = R.string.theme_color),
                        selectedPallet = currentPalletName,
                        isDark = isDark,
                        testTagName = TestTags.THEME_TILE
                    ) {
                        themeViewModel.updateColorPallet(it.second)
                    }

                    NavDrawerItemColorSchemeSwitch(
                        leftIcon = Icons.Rounded.Settings,
                        title = stringResource(id = R.string.theme_setting),
                        currentScheme = currentSchemeName,
                        testTagName = TestTags.COLOR_MODE_TILE
                    ) {
                        themeViewModel.updateColorScheme(it)
                    }

                    SectionTitle(title = stringResource(id = R.string.settings))

                    NavDrawerItem(
                        leftIcon = Icons.Rounded.Star,
                        title = stringResource(id = R.string.manage_tags),
                        subtitle = stringResource(id = R.string.manage_tags_description),
                        testTagName = TestTags.TAGS_TILE,
                        onClick = onTagsPressed
                    )

                    NavDrawerItem(
                        leftIcon = Icons.Rounded.Share,
                        title = stringResource(id = R.string.backup),
                        subtitle = stringResource(id = R.string.backup_description),
                        testTagName = TestTags.BACKUP_TILE,
                        onClick = onBackupPressed
                    )

                    SectionTitle(title = stringResource(id = R.string.about_us))

                    NavDrawerItem(
                        leftIcon = Icons.Rounded.ThumbUp,
                        title = stringResource(id = R.string.rate_app),
                        subtitle = stringResource(id = R.string.rate_app_description),
                        testTagName = TestTags.RATE_APP_TILE,
                        onClick = { openPlayStore(context, appPath, onError) }
                    )

                    NavDrawerItem(
                        leftIcon = Icons.Rounded.Search,
                        title = stringResource(id = R.string.more_apps),
                        subtitle = stringResource(id = R.string.more_apps_description),
                        testTagName = TestTags.MORE_APPS_TILE,
                        onClick = { openPlayStore(context, devPagePath, onError) }
                    )

                    NavDrawerItem(
                        leftIcon = Icons.Rounded.Info,
                        title = stringResource(id = R.string.app_version),
                        subtitle = BuildConfig.VERSION_NAME,
                        testTagName = TestTags.APP_VERSION_TILE,
                        onClick = onUpdateCheckPressed
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        },
        content = { content() },
        modifier = Modifier.semantics { testTag = TestTags.NAV_DRAWER }
    )
}

@Preview(name = "Drawer Light")
@Composable
@SuppressLint("ViewModelConstructorInComposable")
fun DrawerLightPreview() {
    VentNotePreviewTheme(darkTheme = false) {
        val drawerState = rememberDrawerState(DrawerValue.Open)
        NavDrawer(
            drawerState = drawerState,
            content = { },
            onError = {},
            onBackupPressed = {},
            onTagsPressed = {},
            onUpdateCheckPressed = {},
            themeViewModel = ThemeMockVM(isDark = false)
        )
    }
}

@Preview(name = "Drawer Dark")
@Composable
@SuppressLint("ViewModelConstructorInComposable")
fun DrawerDarkPreview() {
    VentNotePreviewTheme(darkTheme = true) {
        val drawerState = rememberDrawerState(DrawerValue.Open)
        NavDrawer(
            drawerState = drawerState,
            content = { },
            onError = {},
            onBackupPressed = {},
            onTagsPressed = {},
            onUpdateCheckPressed = {},
            themeViewModel = ThemeMockVM(isDark = true)
        )
    }
}
