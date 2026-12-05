package com.mc88.vela.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mc88.vela.data.SettingsManager
import com.mc88.vela.services.LockScreenService
import com.mc88.vela.ui.components.QuickToolsOverlay
import com.mc88.vela.ui.components.VelaClock
import com.mc88.vela.utils.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalFoundationApi::class, ExperimentalComposeUiApi::class)
@Composable
fun HomeScreen(
    settingsManager: SettingsManager,
    bg: Color,
    accent: Color,
    clockStyle: Int,
    fontSize: Float,
    iconShape: Int,
    hiddenApps: Set<String>,
    showDrawerButton: Boolean,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    
    var apps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var showHidden by remember { mutableStateOf(false) }
    
    LaunchedEffect(hiddenApps) {
        apps = withContext(Dispatchers.IO) {
            getInstalledApps(context, if (showHidden) emptySet() else hiddenApps)
        }
    }
    
    var showQuickTools by remember { mutableStateOf(false) }
    var isAppDrawerOpen by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        val intent = android.content.Intent(context, LockScreenService::class.java)
                        context.startService(intent)
                    },
                    onLongPress = { onOpenSettings() }
                )
            }
            .pointerInput(showDrawerButton) {
                if (showDrawerButton) {
                    detectVerticalDragGestures { _, dragAmount ->
                        if (dragAmount < -50f && !isAppDrawerOpen) isAppDrawerOpen = true
                        if (dragAmount > 50f && !showQuickTools) showQuickTools = true
                    }
                } else {
                    detectVerticalDragGestures { _, dragAmount ->
                        if (dragAmount > 50f && !showQuickTools) showQuickTools = true
                    }
                }
            }
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier.pointerInput(Unit) {
                    detectTapGestures(onLongPress = { showHidden = !showHidden })
                }
            ) {
                VelaClock(style = clockStyle, color = accent, fontSizeScale = fontSize)
            }
            
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier.weight(1f).padding(top = 48.dp)
            ) {
                items(apps.take(if (showDrawerButton) 11 else 20)) { app ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { launchApp(context, app.packageName) }
                    ) {
                        MonochromeIcon(app, accent, getIconShape(iconShape))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(app.label, color = accent, fontSize = 11.sp * fontSize, maxLines = 1)
                    }
                }
                
                if (showDrawerButton) {
                    item {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { isAppDrawerOpen = true }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Apps,
                                contentDescription = "All Apps",
                                tint = accent,
                                modifier = Modifier.size(56.dp).padding(12.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("All Apps", color = accent, fontSize = 11.sp * fontSize)
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showQuickTools,
            enter = slideInVertically(initialOffsetY = { -it }),
            exit = slideOutVertically(targetOffsetY = { -it })
        ) {
            QuickToolsOverlay(accentColor = accent) { showQuickTools = false }
        }

        AnimatedVisibility(
            visible = isAppDrawerOpen,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it })
        ) {
            AppDrawer(apps, accent, iconShape, fontSize) { isAppDrawerOpen = false }
        }
    }
}
