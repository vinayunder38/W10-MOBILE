package com.vinay.w10mobile.core.windowmanager

import java.util.UUID

data class WindowState(
    val appId: String,
    val title: String = appId,
    val minimized: Boolean = false,
    val maximized: Boolean = false,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val snapSide: Int = 0,
    val widthFraction: Float = 0.94f,
    val heightFraction: Float = 0.78f,
    val windowId: String = UUID.randomUUID().toString()
)
