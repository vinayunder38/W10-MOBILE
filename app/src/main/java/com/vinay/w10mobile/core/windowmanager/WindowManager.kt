package com.vinay.w10mobile.core.windowmanager

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Minimize
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun WindowManager(
    state: WindowState,
    onMinimize: () -> Unit,
    onToggleMaximize: () -> Unit,
    onClose: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        Surface(
            Modifier.align(Alignment.Center)
                .fillMaxWidth(if (state.maximized) 1f else 0.94f)
                .fillMaxHeight(if (state.maximized) 1f else 0.78f),
            shape = if (state.maximized) RoundedCornerShape(0.dp) else RoundedCornerShape(12.dp),
            color = Color(0xFFF4F6FA),
            shadowElevation = if (state.maximized) 0.dp else 18.dp
        ) {
            Column {
                Row(
                    Modifier.fillMaxWidth().background(Color(0xFFE4EAF2)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(state.title, Modifier.weight(1f).padding(start = 14.dp), fontWeight = FontWeight.SemiBold)
                    IconButton(onClick = onMinimize) { Icon(Icons.Default.Minimize, "Minimize") }
                    IconButton(onClick = onToggleMaximize) {
                        Text(if (state.maximized) "❐" else "□", color = Color(0xFF24364B))
                    }
                    IconButton(onClick = onClose) { Icon(Icons.Default.Close, "Close") }
                }
                content()
            }
        }
    }
}
