package com.mc88.vela

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.app.FragmentActivity
import com.mc88.vela.data.SettingsManager
import com.mc88.vela.ui.screens.HomeScreen
import com.mc88.vela.ui.screens.SetupScreen
import com.mc88.vela.ui.screens.SettingsScreen
import com.mc88.vela.ui.theme.VelaTheme
import com.mc88.vela.ui.theme.getThemeColors
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            val context = LocalContext.current
            val settingsManager = remember { SettingsManager(context) }
            val scope = rememberCoroutineScope()
            
            var isSetupDone by remember { mutableStateOf<Boolean?>(null) }
            var currentTheme by remember { mutableStateOf("GRAPHITE") }
            var currentClock by remember { mutableStateOf(0) }
            var currentShape by remember { mutableStateOf(0) }
            var currentFontSize by remember { mutableStateOf(1f) }
            var hiddenApps by remember { mutableStateOf<Set<String>>(emptySet()) }
            var showSettings by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                settingsManager.isSetupDone.collectLatest { isSetupDone = it }
                settingsManager.theme.collectLatest { currentTheme = it }
                settingsManager.clockStyle.collectLatest { currentClock = it }
                settingsManager.iconShape.collectLatest { currentShape = it }
                settingsManager.fontSize.collectLatest { currentFontSize = it }
                settingsManager.hiddenApps.collectLatest { hiddenApps = it }
            }

            val (bg, accent) = getThemeColors(currentTheme)

            VelaTheme(themeName = currentTheme) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    when (isSetupDone) {
                        null -> {}
                        false -> SetupScreen(bg, accent) {
                            scope.launch { settingsManager.setSetupDone(true) }
                        }
                        true -> {
                            if (showSettings) {
                                SettingsScreen(
                                    settingsManager = settingsManager,
                                    currentTheme = currentTheme,
                                    currentClock = currentClock,
                                    currentShape = currentShape,
                                    currentFontSize = currentFontSize,
                                    onThemeChange = { theme -> scope.launch { settingsManager.setTheme(theme) } },
                                    onClockChange = { style -> scope.launch { settingsManager.setClockStyle(style) } },
                                    onShapeChange = { shape -> scope.launch { settingsManager.setIconShape(shape) } },
                                    onFontChange = { size -> scope.launch { settingsManager.setFontSize(size) } },
                                    onBack = { showSettings = false }
                                )
                            } else {
                                HomeScreen(
                                    settingsManager = settingsManager,
                                    bg = bg,
                                    accent = accent,
                                    clockStyle = currentClock,
                                    fontSize = currentFontSize,
                                    iconShape = currentShape,
                                    hiddenApps = hiddenApps,
                                    onOpenSettings = { showSettings = true }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
