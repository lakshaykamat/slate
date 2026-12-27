package com.example.slate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.slate.data.NotesStore
import com.example.slate.ui.notes.NotesApp
import com.example.slate.ui.notes.NotesViewModel
import com.example.slate.ui.theme.SlateTheme

class MainActivity : ComponentActivity() {
    private val viewModel: NotesViewModel by viewModels {
        viewModelFactory {
            initializer { NotesViewModel(NotesStore(applicationContext)) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { SlateTheme { NotesApp(viewModel) } }
    }
}
