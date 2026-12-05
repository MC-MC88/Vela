package com.mc88.vela

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.mc88.vela.ui.screens.HomeScreen
import com.mc88.vela.ui.screens.SetupScreen
import com.mc88.vela.ui.theme.ThemeType
import com.mc88.vela.ui.theme.VelaTheme
import com.mc88.vela.ui.theme.getThemeColors

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            var isSetupDone by remember { mutableStateOf(false) }
            var currentTheme by remember { mutableStateOf(ThemeType.GRAPHITE) }
            val (_, accentColor) = getThemeColors(currentTheme)

            VelaTheme(themeType = currentTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (!isSetupDone) {
                        SetupScreen(onFinish = { isSetupDone = true })
                    } else {
                        HomeScreen(
                            onOpenSettings = { },
                            themeAccent = accentColor
                        )
                    }
                }
            }
        }
    }
}
