package com.vinay.w10mobile.core.desktop

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Intent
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
    val windows = remember { mutableStateListOf<WindowState>() }
    val apps = desktopApps
    val wallpaper = Brush.linearGradient(
        listOf(Color(0xFF06152F), Color(0xFF075B9A), Color(0xFF087EC1), Color(0xFF06152F))
    )
    val desktopText = Color.White

    fun focusWindow(window: WindowState) {
        val index = windows.indexOfFirst { it.windowId == window.windowId }
        if (index >= 0) windows.add(windows.removeAt(index).copy(minimized = false))
    }

    fun updateWindow(window: WindowState, transform: (WindowState) -> WindowState) {
        val index = windows.indexOfFirst { it.windowId == window.windowId }
        if (index >= 0) windows[index] = transform(windows[index])
    }

    fun openApp(app: String) {
        val existing = windows.firstOrNull { it.appId == app }
        if (existing != null) {
            focusWindow(existing)
        } else if (windows.size < 3) {
            windows.add(WindowState(app))
        } else {
            android.widget.Toast.makeText(context, "Close an open window first (3-window limit)", android.widget.Toast.LENGTH_SHORT).show()
            focusWindow(windows.last())
        }
        start = false
    }

    Box(Modifier.fillMaxSize().background(wallpaper)) {
        // Desktop shortcuts occupy the left side like a Windows desktop.
        Column(Modifier.fillMaxSize().padding(start = 6.dp, top = 8.dp, bottom = 58.dp)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("W10", color = desktopText, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                TextButton(onClick = {
                    val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
                        putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, ComponentName(context, com.vinay.w10mobile.wallpaper.W10LiveWallpaperService::class.java))
                    }
                    try { context.startActivity(intent) } catch (_: Exception) {
                        android.widget.Toast.makeText(context, "Wallpaper settings unavailable", android.widget.Toast.LENGTH_SHORT).show()
                    }
                }) { Text("Personalize", color = desktopText) }
            }
            DesktopIcons(apps, onOpen = ::openApp)
        }

        windows.toList().forEach { window ->
            if (!window.minimized) {
                WindowManager(
                    state = window,
                    onMinimize = { updateWindow(window) { it.copy(minimized = true) } },
                    onToggleMaximize = {
                        updateWindow(window) { it.copy(maximized = !it.maximized, snapSide = 0, offsetX = 0f, offsetY = 0f) }
                    },
                    onClose = { windows.removeAll { it.windowId == window.windowId } },
                    onMove = { dx, dy ->
                        updateWindow(window) {
                            it.copy(offsetX = (it.offsetX + dx).coerceIn(-420f, 420f),
                                offsetY = (it.offsetY + dy).coerceIn(-520f, 520f), snapSide = 0)
                        }
                    },
                    onResize = { dx, dy, width, height ->
                        if (width > 0f && height > 0f) updateWindow(window) {
                            it.copy(widthFraction = (it.widthFraction + dx / width).coerceIn(0.55f, 0.98f),
                                heightFraction = (it.heightFraction + dy / height).coerceIn(0.45f, 0.94f))
                        }
                    },
                    onSnap = { side -> updateWindow(window) {
                        it.copy(snapSide = side, maximized = false, offsetX = 0f, offsetY = 0f)
                    } },
                    onFocus = { focusWindow(window) }
                ) {
                    when (window.appId) {
                        "Settings" -> SettingsScreen(darkMode = darkMode, onDarkModeChange = {
                            darkMode = it
                            prefs.edit().putBoolean("dark", it).apply()
                        })
                        "Notepad" -> W10Notepad()
                        "Calculator" -> W10Calculator()
                        "Browser" -> W10Browser()
                        else -> W10Files()
                    }
                }
            }
        }

        if (start) {
            Box(Modifier.align(Alignment.BottomStart).padding(bottom = 54.dp)
                .fillMaxWidth(0.88f).heightIn(max = 440.dp)) {
                StartMenu(apps, onLaunch = ::openApp)
            }
        }

        Taskbar(
            onStart = { start = !start },
            onBrowser = { openApp("Browser") },
            onFiles = { openApp("Files") },
            windows = windows.toList(),
            onWindowClick = ::focusWindow
        )
    }
}
