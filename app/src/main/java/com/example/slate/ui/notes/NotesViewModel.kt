package com.example.slate.ui.notes

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.slate.data.Note
import com.example.slate.data.NotesStore

class NotesViewModel(private val store: NotesStore) : ViewModel() {
    var notes by mutableStateOf(store.load())
        private set
    var query by mutableStateOf("")
        private set
    var editingNote by mutableStateOf<Note?>(null)
        private set

    val visibleNotes: List<Note>
        get() = filterNotes(notes, query)

    val canDelete: Boolean
        get() = notes.any { it.id == editingNote?.id }

    fun search(value: String) {
        query = value
    }

    fun openNote(id: String) {
        editingNote = notes.find { it.id == id }
    }

    fun newNote() {
        editingNote = Note()
    }

    fun closeNote() {
        editingNote = null
    }

    fun setTitle(title: String) {
        editingNote?.let { update(it.copy(title = title)) }
    }

    fun setBody(body: String) {
        editingNote?.let { update(it.copy(body = body)) }
    }

    private fun update(note: Note) {
        val updated = note.copy(updatedAt = System.currentTimeMillis())
        editingNote = updated
        if (canDelete || updated.title.isNotBlank() || updated.body.isNotBlank()) {
            saveNotes(listOf(updated))
        }
    }

    fun deleteNotes(ids: Set<String>): List<Note> {
        val deleted = notes.filter { it.id in ids }
        notes = notes.filterNot { it.id in ids }
        store.save(notes)
        if (editingNote?.id in ids) editingNote = null
        return deleted
    }

    fun saveNotes(changes: List<Note>) {
        val ids = changes.mapTo(mutableSetOf()) { it.id }
        notes = notes.filterNot { it.id in ids } + changes
        store.save(notes)
    }
}

internal fun filterNotes(notes: List<Note>, query: String): List<Note> {
    val term = query.trim()
    return notes.filter {
        it.title.contains(term, ignoreCase = true) || it.body.contains(term, ignoreCase = true)
    }.sortedByDescending { it.updatedAt }
}
