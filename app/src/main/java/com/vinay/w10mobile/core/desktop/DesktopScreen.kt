package com.vinay.w10mobile.core.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.vinay.w10mobile.*
import com.vinay.w10mobile.core.launcher.*
import com.vinay.w10mobile.core.settings.SettingsScreen
import com.vinay.w10mobile.core.windowmanager.*

@Composable
fun DesktopScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("w10_settings", 0) }
    var darkMode by remember { mutableStateOf(prefs.getBoolean("dark", true)) }
    var start by remember { mutableStateOf(false) }
    var active by remember { mutableStateOf<WindowState?>(null) }
    val apps = desktopApps
    val background = if (darkMode) {
        Brush.linearGradient(listOf(Color(0xFF0876B9), Color(0xFF142B59), Color(0xFF08152E)))
    } else {
        Brush.linearGradient(listOf(Color(0xFF62B5E8), Color(0xFFB5DDF5), Color(0xFFEEF7FC)))
    }
    val desktopText = if (darkMode) Color.White else Color(0xFF172B45)

    Box(Modifier.fillMaxSize().background(background)) {
        Column(Modifier.fillMaxSize().padding(bottom = 58.dp)) {
            Text("W10 Mobile", color = desktopText, modifier = Modifier.padding(14.dp))
            DesktopIcons(apps) { app -> active = WindowState(app) }
        }
        active?.let { window ->
            if (!window.minimized) {
                WindowManager(
                    state = window,
                    onMinimize = { active = window.copy(minimized = true) },
                    onToggleMaximize = { active = window.copy(maximized = !window.maximized) },
                    onClose = { active = null }
                ) {
                    when (window.appId) {
                        "Settings" -> SettingsScreen(
                            darkMode = darkMode,
                            onDarkModeChange = {
                                darkMode = it
                                prefs.edit().putBoolean("dark", it).apply()
                            }
                        )
                        "Notepad" -> W10Notepad()
                        "Calculator" -> W10Calculator()
                        "Browser" -> W10Browser()
                        else -> W10Files()
                    }
                }
            }
        }
        if (start) {
            Box(
                Modifier.align(Alignment.BottomStart).padding(bottom = 58.dp)
                    .fillMaxWidth(.88f).heightIn(max = 440.dp)
            ) {
                StartMenu(apps) { app ->
                    active = WindowState(app)
                    start = false
                }
            }
        }
        Column(Modifier.align(Alignment.BottomCenter)) {
            if (active?.minimized == true) {
                TextButton(onClick = { active = active?.copy(minimized = false) }) {
                    Text("Restore " + active?.title)
                }
            }
            Taskbar(
                onStart = { start = !start },
                onBrowser = { active = WindowState("Browser") },
                onFiles = { active = WindowState("Files") }
            )
        }
    }
}
