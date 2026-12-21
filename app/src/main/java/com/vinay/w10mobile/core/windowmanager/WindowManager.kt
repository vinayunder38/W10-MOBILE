package com.vinay.w10mobile.core.windowmanager

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun WindowManager(
    state: WindowState,
    onMinimize: () -> Unit,
    onToggleMaximize: () -> Unit,
    onClose: () -> Unit,
    onMove: (Float, Float) -> Unit,
    onSnap: (Int) -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val alignment = when (state.snapSide) {
        -1 -> Alignment.CenterStart
        1 -> Alignment.CenterEnd
        else -> Alignment.Center
    }
    Box(Modifier.fillMaxSize()) {
        Surface(
            Modifier.align(alignment)
                .offset { IntOffset(state.offsetX.roundToInt(), state.offsetY.roundToInt()) }
                .fillMaxWidth(
                    when {
                        state.maximized -> 1f
                        state.snapSide != 0 -> 0.5f
                        else -> 0.94f
                    }
                )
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
                    Text(
                        state.title,
                        Modifier.weight(1f).padding(start = 14.dp)
                            .pointerInput(state.appId, state.maximized) {
                                detectDragGestures { change, drag ->
                                    change.consume()
                                    if (!state.maximized) onMove(drag.x, drag.y)
                                }
                            },
                        fontWeight = FontWeight.SemiBold
                    )
                    TextButton(onClick = { onSnap(-1) }) { Text("◧") }
                    TextButton(onClick = { onSnap(1) }) { Text("◨") }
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
