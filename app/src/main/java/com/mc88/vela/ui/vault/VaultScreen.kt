package com.mc88.vela.ui.vault

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mc88.vela.data.AppInfo
import com.mc88.vela.system.Pin
import com.mc88.vela.ui.components.AppGlyph
import com.mc88.vela.ui.components.KButton
import com.mc88.vela.ui.components.KIcon
import com.mc88.vela.ui.components.KIconButton
import com.mc88.vela.ui.components.KIconView
import com.mc88.vela.ui.components.KText
import com.mc88.vela.ui.components.pressable
import com.mc88.vela.ui.theme.FW
import com.mc88.vela.ui.theme.LocalVela
import com.mc88.vela.ui.theme.LocalSettings
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun VaultOverlay(
    apps: List<AppInfo>,
    pending: AppInfo?,
    onPendingDone: () -> Unit,
    onClose: () -> Unit,
    onLaunch: (AppInfo, Rect) -> Unit
) {
    val t = LocalVela.current
    val s = LocalSettings.current
    var unlocked by remember { mutableStateOf(false) }
    var justCreated by remember { mutableStateOf(false) }
    Box(
        Modifier
            .fillMaxSize()
            .background(t.bg)
            .pointerInput(Unit) { detectTapGestures { } }
    ) {
        if (justCreated) {
            PinCreated(
                pin = s.pin,
                onContinue = {
                    justCreated = false
                    if (pending != null) onPendingDone() else unlocked = true
                }
            )
        } else if (!unlocked) {
            PinPad(
                creating = s.pinHash.isEmpty(),
                pendingLabel = pending?.label,
                onClose = onClose,
                onVerified = { unlocked = true },
                onCreated = { justCreated = true }
            )
        } else {
            VaultList(apps, onClose, onLaunch, onChangePin = {
                s.pinHash = ""
                s.pin = ""
                unlocked = false
            })
        }
    }
}

@Composable
private fun PinPad(
    creating: Boolean,
    pendingLabel: String?,
    onClose: () -> Unit,
    onVerified: () -> Unit,
    onCreated: () -> Unit
) {
    val t = LocalVela.current
    val s = LocalSettings.current
    var entry by remember { mutableStateOf("") }
    var first by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf("") }
    val shake = remember { Animatable(0f) }
    var askReset by remember { mutableStateOf(false) }

    LaunchedEffect(entry) {
        if (entry.length == 4) {
            delay(140)
            if (creating) {
                if (first == null) {
                    first = entry
                    entry = ""
                    message = ""
                } else if (first == entry) {
                    s.pinHash = Pin.hash(entry)
                    s.pin = entry
                    onCreated()
                } else {
                    message = "PINs did not match. Start again."
                    first = null
                    entry = ""
                    repeat(3) {
                        shake.animateTo(16f, tween(45))
                        shake.animateTo(-16f, tween(45))
                    }
                    shake.animateTo(0f, tween(45))
                }
            } else {
                if (Pin.hash(entry) == s.pinHash) {
                    onVerified()
                } else {
                    message = "Wrong PIN"
                    entry = ""
                    repeat(3) {
                        shake.animateTo(16f, tween(45))
                        shake.animateTo(-16f, tween(45))
                    }
                    shake.animateTo(0f, tween(45))
                }
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth().padding(top = 8.dp)) {
            KIconButton(KIcon.Back, onClick = onClose)
        }
        Spacer(Modifier.weight(1f))
        KIconView(KIcon.Lock, tint = t.accent, dp = 34.dp)
        Spacer(Modifier.height(18.dp))
        KText(
            if (creating) (if (first == null) "Create a PIN" else "Confirm your PIN") else "Hidden apps",
            size = 28.sp,
            weight = FW.Light
        )
        Spacer(Modifier.height(6.dp))
        KText(
            when {
                message.isNotEmpty() -> message
                creating && pendingLabel != null && first == null -> "Choose four digits to hide $pendingLabel"
                creating -> "Four digits. It protects your hidden apps."
                else -> "Enter your PIN"
            },
            size = 14.sp,
            color = if (message.isNotEmpty()) t.accent else t.muted,
            align = TextAlign.Center
        )
        Spacer(Modifier.height(30.dp))
        Row(
            Modifier.offset { IntOffset(shake.value.roundToInt(), 0) },
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            for (i in 0 until 4) {
                Box(
                    Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(if (i < entry.length) t.accent else t.surfaceHigh)
                )
            }
        }
        Spacer(Modifier.height(36.dp))
        val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "", "0", "del")
        keys.chunked(3).forEach { row ->
            Row(Modifier.padding(vertical = 7.dp), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                row.forEach { k ->
                    if (k.isEmpty()) {
                        Spacer(Modifier.size(74.dp))
                    } else {
                        Box(
                            Modifier
                                .pressable({
                                    if (k == "del") {
                                        if (entry.isNotEmpty()) entry = entry.dropLast(1)
                                    } else if (entry.length < 4) entry += k
                                }, scaleDown = 0.9f)
                                .size(74.dp)
                                .clip(CircleShape)
                                .background(if (k == "del") t.bg else t.surface),
                            contentAlignment = Alignment.Center
                        ) {
                            if (k == "del") KIconView(KIcon.Back, tint = t.muted, dp = 24.dp)
                            else KText(k, size = 28.sp, weight = FW.Light)
                        }
                    }
                }
            }
        }
        if (!creating) {
            Spacer(Modifier.height(10.dp))
            Box(
                Modifier
                    .pressable({ askReset = true })
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) { KText("Forgot your PIN?", size = 15.sp, color = t.muted) }
        }
        Spacer(Modifier.weight(1.2f))
    }
    if (askReset) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.6f))
                .pointerInput(Unit) { detectTapGestures { askReset = false } },
            contentAlignment = Alignment.Center
        ) {
            Column(
                Modifier
                    .padding(28.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(t.surface)
                    .pointerInput(Unit) { detectTapGestures { } }
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                KText("Reset your PIN?", size = 22.sp, weight = FW.Medium)
                Spacer(Modifier.height(10.dp))
                KText(
                    "Your hidden apps will become visible again so you never lose them. You can hide them again with a new PIN.",
                    size = 14.sp,
                    color = t.muted,
                    align = TextAlign.Center,
                    lineHeight = 20.sp
                )
                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KButton("Cancel", { askReset = false }, Modifier.weight(1f), filled = false)
                    KButton("Reset", {
                        s.resetPin()
                        askReset = false
                        entry = ""
                        first = null
                        message = ""
                    }, Modifier.weight(1f))
                }
            }
        }
    }
    }
}

