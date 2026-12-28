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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun NotesApp(viewModel: NotesViewModel, onOpenFile: () -> Unit = {}) {
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val note = viewModel.editingNote
    var showSettings by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(note?.id) {
        if (note != null) showSettings = false
    }
    val openError = viewModel.openError
    LaunchedEffect(openError) {
        if (openError != null) {
            viewModel.clearOpenError()
            snackbar.showSnackbar(openError)
        }
    }
    BackHandler(enabled = note != null || showSettings) {
        if (note != null) viewModel.closeNote() else showSettings = false
    }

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
        if (note == null && showSettings) {
            SettingsScreen(viewModel.themeMode, viewModel::setTheme) { showSettings = false }
        } else if (note == null) {
            NotesHome(
                notes = viewModel.visibleNotes,
                query = viewModel.query,
                onQueryChange = viewModel::search,
                onOpen = viewModel::openNote,
                onNew = viewModel::newNote,
                onOpenFile = onOpenFile,
                onSettings = { showSettings = true },
                onDelete = ::delete
            )
        } else {
            NoteEditor(
                note = note,
                canDelete = viewModel.canDelete,
                onTitleChange = viewModel::setTitle,
                onBodyChange = viewModel::setBody,
                onEnableMarkdown = viewModel::enableMarkdown,
                onBack = viewModel::closeNote,
                onDelete = { delete(setOf(note.id)) }
            )
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(16.dp))
    }
}
