package com.vinay.w10mobile.core.desktop
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.vinay.w10mobile.*
import com.vinay.w10mobile.core.launcher.*
import com.vinay.w10mobile.core.settings.SettingsScreen
import com.vinay.w10mobile.core.windowmanager.*
@Composable fun DesktopScreen(){
 var start by remember{mutableStateOf(false)};var active by remember{mutableStateOf<WindowState?>(null)}
 val apps=desktopApps
 Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF0876B9),Color(0xFF142B59),Color(0xFF08152E))))){
  Column(Modifier.fillMaxSize().padding(bottom=58.dp)){Text("W10 Mobile",color=Color.White,modifier=Modifier.padding(14.dp));DesktopIcons(apps){active=WindowState(it)}}
  active?.let{w->if(!w.minimized)WindowManager(w,{active=w.copy(minimized=true)},{active=null}){
   when(w.appId){"Settings"->SettingsScreen();"Notepad"->W10Notepad();"Calculator"->W10Calculator();"Browser"->W10Browser();else->W10Files()}
  }}
  if(start)Box(Modifier.align(Alignment.BottomStart).padding(bottom=58.dp).fillMaxWidth(.88f).heightIn(max=440.dp)){StartMenu(apps){active=WindowState(it);start=false}}
  Column(Modifier.align(Alignment.BottomCenter)){if(active?.minimized==true)TextButton(onClick={active=active?.copy(minimized=false)}){Text("Restore "+active?.title)};Taskbar({start=!start},{active=WindowState("Browser")},{active=WindowState("Files")})}
 }
}