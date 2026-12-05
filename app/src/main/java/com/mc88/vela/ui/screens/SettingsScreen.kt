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
    currentTheme: String,
    currentClock: Int,
    currentShape: Int,
    currentFontSize: Float,
    onThemeChange: (String) -> Unit,
    onClockChange: (Int) -> Unit,
    onShapeChange: (Int) -> Unit,
    onFontChange: (Float) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val installedApps = remember { getInstalledApps(context, emptySet()) }
    var showHiddenAppsDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Settings", fontSize = 32.sp, fontWeight = FontWeight.Thin, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
            TextButton(onClick = onBack) { Text("Done", color = MaterialTheme.colorScheme.primary) }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            item {
                SettingSection("Theme") {
                    val themes = listOf("GRAPHITE", "PAPER", "MIDNIGHT", "EMBER", "MIST", "PLUM")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        themes.forEach { theme ->
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(if (currentTheme == theme) MaterialTheme.colorScheme.primary else Color.Transparent)
                                    .clickable { onThemeChange(theme) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(theme.take(1), color = if (currentTheme == theme) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
            item {
                SettingSection("Clock Style") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0, 1, 2).forEach { style ->
                            TextButton(
                                onClick = { onClockChange(style) },
                                colors = ButtonDefaults.textButtonColors(
                                    containerColor = if (currentClock == style) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else Color.Transparent
                                )
                            ) {
                                Text("Style ${style + 1}", color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
            item {
                SettingSection("Icon Shape") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0, 1, 2).forEach { shape ->
                            TextButton(
                                onClick = { onShapeChange(shape) },
                                colors = ButtonDefaults.textButtonColors(
                                    containerColor = if (currentShape == shape) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else Color.Transparent
                                )
                            ) {
                                Text(if (shape == 0) "Circle" else if (shape == 1) "Squircle" else "Rounded", color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
            item {
                SettingSection("Text Size") {
                    Slider(
                        value = currentFontSize,
                        onValueChange = onFontChange,
                        valueRange = 0.8f..1.5f,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
            item {
                SettingSection("Hidden Apps") {
                    Button(
                        onClick = { showHiddenAppsDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Manage Hidden Apps", color = MaterialTheme.colorScheme.background)
                    }
                }
            }
            item {
                Text("MC88. ALL RIGHTS reserved.", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), modifier = Modifier.padding(top = 32.dp))
            }
        }
    }

    if (showHiddenAppsDialog) {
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
                            Text("Hide", color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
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

@Composable
fun SettingSection(title: String, content: @Composable () -> Unit) {
    Column {
        Text(title, color = MaterialTheme.colorScheme.primary, fontSize = 18.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(8.dp))
        content()
    }
}
