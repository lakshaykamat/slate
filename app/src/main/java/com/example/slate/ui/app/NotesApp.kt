package com.example.slate.ui.app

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
import com.example.slate.domain.model.SavedPdf
import com.example.slate.domain.pdf.PdfPageRendererFactory
import com.example.slate.presentation.notes.NotesViewModel
import com.example.slate.ui.documents.csv.CsvViewer
import com.example.slate.ui.documents.pdf.PdfViewer
import com.example.slate.ui.notes.editor.NoteEditor
import com.example.slate.ui.notes.home.NotesHome
import com.example.slate.ui.settings.SettingsScreen
import kotlinx.coroutines.launch

@Composable
fun NotesApp(
    viewModel: NotesViewModel,
    onOpenFile: () -> Unit = {},
    onOpenPdf: () -> Unit = {},
    onSharePdf: (SavedPdf) -> Unit = {},
    onExportBackup: () -> Unit = {},
    pdfRendererFactory: PdfPageRendererFactory
) {
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val note = viewModel.editingNote
    val pdf = viewModel.openedPdf
    val csv = viewModel.openedCsv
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
    val statusMessage = viewModel.statusMessage
    LaunchedEffect(statusMessage) {
        if (statusMessage != null) {
            viewModel.clearStatusMessage()
            snackbar.showSnackbar(statusMessage)
        }
    }
    BackHandler(enabled = note != null || pdf != null || csv != null || showSettings) {
        when {
            note != null -> viewModel.closeNote()
            pdf != null -> viewModel.closePdf()
            csv != null -> viewModel.closeCsv()
            else -> showSettings = false
        }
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
        if (pdf != null) {
            PdfViewer(
                file = viewModel.pdfFile(pdf),
                title = pdf.title,
                rendererFactory = pdfRendererFactory,
                onBack = viewModel::closePdf,
                onShare = { onSharePdf(pdf) }
            )
        } else if (csv != null) {
            CsvViewer(csv = csv, onBack = viewModel::closeCsv)
        } else if (note == null && showSettings) {
            SettingsScreen(
                themeMode = viewModel.themeMode,
                onThemeChange = viewModel::setTheme,
                noteFontSize = viewModel.noteFontSize,
                onNoteFontSizeChange = viewModel::updateNoteFontSize,
                onBack = { showSettings = false },
                onImportNotes = onOpenFile,
                onImportPdf = onOpenPdf,
                onExportNotes = onExportBackup,
                noteCount = viewModel.notes.size
            )
        } else if (note == null) {
            NotesHome(
                notes = viewModel.visibleNotes,
                pdfs = viewModel.savedPdfs,
                query = viewModel.query,
                onQueryChange = viewModel::search,
                onOpen = viewModel::openNote,
                onNew = viewModel::newNote,
                onOpenFile = onOpenFile,
                onImportPdf = onOpenPdf,
                onOpenPdf = viewModel::openSavedPdf,
                onSettings = { showSettings = true },
                onDelete = ::delete
            )
        } else {
            NoteEditor(
                note = note,
                noteFontSize = viewModel.noteFontSize,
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
