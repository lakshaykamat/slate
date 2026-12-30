package com.example.slate.domain.documents

import com.example.slate.domain.model.Note
import com.example.slate.domain.model.SavedPdf

sealed interface ImportedDocument {
    data class TextNote(val title: String, val body: String, val isMarkdown: Boolean) : ImportedDocument
    data class Csv(val title: String, val rows: List<List<String>>) : ImportedDocument
    data class Backup(val notes: List<Note>) : ImportedDocument
    data class Pdf(val savedPdf: SavedPdf) : ImportedDocument
}
