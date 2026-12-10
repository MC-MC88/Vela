package com.mc88.vela.ui.setup

import com.mc88.vela.ui.components.KChip
import com.mc88.vela.system.Sounds
import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mc88.vela.system.Permissions
import com.mc88.vela.ui.components.ClockPreview
import com.mc88.vela.ui.components.KButton
import com.mc88.vela.ui.components.KIcon
import com.mc88.vela.ui.components.KIconView
import com.mc88.vela.ui.components.KText
import com.mc88.vela.ui.components.VelaLogo
import com.mc88.vela.ui.components.LayoutPreview
import com.mc88.vela.ui.components.Pill
import com.mc88.vela.ui.components.ThemeCard
import com.mc88.vela.ui.components.ToggleRow
import com.mc88.vela.ui.components.pressable
import com.mc88.vela.ui.components.staggerIn
import com.mc88.vela.ui.home.ClockView
import com.mc88.vela.ui.theme.FW
import com.mc88.vela.ui.theme.LocalVela
import com.mc88.vela.ui.theme.LocalResumeTick
import com.mc88.vela.ui.theme.LocalSettings
import com.mc88.vela.ui.theme.Themes
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private const val PAGES = 8

@Composable
fun SetupScreen() {
    val t = LocalVela.current
    val s = LocalSettings.current
    val scope = rememberCoroutineScope()
    val pager = rememberPagerState(pageCount = { PAGES })
    val context = LocalContext.current
    LaunchedEffect(Unit) { Sounds.warm(context) }

    Box(
        Modifier
            .fillMaxSize()
            .background(t.bg)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val f = pager.currentPage + pager.currentPageOffsetFraction
            val c = Offset(
                size.width * (0.5f + 0.38f * sin(f * 1.15f)),
                size.height * (0.26f + 0.08f * cos(f * 0.9f))
            )
            drawCircle(
                Brush.radialGradient(
                    listOf(t.accent.copy(alpha = 0.22f), Color.Transparent),
                    center = c,
                    radius = size.width * 0.95f
                ),
                radius = size.width * 0.95f,
                center = c
            )
        }

        HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
            val shift = (pager.currentPage - page) + pager.currentPageOffsetFraction
            val active = pager.currentPage == page
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = 1f - (abs(shift) * 0.85f).coerceIn(0f, 1f)
                        translationX = shift * size.width * 0.22f
                    }
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 112.dp)
            ) {
                when (page) {
                    0 -> WelcomePage(active)
                    1 -> FeaturesPage(active)
                    2 -> ThemePage(active)
                    3 -> ClockPage(active)
                    4 -> LayoutPage(active)
                    5 -> ModePage(active)
                    6 -> PermissionsPage(active)
                    else -> FinishPage(active)
                }
            }
        }

        SetupMusic(
            Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(16.dp)
        )

        Row(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                for (i in 0 until PAGES) {
                    val w by animateDpAsState(if (pager.currentPage == i) 22.dp else 6.dp, spring(dampingRatio = 0.7f), label = "dot")
                    Box(
                        Modifier
                            .width(w)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(if (pager.currentPage == i) t.accent else t.muted.copy(alpha = 0.4f))
                    )
                }
            }
            val last = pager.currentPage == PAGES - 1
            if (pager.currentPage > 0 && !last) {
                Box(
                    Modifier
                        .pressable({ scope.launch { pager.animateScrollToPage(pager.currentPage - 1) } })
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) { KText("Back", size = 15.sp, color = t.muted) }
            }
            KButton(
                text = if (last) "Enter Vela" else "Continue",
                onClick = {
                    Sounds.play(context, if (last) Sounds.DONE else Sounds.NEXT)
                    if (last) s.setupDone = true
                    else scope.launch { pager.animateScrollToPage(pager.currentPage + 1, animationSpec = tween(520, easing = FastOutSlowInEasing)) }
                },
                modifier = Modifier.width(if (last) 160.dp else 136.dp)
            )
        }
    }
}

