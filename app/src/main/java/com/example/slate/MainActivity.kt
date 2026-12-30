package com.example.slate

import android.content.Intent
import android.content.ClipData
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.slate.data.documents.DocumentRepository
import com.example.slate.data.notes.NotesStore
import com.example.slate.data.pdf.PdfDocumentRenderer
import com.example.slate.data.pdf.PdfLibraryStore
import com.example.slate.data.settings.ThemePreferences
import com.example.slate.domain.model.SavedPdf
import com.example.slate.domain.notes.NotesUseCases
import com.example.slate.domain.pdf.PdfPageRendererFactory
import com.example.slate.presentation.notes.NotesViewModel
import com.example.slate.ui.app.NotesApp
import com.example.slate.ui.theme.SlateTheme

class MainActivity : ComponentActivity() {
    private val viewModel: NotesViewModel by viewModels {
        viewModelFactory {
            initializer {
                NotesViewModel(
                    noteUseCases = NotesUseCases(NotesStore(applicationContext)),
                    documents = DocumentRepository(applicationContext, PdfLibraryStore(applicationContext)),
                    themePreferences = ThemePreferences(applicationContext)
                )
            }
        }
    }

    private val openFile = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.openDocument(uri)
    }

    private val createBackup = registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) viewModel.exportBackup(uri)
    }

    private val openPdf = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.openDocument(uri, "application/pdf")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) handleDocumentIntent(intent)
        setContent {
            SlateTheme(themeMode = viewModel.themeMode) {
                NotesApp(viewModel, onOpenFile = {
                    openFile.launch(arrayOf("text/*", "application/markdown", "application/x-markdown", "application/json", "application/pdf", "application/octet-stream"))
                }, onOpenPdf = {
                    openPdf.launch(arrayOf("application/pdf"))
                }, onSharePdf = { pdf ->
                    sharePdf(pdf)
                }, onExportBackup = {
                    createBackup.launch("slate-backup.json")
                }, pdfRendererFactory = PdfPageRendererFactory(::PdfDocumentRenderer))
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDocumentIntent(intent)
    }

    private fun handleDocumentIntent(intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_VIEW -> {
                intent.data?.let { viewModel.openDocument(it, intent.type) }
            }
            Intent.ACTION_SEND -> {
                val sharedUri = sharedPdfUri(intent)
                if (sharedUri != null && intent.type.equals("application/pdf", ignoreCase = true)) {
                    viewModel.openDocument(sharedUri, intent.type)
                    return
                }
                val sharedText = intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()?.trim()
                if (!sharedText.isNullOrEmpty()) {
                    val title = intent.getStringExtra(Intent.EXTRA_SUBJECT).orEmpty()
                    val markdownBody = "```\n$sharedText\n```"
                    viewModel.importNote(title, markdownBody, isMarkdown = true)
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun sharedPdfUri(intent: Intent): Uri? = if (Build.VERSION.SDK_INT >= 33) {
        intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
    } else {
        intent.getParcelableExtra(Intent.EXTRA_STREAM) as? Uri
    }

    private fun sharePdf(pdf: SavedPdf) {
        try {
            val uri = FileProvider.getUriForFile(
                this,
                "${applicationContext.packageName}.fileprovider",
                viewModel.pdfFile(pdf)
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                clipData = ClipData.newUri(contentResolver, pdf.title, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(shareIntent, "Share PDF"))
        } catch (error: Exception) {
            viewModel.reportOpenError(error.message ?: "Could not share this PDF.")
        }
    }
}
