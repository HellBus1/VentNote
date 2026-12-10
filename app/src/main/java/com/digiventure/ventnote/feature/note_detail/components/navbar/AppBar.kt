package com.digiventure.ventnote.feature.note_detail.components.navbar

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Share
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
fun NoteDetailAppBar(
    isEditing: Boolean,
    onBackPressed: () -> Unit,
    onSharePressed: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior
) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = if (isEditing) stringResource(id = R.string.note_edit) else stringResource(id = R.string.note_detail),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.SemiBold
                )
            )
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        navigationIcon = {
            if (!isEditing) {
                TopNavBarIcon(
                    image = Icons.AutoMirrored.Rounded.ArrowBack,
                    description = stringResource(R.string.back_nav_icon),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { testTag = TestTags.BACK_ICON_BUTTON }
                ) {
                    onBackPressed()
                }
            }
        },
        actions = {
            if (!isEditing) {
                TopNavBarIcon(
                    image = Icons.Rounded.Share,
                    description = stringResource(R.string.share_nav_icon),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { testTag = TestTags.SHARE_ICON_BUTTON }
                ) {
                    onSharePressed()
                }
            }
        },
        scrollBehavior = scrollBehavior
    )
}
