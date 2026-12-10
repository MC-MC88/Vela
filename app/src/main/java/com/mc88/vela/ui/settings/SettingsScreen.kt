package com.mc88.vela.ui.settings

import com.mc88.vela.ui.components.NewBadge
import android.Manifest
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mc88.vela.data.ToolCatalog
import com.mc88.vela.system.Permissions
import com.mc88.vela.system.SystemActions
import com.mc88.vela.ui.components.ClockPreview
import com.mc88.vela.ui.components.Divider
import com.mc88.vela.ui.components.IconShapes
import com.mc88.vela.ui.components.KChip
import com.mc88.vela.ui.components.KIcon
import com.mc88.vela.ui.components.KIconButton
import com.mc88.vela.ui.components.KIconView
import com.mc88.vela.ui.components.KSlider
import com.mc88.vela.ui.components.KText
import com.mc88.vela.ui.components.VelaLogo
import com.mc88.vela.ui.components.LayoutPreview
import com.mc88.vela.ui.components.SectionTitle
import com.mc88.vela.ui.components.SettingCard
import com.mc88.vela.ui.components.SettingRow
import com.mc88.vela.ui.components.ThemeCard
import com.mc88.vela.ui.components.ToggleRow
import com.mc88.vela.ui.components.pressable
import com.mc88.vela.ui.theme.FW
import com.mc88.vela.ui.theme.FontOptions
import com.mc88.vela.ui.theme.LocalFonts
import com.mc88.vela.ui.theme.LocalVela
import com.mc88.vela.ui.theme.LocalResumeTick
import com.mc88.vela.ui.theme.LocalSettings
import com.mc88.vela.ui.theme.Themes
import com.mc88.vela.ui.theme.buildFonts

