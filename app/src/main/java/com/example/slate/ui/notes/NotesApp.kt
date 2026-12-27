package com.example.slate.ui.notes

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun NotesApp(viewModel: NotesViewModel) {
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val note = viewModel.editingNote
    BackHandler(enabled = note != null, onBack = viewModel::closeNote)

    fun delete(ids: Set<String>) {
        val deleted = viewModel.deleteNotes(ids)
        if (deleted.isEmpty()) return
        scope.launch {
            val message = if (deleted.size == 1) "Note deleted" else "Notes deleted"
            if (snackbar.showSnackbar(message, "Undo") == SnackbarResult.ActionPerformed) {
                viewModel.saveNotes(deleted)
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
        if (note == null) {
            NotesHome(
                notes = viewModel.visibleNotes,
                query = viewModel.query,
                onQueryChange = viewModel::search,
                onOpen = viewModel::openNote,
                onNew = viewModel::newNote,
                onDelete = ::delete
            )
        } else {
            NoteEditor(
                note = note,
                canDelete = viewModel.canDelete,
                onTitleChange = viewModel::setTitle,
                onBodyChange = viewModel::setBody,
                onBack = viewModel::closeNote,
                onDelete = { delete(setOf(note.id)) }
            )
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(16.dp))
    }
}
