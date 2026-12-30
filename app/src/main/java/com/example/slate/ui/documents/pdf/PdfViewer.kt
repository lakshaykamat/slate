package com.example.slate.ui.documents.pdf

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.TransformableState
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.slate.domain.pdf.PdfPageRenderer
import com.example.slate.domain.pdf.PdfPageRendererFactory
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfViewer(
    file: File,
    title: String,
    rendererFactory: PdfPageRendererFactory,
    onBack: () -> Unit,
    onShare: () -> Unit
) {
    var session by remember(file) { mutableStateOf<PdfPageRenderer?>(null) }
    var error by remember(file) { mutableStateOf<String?>(null) }
    var zoom by remember(file) { mutableFloatStateOf(1f) }
    var pan by remember(file) { mutableStateOf(Offset.Zero) }
    val transformState = rememberTransformableState { zoomChange, panChange, _ ->
        zoom = (zoom * zoomChange).coerceIn(1f, 5f)
        pan = if (zoom <= 1f) Offset.Zero else pan + panChange
    }

    LaunchedEffect(file) {
        try {
            session = withContext(Dispatchers.IO) { rendererFactory.open(file) }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (exception: Exception) {
            error = exception.message ?: "Could not open this PDF."
        }
    }
    val activeSession = session
    DisposableEffect(activeSession) {
        onDispose { activeSession?.close() }
    }
    BackHandler(onBack = onBack)

    Scaffold(topBar = {
        TopAppBar(
            title = {
                Column {
                    Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Slate")
                }
            },
            actions = {
                IconButton(onClick = onShare) {
                    Icon(Icons.Default.Share, contentDescription = "Share PDF")
                }
            }
        )
    }) { padding ->
        when {
            error != null -> Box(
                Modifier.fillMaxSize().padding(padding).padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
            }
            session == null -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }
            session?.pageCount == 0 -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) { Text("This PDF has no pages.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            else -> PdfPages(
                session = session!!,
                zoom = zoom,
                pan = pan,
                transformState = transformState,
                modifier = Modifier.fillMaxSize().padding(padding)
            )
        }
    }
}

@Composable
private fun PdfPages(
    session: PdfPageRenderer,
    zoom: Float,
    pan: Offset,
    transformState: TransformableState,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier) {
        val pageWidth = with(androidx.compose.ui.platform.LocalDensity.current) {
            ((maxWidth - 24.dp).roundToPx() * 2).coerceAtMost(2048).coerceAtLeast(1)
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize()
                .graphicsLayer {
                    scaleX = zoom
                    scaleY = zoom
                    translationX = pan.x
                    translationY = pan.y
                }
                .transformable(transformState, canPan = { zoom > 1f }),
        ) {
            items(session.pageCount) { index ->
                PdfPage(session = session, pageIndex = index, width = pageWidth)
            }
        }
    }
}

@Composable
private fun PdfPage(session: PdfPageRenderer, pageIndex: Int, width: Int) {
    var bitmap by remember(session, pageIndex, width) { mutableStateOf<Bitmap?>(null) }
    var error by remember(session, pageIndex, width) { mutableStateOf(false) }

    LaunchedEffect(session, pageIndex, width) {
        try {
            bitmap = withContext(Dispatchers.IO) { session.renderPage(pageIndex, width) }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            error = true
        }
    }
    val displayedBitmap = bitmap
    DisposableEffect(displayedBitmap) {
        onDispose { displayedBitmap?.recycle() }
    }

    Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
        Box(Modifier.fillMaxWidth()
            .background(Color.White)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
            when {
                displayedBitmap != null -> Image(
                    bitmap = displayedBitmap.asImageBitmap(),
                    contentDescription = "Page ${pageIndex + 1}",
                    modifier = Modifier.fillMaxWidth()
                )
                error -> Text(
                    "Could not render this page.",
                    Modifier.align(Alignment.Center).padding(24.dp),
                    color = MaterialTheme.colorScheme.error
                )
                else -> Box(
                    Modifier.fillMaxWidth().height(260.dp),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator(Modifier.size(28.dp)) }
            }
        }
    }
}
