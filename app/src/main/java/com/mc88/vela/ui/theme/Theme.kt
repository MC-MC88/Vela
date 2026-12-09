package com.mc88.vela.ui.theme

import android.graphics.Typeface
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.mc88.vela.data.SettingsStore

@Immutable
class VelaTheme(
    val id: String,
    val name: String,
    val dark: Boolean,
    val bg: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val ink: Color,
    val muted: Color,
    val accent: Color,
    val onAccent: Color
) {
    val line: Color get() = ink.copy(alpha = if (id == "glass") 0.3f else 0.12f)
    val panel: Color get() = if (id == "glass") Color(0x38FFFFFF) else surface.copy(alpha = 0.92f)
}

object Themes {
    val graphite = VelaTheme(
        "graphite", "Graphite", true,
        Color(0xFF121212), Color(0xFF1C1C1C), Color(0xFF2A2A2A),
        Color(0xFFF2F2F2), Color(0xFF8E8E8E), Color(0xFFC8F169), Color(0xFF121212)
    )
    val paper = VelaTheme(
        "paper", "Paper", false,
        Color(0xFFF2EFE9), Color(0xFFE8E4DB), Color(0xFFDCD7CB),
        Color(0xFF1C1C1C), Color(0xFF7A766D), Color(0xFF1C1C1C), Color(0xFFF2EFE9)
    )
    val midnight = VelaTheme(
        "midnight", "Midnight", true,
        Color(0xFF0B1020), Color(0xFF141B30), Color(0xFF1F2843),
        Color(0xFFE8ECFA), Color(0xFF7F8AAD), Color(0xFF7C9CFF), Color(0xFF0B1020)
    )
    val ember = VelaTheme(
        "ember", "Ember", true,
        Color(0xFF1A0F0D), Color(0xFF261815), Color(0xFF34221E),
        Color(0xFFF7E9E4), Color(0xFFA08A83), Color(0xFFFF7A59), Color(0xFF1A0F0D)
    )
    val mist = VelaTheme(
        "mist", "Mist", false,
        Color(0xFFE3EAEC), Color(0xFFD5DEE1), Color(0xFFC6D2D6),
        Color(0xFF14262C), Color(0xFF5F7780), Color(0xFF2F5D6E), Color(0xFFE3EAEC)
    )
    val plum = VelaTheme(
        "plum", "Plum", true,
        Color(0xFF17101C), Color(0xFF221828), Color(0xFF2F2237),
        Color(0xFFF1E8F7), Color(0xFF9A87A6), Color(0xFFD6A8FF), Color(0xFF17101C)
    )

    val glass = VelaTheme(
        "glass", "Glass", true,
        Color(0xFF0B1220), Color(0xB8182236), Color(0xD02A3A57),
        Color(0xFFF4F8FF), Color(0xFFA9B8CF), Color(0xFF8FD3FF), Color(0xFF0B1220)
    )

    val all = listOf(graphite, paper, midnight, ember, mist, plum, glass)

    fun byId(id: String): VelaTheme = all.firstOrNull { it.id == id } ?: graphite
}

@Composable
fun animateVelaTheme(t: VelaTheme): VelaTheme {
    val bg by animateColorAsState(t.bg, tween(450), label = "bg")
    val surface by animateColorAsState(t.surface, tween(450), label = "surface")
    val high by animateColorAsState(t.surfaceHigh, tween(450), label = "high")
    val ink by animateColorAsState(t.ink, tween(450), label = "ink")
    val muted by animateColorAsState(t.muted, tween(450), label = "muted")
    val accent by animateColorAsState(t.accent, tween(450), label = "accent")
    val onAccent by animateColorAsState(t.onAccent, tween(450), label = "onAccent")
    return VelaTheme(t.id, t.name, t.dark, bg, surface, high, ink, muted, accent, onAccent)
}

enum class FW(val value: Int) { Thin(200), Light(300), Regular(400), Medium(500) }

class VelaFonts(private val map: Map<FW, FontFamily>) {
    operator fun get(w: FW): FontFamily = map.getValue(w)
}

class FontOption(val id: String, val name: String, val family: String)

object FontOptions {
    val all = listOf(
        FontOption("sans", "Sans", "sans-serif"),
        FontOption("condensed", "Condensed", "sans-serif-condensed"),
        FontOption("serif", "Serif", "serif"),
        FontOption("mono", "Mono", "monospace"),
        FontOption("casual", "Casual", "casual"),
        FontOption("cursive", "Script", "cursive")
    )

    fun byId(id: String): FontOption = all.firstOrNull { it.id == id } ?: all[0]
}

fun buildFonts(family: String): VelaFonts {
    val base = Typeface.create(family, Typeface.NORMAL)
    return VelaFonts(FW.values().associateWith { FontFamily(Typeface.create(base, it.value, false)) })
}

val LocalVela = compositionLocalOf { Themes.graphite }
val LocalFonts = compositionLocalOf<VelaFonts> { error("Fonts not provided") }
val LocalSettings = compositionLocalOf<SettingsStore> { error("Settings not provided") }
val LocalNow = compositionLocalOf { 0L }
val LocalResumeTick = compositionLocalOf { 0 }
