package com.example.slate.data.documents

import android.content.Context
import android.net.Uri
import com.example.slate.data.backup.NotesBackup
import com.example.slate.data.pdf.PdfLibraryStore
import com.example.slate.domain.documents.DocumentsRepository
import com.example.slate.domain.documents.ImportedDocument
import com.example.slate.domain.model.Note
import com.example.slate.domain.model.SavedPdf
import java.io.File
import java.io.IOException

class DocumentRepository(context: Context, private val pdfLibrary: PdfLibraryStore) : DocumentsRepository {
    private val appContext = context.applicationContext

    override fun open(uri: Uri, offeredMime: String?): ImportedDocument {
        val resolver = appContext.contentResolver
        val mime = offeredMime ?: resolver.getType(uri)
        val name = DocumentMetadata.displayName(appContext, uri, "Document")
        if (mime.equals("application/json", ignoreCase = true) || name.endsWith(".json", ignoreCase = true)) {
            val input = resolver.openInputStream(uri)
                ?: throw IOException("Could not read this backup file.")
            return input.bufferedReader(Charsets.UTF_8).use {
                ImportedDocument.Backup(NotesBackup.decode(it.readText()))
            }
        }
        if (pdfLibrary.isPdf(uri, mime)) {
            return ImportedDocument.Pdf(pdfLibrary.savePdf(uri))
        }
        val document = TextDocuments.read(appContext, uri, mime)
        return if (TextDocuments.isCsv(name, mime)) {
            ImportedDocument.Csv(document.title, CsvDocuments.parse(document.body))
        } else {
            ImportedDocument.TextNote(document.title, document.body, document.isMarkdown)
        }
    }

    override fun exportBackup(uri: Uri, notes: List<Note>) {
        val output = appContext.contentResolver.openOutputStream(uri, "wt")
            ?: throw IOException("Could not write the backup file.")
        output.use { it.write(NotesBackup.encode(notes).toByteArray(Charsets.UTF_8)) }
    }

    override fun savedPdfs(): List<SavedPdf> = pdfLibrary.load()

    override fun pdfFile(pdf: SavedPdf): File = pdfLibrary.fileFor(pdf)
}