@Composable
private fun PinCreated(pin: String, onContinue: () -> Unit) {
    val t = LocalVela.current
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(1f))
        KIconView(KIcon.Check, tint = t.accent, dp = 40.dp)
        Spacer(Modifier.height(18.dp))
        KText("Your PIN is ready", size = 28.sp, weight = FW.Light)
        Spacer(Modifier.height(8.dp))
        KText(
            "Remember it. You can see it again inside the vault.",
            size = 14.sp,
            color = t.muted,
            align = TextAlign.Center
        )
        Spacer(Modifier.height(32.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            pin.forEach { d ->
                Box(
                    Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(t.surface),
                    contentAlignment = Alignment.Center
                ) { KText(d.toString(), size = 32.sp, weight = FW.Light, color = t.accent) }
            }
        }
        Spacer(Modifier.weight(1f))
        KButton("Continue", onContinue, Modifier.fillMaxWidth())
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun VaultList(
    apps: List<AppInfo>,
    onClose: () -> Unit,
    onLaunch: (AppInfo, Rect) -> Unit,
    onChangePin: () -> Unit
) {
    val t = LocalVela.current
    val s = LocalSettings.current
    var adding by remember { mutableStateOf(false) }
    val hiddenIds = s.hidden
    val hiddenApps = apps.filter { it.id in hiddenIds }
    val others = apps.filter { it.id !in hiddenIds }
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            KIconButton(KIcon.Back, onClick = onClose)
            Spacer(Modifier.width(6.dp))
            KText(if (adding) "Choose apps to hide" else "Hidden apps", size = 26.sp, weight = FW.Light)
        }
        if (!adding) PinCard()
        LazyColumn(Modifier.weight(1f).padding(horizontal = 20.dp)) {
            if (adding) {
                items(others, key = { it.id }) { app ->
                    AppRow(app, "Hide", onClick = { s.hideApp(app.id) }, onAction = { s.hideApp(app.id) })
                }
            } else {
                if (hiddenApps.isEmpty()) {
                    item {
                        Column(Modifier.fillMaxWidth().padding(top = 80.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            KIconView(KIcon.EyeOff, tint = t.muted, dp = 40.dp)
                            Spacer(Modifier.height(16.dp))
                            KText("Nothing hidden yet", size = 18.sp, weight = FW.Medium)
                            Spacer(Modifier.height(6.dp))
                            KText(
                                "Hidden apps vanish from your home, drawer and search. Only this vault can open them.",
                                size = 14.sp,
                                color = t.muted,
                                align = TextAlign.Center
                            )
                        }
                    }
                } else {
                    items(hiddenApps, key = { it.id }) { app ->
                        AppRow(app, "Unhide", onClick = { onLaunch(app, Rect.Zero) }, onAction = { s.unhideApp(app.id) })
                    }
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!adding) KButton("Change PIN", onChangePin, Modifier.weight(1f), filled = false)
            KButton(if (adding) "Done" else "Add apps", { adding = !adding }, Modifier.weight(1f))
        }
    }
}

@Composable
private fun AppRow(app: AppInfo, action: String, onClick: () -> Unit, onAction: () -> Unit) {
    val t = LocalVela.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .pressable(onClick, scaleDown = 0.985f)
            .clip(RoundedCornerShape(22.dp))
            .background(t.surface)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppGlyph(app, 44.dp)
        Spacer(Modifier.width(14.dp))
        KText(app.label, size = 16.sp, maxLines = 1, modifier = Modifier.weight(1f))
        Box(
            Modifier
                .pressable(onAction)
                .clip(RoundedCornerShape(16.dp))
                .background(t.surfaceHigh)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            KText(action, size = 13.sp, weight = FW.Medium)
        }
    }
}

@Composable
private fun PinCard() {
    val t = LocalVela.current
    val s = LocalSettings.current
    var shown by remember { mutableStateOf(false) }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(t.surface)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        KIconView(KIcon.Lock, tint = t.accent, dp = 22.dp)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            KText("Your PIN", size = 13.sp, color = t.muted)
            KText(
                if (s.pin.isEmpty()) "Not saved. Change PIN to set it again." else if (shown) s.pin.toCharArray().joinToString("  ") else "•  •  •  •",
                size = 20.sp,
                weight = FW.Medium
            )
        }
        if (s.pin.isNotEmpty()) {
            KIconButton(if (shown) KIcon.EyeOff else KIcon.Eye, onClick = { shown = !shown })
        }
    }
}
