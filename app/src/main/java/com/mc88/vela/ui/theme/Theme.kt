package com.mc88.vela.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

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
