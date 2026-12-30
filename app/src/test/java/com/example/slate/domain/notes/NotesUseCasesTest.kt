package com.example.slate.domain.notes

import com.example.slate.domain.model.Note
import org.junit.Assert.assertEquals
import org.junit.Test

class NotesUseCasesTest {
    private val useCases = NotesUseCases(object : NotesRepository {
        override fun load() = notes
        override fun save(notes: List<Note>) = Unit
    })

    private val notes = listOf(
        Note(id = "1", title = "Shopping", body = "Coffee", updatedAt = 10),
        Note(id = "2", title = "Coffee beans", updatedAt = 30),
        Note(id = "3", title = "Weekend", updatedAt = 20)
    )

    @Test
    fun `search matches title and body`() {
        assertEquals(listOf("2", "1"), useCases.search(notes, "  COFFEE ").map { it.id })
    }

    @Test
    fun `blank search shows recent notes first`() {
        assertEquals(listOf("2", "3", "1"), useCases.search(notes, "").map { it.id })
    }
}
