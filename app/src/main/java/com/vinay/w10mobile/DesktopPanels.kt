package com.vinay.w10mobile

import android.content.Intent
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.documentfile.provider.DocumentFile

@Composable
internal fun W10Notepad() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("w10_notes", 0) }
    var note by remember { mutableStateOf(prefs.getString("note", "") ?: "") }
    Column(Modifier.fillMaxSize().padding(10.dp)) {
        Row {
            Text("Saved locally on this device", Modifier.weight(1f), color = Color.DarkGray)
            TextButton(onClick = { prefs.edit().putString("note", note).apply() }) { Text("Save") }
        }
        OutlinedTextField(note, { note = it }, Modifier.fillMaxSize(), placeholder = { Text("Start typing...") })
    }
}

@Composable
internal fun W10Calculator() {
    var expression by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("0") }
    val keys = listOf("7","8","9","÷","4","5","6","×","1","2","3","−","C","0",".","+","=")
    Column(Modifier.fillMaxSize().padding(10.dp)) {
        Text(expression, fontSize = 22.sp, color = Color.DarkGray)
        Text(answer, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        keys.chunked(4).forEach { row ->
            Row(Modifier.fillMaxWidth()) {
                row.forEach { key ->
                    Button(onClick = {
                        when (key) {
                            "C" -> { expression = ""; answer = "0" }
                            "=" -> { answer = w10Evaluate(expression); expression = answer }
                            else -> expression += key
                        }
                    }, modifier = Modifier.weight(1f).padding(2.dp)) { Text(key) }
                }
                repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

private fun w10Evaluate(raw: String): String = try {
    val parts = Regex("(?<=[+*/-])|(?=[+*/-])")
        .split(raw.replace("×", "*").replace("÷", "/").replace("−", "-"))
        .filter { it.isNotBlank() }
    var value = parts[0].toDouble()
    var index = 1
    while (index + 1 < parts.size) {
        val next = parts[index + 1].toDouble()
        value = when (parts[index]) {
            "+" -> value + next
            "-" -> value - next
            "*" -> value * next
            "/" -> value / next
            else -> value
        }
        index += 2
    }
    if (!value.isFinite()) "Error"
    else if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
} catch (_: Exception) { "Error" }

@Composable
internal fun W10Browser() {
    var address by remember { mutableStateOf("https://www.google.com") }
    var page by remember { mutableStateOf("https://www.google.com") }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth()) {
            OutlinedTextField(address, { address = it }, Modifier.weight(1f), singleLine = true,
                placeholder = { Text("Search or enter URL") })
            IconButton(onClick = {
                page = if (address.startsWith("http")) address
                else "https://www.google.com/search?q=" + Uri.encode(address)
            }) { Icon(Icons.Default.ArrowForward, "Go") }
        }
        AndroidView(factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                webViewClient = WebViewClient()
                loadUrl(page)
            }
        }, update = { it.loadUrl(page) }, modifier = Modifier.fillMaxSize())
    }
}

@Composable
internal fun W10Files() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("w10_files", 0) }
    var rootUri by remember { mutableStateOf(prefs.getString("tree_uri", null)?.let(Uri::parse)) }
    var currentUri by remember { mutableStateOf(rootUri) }
    var refresh by remember { mutableIntStateOf(0) }
    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            } catch (_: Exception) { }
            rootUri = uri
            currentUri = uri
            prefs.edit().putString("tree_uri", uri.toString()).apply()
        }
    }
    val currentFolder = remember(currentUri, refresh) {
        currentUri?.let { DocumentFile.fromTreeUri(context, it) }
    }
    val entries = remember(currentUri, refresh) {
        currentFolder?.listFiles()?.sortedWith(compareBy<DocumentFile> { !it.isDirectory }.thenBy { it.name?.lowercase() ?: "" })
            ?: emptyList()
    }

    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.FolderOpen, null, tint = Color(0xFF2878B9))
            Text(" File Manager", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            TextButton(onClick = { folderPicker.launch(null) }) { Text(if (rootUri == null) "Choose folder" else "Change") }
        }
        if (rootUri == null) {
            Text("Choose a folder to browse its files. Android will ask you to grant access.")
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        val parent = currentFolder?.parentFile
                        if (parent != null && parent.uri != currentUri) currentUri = parent.uri
                        else currentUri = rootUri
                    },
                    enabled = currentUri != rootUri
                ) { Icon(Icons.Default.ArrowBack, "Back") }
                Text(currentFolder?.name ?: "Selected folder", maxLines = 1, modifier = Modifier.weight(1f))
                IconButton(onClick = { refresh++ }) { Text("↻") }
            }
            HorizontalDivider()
            if (entries.isEmpty()) {
                Text("This folder is empty or cannot be read.", modifier = Modifier.padding(12.dp), color = Color.Gray)
            } else {
                LazyColumn {
                    items(entries, key = { it.uri.toString() }) { file ->
                        Row(
                            Modifier.fillMaxWidth().clickable {
                                if (file.isDirectory) {
                                    currentUri = file.uri
                                } else {
                                    val view = Intent(Intent.ACTION_VIEW).apply {
                                        setDataAndType(file.uri, context.contentResolver.getType(file.uri) ?: "*/*")
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    try { context.startActivity(view) }
                                    catch (_: Exception) {
                                        android.widget.Toast.makeText(context, "No app found to open this file", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }.padding(horizontal = 8.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (file.isDirectory) Icons.Default.Folder else Icons.Default.InsertDriveFile,
                                null, tint = if (file.isDirectory) Color(0xFF2878B9) else Color.Gray
                            )
                            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                Text(file.name ?: "Unnamed", maxLines = 1)
                                Text(
                                    if (file.isDirectory) "Folder" else file.type ?: "File",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            }
                        }
                        HorizontalDivider()
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text("Access is limited to folders you select. Files open in compatible Android apps.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
    }
}
