package com.digiventure.ventnote.feature.share_preview.components.navbar

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.font.FontWeight
import com.digiventure.ventnote.R
import com.digiventure.ventnote.commons.TestTags
import com.digiventure.ventnote.components.navbar.TopNavBarIcon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SharePreviewAppBar(
    onBackPressed: () -> Unit,
    onHelpPressed: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior) {

    CenterAlignedTopAppBar(
        title = {
            Text(
                text = stringResource(id = R.string.share_preview),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.SemiBold
                ),
            )
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        navigationIcon = {
            TopNavBarIcon(
                Icons.AutoMirrored.Rounded.ArrowBack,
                stringResource(R.string.back_nav_icon),
                Modifier.semantics { testTag = TestTags.BACK_ICON_BUTTON },
                tint = MaterialTheme.colorScheme.onSurface
            ) {
                onBackPressed()
            }
        },
        actions = {
            TopNavBarIcon(
                Icons.Rounded.Info,
                stringResource(R.string.menu_nav_icon),
                Modifier.semantics { testTag = TestTags.HELP_ICON_BUTTON },
                tint = MaterialTheme.colorScheme.onSurface
            ) {
                onHelpPressed()
            }
        },
        scrollBehavior = scrollBehavior,
        modifier = Modifier.semantics { testTag = TestTags.TOP_APPBAR },
    )
}