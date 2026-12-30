package com.example.slate.ui.notes.editor

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.slate.domain.model.Note
import com.example.slate.ui.theme.SlateTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MarkdownEditorTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun previewRendersMarkdownAndCanReturnToSource() {
        var enabled = false
        val example = Note(title = "Example", body = "# Heading\n\n**Bold**")
        compose.setContent {
            SlateTheme {
                NoteEditor(
                    note = example,
                    canDelete = false,
                    onTitleChange = {},
                    onBodyChange = {},
                    onEnableMarkdown = { enabled = true },
                    onBack = {},
                    onDelete = {}
                )
            }
        }
        compose.onNodeWithText("Preview").performClick()
        compose.onNodeWithText("Heading").assertExists()
        compose.onNodeWithText("Bold").assertExists()
        compose.runOnIdle { assertTrue(enabled) }
        compose.onNodeWithText("Edit").performClick()
        compose.onNodeWithText("# Heading\n\n**Bold**").assertExists()
    }
}
