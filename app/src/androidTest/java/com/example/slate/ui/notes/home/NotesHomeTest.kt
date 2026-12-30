package com.example.slate.ui.notes.home

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import com.example.slate.domain.model.Note
import com.example.slate.ui.theme.SlateTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class NotesHomeTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun longPressSelectsAndDeletesMultipleNotes() {
        val notes = listOf(
            Note(id = "first", title = "First note"),
            Note(id = "second", title = "Second note")
        )
        var deleted = emptySet<String>()
        var opened: String? = null
        compose.setContent {
            SlateTheme {
                NotesHome(
                    notes = notes,
                    query = "",
                    isLoading = false,
                    onQueryChange = {},
                    onOpen = { opened = it },
                    onNew = {},
                    onDelete = { deleted = it }
                )
            }
        }

        compose.onNodeWithText("First note").performClick()
        compose.runOnIdle { assertEquals("first", opened) }
        compose.onNodeWithText("First note").performTouchInput { longClick() }
        compose.onNodeWithText("1 selected").assertExists()
        compose.onNodeWithText("Second note").performClick()
        compose.onNodeWithText("2 selected").assertExists()
        compose.onNodeWithContentDescription("Delete selected notes").performClick()
        compose.onNodeWithText("Delete 2 notes?").assertExists()
        compose.onNodeWithText("Delete").performClick()
        compose.runOnIdle { assertEquals(setOf("first", "second"), deleted) }
    }
}
