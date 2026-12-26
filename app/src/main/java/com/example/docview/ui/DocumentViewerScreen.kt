package com.example.docview.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.example.docview.model.DocumentType
import com.example.docview.model.DocumentType.Kind
import com.example.docview.viewmodel.DocumentViewerViewModel
import com.example.docview.viewmodel.DocumentViewerViewModelFactory
import com.example.docview.viewmodel.ViewerUiState
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest

@Composable
fun DocumentViewerScreen(uri: Uri) {
    val viewModel = viewModel(
        factoryProducer = { factory -> DocumentViewerViewModelFactory(factory, LocalContext.current.applicationContext, uri) }
    )
    val state by viewModel.uiState.collectAsState()

    when (val s = state) {
        is ViewerUiState.Loading -> LoadingScreen(Modifier.fillMaxSize())
        is ViewerUiState.Error -> ErrorScreen(s.message) { viewModel.reload() }
        is ViewerUiState.PermissionDenied -> PermissionDeniedViewerScreen()
        is ViewerUiState.Content -> when (s.info.kind) {
            Kind.PDF -> PdfContent(s, viewModel)
            Kind.TEXT, Kind.MARKDOWN -> TextContent(s.text ?: "", s.info.displayName)
            Kind.IMAGE -> ImageContent(s.uri, s.info.displayName, s.zoom, viewModel)
            else -> {
                val intent = Intent(Intent.ACTION_VIEW)
                    .setData(s.uri)
                    .setType(s.info.mimeType ?: "*/*")
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                if (activity?.packageManager?.resolveActivity(intent) != null) {
                    activity?.startActivity(intent)
                } else {
                    UnsupportedScreen(s.info)
                }
            }
        }
    }
}

@Composable
fun PdfContent(state: ViewerUiState.Content, viewModel: DocumentViewerViewModel) {
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    LaunchedEffect(state.currentPage) {
        scope.launch { listState.animateScrollToItem(state.currentPage) }
    }
    LaunchedEffect(listState.firstVisibleItemIndex) {
        viewModel.onPageScrolledTo(listState.firstVisibleItemIndex)
    }

    Column(Modifier.fillMaxSize()) {
        Text(
            text = state.info.displayName,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(16.dp).fillMaxWidth()
        )
        Text(
            text = "${state.info.mimeType ?: "PDF"}  •  ${state.pageCount} pages",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth()
        )
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
                .onSizeChanged { viewModel.onContainerWidthChanged(it.size.width.toInt()) },
            state = listState
        ) {
            items(state.pageCount, key = { it }) { index ->
                val bitmap = state.pageBitmaps[index]
                androidx.compose.runtime.LaunchedEffect(index, state.renderVersion) {
                    if (bitmap == null) {
                        viewModel.requestPageRender(index)
                    }
                }
                Box(modifier = Modifier.fillMaxSize()) {
                    bitmap?.let {
                        androidx.compose.foundation.Image(
                            imageBitmap = it,
                            contentDescription = "Page ${index + 1}",
                            contentScale = androidx.compose.foundation.layout.ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    } ?: CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = { viewModel.onPreviousPage(state.pageCount) }) {
                androidx.compose.material3.Icon(
                    imageVector = Icons.Default.NavigateBefore,
                    contentDescription = "Previous page"
                )
            }
            Text(
                text = "Page ${state.currentPage + 1} of ${state.pageCount}",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { viewModel.onNextPage(state.pageCount) }) {
                androidx.compose.material3.Icon(
                    imageVector = Icons.Default.NavigateNext,
                    contentDescription = "Next page"
                )
            }
            IconButton(onClick = { viewModel.onZoomOut() }) {
                androidx.compose.material3.Icon(imageVector = Icons.Default.ZoomOut, contentDescription = "Zoom out")
            }
            IconButton(onClick = { viewModel.onZoomIn() }) {
                androidx.compose.material3.Icon(imageVector = Icons.Default.ZoomIn, contentDescription = "Zoom in")
            }
            IconButton(onClick = { viewModel.onFitToWidth() }) {
                androidx.compose.material3.Icon(imageVector = Icons.Default.AspectRatio, contentDescription = "Fit to width")
            }
            ShareButton(state.uri, state.info.mimeType)
        }
    }
}

@Composable
fun TextContent(text: String, displayName: String) {
    Column(Modifier.fillMaxSize()) {
        Text(
            text = displayName,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(16.dp).fillMaxWidth()
        )
        androidx.compose.material3.Text(
            text = text,
            modifier = Modifier
                .padding(16.dp)
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun ImageContent(uri: Uri, displayName: String, zoom: Float, viewModel: DocumentViewerViewModel) {
    Column(Modifier.fillMaxSize()) {
        Text(
            text = displayName,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(16.dp).fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .graphicsLayer(scale = zoom)
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(uri)
                    .build(),
                contentDescription = "Document image",
                contentScale = androidx.compose.foundation.layout.ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
        Row(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = { viewModel.onZoomOut() }) {
                androidx.compose.material3.Icon(imageVector = Icons.Default.ZoomOut, contentDescription = "Zoom out")
            }
            IconButton(onClick = { viewModel.onZoomIn() }) {
                androidx.compose.material3.Icon(imageVector = Icons.Default.ZoomIn, contentDescription = "Zoom in")
            }
            IconButton(onClick = { viewModel.onFitToWidth() }) {
                androidx.compose.material3.Icon(imageVector = Icons.Default.AspectRatio, contentDescription = "Fit to width")
            }
            ShareButton(uri, null)
        }
    }
}

@Composable
private fun ShareButton(uri: Uri, mimeType: String?) {
    val context = LocalContext.current
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = mimeType ?: "*/*"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    IconButton(onClick = { context.startActivity(Intent.createChooser(sendIntent, "Share")) }) {
        androidx.compose.material3.Icon(imageVector = Icons.Default.Share, contentDescription = "Share")
    }
}

@Composable
fun PermissionDeniedViewerScreen() {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Access to this document was revoked.", style = MaterialTheme.typography.titleLarge)
    }
}
