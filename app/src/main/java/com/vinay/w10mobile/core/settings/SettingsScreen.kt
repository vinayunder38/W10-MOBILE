package com.vinay.w10mobile.core.settings
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
@Composable fun SettingsScreen(){
 val ctx=LocalContext.current;val prefs= remember{ctx.getSharedPreferences("w10_settings",0)}
 var dark by remember{mutableStateOf(prefs.getBoolean("dark",true))};var about by remember{mutableStateOf(false)}
 Column(Modifier.fillMaxSize().padding(16.dp)){Text("System Settings",fontSize=21.sp,fontWeight=FontWeight.Bold);Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically){Text("Dark desktop mode",Modifier.weight(1f));Switch(dark,{dark=it;prefs.edit().putBoolean("dark",it).apply()})};HorizontalDivider();TextButton(onClick={about=!about}){Text("About W10 Mobile")};if(about)Text("Version 0.2.0\nAndroid desktop experience.")}
}