package com.vinay.w10mobile

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoView
import java.io.File

private object W10GeckoRuntimeHolder {
    @Volatile private var instance: GeckoRuntime? = null
    fun get(context: Context): GeckoRuntime = instance ?: synchronized(this) {
        instance ?: GeckoRuntime.create(context.applicationContext).also { instance = it }
    }
}

@Composable
internal fun W10GeckoBrowser(onBack: () -> Unit) {
    val context = LocalContext.current
    val runtime = remember { W10GeckoRuntimeHolder.get(context) }
    val session = remember { GeckoSession() }
    var address by remember { mutableStateOf("https://www.google.com") }
    var installedCount by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf("GeckoView engine ready") }
    var showAddons by remember { mutableStateOf(false) }

    val addonPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            try {
                val addonFile = File(context.cacheDir, "w10-addon-${System.currentTimeMillis()}.xpi")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    addonFile.outputStream().use { output -> input.copyTo(output) }
                } ?: throw IllegalStateException("Could not read selected add-on")
                runtime.webExtensionController.install(Uri.fromFile(addonFile).toString())
                    .accept(
                        { extension ->
                            message = "Installed: ${extension.metaData.name}"
                            runtime.webExtensionController.list().accept({ installed ->
                                installedCount = installed.size
                            }, { message = "Installed, but list refresh failed" })
                        },
                        { error -> message = "Add-on install failed: ${error.message ?: "unsupported or unsigned add-on"}" }
                    )
            } catch (error: Exception) {
                message = "Could not open add-on: ${error.message ?: "unknown error"}"
            }
        }
    }

    DisposableEffect(session, runtime) {
        session.settings.allowJavascript = true
        session.settings.useTrackingProtection = true
        session.open(runtime)
        runtime.webExtensionController.list().accept(
            { installed -> installedCount = installed.size },
            { message = "Could not read add-on list" }
        )
        onDispose {
            try { session.close() } catch (_: Exception) { }
        }
    }

    Column(Modifier.fillMaxSize().padding(6.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = onBack) { Text("← WebView browser") }
            TextButton(onClick = { showAddons = true }) { Text("Add-ons ($installedCount)") }
        }
        Row(Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                placeholder = { Text("Search or enter URL") }
            )
            TextButton(onClick = {
                val input = address.trim()
                if (input.isNotEmpty()) {
                    val target = when {
                        input.startsWith("https://", true) || input.startsWith("http://", true) -> input
                        input.contains(".") && !input.contains(" ") -> "https://$input"
                        else -> "https://www.google.com/search?q=" + Uri.encode(input)
                    }
                    address = target
                    session.loadUri(target)
                }
            }) { Text("Go") }
        }
        Row(Modifier.fillMaxWidth()) {
            TextButton(onClick = { session.goBack() }) { Text("Back") }
            TextButton(onClick = { session.goForward() }) { Text("Forward") }
            TextButton(onClick = { session.reload() }) { Text("Reload") }
            TextButton(onClick = { address = "https://www.google.com"; session.loadUri(address) }) { Text("Home") }
        }
        Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
        AndroidView(
            factory = { viewContext ->
                GeckoView(viewContext).apply {
                    setSession(session)
                    session.loadUri(address)
                }
            },
            modifier = Modifier.weight(1f).fillMaxWidth()
        )
    }

    if (showAddons) {
        AlertDialog(
            onDismissRequest = { showAddons = false },
            title = { Text("WebExtensions manager") },
            text = {
                Column {
                    Text("Installed add-ons: $installedCount")
                    Spacer(Modifier.height(8.dp))
                    Text("Install a Mozilla-signed Firefox-compatible .xpi add-on. Chrome-only extensions and unsupported WebExtension APIs may not work.")
                    Spacer(Modifier.height(8.dp))
                    Text("GeckoView uses Firefox's extension engine and built-in tracking protection. Add-on installation may increase storage and memory use.", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showAddons = false
                    addonPicker.launch(arrayOf("application/x-xpinstall", "application/zip", "application/octet-stream"))
                }) { Text("Choose .xpi add-on") }
            },
            dismissButton = { TextButton(onClick = { showAddons = false }) { Text("Close") } }
        )
    }
}