@Composable
private fun PageTitle(text: String, sub: String, active: Boolean) {
    val t = LocalVela.current
    Column(Modifier.padding(top = 36.dp)) {
        KText(text, size = 34.sp, weight = FW.Light, lineHeight = 40.sp, modifier = Modifier.staggerIn(active, 0))
        Spacer(Modifier.height(10.dp))
        KText(sub, size = 16.sp, color = t.muted, lineHeight = 22.sp, modifier = Modifier.staggerIn(active, 1))
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun WelcomePage(active: Boolean) {
    val t = LocalVela.current
    val progress = remember { Animatable(0f) }
    LaunchedEffect(active) {
        if (active) {
            progress.snapTo(0f)
            delay(250)
            progress.animateTo(1f, tween(1500, easing = FastOutSlowInEasing))
        }
    }
    val breathe = rememberInfiniteTransition(label = "breathe")
    val k by breathe.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "k"
    )
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        VelaLogo(
            Modifier
                .size(132.dp)
                .graphicsLayer {
                    scaleX = k
                    scaleY = k
                },
            progress = progress.value,
            dark = t.surface,
            ink = t.ink,
            spark = t.accent
        )
        Spacer(Modifier.height(36.dp))
        KText("Vela", size = 58.sp, weight = FW.Thin, letterSpacing = 2.sp, modifier = Modifier.staggerIn(active, 4))
        Spacer(Modifier.height(8.dp))
        KText("A calm home for your phone.", size = 17.sp, color = t.muted, align = TextAlign.Center, modifier = Modifier.staggerIn(active, 5))
        Spacer(Modifier.height(30.dp))
        Row(
            Modifier
                .staggerIn(active, 6)
                .clip(RoundedCornerShape(20.dp))
                .background(t.accent)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            KIconView(KIcon.Shield, tint = t.onAccent, dp = 18.dp)
            Spacer(Modifier.width(8.dp))
            KText("100% no ads", size = 14.sp, weight = FW.Medium, color = t.onAccent)
        }
        Spacer(Modifier.height(22.dp))
        val s = LocalSettings.current
        Row(Modifier.staggerIn(active, 7), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("system" to "Auto", "en" to "English", "fr" to "Français").forEach { (code, name) ->
                KChip(name, s.language == code, { s.language = code })
            }
        }
    }
}

private class Feature(val icon: KIcon, val title: String, val sub: String)

@Composable
private fun FeaturesPage(active: Boolean) {
    val t = LocalVela.current
    val items = listOf(
        Feature(KIcon.Sliders, "Quick tools", "Torch, Wi-Fi, data, screenshot and more. One swipe down."),
        Feature(KIcon.EyeOff, "Hidden apps", "Lock any app away behind your own PIN."),
        Feature(KIcon.Lock, "Double tap to lock", "Tap an empty spot twice and the screen turns off."),
        Feature(KIcon.Contrast, "Colorless icons", "Every icon follows your theme. Never the app's own colors."),
        Feature(KIcon.Clock, "Yours to shape", "7 themes, 3 clocks, your font, your icon shape."),
        Feature(KIcon.Shield, "100% no ads", "No ads, no trackers, no internet access. Ever.")
    )
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        PageTitle("Everything you need.\nNothing you don't.", "Six ideas that make Vela feel different.", active)
        items.forEachIndexed { i, f ->
            Row(
                Modifier
                    .staggerIn(active, i + 2)
                    .fillMaxWidth()
                    .padding(vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(t.surface),
                    contentAlignment = Alignment.Center
                ) { KIconView(f.icon, tint = t.accent, dp = 24.dp) }
                Spacer(Modifier.width(16.dp))
                Column {
                    KText(f.title, size = 17.sp, weight = FW.Medium)
                    Spacer(Modifier.height(2.dp))
                    KText(f.sub, size = 14.sp, color = t.muted, lineHeight = 19.sp)
                }
            }
        }
    }
}

@Composable
private fun ThemePage(active: Boolean) {
    val s = LocalSettings.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        PageTitle("Pick your look", "Tap a theme. The whole screen changes with you.", active)
        Themes.all.chunked(3).forEachIndexed { r, row ->
            Row(
                Modifier
                    .staggerIn(active, r + 2)
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { th ->
                    ThemeCard(th, th.id == s.themeId, { s.themeId = th.id }, Modifier.weight(1f), height = 150)
                }
            }
        }
    }
}

