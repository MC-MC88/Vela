package com.mc88.vela.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

enum class ThemeType {
    GRAPHITE, PAPER, MIDNIGHT, EMBER, MIST, PLUM
}

fun getThemeColors(theme: ThemeType): Pair<Color, Color> {
    return when (theme) {
        ThemeType.GRAPHITE -> Pair(GraphiteBg, GraphiteAccent)
        ThemeType.PAPER -> Pair(PaperBg, PaperAccent)
        ThemeType.MIDNIGHT -> Pair(MidnightBg, MidnightAccent)
        ThemeType.EMBER -> Pair(EmberBg, EmberAccent)
        ThemeType.MIST -> Pair(MistBg, MistAccent)
        ThemeType.PLUM -> Pair(PlumBg, PlumAccent)
    }
}

@Composable
fun VelaTheme(
    themeType: ThemeType = ThemeType.GRAPHITE,
    content: @Composable () -> Unit
) {
    val (bgColor, accentColor) = getThemeColors(themeType)
    val isLight = themeType == ThemeType.PAPER || themeType == ThemeType.MIST

    val colorScheme = if (isLight) {
        lightColorScheme(
            background = bgColor,
            onBackground = accentColor,
            primary = accentColor,
            onPrimary = bgColor,
            surface = bgColor,
            onSurface = accentColor
        )
    } else {
        darkColorScheme(
            background = bgColor,
            onBackground = accentColor,
            primary = accentColor,
            onPrimary = bgColor,
            surface = bgColor,
            onSurface = accentColor
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = bgColor.toArgb()
            window.navigationBarColor = bgColor.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = isLight
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = VelaTypography,
        content = content
    )
}
