package com.example.slate.ui.documents.csv

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.slate.domain.documents.ImportedDocument

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CsvViewer(csv: ImportedDocument.Csv, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val columnCount = remember(csv.rows) { csv.rows.maxOfOrNull { it.size } ?: 0 }
    val dataRows = remember(csv.rows) { csv.rows.drop(1) }
    val horizontalScroll = rememberScrollState()

    Scaffold(topBar = {
        TopAppBar(
            title = {
                Column {
                    Text(csv.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        "${dataRows.size} rows · $columnCount columns",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Slate")
                }
            },
            actions = {
                Icon(
                    Icons.Default.TableChart,
                    contentDescription = "CSV table",
                    modifier = Modifier.padding(end = 16.dp)
                )
            }
        )
    }) { padding ->
        when {
            csv.rows.isEmpty() || columnCount == 0 -> Box(
                Modifier.fillMaxSize().padding(padding).padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("This CSV file is empty.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            else -> {
                val cellWidth = 168.dp
                val tableWidth = cellWidth * columnCount
                Column(
                    Modifier.fillMaxSize().padding(padding).horizontalScroll(horizontalScroll)
                ) {
                    CsvRow(
                        values = csv.rows.first(),
                        columnCount = columnCount,
                        cellWidth = cellWidth,
                        isHeader = true,
                        rowIndex = 0,
                        modifier = Modifier.width(tableWidth)
                    )
                    LazyColumn(
                        modifier = Modifier.width(tableWidth).weight(1f),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        itemsIndexed(dataRows) { index, values ->
                            CsvRow(
                                values = values,
                                columnCount = columnCount,
                                cellWidth = cellWidth,
                                isHeader = false,
                                rowIndex = index,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CsvRow(
    values: List<String>,
    columnCount: Int,
    cellWidth: Dp,
    isHeader: Boolean,
    rowIndex: Int,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Row(modifier) {
        repeat(columnCount) { column ->
            val background = when {
                isHeader -> colors.secondaryContainer
                rowIndex % 2 == 0 -> colors.surface
                else -> colors.surfaceContainerLow
            }
            Box(
                Modifier.width(cellWidth).heightIn(min = 48.dp)
                    .background(background)
                    .border(0.5.dp, colors.outlineVariant)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    values.getOrElse(column) { "" },
                    style = if (isHeader) MaterialTheme.typography.labelLarge else MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isHeader) FontWeight.SemiBold else FontWeight.Normal,
                    color = colors.onSurface,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