@Composable
private fun ClockPage(active: Boolean) {
    val t = LocalVela.current
    val s = LocalSettings.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        PageTitle("Choose your clock", "This is the first thing you see. Make it yours.", active)
        Box(
            Modifier
                .staggerIn(active, 2)
                .fillMaxWidth()
                .height(250.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(t.surface)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Crossfade(targetState = s.clockStyle, animationSpec = tween(420), label = "clock") { _ ->
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    ClockView(onTap = {}, onLong = {})
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(Modifier.staggerIn(active, 3).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("Stack", "Line", "Analog").forEachIndexed { i, name ->
                ClockPreview(i, name, s.clockStyle == i, { s.clockStyle = i }, Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(10.dp))
        Box(
            Modifier
                .staggerIn(active, 4)
                .clip(RoundedCornerShape(24.dp))
                .background(t.surface)
                .padding(horizontal = 18.dp)
        ) {
            ToggleRow("24-hour time", null, s.clock24) { s.clock24 = it }
        }
    }
}

@Composable
private fun LayoutPage(active: Boolean) {
    val t = LocalVela.current
    val s = LocalSettings.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        PageTitle("How do you like your home?", "You can change this any time in Settings.", active)
        listOf(
            Triple("drawer", "Home + Apps", "A clean home with your favorites. Swipe up to see every app, or search."),
            Triple("home", "Home only", "No drawer. Every app sits on your home pages, ready to swipe through.")
        ).forEachIndexed { i, (mode, title, sub) ->
            val sel = s.layoutMode == mode
            val shape = RoundedCornerShape(28.dp)
            Row(
                Modifier
                    .staggerIn(active, i + 2)
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
                    .pressable({ s.layoutMode = mode }, scaleDown = 0.98f)
                    .clip(shape)
                    .background(t.surface)
                    .border(if (sel) 2.5.dp else 0.5.dp, if (sel) t.accent else t.line, shape)
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LayoutPreview(mode)
                Spacer(Modifier.width(20.dp))
                Column(Modifier.weight(1f)) {
                    KText(title, size = 19.sp, weight = FW.Medium)
                    Spacer(Modifier.height(6.dp))
                    KText(sub, size = 14.sp, color = t.muted, lineHeight = 20.sp)
                }
                if (sel) {
                    Box(
                        Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(t.accent),
                        contentAlignment = Alignment.Center
                    ) { KIconView(KIcon.Check, tint = t.onAccent, dp = 15.dp) }
                }
            }
        }
    }
}

@Composable
private fun ModePage(active: Boolean) {
    val t = LocalVela.current
    val s = LocalSettings.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        PageTitle("Who is this for?", "Pick the experience that feels right. You can change it later.", active)
        listOf(
            Triple(false, "Standard", "Clean, colorless and minimal. Every icon follows your theme."),
            Triple(true, "Senior mode", "Big icons and text, a simple home, a Quick tools button and every app in its real colors.")
        ).forEachIndexed { i, (senior, title, sub) ->
            val sel = s.seniorMode == senior
            val shape = RoundedCornerShape(28.dp)
            Row(
                Modifier
                    .staggerIn(active, i + 2)
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
                    .pressable({
                        s.seniorMode = senior
                        s.naturalIcons = senior
                    }, scaleDown = 0.98f)
                    .clip(shape)
                    .background(t.surface)
                    .border(if (sel) 2.5.dp else 0.5.dp, if (sel) t.accent else t.line, shape)
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(t.surfaceHigh),
                    contentAlignment = Alignment.Center
                ) { KIconView(if (senior) KIcon.Eye else KIcon.Contrast, tint = t.accent, dp = 28.dp) }
                Spacer(Modifier.width(18.dp))
                Column(Modifier.weight(1f)) {
                    KText(title, size = 19.sp, weight = FW.Medium)
                    Spacer(Modifier.height(6.dp))
                    KText(sub, size = 14.sp, color = t.muted, lineHeight = 20.sp)
                }
                if (sel) {
                    Box(
                        Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(t.accent),
                        contentAlignment = Alignment.Center
                    ) { KIconView(KIcon.Check, tint = t.onAccent, dp = 15.dp) }
                }
            }
        }
    }
}

@Composable
private fun PermissionsPage(active: Boolean) {
    val t = LocalVela.current
    val context = LocalContext.current
    val tick = LocalResumeTick.current
    val calendarLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    val calendarOk = remember(tick) { Permissions.calendar(context) }
    val writeOk = remember(tick) { Permissions.writeSettings(context) }
    val accessOk = remember(tick) { Permissions.accessibility(context) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        PageTitle("A few optional permissions", "Everything here is optional. Vela works without it.", active)
        PermCard(KIcon.Calendar, "Calendar", "Show your next event on the home screen.", calendarOk, Modifier.staggerIn(active, 2)) {
            calendarLauncher.launch(Manifest.permission.READ_CALENDAR)
        }
        PermCard(KIcon.Sun, "Display settings", "Brightness and auto-rotate inside Quick tools.", writeOk, Modifier.staggerIn(active, 3)) {
            Permissions.openWriteSettings(context)
        }
        PermCard(KIcon.Lock, "Accessibility", "Double tap to lock and screenshots. Vela never reads your screen.", accessOk, Modifier.staggerIn(active, 4)) {
            Permissions.openAccessibility(context)
        }
        Spacer(Modifier.height(6.dp))
        KText(
            "Vela has no internet permission. Nothing you do ever leaves your phone.",
            size = 13.sp,
            color = t.muted,
            lineHeight = 18.sp,
            modifier = Modifier.staggerIn(active, 5).padding(horizontal = 4.dp)
        )
    }
}

@Composable
private fun PermCard(icon: KIcon, title: String, sub: String, ok: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val t = LocalVela.current
    val scale = remember { Animatable(1f) }
    LaunchedEffect(ok) {
        if (ok) {
            scale.snapTo(0.6f)
            scale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 380f))
        }
    }
    Row(
        modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(t.surface)
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        KIconView(icon, tint = t.accent, dp = 26.dp)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            KText(title, size = 17.sp, weight = FW.Medium)
            Spacer(Modifier.height(3.dp))
            KText(sub, size = 13.sp, color = t.muted, lineHeight = 18.sp)
        }
        Spacer(Modifier.width(12.dp))
        if (ok) {
            Box(
                Modifier
                    .graphicsLayer {
                        scaleX = scale.value
                        scaleY = scale.value
                    }
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(t.accent),
                contentAlignment = Alignment.Center
            ) { KIconView(KIcon.Check, tint = t.onAccent, dp = 18.dp) }
        } else {
            Box(
                Modifier
                    .pressable(onClick)
                    .clip(RoundedCornerShape(18.dp))
                    .background(t.surfaceHigh)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) { KText("Allow", size = 14.sp, weight = FW.Medium) }
        }
    }
}

