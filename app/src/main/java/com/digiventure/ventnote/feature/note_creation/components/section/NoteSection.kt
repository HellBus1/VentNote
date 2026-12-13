package com.digiventure.ventnote.feature.note_creation.components.section

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.digiventure.ventnote.commons.TestTags
import com.digiventure.ventnote.commons.richtext.RichTextEditor
import com.digiventure.ventnote.commons.richtext.RichTextState

@Composable
fun NoteSection(
    richTextState: RichTextState,
    bodyTextField: String,
    bodyInput: String,
    onFocusChanged: (Boolean) -> Unit = {}
) {
    RichTextEditor(
        richTextState = richTextState,
        isEditing = true,
        readOnly = false,
        placeholder = bodyInput,
        contentDescriptionText = bodyTextField,
        testTagText = TestTags.BODY_TEXT_FIELD,
        textStyle = MaterialTheme.typography.bodyLarge,
        minHeight = 320.dp,
        onFocusChanged = onFocusChanged
    )
}
