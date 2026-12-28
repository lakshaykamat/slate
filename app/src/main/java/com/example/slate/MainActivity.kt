package com.example.slate

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.slate.data.NotesStore
import com.example.slate.ui.notes.NotesApp
import com.example.slate.ui.notes.NotesViewModel
import com.example.slate.ui.theme.SlateTheme
import com.example.slate.ui.theme.ThemePreferences

class MainActivity : ComponentActivity() {
    private val viewModel: NotesViewModel by viewModels {
        viewModelFactory {
            initializer { NotesViewModel(NotesStore(applicationContext), ThemePreferences(applicationContext)) }
        }
    }

    private val openFile = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.openDocument(applicationContext, uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) handleDocumentIntent(intent)
        setContent {
            SlateTheme(themeMode = viewModel.themeMode) {
                NotesApp(viewModel, onOpenFile = {
                    openFile.launch(arrayOf("text/*", "application/markdown", "application/x-markdown", "application/octet-stream"))
                })
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDocumentIntent(intent)
    }

    private fun handleDocumentIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_VIEW) {
            intent.data?.let { viewModel.openDocument(applicationContext, it, intent.type) }
        }
    }
}
