package com.example.slate.data.documents

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns

/** Shared filename handling for documents opened through Android's content providers. */
internal object DocumentMetadata {
    fun displayName(context: Context, uri: Uri, fallback: String): String {
        val providerName = runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
        }.getOrNull()

        return providerName?.takeIf { it.isNotBlank() }
            ?: uri.lastPathSegment?.substringAfterLast('/')?.substringBefore('?')?.takeIf { it.isNotBlank() }
            ?: fallback
    }

    fun titleFrom(name: String, fallback: String = name): String =
        name.substringBeforeLast('.', name).ifBlank { fallback }
}
