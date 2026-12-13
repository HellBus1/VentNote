package com.digiventure.ventnote.feature.note_detail.components.section

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.digiventure.ventnote.commons.TestTags
import com.digiventure.ventnote.commons.richtext.RichTextEditor
import com.digiventure.ventnote.commons.richtext.RichTextState

@Composable
fun TitleSection(
    titleRichTextState: RichTextState,
    isEditingState: Boolean,
    titleTextField: String,
    titleInput: String,
    onFocusChanged: (Boolean) -> Unit = {}
) {
    RichTextEditor(
        richTextState = titleRichTextState,
        isEditing = isEditingState,
        readOnly = !isEditingState,
        placeholder = if (isEditingState) titleInput else "",
        contentDescriptionText = titleTextField,
        testTagText = TestTags.TITLE_TEXT_FIELD,
        textStyle = MaterialTheme.typography.headlineSmall,
        minHeight = 40.dp,
        onFocusChanged = onFocusChanged
    )
}
