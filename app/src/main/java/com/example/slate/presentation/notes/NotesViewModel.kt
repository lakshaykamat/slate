package com.example.slate.presentation.notes

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.slate.domain.documents.DocumentsRepository
import com.example.slate.domain.documents.ImportedDocument
import com.example.slate.domain.model.Note
import com.example.slate.domain.model.SavedPdf
import com.example.slate.domain.notes.NotesUseCases
import com.example.slate.domain.settings.ThemeMode
import com.example.slate.domain.settings.ThemeSettingsRepository
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class NotesViewModel(
    private val noteUseCases: NotesUseCases,
    private val documents: DocumentsRepository,
    private val themePreferences: ThemeSettingsRepository
) : ViewModel() {
    var themeMode by mutableStateOf(themePreferences.loadTheme())
        private set
    var noteFontSize by mutableIntStateOf(themePreferences.loadFontSize())
        private set

    fun setTheme(mode: ThemeMode) {
        themeMode = mode
        themePreferences.saveTheme(mode)
    }

    fun updateNoteFontSize(sizeSp: Int) {
        noteFontSize = sizeSp.coerceIn(12, 24)
        themePreferences.saveFontSize(noteFontSize)
    }
    var notes by mutableStateOf(noteUseCases.load())
        private set
    var query by mutableStateOf("")
        private set
    var editingNote by mutableStateOf<Note?>(null)
        private set
    var openedPdf by mutableStateOf<SavedPdf?>(null)
        private set
    var openedCsv by mutableStateOf<ImportedDocument.Csv?>(null)
        private set
    var savedPdfs by mutableStateOf(documents.savedPdfs())
        private set
    var openError by mutableStateOf<String?>(null)
        private set
    var statusMessage by mutableStateOf<String?>(null)
        private set

    val visibleNotes: List<Note>
        get() = noteUseCases.search(notes, query)

    val canDelete: Boolean
        get() = notes.any { it.id == editingNote?.id }

    fun search(value: String) {
        query = value
    }

    fun openNote(id: String) {
        openedPdf = null
        openedCsv = null
        editingNote = notes.find { it.id == id }
    }

    fun newNote() {
        openedPdf = null
        openedCsv = null
        editingNote = Note()
    }

    fun importNote(title: String, body: String, isMarkdown: Boolean) {
        val note = Note(title = title, body = body, isMarkdown = isMarkdown)
        saveNotes(listOf(note))
        openedPdf = null
        openedCsv = null
        editingNote = note
    }

    fun openDocument(uri: Uri, mime: String? = null) {
        viewModelScope.launch {
            try {
                when (val imported = withContext(Dispatchers.IO) { documents.open(uri, mime) }) {
                    is ImportedDocument.Backup -> {
                        saveNotes(imported.notes)
                        statusMessage = "Imported ${imported.notes.size} notes"
                    }
                    is ImportedDocument.Pdf -> {
                        savedPdfs = documents.savedPdfs()
                        editingNote = null
                        openedCsv = null
                        openedPdf = imported.savedPdf
                    }
                    is ImportedDocument.Csv -> {
                        editingNote = null
                        openedPdf = null
                        openedCsv = imported
                    }
                    is ImportedDocument.TextNote -> importNote(imported.title, imported.body, imported.isMarkdown)
                }
            } catch (error: kotlinx.coroutines.CancellationException) {
                throw error
            } catch (error: Exception) {
                reportOpenError(error.message ?: "Could not open this file.")
            }
        }
    }

    fun exportBackup(uri: Uri) {
        val snapshot = notes.toList()
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) { documents.exportBackup(uri, snapshot) }
                statusMessage = "Exported ${snapshot.size} notes"
            } catch (error: kotlinx.coroutines.CancellationException) {
                throw error
            } catch (error: Exception) {
                reportOpenError(error.message ?: "Could not export notes.")
            }
        }
    }

    fun reportOpenError(message: String) {
        openError = message
    }

    fun clearOpenError() {
        openError = null
    }

    fun clearStatusMessage() {
        statusMessage = null
    }

    fun closeNote() {
        editingNote = null
    }

    fun closeCsv() {
        openedCsv = null
    }

    fun openSavedPdf(id: String) {
        val pdf = savedPdfs.find { it.id == id } ?: return
        if (!documents.pdfFile(pdf).isFile) {
            reportOpenError("This saved PDF is no longer available.")
            savedPdfs = documents.savedPdfs()
            return
        }
        editingNote = null
        openedCsv = null
        openedPdf = pdf
    }

    fun closePdf() {
        openedPdf = null
    }

    fun pdfFile(pdf: SavedPdf): File = documents.pdfFile(pdf)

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
        val updated = noteUseCases.update(note)
        editingNote = updated
        if (canDelete || updated.title.isNotBlank() || updated.body.isNotBlank()) {
            saveNotes(listOf(updated))
        }
    }

    fun deleteNotes(ids: Set<String>): List<Note> {
        val (remaining, deleted) = noteUseCases.delete(notes, ids)
        notes = remaining
        if (editingNote?.id in ids) editingNote = null
        return deleted
    }

    fun saveNotes(changes: List<Note>) {
        notes = noteUseCases.save(notes, changes)
    }
}
