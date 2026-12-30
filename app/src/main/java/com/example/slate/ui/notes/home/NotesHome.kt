package com.example.slate.ui.notes.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.slate.domain.model.Note
import com.example.slate.domain.model.SavedPdf
import com.example.slate.R
import com.example.slate.presentation.notes.NoteDisplayFormatting

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesHome(notes: List<Note>, pdfs: List<SavedPdf> = emptyList(), query: String, isLoading: Boolean = false,
    onQueryChange: (String) -> Unit, onOpen: (String) -> Unit, onNew: () -> Unit,
    onDelete: (Set<String>) -> Unit, onOpenFile: () -> Unit = {}, onImportPdf: () -> Unit = {},
    onOpenPdf: (String) -> Unit = {}, onSettings: () -> Unit = {}) {
    var selectedIds by rememberSaveable(stateSaver = listSaver<List<String>, String>(
        save = { it }, restore = { it })) { mutableStateOf(emptyList<String>()) }
    var confirm by rememberSaveable { mutableStateOf(false) }
    val selecting = selectedIds.isNotEmpty()
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    fun toggle(id: String) {
        selectedIds = if (id in selectedIds) selectedIds - id else selectedIds + id
    }
    LaunchedEffect(notes, isLoading) {
        if (!isLoading) {
            val visible = notes.mapTo(mutableSetOf()) { it.id }
            selectedIds = selectedIds.filter { it in visible }
        }
    }
    BackHandler(enabled = selecting) { selectedIds = emptyList() }
    Scaffold(modifier = Modifier.fillMaxSize().imePadding(), topBar = {
        if (selecting) {
            TopAppBar(title = { Text("Select notes") }, navigationIcon = {
                IconButton(onClick = { selectedIds = emptyList() }) {
                    Icon(Icons.Default.Clear, "Exit selection")
                }
            }, actions = {
                TextButton(onClick = {
                    selectedIds = if (selectedIds.size == notes.size) emptyList() else notes.map { it.id }
                }, shape = RectangleShape) { Text(if (selectedIds.size == notes.size) "Clear all" else "Select all") }
                IconButton(onClick = { confirm = true }) { Icon(Icons.Default.Delete, "Delete selected notes") }
            })
        } else {
            TopAppBar(title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(38.dp).clipToBounds().background(Color(0xFF49358B),
                        RectangleShape), contentAlignment = Alignment.Center) {
                        Image(painterResource(R.drawable.ic_launcher_foreground), null,
                            Modifier.requiredSize(64.dp), contentScale = ContentScale.Fit)
                    }
                    Spacer(Modifier.width(12.dp))
                    Text("Slate", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
                }
            }, actions = {
                IconButton(onClick = onOpenFile) {
                    Icon(Icons.Default.FolderOpen, contentDescription = "Import notes or a file")
                }
                IconButton(onClick = onImportPdf) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = "Add PDF")
                }
                IconButton(onClick = onSettings) { Icon(Icons.Default.Settings, contentDescription = "Settings") }
            })
        }
    }, floatingActionButton = {
        if (!selecting && !isLoading) ExtendedFloatingActionButton(onClick = onNew,
            shape = RectangleShape, icon = { Icon(Icons.Default.Add, null) }, text = { Text("New note") })
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (!selecting) OutlinedTextField(value = query, onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                singleLine = true, placeholder = { Text("Search notes") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Clear, "Clear search")
                } }, shape = RectangleShape,
                colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant))
            when {
                isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                notes.isEmpty() && pdfs.isEmpty() -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(if (query.isBlank()) Icons.Default.Edit else Icons.Default.Search, null,
                            tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.height(12.dp))
                        Text(if (query.isBlank()) "No notes yet" else "No matching notes",
                            style = MaterialTheme.typography.titleLarge)
                        TextButton(onClick = { if (query.isBlank()) onNew() else onQueryChange("") }, shape = RectangleShape) {
                            Text(if (query.isBlank()) "Create note" else "Clear search")
                        }
                    }
                }
                else -> LazyColumn(modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (pdfs.isNotEmpty()) {
                        item {
                            Text("Saved PDFs", style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.SemiBold)
                        }
                        items(pdfs, key = { "pdf_${it.id}" }) { pdf ->
                            PdfCard(pdf, onClick = { onOpenPdf(pdf.id) })
                        }
                    }
                    if (notes.isEmpty()) {
                        item {
                            Text(if (query.isBlank()) "No notes yet" else "No matching notes",
                                Modifier.padding(top = 16.dp), style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        item {
                            Text(if (query.isBlank()) "All notes" else "Search results",
                                Modifier.padding(top = if (pdfs.isEmpty()) 0.dp else 16.dp),
                                style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                        }
                        notes.groupBy { NoteDisplayFormatting.section(it.updatedAt) }.forEach { (label, group) ->
                            item(key = "section_$label") {
                                Text(label, Modifier.padding(top = 6.dp), style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                            }
                            items(group, key = { "note_${it.id}" }) { note ->
                                NoteCard(note, selecting, note.id in selectedIds,
                                    onClick = { if (selecting) toggle(note.id) else onOpen(note.id) },
                                    onLongClick = {
                                        if (selecting) toggle(note.id) else {
                                            focus.clearFocus()
                                            keyboard?.hide()
                                            selectedIds = listOf(note.id)
                                        }
                                    })
                            }
                        }
                    }
                }
            }
        }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false },
        shape = RectangleShape,
        title = { Text(if (selectedIds.size == 1) "Delete note?" else "Delete ${selectedIds.size} notes?") },
        text = { Text("You can undo this from the message after deletion.") },
        confirmButton = { TextButton(onClick = {
            onDelete(selectedIds.toSet()); selectedIds = emptyList(); confirm = false
        }, shape = RectangleShape) { Text("Delete", color = MaterialTheme.colorScheme.error) } },
        dismissButton = { TextButton(onClick = { confirm = false }, shape = RectangleShape) { Text("Cancel") } })
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PdfCard(pdf: SavedPdf, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth()
            .background(colors.surfaceContainer, RectangleShape)
            .border(1.dp, colors.outlineVariant, RectangleShape)
            .combinedClickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = colors.primary,
            modifier = Modifier.size(28.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(pdf.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold,
                maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(3.dp))
            Text("PDF · saved ${NoteDisplayFormatting.dateLabel(pdf.savedAt)}", style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = "Open PDF", tint = colors.onSurfaceVariant)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NoteCard(note: Note, selecting: Boolean, selected: Boolean, onClick: () -> Unit, onLongClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val shape = RectangleShape
    Row(Modifier.fillMaxWidth().background(if (selected) c.primaryContainer else c.surfaceContainer, shape)
        .border(1.dp, if (selected) c.primary else c.outlineVariant, shape)
        .combinedClickable(onClick = onClick, onLongClick = onLongClick, onLongClickLabel = "Select note")
        .semantics { if (selecting) this.selected = selected }.padding(16.dp)) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.Top) {
                Text(note.title.ifBlank { "Untitled note" }, Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.width(8.dp))
                Text("Edited ${NoteDisplayFormatting.dateLabel(note.updatedAt)}", style = MaterialTheme.typography.labelSmall,
                    color = c.onSurfaceVariant)
            }
            if (note.body.isNotBlank()) {
                Spacer(Modifier.height(5.dp))
                Text(NoteDisplayFormatting.preview(note.body), style = MaterialTheme.typography.bodyMedium,
                    color = c.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

