package com.example.slate.data.documents

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TextDocumentsTest {
    @Test
    fun `recognizes markdown by extension or mime`() {
        assertTrue(TextDocuments.isMarkdown("README.MD", "text/plain"))
        assertTrue(TextDocuments.isMarkdown("document", "application/x-markdown"))
        assertTrue(TextDocuments.isMarkdown("notes.markdown", null))
        assertFalse(TextDocuments.isMarkdown("notes.txt", "text/plain"))
    }

    @Test
    fun `accepts text files and rejects unrelated binary files`() {
        assertTrue(TextDocuments.isText("notes.txt", "application/octet-stream"))
        assertTrue(TextDocuments.isText("document", "text/csv"))
        assertFalse(TextDocuments.isText("photo.jpg", "image/jpeg"))
    }

    @Test
    fun `decodes byte order marks and utf8`() {
        assertEquals("Hello", TextDocuments.decode("Hello".toByteArray()))
        assertEquals("Hello", TextDocuments.decode(byteArrayOf(0xef.toByte(), 0xbb.toByte(), 0xbf.toByte()) + "Hello".toByteArray()))
        assertEquals("Hello", TextDocuments.decode(byteArrayOf(0xff.toByte(), 0xfe.toByte()) + "Hello".toByteArray(Charsets.UTF_16LE)))
        assertEquals("Hello", TextDocuments.decode(byteArrayOf(0xfe.toByte(), 0xff.toByte()) + "Hello".toByteArray(Charsets.UTF_16BE)))
    }
}
