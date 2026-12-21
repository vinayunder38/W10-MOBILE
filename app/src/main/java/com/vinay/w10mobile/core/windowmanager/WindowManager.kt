package com.vinay.w10mobile.core.windowmanager

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
    onResize: (Float, Float, Float, Float) -> Unit,
    onFocus: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val alignment = when (state.snapSide) {
        -1 -> Alignment.CenterStart
        1 -> Alignment.CenterEnd
        else -> Alignment.Center
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val availableWidth = maxWidth.value
        val availableHeight = maxHeight.value
        Surface(
            Modifier.align(alignment)
                .offset { IntOffset(state.offsetX.roundToInt(), state.offsetY.roundToInt()) }
                .width(maxWidth * when {
                    state.maximized -> 1f
                    state.snapSide != 0 -> 0.5f
                    else -> state.widthFraction.coerceIn(0.55f, 0.98f)
                })
                .height(maxHeight * if (state.maximized) 1f else state.heightFraction.coerceIn(0.45f, 0.94f)),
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
                            .pointerInput(state.windowId) { detectTapGestures(onTap = { onFocus() }) }
                            .pointerInput(state.windowId, state.maximized) {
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
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    Column(Modifier.fillMaxSize()) { content() }
                    if (!state.maximized && state.snapSide == 0) {
                        Text(
                            "◢",
                            modifier = Modifier.align(Alignment.BottomEnd)
                                .padding(5.dp)
                                .pointerInput(state.appId, availableWidth, availableHeight) {
                                    detectDragGestures { change, drag ->
                                        change.consume()
                                        onResize(drag.x, drag.y, availableWidth, availableHeight)
                                    }
                                },
                            color = Color(0xFF52677F)
                        )
                    }
                }
            }
        }
    }
}
