package com.example.slate.domain.pdf

import android.graphics.Bitmap
import java.io.Closeable
import java.io.File

interface PdfPageRenderer : Closeable {
    val pageCount: Int
    fun renderPage(index: Int, targetWidth: Int): Bitmap
}

fun interface PdfPageRendererFactory {
    fun open(file: File): PdfPageRenderer
}
