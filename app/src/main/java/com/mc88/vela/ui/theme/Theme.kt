package com.mc88.vela.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val GraphiteBg = Color(0xFF0D0D0D)
val GraphiteAccent = Color(0xFFE0E0E0)
val PaperBg = Color(0xFFF5F5F5)
val PaperAccent = Color(0xFF1A1A1A)
val MidnightBg = Color(0xFF071224)
val MidnightAccent = Color(0xFF64B5F6)
val EmberBg = Color(0xFF1C0F0A)
val EmberAccent = Color(0xFFFF7043)
val MistBg = Color(0xFFE8ECEF)
val MistAccent = Color(0xFF455A64)
val PlumBg = Color(0xFF17091E)
val PlumAccent = Color(0xFFBA68C8)

fun getThemeColors(theme: String): Pair<Color, Color> {
    return when (theme) {
        "PAPER" -> Pair(PaperBg, PaperAccent)
        "MIDNIGHT" -> Pair(MidnightBg, MidnightAccent)
        "EMBER" -> Pair(EmberBg, EmberAccent)
        "MIST" -> Pair(MistBg, MistAccent)
        "PLUM" -> Pair(PlumBg, PlumAccent)
        else -> Pair(GraphiteBg, GraphiteAccent)
    }
}

@Composable
fun VelaTheme(
    themeName: String,
    content: @Composable () -> Unit
) {
    val (bg, accent) = getThemeColors(themeName)
    val isLight = themeName == "PAPER" || themeName == "MIST"
    
    val colorScheme = if (isLight) {
        lightColorScheme(background = bg, onBackground = accent, primary = accent, surface = bg, onSurface = accent)
    } else {
        darkColorScheme(background = bg, onBackground = accent, primary = accent, surface = bg, onSurface = accent)
    }

    MaterialTheme(colorScheme = colorScheme, content = content)
}
