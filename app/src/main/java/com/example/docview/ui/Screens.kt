package com.example.docview.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        Text(text = "Loading...", modifier = Modifier.padding(top = 16.dp), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun ErrorScreen(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Error", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Text(text = message, style = MaterialTheme.typography.bodyMedium, textAlign = androidx.compose.ui.text.TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRetry) { Text(text = "Try again") }
    }
}

@Composable
fun PermissionDeniedScreen(uri: android.net.Uri, openLauncher: androidx.activity.result.ActivityResultLauncher<Array<String>>) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Permission revoked", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Access to this document was revoked. Pick it again to open it.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = androidx.compose.ui.text.TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = { openLauncher.launch(arrayOf("*/*")) }) { Text(text = "Pick again") }
    }
}

@Composable
fun EmptyScreen() {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        androidx.compose.material3.Icon(imageVector = Icons.Default.Description, contentDescription = null, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(16.dp))
        Text(text = "No recent documents", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Text(text = "Use Open document to pick a file from your storage providers.", style = MaterialTheme.typography.bodyMedium, textAlign = androidx.compose.ui.text.TextAlign.Center)
    }
}

@Composable
fun UnsupportedScreen(info: DocumentType.Info) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Format is not supported natively", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Text(text = "${info.displayName}\nUse “Open with” to view it in another app.", style = MaterialTheme.typography.bodyMedium, textAlign = androidx.compose.ui.text.TextAlign.Center)
    }
}
