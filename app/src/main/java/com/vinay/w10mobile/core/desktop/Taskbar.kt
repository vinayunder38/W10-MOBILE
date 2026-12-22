package com.vinay.w10mobile.core.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vinay.w10mobile.core.windowmanager.WindowState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun Taskbar(
    onStart: () -> Unit,
    onBrowser: () -> Unit,
    onFiles: () -> Unit,
    windows: List<WindowState>,
    onWindowClick: (WindowState) -> Unit
) {
    var clock by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        while (true) {
            clock = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) + "\n" +
                SimpleDateFormat("EEE, dd MMM", Locale.getDefault()).format(Date())
            delay(15000)
        }
    }
    Row(
        Modifier.fillMaxWidth().height(54.dp).background(Color(0xF20B1728)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onStart, modifier = Modifier.width(48.dp)) {
            // Four-pane Windows-style Start mark.
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Box(Modifier.size(8.dp).background(Color.White))
                    Box(Modifier.size(8.dp).background(Color.White))
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Box(Modifier.size(8.dp).background(Color.White))
                    Box(Modifier.size(8.dp).background(Color.White))
                }
            }
        }
        IconButton(onClick = onBrowser) { Icon(Icons.Default.Language, "Browser", tint = Color.White) }
        IconButton(onClick = onFiles) { Icon(Icons.Default.Folder, "Files", tint = Color.White) }
        windows.take(2).forEach { window ->
            TextButton(onClick = { onWindowClick(window) },
                contentPadding = PaddingValues(horizontal = 5.dp, vertical = 2.dp)) {
                Text((if (window.minimized) "· " else "▣ ") + window.title,
                    color = Color.White, fontSize = 10.sp, maxLines = 1)
            }
        }
        Spacer(Modifier.weight(1f))
        Text(clock, color = Color.White, fontSize = 10.sp,
            lineHeight = 12.sp, modifier = Modifier.padding(horizontal = 8.dp))
    }
}
