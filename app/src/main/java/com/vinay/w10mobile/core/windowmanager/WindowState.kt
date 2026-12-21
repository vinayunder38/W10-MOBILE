package com.vinay.w10mobile.core.windowmanager

data class WindowState(
    val appId: String,
    val title: String = appId,
    val minimized: Boolean = false,
    val maximized: Boolean = false,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val snapSide: Int = 0
)