@Composable
fun SettingsScreen(onClose: () -> Unit, onOpenVault: () -> Unit, onArrange: () -> Unit, onPages: () -> Unit) {
    val t = LocalVela.current
    val s = LocalSettings.current
    val context = LocalContext.current
    val tick = LocalResumeTick.current
    val calendarLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    val homeLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {}
    val wallpaperPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) SystemActions.setWallpaper(context, uri)
    }
    val calendarOk = remember(tick) { Permissions.calendar(context) }
    val writeOk = remember(tick) { Permissions.writeSettings(context) }
    val accessOk = remember(tick) { Permissions.accessibility(context) }
    val homeOk = remember(tick) { Permissions.isDefaultHome(context) }
    val version = remember { runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "" }

    Column(
        Modifier
            .fillMaxSize()
            .background(t.bg)
            .pointerInput(Unit) { detectTapGestures { } }
            .statusBarsPadding()
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 20.dp, top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            KIconButton(KIcon.Back, onClick = onClose, filled = true)
            Spacer(Modifier.width(14.dp))
            KText("Settings", size = 32.sp, weight = FW.Light)
        }
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            SectionTitle("LANGUAGE")
            SettingCard {
                Column(Modifier.padding(vertical = 14.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf("system" to "Auto", "en" to "English", "fr" to "Français").forEach { (code, name) ->
                            KChip(name, s.language == code, { s.language = code }, Modifier.weight(1f))
                        }
                    }
                }
            }

            SectionTitle("MODE")
            SettingCard {
                ToggleRow(
                    "Senior mode",
                    "Bigger icons, a simpler home, a Quick tools button and original app colors",
                    s.seniorMode
                ) { on ->
                    s.seniorMode = on
                    if (on) s.naturalIcons = true
                }
            }

            SectionTitle("THEME  ·  NEW: GLASS")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(Themes.all, key = { it.id }) { th ->
                    ThemeCard(th, th.id == s.themeId, { s.themeId = th.id }, Modifier.width(112.dp))
                }
            }

            SectionTitle("FONT")
            FontGrid()

            SectionTitle("CLOCK")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("Stack", "Line", "Analog").forEachIndexed { i, name ->
                    ClockPreview(i, name, s.clockStyle == i, { s.clockStyle = i }, Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(12.dp))
            SettingCard {
                ToggleRow("24-hour time", "Show the clock as 13:00 instead of 1:00 PM", s.clock24) { s.clock24 = it }
            }

            SectionTitle("LAYOUT")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LayoutCard("Home + Apps", "A clean home. Swipe up for all apps.", "drawer", s.layoutMode == "drawer", Modifier.weight(1f)) {
                    s.layoutMode = "drawer"
                }
                LayoutCard("Home only", "Every app lives on your home pages.", "home", s.layoutMode == "home", Modifier.weight(1f)) {
                    s.layoutMode = "home"
                }
            }

            SectionTitle("ICONS")
            SettingCard {
                Column(Modifier.padding(vertical = 14.dp)) {
                    KText("Shape", size = 16.sp)
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconShapes.all.forEach { opt ->
                            val sel = s.iconShape == opt.id
                            Column(
                                Modifier
                                    .weight(1f)
                                    .pressable({ s.iconShape = opt.id }, scaleDown = 0.92f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .clip(opt.shape)
                                        .background(if (sel) t.accent else t.surfaceHigh)
                                        .border(if (sel) 0.dp else 0.5.dp, t.line, opt.shape)
                                )
                                Spacer(Modifier.height(6.dp))
                                KText(opt.name, size = 11.sp, color = if (sel) t.ink else t.muted, maxLines = 1, align = TextAlign.Center)
                            }
                        }
                    }
                }
                Divider()
                ToggleRow("Original app colors", "Show every app in its real colors instead of your theme", s.naturalIcons) { s.naturalIcons = it }
                if (s.seniorMode) {
                    Divider()
                    SettingRow("Size and columns", "Senior mode keeps icons large and easy to tap")
                } else {
                    Divider()
                    Column(Modifier.padding(vertical = 14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            KText("Size", size = 16.sp, modifier = Modifier.weight(1f))
                            KText("${s.iconSize} dp", size = 14.sp, color = t.muted)
                        }
                        KSlider(s.iconSize.toFloat(), { s.iconSize = it.toInt() }, 44f..68f, Modifier.fillMaxWidth())
                    }
                    Divider()
                    Column(Modifier.padding(vertical = 14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            KText("Columns", size = 16.sp)
                            Spacer(Modifier.width(8.dp))
                            NewBadge()
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf(2, 3, 4, 5).forEach { n ->
                                KChip("$n", s.columns == n, { s.columns = n }, Modifier.weight(1f))
                            }
                        }
                    }
                    Divider()
                    ToggleRow("App names", "Show labels under icons", s.showLabels) { s.showLabels = it }
                }
                if (!s.naturalIcons) {
                    Divider()
                    ToggleRow("Icon background", "Place each icon on a tile", s.iconBg) { s.iconBg = it }
                }
            }

            SectionTitle("APPS")
            SettingCard {
                Column(Modifier.padding(vertical = 14.dp)) {
                    KText("Order", size = 16.sp)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        KChip("A to Z", s.sortMode == "alpha", { s.sortMode = "alpha" }, Modifier.weight(1f))
                        KChip("Custom", s.sortMode == "custom", { s.sortMode = "custom" }, Modifier.weight(1f))
                    }
                }
                Divider()
                SettingRow("Arrange apps", "Drag to reorder apps, favorites and your dock", onClick = onArrange) {
                    KIconView(KIcon.Chevron, tint = t.muted, dp = 20.dp)
                }
                Divider()
                SettingRow("Folders", "Long-press any app and choose Add to folder")
            }

            SectionTitle("WALLPAPER")
            SettingCard {
                SettingRow("Change wallpaper", "Pick a picture from your gallery or files", isNew = true, onClick = {
                    wallpaperPicker.launch("image/*")
                }) { KIconView(KIcon.Image, tint = t.muted) }
                Divider()
                Column(Modifier.padding(vertical = 14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        KText("Readability tint", size = 16.sp, modifier = Modifier.weight(1f))
                        KText("${s.scrim}%", size = 14.sp, color = t.muted)
                    }
                    KSlider(s.scrim.toFloat(), { s.scrim = it.toInt() }, 0f..70f, Modifier.fillMaxWidth())
                }
            }

            SectionTitle("HOME SCREEN")
            SettingCard {
                ToggleRow("Clock", "Show the clock on your home screen", s.showClock, isNew = true) { s.showClock = it }
                Divider()
                ToggleRow("Search bar", "Show the search bar above your dock", s.showSearch, isNew = true) { s.showSearch = it }
                Divider()
                ToggleRow("Dock frame", "Turn off to show dock apps without a background", s.dockFrame, isNew = true) { s.dockFrame = it }
                if (!s.seniorMode) {
                    Divider()
                    Column(Modifier.padding(vertical = 14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            KText("Dock size", size = 16.sp)
                            Spacer(Modifier.width(8.dp))
                            NewBadge()
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf(4, 5, 6).forEach { n ->
                                KChip("$n apps", s.dockSlots == n, { s.dockSlots = n }, Modifier.weight(1f))
                            }
                        }
                    }
                }
                if (s.layoutMode == "home") {
                    Divider()
                    SettingRow("Pages", "Add pages and move apps between them", isNew = true, onClick = onPages) {
                        KIconView(KIcon.Chevron, tint = t.muted, dp = 20.dp)
                    }
                    Divider()
                    ToggleRow("Notifications page", "A page that gathers your notifications so you can read and clear them", s.notifPage, isNew = true) { s.notifPage = it }
                    Divider()
                    Column(Modifier.padding(vertical = 14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            KText("Start page", size = 16.sp)
                            Spacer(Modifier.width(8.dp))
                            NewBadge()
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf("Home", "Page 1", "Page 2", "Page 3").forEachIndexed { i, name ->
                                KChip(name, s.startPage == i, { s.startPage = i }, Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            SectionTitle("WIDGETS")
            SettingCard {
                ToggleRow("Next event", "From your calendar", s.widgetEvent) { s.widgetEvent = it }
                Divider()
                ToggleRow("Battery", "Level and charging state", s.widgetBattery) { s.widgetBattery = it }
                if (s.widgetBattery) {
                    Divider()
                    Column(Modifier.padding(vertical = 14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            KText("Battery style", size = 16.sp)
                            Spacer(Modifier.width(8.dp))
                            NewBadge()
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf("Line", "Ring", "Segments").forEachIndexed { i, name ->
                                KChip(name, s.batteryStyle == i, { s.batteryStyle = i }, Modifier.weight(1f))
                            }
                        }
                    }
                }
                Divider()
                ToggleRow("Quick note", "A small note on your home screen", s.widgetNote) { s.widgetNote = it }
            }

            SectionTitle("QUICK TOOLS")
            SettingCard {
                SettingRow(
                    if (s.seniorMode) "Showing in Senior mode" else "Showing in Standard mode",
                    "Switch on only the tools you want"
                )
                ToolCatalog.all.forEach { tool ->
                    Divider()
                    ToggleRow(tool.label, null, tool.id in s.activeTools) { s.toggleTool(tool.id) }
                }
            }

            SectionTitle("GESTURES")
            SettingCard {
                if (!s.seniorMode) {
                    ToggleRow("Quick tools button", "Show a button on the home screen", s.toolsButton) { s.toolsButton = it }
                    Divider()
                }
                ToggleRow("Double tap to lock", "Tap an empty spot twice to turn the screen off", s.doubleTapLock) { s.doubleTapLock = it }
                Divider()
                ToggleRow("Haptic feedback", "A light tick on long-press and scrolling", s.haptics) { s.haptics = it }
                Divider()
                ToggleRow("Interface sounds", "Soft sounds when you switch things on or off", s.uiSounds, isNew = true) { s.uiSounds = it }
                Divider()
                ToggleRow("Setup music", "Gentle music while you set up Vela", s.setupMusic, isNew = true) { s.setupMusic = it }
            }

            SectionTitle("PRIVACY")
            SettingCard {
                SettingRow("Hidden apps", "Open the vault. Long-press the clock works too.", onClick = onOpenVault) {
                    KIconView(KIcon.Chevron, tint = t.muted, dp = 20.dp)
                }
            }

            SectionTitle("PERMISSIONS")
            SettingCard {
                SettingRow("Default home app", if (homeOk) "Vela is your home" else "Make Vela your home screen", onClick = {
                    if (!homeOk) homeLauncher.launch(Permissions.homeIntent(context))
                }) { StatusDot(homeOk) }
                Divider()
                SettingRow("Calendar", "Powers the next event widget", onClick = {
                    if (!calendarOk) calendarLauncher.launch(Manifest.permission.READ_CALENDAR)
                }) { StatusDot(calendarOk) }
                Divider()
                SettingRow("Display settings", "Brightness and auto-rotate tools", onClick = {
                    if (!writeOk) Permissions.openWriteSettings(context)
                }) { StatusDot(writeOk) }
                Divider()
                SettingRow("Accessibility", "Double tap to lock and screenshots", onClick = {
                    if (!accessOk) Permissions.openAccessibility(context)
                }) { StatusDot(accessOk) }
            }

            NavSection()

            SectionTitle("ABOUT")
            SettingCard {
                Row(Modifier.padding(vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                    VelaLogo(Modifier.size(56.dp))
                    Spacer(Modifier.width(16.dp))
                    Column {
                        KText("Vela", size = 22.sp, weight = FW.Medium)
                        KText("Version $version", size = 14.sp, color = t.muted)
                    }
                }
                Divider()
                Column(Modifier.padding(vertical = 14.dp)) {
                    KText("100% no ads. No trackers. No internet access.", size = 14.sp, color = t.muted)
                    Spacer(Modifier.height(6.dp))
                    KText("© 2026 MC88. All rights reserved.", size = 14.sp, color = t.muted)
                }
                Divider()
                SettingRow(
                    "Check for updates",
                    "Opens the latest release on GitHub. Tap Watch, then Custom, then Releases there to get notified.",
                    isNew = true,
                    onClick = {
                        SystemActions.start(context, Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://github.com/MC-MC88/Vela/releases/latest")))
                    }
                ) {
                    KIconView(KIcon.Chevron, tint = t.muted, dp = 20.dp)
                }
                Divider()
                SettingRow("Replay setup", "Walk through the welcome again", onClick = { s.setupDone = false }) {
                    KIconView(KIcon.Chevron, tint = t.muted, dp = 20.dp)
                }
            }
            Spacer(Modifier.height(32.dp))
            Spacer(Modifier.navigationBarsPadding())
        }
    }
}

@Composable
private fun StatusDot(ok: Boolean) {
    val t = LocalVela.current
    Box(
        Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(if (ok) t.accent else t.surfaceHigh),
        contentAlignment = Alignment.Center
    ) {
        if (ok) KIconView(KIcon.Check, tint = t.onAccent, dp = 16.dp)
        else KIconView(KIcon.Chevron, tint = t.muted, dp = 16.dp)
    }
}

@Composable
private fun FontGrid() {
    val t = LocalVela.current
    val s = LocalSettings.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        FontOptions.all.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { opt ->
                    val sel = s.fontId == opt.id
                    val fonts = remember(opt.id) { buildFonts(opt.family) }
                    val shape = RoundedCornerShape(20.dp)
                    Column(
                        Modifier
                            .weight(1f)
                            .pressable({ s.fontId = opt.id }, scaleDown = 0.95f)
                            .height(86.dp)
                            .clip(shape)
                            .background(t.surface)
                            .border(if (sel) 2.5.dp else 0.5.dp, if (sel) t.accent else t.line, shape),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CompositionLocalProvider(LocalFonts provides fonts) {
                            KText("Aa", size = 28.sp, weight = FW.Regular, color = if (sel) t.accent else t.ink)
                        }
                        KText(opt.name, size = 12.sp, color = t.muted)
                    }
                }
            }
        }
    }
}

@Composable
private fun LayoutCard(
    title: String,
    sub: String,
    mode: String,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val t = LocalVela.current
    val shape = RoundedCornerShape(26.dp)
    Column(
        modifier
            .pressable(onClick, scaleDown = 0.97f)
            .clip(shape)
            .background(t.surface)
            .border(if (selected) 2.5.dp else 0.5.dp, if (selected) t.accent else t.line, shape)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LayoutPreview(mode)
        Spacer(Modifier.height(14.dp))
        KText(title, size = 15.sp, weight = FW.Medium, align = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        KText(sub, size = 12.sp, color = t.muted, align = TextAlign.Center)
    }
}
