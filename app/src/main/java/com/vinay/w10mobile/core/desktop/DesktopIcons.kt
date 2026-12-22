package com.vinay.w10mobile.core.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vinay.w10mobile.core.launcher.DesktopApp

@Composable
fun DesktopIcons(apps: List<DesktopApp>, onOpen: (String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(0.38f).fillMaxHeight(),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        apps.forEach { app ->
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                    .background(Color.Transparent, RoundedCornerShape(5.dp))
                    .clickable { onOpen(app.name) }
                    .padding(horizontal = 4.dp, vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(app.icon, contentDescription = app.name, tint = Color.White,
                    modifier = Modifier.size(34.dp))
                Text(app.name, color = Color.White, fontSize = 11.sp,
                    textAlign = TextAlign.Center, maxLines = 2, lineHeight = 13.sp)
            }
        }
    }
}
