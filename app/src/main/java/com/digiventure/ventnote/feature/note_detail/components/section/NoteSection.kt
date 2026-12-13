package com.digiventure.ventnote.feature.note_detail.components.section

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.digiventure.ventnote.commons.TestTags
import com.digiventure.ventnote.commons.richtext.RichTextEditor
import com.digiventure.ventnote.commons.richtext.RichTextState

@Composable
fun NoteSection(
    richTextState: RichTextState,
    isEditingState: Boolean,
    bodyTextField: String,
    bodyInput: String,
    onFocusChanged: (Boolean) -> Unit = {}
) {
    RichTextEditor(
        richTextState = richTextState,
        isEditing = isEditingState,
        readOnly = !isEditingState,
        placeholder = if (isEditingState) bodyInput else "",
        contentDescriptionText = bodyTextField,
        testTagText = TestTags.BODY_TEXT_FIELD,
        textStyle = MaterialTheme.typography.bodyLarge,
        minHeight = 320.dp,
        onFocusChanged = onFocusChanged
    )
}
