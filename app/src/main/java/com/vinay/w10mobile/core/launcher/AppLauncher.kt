package com.vinay.w10mobile.core.launcher
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
data class DesktopApp(val name:String,val icon:ImageVector)
val desktopApps=listOf(DesktopApp("This PC",Icons.Default.Computer),DesktopApp("Files",Icons.Default.Folder),DesktopApp("Browser",Icons.Default.Language),DesktopApp("Notepad",Icons.Default.Description),DesktopApp("Calculator",Icons.Default.Calculate),DesktopApp("Settings",Icons.Default.Settings))