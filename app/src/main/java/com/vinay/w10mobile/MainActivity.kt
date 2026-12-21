package com.vinay.w10mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Blue = Color(0xFF0878D1)
private data class DesktopApp(val name: String, val icon: ImageVector)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { W10Desktop() }
    }
}

@Composable
private fun W10Desktop() {
    var startOpen by remember { mutableStateOf(false) }
    var activeWindow by remember { mutableStateOf<String?>(null) }
    var search by remember { mutableStateOf("") }
    val apps = listOf(
        DesktopApp("This PC", Icons.Default.Computer),
        DesktopApp("Browser", Icons.Default.Language),
        DesktopApp("Notepad", Icons.Default.Description),
        DesktopApp("Calculator", Icons.Default.Calculate),
        DesktopApp("Settings", Icons.Default.Settings)
    )
    Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF0876B9), Color(0xFF142B59), Color(0xFF08152E))))) {
        Column(Modifier.fillMaxSize().padding(bottom = 54.dp)) {
            Text("W10 Mobile", color = Color.White, fontSize = 13.sp, modifier = Modifier.padding(14.dp))
            LazyVerticalGrid(columns = GridCells.Fixed(3), modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(8.dp)) {
                items(apps) { app ->
                    Column(
                        Modifier.padding(8.dp).clickable { activeWindow = app.name }.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(app.icon, app.name, tint = Color.White, modifier = Modifier.size(34.dp))
                        Text(app.name, color = Color.White, fontSize = 12.sp)
                    }
                }
            }
        }
        if (activeWindow != null) {
            Surface(
                modifier = Modifier.align(Alignment.Center).fillMaxWidth(0.92f).fillMaxHeight(0.62f),
                shape = RoundedCornerShape(12.dp), color = Color(0xFFF4F6FA), shadowElevation = 16.dp
            ) {
                Column {
                    Row(Modifier.fillMaxWidth().background(Color(0xFFE4EAF2)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(activeWindow ?: "", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        IconButton(onClick = { activeWindow = null }) { Icon(Icons.Default.Close, "Close") }
                    }
                    when (activeWindow) {
                        "Settings" -> SettingsPanel()
                        "Notepad" -> var note by remember { mutableStateOf("") }; TextField(note, { note = it }, Modifier.fillMaxSize(), placeholder = { Text("Start typing...") })
                        "Calculator" -> Text("Calculator is coming in the next milestone.", Modifier.padding(16.dp))
                        "Browser" -> Text("Browser engine will be added in a later milestone.", Modifier.padding(16.dp))
                        else -> Text("File manager is planned for the next milestone.", Modifier.padding(16.dp))
                    }
                }
            }
        }
        if (startOpen) {
            Surface(Modifier.align(Alignment.BottomStart).padding(bottom = 54.dp).fillMaxWidth(0.88f).heightIn(max = 430.dp), color = Color(0xFF172B45), shape = RoundedCornerShape(topEnd = 14.dp), shadowElevation = 18.dp) {
                Column(Modifier.padding(16.dp)) {
                    Text("Start", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(search, { search = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Search apps") }, singleLine = true)
                    Spacer(Modifier.height(8.dp))
                    apps.filter { it.name.contains(search, true) }.forEach { app ->
                        Row(Modifier.fillMaxWidth().clickable { activeWindow = app.name; startOpen = false }.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(app.icon, null, tint = Color.White)
                            Text(app.name, color = Color.White, modifier = Modifier.padding(start = 12.dp))
                        }
                    }
                }
            }
        }
        Row(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(54.dp).background(Color(0xE8172438)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { startOpen = !startOpen }) { Icon(Icons.Default.Window, "Start", tint = Color.White) }
            IconButton(onClick = { activeWindow = "Browser" }) { Icon(Icons.Default.Language, "Browser", tint = Color.White) }
            IconButton(onClick = { activeWindow = "Settings" }) { Icon(Icons.Default.Settings, "Settings", tint = Color.White) }
            Spacer(Modifier.weight(1f))
            Text(SimpleDateFormat("HH:mm  dd/MM", Locale.getDefault()).format(Date()), color = Color.White, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 12.dp))
        }
    }
}

@Composable
private fun SettingsPanel() {
    var dark by remember { mutableStateOf(true) }
    var about by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("System Settings", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Dark desktop mode", modifier = Modifier.weight(1f))
            Switch(checked = dark, onCheckedChange = { dark = it })
        }
        HorizontalDivider()
        TextButton(onClick = { about = !about }) { Text("About W10 Mobile") }
        if (about) Text("W10 Mobile 0.1.0\nAndroid desktop experience. Built for low-memory devices.")
    }
}
