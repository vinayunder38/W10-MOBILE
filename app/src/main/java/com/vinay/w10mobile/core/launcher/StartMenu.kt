package com.vinay.w10mobile.core.launcher
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
@Composable fun StartMenu(apps:List<DesktopApp>,onLaunch:(String)->Unit){
 var search by remember{mutableStateOf("")}
 Surface(color=Color(0xFF172B45),shape=RoundedCornerShape(topEnd=14.dp),shadowElevation=18.dp){Column(Modifier.padding(14.dp)){Text("Start",color=Color.White,fontSize=22.sp);OutlinedTextField(search,{search=it},Modifier.fillMaxWidth(),singleLine=true,placeholder={Text("Search apps")});apps.filter{it.name.contains(search,true)}.forEach{app->Row(Modifier.fillMaxWidth().clickable{onLaunch(app.name)}.padding(10.dp),verticalAlignment=Alignment.CenterVertically){Icon(app.icon,null,tint=Color.White);Text(app.name,color=Color.White,modifier=Modifier.padding(start=12.dp))}}}}
}