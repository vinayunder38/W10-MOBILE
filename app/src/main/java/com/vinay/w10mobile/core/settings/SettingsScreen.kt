package com.vinay.w10mobile.core.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingsScreen(
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit
) {
    var aboutVisible = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("System Settings", fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Dark desktop mode", fontWeight = FontWeight.Medium)
                Text("Use a darker Windows-style desktop", style = MaterialTheme.typography.bodySmall)
            }
            Switch(checked = darkMode, onCheckedChange = onDarkModeChange)
        }
        HorizontalDivider(Modifier.padding(vertical = 12.dp))
        TextButton(onClick = { aboutVisible.value = !aboutVisible.value }) {
            Text("About W10 Mobile")
        }
        if (aboutVisible.value) {
            Text("Version 0.3.0\nA lightweight Android desktop experience.")
        }
    }
}
