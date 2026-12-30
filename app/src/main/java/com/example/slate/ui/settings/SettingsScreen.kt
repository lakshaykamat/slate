package com.example.slate.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.slate.domain.settings.ThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    onBack: () -> Unit,
    onImportNotes: () -> Unit = {},
    onImportPdf: () -> Unit = {},
    onExportNotes: () -> Unit = {},
    noteCount: Int = 0,
    noteFontSize: Int = 16,
    onNoteFontSizeChange: (Int) -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to notes")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Appearance", style = MaterialTheme.typography.headlineSmall)
            Text("Choose how Slate looks.", style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Column(Modifier.selectableGroup()) {
                ThemeMode.entries.forEach { mode ->
                    Row(
                        Modifier.fillMaxWidth().selectable(
                            selected = themeMode == mode,
                            role = Role.RadioButton,
                            onClick = { onThemeChange(mode) }
                        ).padding(vertical = 12.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        RadioButton(selected = themeMode == mode, onClick = null)
                        Text(mode.label, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
            Text("Note text size", style = MaterialTheme.typography.titleMedium)
            Text("${noteFontSize} sp", style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Slider(
                value = noteFontSize.toFloat(),
                onValueChange = { onNoteFontSizeChange(it.toInt().coerceIn(12, 24)) },
                valueRange = 12f..24f,
                steps = 5,
                modifier = Modifier.fillMaxWidth()
            )
            Text("Import and export", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Import Markdown, text, and PDF files, or restore a Slate backup. PDFs stay saved in Slate for quick access.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(onClick = onImportNotes, modifier = Modifier.fillMaxWidth()) {
                Text("Import a file")
            }
            OutlinedButton(onClick = onImportPdf, modifier = Modifier.fillMaxWidth()) {
                Text("Add PDF")
            }
            OutlinedButton(
                onClick = onExportNotes,
                modifier = Modifier.fillMaxWidth(),
                enabled = noteCount > 0
            ) {
                Text("Export all notes ($noteCount)")
            }
        }
    }
}
