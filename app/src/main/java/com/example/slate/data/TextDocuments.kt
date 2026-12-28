package com.example.slate.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.IOException
import java.util.Locale

data class TextDocument(val title: String, val body: String, val isMarkdown: Boolean)

object TextDocuments {
    private val markdownExtensions = setOf("md", "markdown", "mdown", "mkd")
    private val textExtensions = markdownExtensions + setOf(
        "txt", "text", "log", "csv", "tsv", "json", "xml", "yaml", "yml", "ini", "properties", "rst"
    )

    fun isMarkdown(name: String, mime: String?): Boolean =
        extension(name) in markdownExtensions || mime?.lowercase(Locale.ROOT) in
            setOf("text/markdown", "text/x-markdown", "application/markdown", "application/x-markdown")

    fun isText(name: String, mime: String?): Boolean =
        extension(name) in textExtensions || mime?.lowercase(Locale.ROOT)?.startsWith("text/") == true ||
            isMarkdown(name, mime)

    private fun extension(name: String) = name.substringAfterLast('.', "").lowercase(Locale.ROOT)

    fun read(context: Context, uri: Uri, offeredMime: String? = null): TextDocument {
        require(uri.scheme == "content" || uri.scheme == "file") { "Unsupported file location." }
        val resolver = context.contentResolver
        val name = runCatching {
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }.getOrNull()?.takeIf { it.isNotBlank() } ?: uri.lastPathSegment ?: "Document.txt"
        val mime = runCatching { resolver.getType(uri) }.getOrNull() ?: offeredMime
        require(isText(name, mime)) { "Choose a text or Markdown file." }
        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IOException("Could not open this file.")
        val title = name.substringBeforeLast('.', name).ifBlank { name }
        return TextDocument(title, decode(bytes), isMarkdown(name, mime))
    }

    internal fun decode(bytes: ByteArray): String {
        fun starts(vararg prefix: Int) = bytes.size >= prefix.size &&
            prefix.indices.all { (bytes[it].toInt() and 0xff) == prefix[it] }
        val (charset, offset) = when {
            starts(0xef, 0xbb, 0xbf) -> Charsets.UTF_8 to 3
            starts(0xff, 0xfe) -> Charsets.UTF_16LE to 2
            starts(0xfe, 0xff) -> Charsets.UTF_16BE to 2
            else -> Charsets.UTF_8 to 0
        }
        return String(bytes, offset, bytes.size - offset, charset)
    }
}
