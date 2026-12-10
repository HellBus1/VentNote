package com.digiventure.ventnote.commons.richtext

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class RichTextStatePerformanceTest {

    @Test
    fun onTextFieldValueChange_cursorMoveOnly_reusesExistingAnnotatedString() {
        val state = RichTextState()
        state.setFromMarkdown("**Bold** and plain text")
        val originalAnnotated = state.textFieldValue.annotatedString

        state.onTextFieldValueChange(
            TextFieldValue(
                text = state.textFieldValue.text,
                selection = TextRange(2)
            )
        )

        assertSame(originalAnnotated, state.textFieldValue.annotatedString)
        assertTrue(state.isStyleActive(RichTextStyle.Bold))
    }

    @Test
    fun onTextFieldValueChange_plainTextInsertionAndDeletion_handlesEmptyStyleRangesCleanly() {
        val state = RichTextState()
        state.onTextFieldValueChange(TextFieldValue("Hello", selection = TextRange(5)))
        state.onTextFieldValueChange(TextFieldValue("Hello world", selection = TextRange(11)))
        assertEquals("Hello world", state.toPlainText())

        state.onTextFieldValueChange(TextFieldValue("Hello", selection = TextRange(5)))
        assertEquals("Hello", state.toPlainText())
        assertTrue(state.styleRanges.isEmpty())
    }

    @Test
    fun isBulletListActive_accuratelyDetectsBulletLineAcrossMultilineText() {
        val state = RichTextState()
        state.setFromMarkdown("Header line\n- Bullet item\nPlain footer")

        // Cursor on line 0 ("Header line")
        state.onTextFieldValueChange(
            TextFieldValue(state.textFieldValue.text, selection = TextRange(3))
        )
        assertFalse(state.isBulletListActive())

        // Cursor on line 1 ("•  Bullet item")
        val line1Pos = state.textFieldValue.text.indexOf("Bullet")
        state.onTextFieldValueChange(
            TextFieldValue(state.textFieldValue.text, selection = TextRange(line1Pos))
        )
        assertTrue(state.isBulletListActive())

        // Cursor on line 2 ("Plain footer")
        val line2Pos = state.textFieldValue.text.indexOf("Plain")
        state.onTextFieldValueChange(
            TextFieldValue(state.textFieldValue.text, selection = TextRange(line2Pos))
        )
        assertFalse(state.isBulletListActive())
    }
}
