package com.digiventure.ventnote.commons.richtext

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Borderless editorial rich text editor supporting styled text (bold, italic, underline, bullets)
 * via AnnotatedString with customizable [textStyle] for clear title-to-body hierarchy.
 */
@Composable
fun RichTextEditor(
    richTextState: RichTextState,
    modifier: Modifier = Modifier,
    readOnly: Boolean = false,
    isEditing: Boolean = true,
    placeholder: String = "",
    contentDescriptionText: String = "",
    testTagText: String = "",
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    minHeight: Dp = 240.dp,
    onFocusChanged: ((Boolean) -> Unit)? = null
) {
    val resolvedStyle = textStyle.copy(color = MaterialTheme.colorScheme.onSurface)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
    ) {
        if (richTextState.toPlainText().isEmpty() && isEditing && placeholder.isNotEmpty()) {
            Text(
                text = placeholder,
                style = textStyle.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            )
        }

        if (readOnly) {
            SelectionContainer {
                Text(
                    text = richTextState.textFieldValue.annotatedString,
                    style = resolvedStyle,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = minHeight)
                        .semantics {
                            if (testTagText.isNotEmpty()) {
                                testTag = testTagText
                            }
                            if (contentDescriptionText.isNotEmpty()) {
                                contentDescription = contentDescriptionText
                            }
                        }
                )
            }
        } else {
            BasicTextField(
                value = richTextState.textFieldValue,
                onValueChange = { newValue ->
                    if (!readOnly) {
                        richTextState.onTextFieldValueChange(newValue)
                    }
                },
                readOnly = readOnly,
                textStyle = resolvedStyle,
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minHeight)
                    .onFocusChanged { focusState ->
                        onFocusChanged?.invoke(focusState.isFocused)
                    }
                    .semantics {
                        if (testTagText.isNotEmpty()) {
                            testTag = testTagText
                        }
                        if (contentDescriptionText.isNotEmpty()) {
                            contentDescription = contentDescriptionText
                        }
                    }
            )
        }
    }
}
