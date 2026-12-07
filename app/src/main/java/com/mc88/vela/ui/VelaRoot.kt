package com.mc88.vela.ui

import android.app.Activity
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.core.view.WindowCompat
import com.mc88.vela.data.LauncherViewModel
import com.mc88.vela.data.SettingsStore
import com.mc88.vela.system.QuickToolsController
import com.mc88.vela.ui.home.rememberNow
import com.mc88.vela.ui.setup.SetupScreen
import com.mc88.vela.ui.theme.FontOptions
import com.mc88.vela.ui.theme.LocalFonts
import com.mc88.vela.ui.theme.LocalVela
import com.mc88.vela.ui.theme.LocalNow
import com.mc88.vela.ui.theme.LocalResumeTick
import com.mc88.vela.ui.theme.LocalSettings
import com.mc88.vela.ui.theme.Themes
import com.mc88.vela.ui.theme.animateVelaTheme
import com.mc88.vela.ui.theme.buildFonts

@Composable
fun VelaRoot(
    vm: LauncherViewModel,
    settings: SettingsStore,
    tools: QuickToolsController,
    homeSignal: Int,
    resumeTick: Int
) {
    val theme = animateVelaTheme(Themes.byId(settings.themeId))
    val fonts = remember(settings.fontId) { buildFonts(FontOptions.byId(settings.fontId).family) }
    val now by rememberNow()
    val view = LocalView.current

    SideEffect {
        val window = (view.context as? Activity)?.window
        if (window != null) {
            val c = WindowCompat.getInsetsController(window, view)
            c.isAppearanceLightStatusBars = !theme.dark
            c.isAppearanceLightNavigationBars = !theme.dark
        }
    }

    CompositionLocalProvider(
        LocalVela provides theme,
        LocalFonts provides fonts,
        LocalSettings provides settings,
        LocalNow provides now,
        LocalResumeTick provides resumeTick
    ) {
        Crossfade(targetState = settings.setupDone, animationSpec = tween(600), label = "root") { done ->
            if (done) {
                LauncherRoot(vm, tools, homeSignal)
            } else {
                SetupScreen()
            }
        }
    }
}
