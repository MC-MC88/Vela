package com.mc88.vela.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mc88.vela.data.SettingsManager
import com.mc88.vela.utils.getInstalledApps
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalContext

@Composable
fun SettingsScreen(
    settingsManager: SettingsManager,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    val currentTheme by settingsManager.theme.collectAsState(initial = "GRAPHITE")
    val currentClock by settingsManager.clockStyle.collectAsState(initial = 0)
    val currentShape by settingsManager.iconShape.collectAsState(initial = 0)
    val currentFontSize by settingsManager.fontSize.collectAsState(initial = 1f)
    val showDrawerButton by settingsManager.showDrawerButton.collectAsState(initial = true)
    
    var showHiddenAppsDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text("Settings", fontSize = 32.sp, fontWeight = FontWeight.Thin, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
            TextButton(onClick = onBack) { Text("Done", color = MaterialTheme.colorScheme.primary) }
        }

        Spacer(modifier = Modifier.height(24.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(32.dp)) {
            item {
                Column {
                    Text("Theme", color = MaterialTheme.colorScheme.primary, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(12.dp))
                    val themes = listOf("GRAPHITE", "PAPER", "MIDNIGHT", "EMBER", "MIST", "PLUM")
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        themes.forEach { theme ->
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(if (currentTheme == theme) MaterialTheme.colorScheme.primary else Color.Transparent)
                                    .clickable { scope.launch { settingsManager.setTheme(theme) } },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(theme.take(1), color = if (currentTheme == theme) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
            
            item {
                Column {
                    Text("Launcher Mode", color = MaterialTheme.colorScheme.primary, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TextButton(
                            onClick = { scope.launch { settingsManager.setShowDrawerButton(true) } },
                            colors = ButtonDefaults.textButtonColors(containerColor = if (showDrawerButton) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else Color.Transparent)
                        ) { Text("Home + Apps", color = MaterialTheme.colorScheme.primary) }
                        
                        TextButton(
                            onClick = { scope.launch { settingsManager.setShowDrawerButton(false) } },
                            colors = ButtonDefaults.textButtonColors(containerColor = if (!showDrawerButton) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else Color.Transparent)
                        ) { Text("Home Only", color = MaterialTheme.colorScheme.primary) }
                    }
                }
            }

            item {
                Column {
                    Text("Clock Style", color = MaterialTheme.colorScheme.primary, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        listOf(0, 1, 2).forEach { style ->
                            Box(
                                modifier = Modifier
                                    .background(if (currentClock == style) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else Color.Transparent)
                                    .clickable { scope.launch { settingsManager.setClockStyle(style) } }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text("Style ${style + 1}", color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
            
            item {
                Column {
                    Text("Text Size", color = MaterialTheme.colorScheme.primary, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                    Slider(
                        value = currentFontSize,
                        onValueChange = { scope.launch { settingsManager.setFontSize(it) } },
                        valueRange = 0.8f..1.5f,
                        colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary, activeTrackColor = MaterialTheme.colorScheme.primary)
                    )
                }
            }
            
            item {
                Button(
                    onClick = { showHiddenAppsDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Manage Hidden Apps", color = MaterialTheme.colorScheme.background)
                }
            }
            item {
                Text("MC88. ALL RIGHTS reserved.", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), modifier = Modifier.padding(top = 32.dp))
            }
        }
    }

    if (showHiddenAppsDialog) {
        val installedApps = remember { getInstalledApps(context, emptySet()) }
        AlertDialog(
            onDismissRequest = { showHiddenAppsDialog = false },
            title = { Text("Hide Apps", color = MaterialTheme.colorScheme.primary) },
            text = {
                LazyColumn {
                    items(installedApps) { app ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable {
                                scope.launch { settingsManager.toggleHiddenApp(app.packageName) }
                            }.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(app.label, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showHiddenAppsDialog = false }) {
                    Text("Close", color = MaterialTheme.colorScheme.primary)
                }
            },
            containerColor = MaterialTheme.colorScheme.background
        )
    }
}
