package com.vinay.w10mobile.core.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
            clock = SimpleDateFormat("HH:mm\\nEEE, dd MMM", Locale.getDefault()).format(Date())
            delay(1000)
        }
    }
    Row(
        Modifier.fillMaxWidth().height(58.dp).background(Color(0xE8172438)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onStart) { Icon(Icons.Default.Menu, "Start", tint = Color.White) }
        IconButton(onClick = onBrowser) { Icon(Icons.Default.Language, "Browser", tint = Color.White) }
        IconButton(onClick = onFiles) { Icon(Icons.Default.Folder, "Files", tint = Color.White) }
        windows.forEach { window ->
            TextButton(
                onClick = { onWindowClick(window) },
                contentPadding = PaddingValues(horizontal = 7.dp, vertical = 4.dp)
            ) {
                Text(
                    (if (window.minimized) "· " else "▣ ") + window.title,
                    color = if (window.minimized) Color(0xFFB9C7D8) else Color.White,
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
        }
        Spacer(Modifier.weight(1f))
        Text(clock, color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 12.dp))
    }
}
