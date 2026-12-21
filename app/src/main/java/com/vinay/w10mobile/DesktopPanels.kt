package com.vinay.w10mobile

import android.content.Intent
import android.app.DownloadManager
import android.os.Environment
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient
import android.webkit.URLUtil
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import java.io.ByteArrayInputStream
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
    val keys = listOf("7","8","9","÷","4","5","6","×","1","2","3","−","C","0",".","+","⌫","=")
    Column(Modifier.fillMaxSize().padding(10.dp)) {
        Text(expression, fontSize = 22.sp, color = Color.DarkGray)
        Text(answer, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        keys.chunked(4).forEach { row ->
            Row(Modifier.fillMaxWidth()) {
                row.forEach { key ->
                    Button(onClick = {
                        when (key) {
                            "C" -> { expression = ""; answer = "0" }
                            "⌫" -> { expression = expression.dropLast(1) }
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
    val value = W10ExpressionParser(raw).parse()
    if (!value.isFinite()) "Error"
    else if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
} catch (_: Exception) { "Error" }

private class W10ExpressionParser(private val source: String) {
    private var position = 0
    fun parse(): Double {
        val result = expression()
        skipSpaces()
        require(position == source.length)
        return result
    }
    private fun expression(): Double {
        var value = term()
        while (true) {
            skipSpaces()
            value = when { consume('+') -> value + term(); consume('-') -> value - term(); else -> return value }
        }
    }
    private fun term(): Double {
        var value = factor()
        while (true) {
            skipSpaces()
            value = when { consume('*') || consume('×') -> value * factor(); consume('/') || consume('÷') -> value / factor(); else -> return value }
        }
    }
    private fun factor(): Double {
        skipSpaces()
        if (consume('+')) return factor()
        if (consume('-') || consume('−')) return -factor()
        val start = position
        var decimalSeen = false
        while (position < source.length) {
            val ch = source[position]
            if (ch.isDigit()) position++
            else if (ch == '.' && !decimalSeen) { decimalSeen = true; position++ }
            else break
        }
        require(position > start)
        return source.substring(start, position).toDouble()
    }
    private fun consume(expected: Char): Boolean {
        if (position < source.length && source[position] == expected) { position++; return true }
        return false
    }
    private fun skipSpaces() { while (position < source.length && source[position].isWhitespace()) position++ }
}

private data class W10BrowserTab(val url: String, val title: String)

@Composable
internal fun W10Browser() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("w10_browser", 0) }
    var useGeckoEngine by remember { mutableStateOf(false) }
    var showChromiumInstall by remember { mutableStateOf(false) }
    if (useGeckoEngine) {
        W10GeckoBrowser(onBack = { useGeckoEngine = false })
        return
    }
    val tabs = remember { mutableStateListOf(W10BrowserTab("https://www.google.com", "New tab")) }
    var selectedIndex by remember { mutableIntStateOf(0) }
    var address by remember { mutableStateOf(tabs[0].url) }
    var webView by remember { mutableStateOf<WebView?>(null) }
    val bookmarks = remember {
        mutableStateListOf<String>().apply {
            addAll(prefs.getStringSet("bookmarks", emptySet())?.toList()?.sorted() ?: emptyList())
        }
    }
    var extensionsEnabled by remember { mutableStateOf(prefs.getBoolean("extensions_enabled", true)) }
    var showExtensions by remember { mutableStateOf(false) }
    var customScript by remember { mutableStateOf(prefs.getString("custom_script", "") ?: "") }
    val activeTab = tabs.getOrNull(selectedIndex) ?: tabs.first()
    val activeUrl = activeTab.url

    fun navigate(raw: String) {
        val input = raw.trim()
        if (input.isEmpty()) return
        val target = when {
            input.startsWith("https://", true) || input.startsWith("http://", true) -> input
            input.contains(".") && !input.contains(" ") -> "https://$input"
            else -> "https://www.google.com/search?q=" + Uri.encode(input)
        }
        address = target
        tabs[selectedIndex] = tabs[selectedIndex].copy(url = target)
    }

    LaunchedEffect(activeUrl) {
        address = activeUrl
        webView?.let { view ->
            if (view.url != activeUrl) view.loadUrl(activeUrl)
        }
    }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = {
                if (tabs.size < 5) {
                    tabs.add(W10BrowserTab("https://www.google.com", "New tab"))
                    selectedIndex = tabs.lastIndex
                }
            }, enabled = tabs.size < 5) { Text("+ Tab") }
            Text(" ${tabs.size}/5 ", style = MaterialTheme.typography.labelSmall)
            TextButton(onClick = { showExtensions = true }) { Text("Extensions") }
            TextButton(onClick = {
                val chromiumIntent = context.packageManager.getLaunchIntentForPackage("io.github.jqssun.helium")
                if (chromiumIntent != null) {
                    try { context.startActivity(chromiumIntent) }
                    catch (_: Exception) { showChromiumInstall = true }
                } else {
                    showChromiumInstall = true
                }
            }) { Text("Chrome extensions") }
            TextButton(onClick = { useGeckoEngine = true }) { Text("Firefox add-ons") }
            TextButton(onClick = {
                if (bookmarks.contains(activeUrl)) bookmarks.remove(activeUrl) else bookmarks.add(activeUrl)
                prefs.edit().putStringSet("bookmarks", bookmarks.toSet()).apply()
            }) { Text(if (bookmarks.contains(activeUrl)) "★" else "☆") }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = address, onValueChange = { address = it },
                modifier = Modifier.weight(1f), singleLine = true,
                placeholder = { Text("Search or enter URL") }
            )
            IconButton(onClick = { navigate(address) }) {
                Icon(Icons.Default.ArrowForward, "Go")
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { webView?.takeIf { it.canGoBack() }?.goBack() }) { Text("←") }
            TextButton(onClick = { webView?.takeIf { it.canGoForward() }?.goForward() }) { Text("→") }
            TextButton(onClick = { webView?.reload() }) { Text("↻") }
            TextButton(onClick = { navigate("https://www.google.com") }) { Text("Home") }
        }
        if (bookmarks.isNotEmpty()) {
            androidx.compose.foundation.lazy.LazyRow(
                contentPadding = PaddingValues(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(bookmarks) { saved ->
                    AssistChip(
                        onClick = { navigate(saved) },
                        label = { Text(Uri.parse(saved).host ?: saved, maxLines = 1) },
                        trailingIcon = {
                            TextButton(onClick = {
                                bookmarks.remove(saved)
                                prefs.edit().putStringSet("bookmarks", bookmarks.toSet()).apply()
                            }) { Text("×") }
                        }
                    )
                }
            }
        }
        if (tabs.size > 1) {
            androidx.compose.foundation.lazy.LazyRow(
                contentPadding = PaddingValues(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(tabs.size) { index ->
                    FilterChip(
                        selected = selectedIndex == index,
                        onClick = { selectedIndex = index },
                        label = { Text(tabs[index].title.take(14), maxLines = 1) },
                        trailingIcon = {
                            TextButton(onClick = {
                                if (tabs.size > 1) {
                                    tabs.removeAt(index)
                                    if (selectedIndex >= tabs.size) selectedIndex = tabs.lastIndex
                                    else if (index < selectedIndex) selectedIndex--
                                }
                            }) { Text("×") }
                        }
                    )
                }
            }
        }
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.loadsImagesAutomatically = true
                    webChromeClient = WebChromeClient()
                    webViewClient = object : WebViewClient() {
                        private val blockedHosts = setOf("doubleclick.net", "googlesyndication.com", "googleadservices.com", "adservice.google.com", "adnxs.com", "connect.facebook.net")
                        override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
                            val host = request?.url?.host?.lowercase() ?: return super.shouldInterceptRequest(view, request)
                            if (extensionsEnabled && blockedHosts.any { host == it || host.endsWith(".$it") }) {
                                return WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))
                            }
                            return super.shouldInterceptRequest(view, request)
                        }
                        override fun onPageFinished(view: WebView, url: String) {
                            super.onPageFinished(view, url)
                            if (extensionsEnabled && customScript.isNotBlank()) {
                                view.evaluateJavascript("(function(){try{" + customScript + "}catch(e){}})();", null)
                            }
                            address = url
                            if (selectedIndex in tabs.indices) {
                                tabs[selectedIndex] = tabs[selectedIndex].copy(
                                    url = url,
                                    title = view.title?.takeIf { it.isNotBlank() } ?: url
                                )
                            }
                        }
                    }
                    setDownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
                        try {
                            val request = DownloadManager.Request(Uri.parse(url))
                                .setMimeType(mimeType)
                                .addRequestHeader("User-Agent", userAgent)
                                .setTitle(URLUtil.guessFileName(url, contentDisposition, mimeType))
                                .setDescription("Downloading file")
                                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                                .setDestinationInExternalPublicDir(
                                    Environment.DIRECTORY_DOWNLOADS,
                                    URLUtil.guessFileName(url, contentDisposition, mimeType)
                                )
                            (ctx.getSystemService(android.content.Context.DOWNLOAD_SERVICE) as DownloadManager)
                                .enqueue(request)
                            android.widget.Toast.makeText(ctx, "Download started", android.widget.Toast.LENGTH_SHORT).show()
                        } catch (_: Exception) {
                            android.widget.Toast.makeText(ctx, "Download could not start", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    }
                    webView = this
                    loadUrl(activeUrl)
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    }
    if (showChromiumInstall) {
        AlertDialog(
            onDismissRequest = { showChromiumInstall = false },
            title = { Text("Chrome extensions browser") },
            text = {
                Text("W10 Mobile's built-in WebView cannot run Chrome extensions. Install Titanium Browser (Chromium-based) to use Chrome Web Store extensions. It opens as a separate Android app; it is not embedded inside the W10 desktop window.")
            },
            confirmButton = {
                TextButton(onClick = {
                    showChromiumInstall = false
                    val market = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=io.github.jqssun.helium"))
                    val web = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=io.github.jqssun.helium"))
                    try { context.startActivity(market) } catch (_: Exception) { context.startActivity(web) }
                }) { Text("Get Titanium Browser") }
            },
            dismissButton = {
                TextButton(onClick = { showChromiumInstall = false }) { Text("Not now") }
            }
        )
    }

    if (showExtensions) {
        AlertDialog(
            onDismissRequest = { showExtensions = false },
            title = { Text("Browser extensions") },
            text = {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Enable extensions & tracker blocking", modifier = Modifier.weight(1f))
                        Switch(checked = extensionsEnabled, onCheckedChange = {
                            extensionsEnabled = it
                            prefs.edit().putBoolean("extensions_enabled", it).apply()
                        })
                    }
                    Text("Custom userscript (JavaScript)", style = MaterialTheme.typography.titleSmall)
                    OutlinedTextField(
                        value = customScript,
                        onValueChange = { customScript = it },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 110.dp),
                        placeholder = { Text("document.body.style.fontFamily = 'Arial';") }
                    )
                    Text("Runs after pages load. Only add code you trust.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    prefs.edit().putString("custom_script", customScript).apply()
                    showExtensions = false
                    webView?.reload()
                }) { Text("Save & reload") }
            },
            dismissButton = { TextButton(onClick = { showExtensions = false }) { Text("Cancel") } }
        )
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
