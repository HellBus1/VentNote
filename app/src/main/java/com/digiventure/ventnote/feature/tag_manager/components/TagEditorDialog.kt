package com.digiventure.ventnote.feature.tag_manager.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.digiventure.ventnote.commons.TestTags
import com.digiventure.ventnote.data.persistence.TagModel
import com.digiventure.ventnote.ui.theme.components.VentNotePreviewTheme

private const val MAX_TAG_NAME_LENGTH = 20

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TagEditorDialog(
    existingTag: TagModel? = null,
    onConfirm: (TagModel) -> Unit,
    onDismiss: () -> Unit
) {
    val isEditing = existingTag != null
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var tagName by remember { mutableStateOf(existingTag?.name ?: "") }
    var selectedColor by remember { mutableStateOf(existingTag?.colorHex ?: TAG_COLOR_PALETTE.first().first) }

    val isConfirmEnabled = tagName.isNotBlank()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = MaterialTheme.colorScheme.outlineVariant
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = if (isEditing) "Edit Tag" else "New Tag",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            OutlinedTextField(
                value = tagName,
                onValueChange = { if (it.length <= MAX_TAG_NAME_LENGTH) tagName = it },
                label = { Text("Tag name") },
                placeholder = { Text("e.g. Work, Personal…") },
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                supportingText = {
                    Text(
                        text = "${tagName.length}/$MAX_TAG_NAME_LENGTH",
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { testTag = TestTags.TAG_NAME_FIELD }
            )

            TagColorPicker(
                selectedHex = selectedColor,
                onColorSelected = { selectedColor = it }
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Preview",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TagChip(
                    tag = TagModel(
                        id = existingTag?.id ?: 0,
                        name = tagName.ifBlank { "Preview" },
                        colorHex = selectedColor
                    )
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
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
                    Text("Cancel", style = MaterialTheme.typography.labelLarge)
                }

                Button(
                    onClick = {
                        onConfirm(
                            TagModel(
                                id = existingTag?.id ?: 0,
                                name = tagName.trim(),
                                colorHex = selectedColor
                            )
                        )
                    },
                    enabled = isConfirmEnabled,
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
                        text = if (isEditing) "Save" else "Create",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }
    }
}

@Preview(name = "TagEditor Light")
@Composable
private fun TagEditorLightPreview() {
    VentNotePreviewTheme(darkTheme = false) {
        TagEditorDialog(onConfirm = {}, onDismiss = {})
    }
}

@Preview(name = "TagEditor Dark")
@Composable
private fun TagEditorDarkPreview() {
    VentNotePreviewTheme(darkTheme = true) {
        TagEditorDialog(
            existingTag = TagModel(1, "Work", "#42A5F5"),
            onConfirm = {},
            onDismiss = {}
        )
    }
}
