package com.example.slate.ui.notes

import com.example.slate.data.Note
import org.junit.Assert.assertEquals
import org.junit.Test

class NotesFilterTest {
    private val notes = listOf(
        Note(id = "1", title = "Shopping", body = "Coffee", updatedAt = 10),
        Note(id = "2", title = "Coffee beans", updatedAt = 30),
        Note(id = "3", title = "Weekend", updatedAt = 20)
    )

    @Test
    fun `search matches title and body`() {
        assertEquals(listOf("2", "1"), filterNotes(notes, "  COFFEE ").map { it.id })
    }

    @Test
    fun `blank search shows recent notes first`() {
        assertEquals(listOf("2", "3", "1"), filterNotes(notes, "").map { it.id })
    }
}
