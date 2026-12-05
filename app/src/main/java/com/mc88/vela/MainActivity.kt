package com.mc88.vela

import android.os.Bundle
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
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            val context = LocalContext.current
            val settingsManager = remember { SettingsManager(context) }
            val scope = rememberCoroutineScope()
            
            val isSetupDone by settingsManager.isSetupDone.collectAsState(initial = null)
            val currentTheme by settingsManager.theme.collectAsState(initial = "GRAPHITE")
            val currentClock by settingsManager.clockStyle.collectAsState(initial = 0)
            val currentShape by settingsManager.iconShape.collectAsState(initial = 0)
            val currentFontSize by settingsManager.fontSize.collectAsState(initial = 1f)
            val hiddenApps by settingsManager.hiddenApps.collectAsState(initial = emptySet())
            val showDrawerButton by settingsManager.showDrawerButton.collectAsState(initial = true)
            
            var showSettings by remember { mutableStateOf(false) }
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
                                    showDrawerButton = showDrawerButton,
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
