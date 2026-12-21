package com.vinay.w10mobile.core.desktop
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vinay.w10mobile.core.launcher.DesktopApp
@Composable fun DesktopIcons(apps:List<DesktopApp>,onOpen:(String)->Unit){
 LazyVerticalGrid(columns=GridCells.Fixed(3),modifier=Modifier.fillMaxSize(),contentPadding=PaddingValues(8.dp)){items(apps){app->Column(Modifier.padding(8.dp).clickable{onOpen(app.name)}.padding(8.dp),horizontalAlignment=Alignment.CenterHorizontally){Icon(app.icon,app.name,tint=Color.White,modifier=Modifier.size(36.dp));Text(app.name,color=Color.White,fontSize=12.sp)}}}
}