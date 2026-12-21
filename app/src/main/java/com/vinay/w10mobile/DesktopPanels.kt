package com.vinay.w10mobile

import android.content.Intent
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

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
    var selected by remember { mutableStateOf("Choose a file from device storage.") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            selected = uri.lastPathSegment ?: uri.toString()
            try { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            catch (_: Exception) { }
        }
    }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(Icons.Default.FolderOpen, null, tint = Color(0xFF2878B9))
        Text("Device files", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(selected, color = Color.DarkGray)
        Button(onClick = { picker.launch(arrayOf("*/*")) }) { Text("Browse device storage") }
        Text("Android's secure file picker controls access.", color = Color.Gray, fontSize = 12.sp)
    }
}
