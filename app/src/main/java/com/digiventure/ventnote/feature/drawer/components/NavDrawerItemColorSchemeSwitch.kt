package com.digiventure.ventnote.feature.drawer.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.digiventure.ventnote.R
import com.digiventure.ventnote.commons.ColorSchemeName
import com.digiventure.ventnote.commons.Constants.EMPTY_STRING

@Composable
fun NavDrawerItemColorSchemeSwitch(
    leftIcon: ImageVector,
    title: String,
    testTagName: String = EMPTY_STRING,
    currentScheme: String,
    onColorSchemePicked: (scheme: String) -> Unit
) {
    val isDark = currentScheme == ColorSchemeName.DARK_MODE
    val lightModeString = stringResource(R.string.switch_to_light_mode)
    val darkModeString = stringResource(R.string.switch_to_dark_mode)
    val subtitle = if (isDark) lightModeString else darkModeString

    fun toggleScheme() {
        onColorSchemePicked(
            if (isDark) ColorSchemeName.LIGHT_MODE else ColorSchemeName.DARK_MODE
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { toggleScheme() }
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .semantics { testTag = testTagName },
        verticalAlignment = Alignment.CenterVertically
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

        Column(
            modifier = Modifier
                .padding(start = 16.dp, end = 12.dp)
                .weight(1f)
        ) {
            Text(
                text = title.replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )
            Text(
                text = subtitle,
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }

        Switch(
            checked = isDark,
            onCheckedChange = { checked ->
                onColorSchemePicked(
                    if (checked) ColorSchemeName.DARK_MODE else ColorSchemeName.LIGHT_MODE
                )
            }
        )
    }
}