@Composable
private fun FinishPage(active: Boolean) {
    val t = LocalVela.current
    val context = LocalContext.current
    val tick = LocalResumeTick.current
    val homeLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {}
    val homeOk = remember(tick) { Permissions.isDefaultHome(context) }
    val pulse = rememberInfiniteTransition(label = "pulse")
    val ring by pulse.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
        label = "ring"
    )
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(Modifier.size(150.dp).staggerIn(active, 0), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val r = size.minDimension / 2f
                drawCircle(t.accent.copy(alpha = (1f - ring) * 0.5f), r * (0.55f + 0.45f * ring), center, style = androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
                drawCircle(t.accent, r * 0.52f, center)
            }
            KIconView(KIcon.Check, tint = t.onAccent, dp = 44.dp)
        }
        Spacer(Modifier.height(30.dp))
        KText("You're all set", size = 36.sp, weight = FW.Light, modifier = Modifier.staggerIn(active, 1))
        Spacer(Modifier.height(10.dp))
        KText(
            "100% no ads. No trackers.\nYour data never leaves your phone.",
            size = 16.sp,
            color = t.muted,
            align = TextAlign.Center,
            lineHeight = 23.sp,
            modifier = Modifier.staggerIn(active, 2)
        )
        Spacer(Modifier.height(30.dp))
        Box(Modifier.staggerIn(active, 3)) {
            if (homeOk) {
                Pill("Vela is your home app")
            } else {
                KButton(
                    "Make Vela my home",
                    { homeLauncher.launch(Permissions.homeIntent(context)) },
                    Modifier.width(240.dp),
                    filled = false
                )
            }
        }
    }
}
