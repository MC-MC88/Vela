package com.mc88.vela.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mc88.vela.services.LockScreenService
import com.mc88.vela.ui.components.*
import com.mc88.vela.utils.MonochromeIcon
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    onOpenSettings: () -> Unit,
    themeAccent: Color
) {
    var showQuickTools by remember { mutableStateOf(false) }
    var showAppDrawer by remember { mutableStateOf(false) }
    var showHiddenApps by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val pm = context.packageManager

    val apps = remember {
        pm.getInstalledApplications(0).filter { pm.getLaunchIntentForPackage(it.packageName) != null }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        val intent = android.content.Intent(context, LockScreenService::class.java)
                        context.startService(intent)
                    },
                    onLongPress = { onOpenSettings() }
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            ClockWidget(
                accentColor = themeAccent,
                onLongClick = { showHiddenApps = true }
            )
            
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(apps.take(8)) { app ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        MonochromeIcon(
                            context = context,
                            packageName = app.packageName,
                            color = themeAccent,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = pm.getApplicationLabel(app).toString(),
                            color = themeAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Light
                        )
                    }
                }
            }
        }

        if (showQuickTools) {
            QuickTools(onDismiss = { showQuickTools = false }, accentColor = themeAccent)
        }
        if (showAppDrawer) {
            AppDrawer(onDismiss = { showAppDrawer = false }, accentColor = themeAccent)
        }
    }
}
