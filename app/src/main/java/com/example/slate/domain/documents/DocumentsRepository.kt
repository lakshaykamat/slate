package com.example.slate.domain.documents

import android.net.Uri
import com.example.slate.domain.model.Note
import com.example.slate.domain.model.SavedPdf
import java.io.File

interface DocumentsRepository {
    fun open(uri: Uri, offeredMime: String? = null): ImportedDocument
    fun exportBackup(uri: Uri, notes: List<Note>)
    fun savedPdfs(): List<SavedPdf>
    fun pdfFile(pdf: SavedPdf): File
}
