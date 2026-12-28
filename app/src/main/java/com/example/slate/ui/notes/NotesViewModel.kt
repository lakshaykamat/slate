package com.example.slate.ui.notes

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.slate.data.Note
import com.example.slate.data.NotesStore
import com.example.slate.data.TextDocuments
import com.example.slate.ui.theme.ThemeMode
import com.example.slate.ui.theme.ThemePreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class NotesViewModel(private val store: NotesStore, private val themePreferences: ThemePreferences) : ViewModel() {
    var themeMode by mutableStateOf(themePreferences.load())
        private set

    fun setTheme(mode: ThemeMode) {
        themeMode = mode
        themePreferences.save(mode)
    }
    var notes by mutableStateOf(store.load())
        private set
    var query by mutableStateOf("")
        private set
    var editingNote by mutableStateOf<Note?>(null)
        private set
    var openError by mutableStateOf<String?>(null)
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

    fun importNote(title: String, body: String, isMarkdown: Boolean) {
        val note = Note(title = title, body = body, isMarkdown = isMarkdown)
        saveNotes(listOf(note))
        editingNote = note
    }

    fun openDocument(context: Context, uri: Uri, mime: String? = null) {
        viewModelScope.launch {
            try {
                val document = withContext(Dispatchers.IO) { TextDocuments.read(context.applicationContext, uri, mime) }
                importNote(document.title, document.body, document.isMarkdown)
            } catch (error: kotlinx.coroutines.CancellationException) {
                throw error
            } catch (error: Exception) {
                reportOpenError(error.message ?: "Could not open this file.")
            }
        }
    }

    fun reportOpenError(message: String) {
        openError = message
    }

    fun clearOpenError() {
        openError = null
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

    fun enableMarkdown() {
        editingNote?.let { if (!it.isMarkdown) update(it.copy(isMarkdown = true)) }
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
