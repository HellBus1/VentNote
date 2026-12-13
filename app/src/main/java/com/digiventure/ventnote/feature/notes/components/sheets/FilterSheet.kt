package com.digiventure.ventnote.feature.notes.components.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.digiventure.ventnote.R
import com.digiventure.ventnote.commons.Constants
import com.digiventure.ventnote.commons.TestTags
import com.digiventure.ventnote.components.bottomSheet.RegularBottomSheet
import com.digiventure.ventnote.ui.theme.components.VentNotePreviewTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterSheet(
    openBottomSheet: Boolean,
    bottomSheetState: SheetState,
    onDismiss: () -> Unit,
    sortAndOrderData: Pair<String, String>?,
    onFilter: (sortBy: String, orderBy: String) -> Unit
) {
    val sortOptions = remember {
        listOf(
            SortOption(R.string.sort_title, Constants.TITLE, Icons.Rounded.Info),
            SortOption(R.string.sort_created_date, Constants.CREATED_AT, Icons.Rounded.DateRange),
            SortOption(R.string.sort_modified_date, Constants.UPDATED_AT, Icons.Rounded.Refresh)
        )
    }

    val orderOptions = remember {
        listOf(
            OrderOption(R.string.order_ascending, Constants.ASCENDING, Icons.Rounded.KeyboardArrowUp),
            OrderOption(R.string.order_descending, Constants.DESCENDING, Icons.Rounded.KeyboardArrowDown)
        )
    }

    var selectedSortBy by remember { mutableStateOf(sortAndOrderData?.first) }
    var selectedOrderBy by remember { mutableStateOf(sortAndOrderData?.second) }

    RegularBottomSheet(
        isOpened = openBottomSheet,
        bottomSheetState = bottomSheetState,
        modifier = Modifier.semantics { testTag = TestTags.BOTTOM_SHEET },
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            FilterSection(
                title = stringResource(R.string.sort_by),
                icon = Icons.AutoMirrored.Rounded.List
            ) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 0.dp)
                ) {
                    items(items = sortOptions, key = { it.value }) { option ->
                        CompactFilterChip(
                            label = stringResource(option.labelRes),
                            icon = option.icon,
                            selected = selectedSortBy == option.value,
                            onClick = { selectedSortBy = option.value }
                        )
                    }
                }
            }

            FilterSection(
                title = stringResource(R.string.order_by),
                icon = Icons.AutoMirrored.Rounded.List
            ) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 0.dp)
                ) {
                    items(items = orderOptions, key = { it.value }) { option ->
                        CompactFilterChip(
                            label = stringResource(option.labelRes),
                            icon = option.icon,
                            selected = selectedOrderBy == option.value,
                            onClick = { selectedOrderBy = option.value }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.dismiss),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Button(
                    onClick = {
                        onFilter(
                            selectedSortBy ?: Constants.CREATED_AT,
                            selectedOrderBy ?: Constants.DESCENDING
                        )
                        onDismiss()
                    },
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.confirm),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterSection(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        content()
    }
}

@Composable
private fun CompactFilterChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            )
        },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        },
        selected = selected,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            iconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = MaterialTheme.colorScheme.outlineVariant,
            selectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        )
    )
}

private data class SortOption(
    val labelRes: Int,
    val value: String,
    val icon: ImageVector
)

private data class OrderOption(
    val labelRes: Int,
    val value: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Preview(name = "FilterSheet Light")
@Composable
fun FilterSheetLightPreview() {
    VentNotePreviewTheme(darkTheme = false) {
        FilterSheet(
            openBottomSheet = true,
            bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            onDismiss = {},
            sortAndOrderData = Constants.UPDATED_AT to Constants.DESCENDING
        ) { _, _ -> }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(name = "FilterSheet Dark")
@Composable
fun FilterSheetDarkPreview() {
    VentNotePreviewTheme(darkTheme = true) {
        FilterSheet(
            openBottomSheet = true,
            bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            onDismiss = {},
            sortAndOrderData = Constants.TITLE to Constants.ASCENDING
        ) { _, _ -> }
    }
}
