package com.example.slate.data.pdf

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.core.graphics.createBitmap
import com.example.slate.domain.pdf.PdfPageRenderer
import java.io.File

class PdfDocumentRenderer(file: File) : PdfPageRenderer {
    private val descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
    private val renderer = try {
        PdfRenderer(descriptor)
    } catch (exception: Exception) {
        descriptor.close()
        throw exception
    }

    override val pageCount: Int = renderer.pageCount

    @Synchronized
    override fun renderPage(index: Int, targetWidth: Int): Bitmap {
        check(!closed) { "This PDF is already closed." }
        val page = renderer.openPage(index)
        try {
            val scale = targetWidth.toFloat() / page.width.toFloat()
            val bitmap = createBitmap(
                targetWidth,
                (page.height * scale).toInt().coerceAtLeast(1),
                Bitmap.Config.ARGB_8888
            )
            try {
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                return bitmap
            } catch (exception: Exception) {
                bitmap.recycle()
                throw exception
            }
        } finally {
            page.close()
        }
    }

    private var closed = false

    @Synchronized
    override fun close() {
        if (closed) return
        closed = true
        try {
            renderer.close()
        } finally {
            descriptor.close()
        }
    }
}
