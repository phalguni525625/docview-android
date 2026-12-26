package com.example.docview.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.docview.model.DocumentListUiState
import com.example.docview.model.DocumentListViewModel
import com.example.docview.model.RecentDocument
import kotlinx.coroutines.launch

@Composable
fun DocumentApp(viewModel: DocumentListViewModel, modifier: Modifier = Modifier) {
    val uiState by viewModel.uiState.collectAsState()
    var pendingViewingUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    val openLauncher = rememberLauncherForActivityResult(OpenDocument()) { uri ->
        uri?.let { viewModel.onDocumentPicked(it) }
    }

    androidx.compose.runtime.LaunchedEffect(uiState, pendingViewingUri) {
        when (val s = uiState) {
            is DocumentListUiState.Viewing -> {
                if (pendingViewingUri != s.uri) pendingViewingUri = s.uri
            }
            is DocumentListUiState.Content -> {
                if (pendingViewingUri != null) {
                    viewModel.openDocument(pendingViewingUri)
                    pendingViewingUri = null
                }
            }
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = "DocView") },
                colors = TopAppBarDefaults.mediumTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    if (uiState is DocumentListUiState.Viewing) {
                        IconButton(onClick = { viewModel.returnToList() }) {
                            androidx.compose.material3.Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        when (val s = uiState) {
            is DocumentListUiState.Loading -> LoadingScreen(Modifier.padding(innerPadding))
            is DocumentListUiState.Error -> ErrorScreen(s.message) { viewModel.reload() }
            is DocumentListUiState.PermissionDenied -> PermissionDeniedScreen(s.uri, openLauncher)
            is DocumentListUiState.Viewing -> DocumentViewerScreen(s.uri)
            is DocumentListUiState.Content -> DocumentListScreen(s, viewModel, openLauncher)
        }
    }
}

@Composable
fun DocumentListScreen(
    state: DocumentListUiState.Content,
    viewModel: DocumentListViewModel,
    openLauncher: ActivityResultLauncher<Array<String>>,
) {
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize()) {
        TextField(
            value = state.query,
            onValueChange = { viewModel.onQueryChanged(it) },
            label = { Text(text = "Search documents") },
            leadingIcon = { androidx.compose.material3.Icon(imageVector = Icons.Default.Search, contentDescription = null) },
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(onClick = { viewModel.onSortToggled() }) {
                Text(text = if (state.sortByDate) "Sort by name" else "Sort by date")
            }
            Spacer(Modifier.width(8.dp))
            Button(onClick = { openLauncher.launch(arrayOf("*/*")) }) {
                Text(text = "Open document")
            }
        }
        if (state.recents.isEmpty()) {
            EmptyScreen()
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(8.dp)
            ) {
                items(state.recents, key = { it.uri }) { doc ->
                    DocumentRow(doc, viewModel, scope)
                }
            }
        }
    }
}

@Composable
private fun DocumentRow(doc: RecentDocument, viewModel: DocumentListViewModel, scope: androidx.compose.runtime.CoroutineScope) {
    val context = LocalContext.current
    val uri: Uri = when (doc.uri) {
        is android.net.Uri -> doc.uri
        else -> Uri.parse(doc.uri)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { viewModel.openDocument(uri) }
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.material3.Icon(
            imageVector = Icons.Default.Description,
            contentDescription = null,
            modifier = Modifier.size(24.dp)
        )
        Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
            Text(text = doc.displayName, style = MaterialTheme.typography.titleMedium, maxLines = 1)
            Text(
                text = "${doc.mimeType ?: "document"}  •  ${formatSize(doc.size)}  •  ${formatDate(doc.addedAt)}",
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1
            )
        }
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = doc.mimeType ?: "*/*"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        IconButton(onClick = { context.startActivity(Intent.createChooser(shareIntent, "Share")) }) {
            androidx.compose.material3.Icon(imageVector = Icons.Default.Share, contentDescription = "Share")
        }
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, doc.mimeType ?: "*/*")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        IconButton(onClick = { context.startActivity(Intent.createChooser(viewIntent, "Open with")) }) {
            androidx.compose.material3.Icon(imageVector = Icons.Default.OpenInNew, contentDescription = "Open with")
        }
        IconButton(onClick = { viewModel.deleteRecent(doc.uri) }) {
            androidx.compose.material3.Icon(imageVector = Icons.Default.Delete, contentDescription = "Remove")
        }
    }
}

private fun formatSize(size: Long?): String {
    if (size == null) return "unknown size"
    return when {
        size < 1024 -> "$size B"
        size < 1048576 -> "${size / 1024} KB"
        else -> "${size / 1048576} MB"
    }
}

private fun formatDate(millis: Long): String {
    return java.text.DateFormat.getDateTimeInstance().format(java.util.Date(millis))
}
