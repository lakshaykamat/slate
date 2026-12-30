package com.example.slate.data.pdf

import android.content.Context
import android.net.Uri
import androidx.core.content.edit
import com.example.slate.data.documents.DocumentMetadata
import com.example.slate.domain.model.SavedPdf
import java.io.File
import java.io.IOException
import java.util.UUID
import org.json.JSONArray
import org.json.JSONObject

class PdfLibraryStore(context: Context) {
    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences("slate_pdfs", Context.MODE_PRIVATE)
    private val pdfDirectory = File(appContext.filesDir, "saved_pdfs")

    fun load(): List<SavedPdf> {
        val records = JSONArray(preferences.getString("pdfs", "[]") ?: "[]")
        return (0 until records.length()).map { index ->
            val record = records.getJSONObject(index)
            SavedPdf(
                id = record.getString("id"),
                title = record.optString("title", "PDF document"),
                savedAt = record.optLong("savedAt")
            )
        }.filter { fileFor(it).isFile }
            .sortedByDescending { it.savedAt }
    }

    fun savePdf(uri: Uri): SavedPdf {
        val name = displayName(uri)
        val id = UUID.randomUUID().toString()
        if (!pdfDirectory.exists() && !pdfDirectory.mkdirs()) {
            throw IOException("Could not save this PDF on the device.")
        }
        val destination = fileForId(id)
        try {
            val input = appContext.contentResolver.openInputStream(uri)
                ?: throw IOException("Could not read this PDF.")
            input.use { source -> destination.outputStream().use { output -> source.copyTo(output) } }
            if (destination.length() == 0L) throw IOException("This PDF is empty.")
        } catch (error: Exception) {
            destination.delete()
            throw error
        }

        val pdf = SavedPdf(
            id = id,
            title = name.substringBeforeLast('.', name).ifBlank { "PDF document" },
            savedAt = System.currentTimeMillis()
        )
        save(load() + pdf)
        return pdf
    }

    fun fileFor(pdf: SavedPdf): File = fileForId(pdf.id)

    fun isPdf(uri: Uri, mime: String?): Boolean =
        mime.equals("application/pdf", ignoreCase = true) || displayName(uri).endsWith(".pdf", ignoreCase = true)

    fun remove(id: String) {
        fileForId(id).delete()
        save(load().filterNot { it.id == id })
    }

    private fun fileForId(id: String) = File(pdfDirectory, "$id.pdf")

    private fun displayName(uri: Uri): String = DocumentMetadata.displayName(appContext, uri, "PDF document")

    private fun save(pdfs: List<SavedPdf>) {
        val records = JSONArray()
        pdfs.forEach { pdf ->
            records.put(JSONObject()
                .put("id", pdf.id)
                .put("title", pdf.title)
                .put("savedAt", pdf.savedAt))
        }
        preferences.edit { putString("pdfs", records.toString()) }
    }
}
