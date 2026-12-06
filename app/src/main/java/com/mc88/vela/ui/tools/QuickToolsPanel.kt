package com.mc88.vela.ui.tools

import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mc88.vela.system.QuickToolsController
import com.mc88.vela.ui.components.KIcon
import com.mc88.vela.ui.components.KIconButton
import com.mc88.vela.ui.components.KIconView
import com.mc88.vela.ui.components.KSlider
import com.mc88.vela.ui.components.KText
import com.mc88.vela.ui.components.pressable
import com.mc88.vela.ui.theme.FW
import com.mc88.vela.ui.theme.LocalVela
import com.mc88.vela.ui.theme.LocalResumeTick
import kotlinx.coroutines.delay

private class Tile(
    val icon: KIcon,
    val label: String,
    val active: Boolean,
    val sub: String,
    val action: () -> Unit
)

@Composable
fun QuickToolsPanel(
    progress: () -> Float,
    controller: QuickToolsController,
    onDrag: (Float) -> Unit,
    onDragStop: (Float) -> Unit,
    onClose: () -> Unit,
    onSettings: () -> Unit,
    onScreenshot: () -> Unit,
    onLock: () -> Unit
) {
    val t = LocalVela.current
    val context = LocalContext.current
    LocalResumeTick.current
    var panelH by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            controller.refresh()
            delay(900)
        }
    }
    val canWrite = Settings.System.canWrite(context)
    fun onOff(b: Boolean) = if (b) "On" else "Off"
    val tiles = listOf(
        Tile(KIcon.Torch, "Torch", controller.torchOn, onOff(controller.torchOn)) { controller.toggleTorch() },
        Tile(KIcon.Wifi, "Wi-Fi", controller.wifi, onOff(controller.wifi)) { controller.openInternet(); onClose() },
        Tile(KIcon.Bluetooth, "Bluetooth", controller.bluetooth, onOff(controller.bluetooth)) { controller.openBluetooth(); onClose() },
        Tile(KIcon.Data, "Mobile data", false, "Settings") { controller.openMobileData(); onClose() },
        Tile(KIcon.Airplane, "Airplane", controller.airplane, onOff(controller.airplane)) { controller.openAirplane(); onClose() },
        Tile(KIcon.Silent, "Silent", controller.silent, onOff(controller.silent)) { controller.toggleSilent() },
        Tile(KIcon.Rotate, "Auto-rotate", controller.rotate, onOff(controller.rotate)) { controller.toggleRotate() },
        Tile(KIcon.Screenshot, "Screenshot", false, "Capture") { onScreenshot() },
        Tile(KIcon.Location, "Location", false, "Settings") { controller.openLocation(); onClose() },
        Tile(KIcon.Lock, "Lock screen", false, "Now") { onLock() }
    )

    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = progress() }
                .background(Color.Black.copy(alpha = 0.5f))
                .pointerInput(Unit) { detectTapGestures { onClose() } }
        )
        Column(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .onSizeChanged { panelH = it.height }
                .graphicsLayer {
                    translationY = -(1f - progress()) * (panelH + 80f)
                    alpha = if (panelH == 0) 0f else 1f
                }
                .draggable(
                    state = rememberDraggableState { onDrag(it) },
                    orientation = Orientation.Vertical,
                    onDragStopped = { onDragStop(it) }
                )
                .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                .background(t.bg)
                .pointerInput(Unit) { detectTapGestures { } }
                .statusBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(top = 12.dp, bottom = 10.dp)
        ) {
            Row(Modifier.fillMaxWidth().padding(start = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                KText("Quick tools", size = 24.sp, weight = FW.Light, modifier = Modifier.weight(1f))
                KIconButton(KIcon.Sliders, onClick = onSettings, filled = true)
            }
            Spacer(Modifier.height(14.dp))
            tiles.chunked(2).forEach { row ->
                Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { tile -> TileView(tile, Modifier.weight(1f)) }
                }
            }
            Spacer(Modifier.height(2.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(t.surface)
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                KIconView(KIcon.Sun, tint = t.accent, dp = 22.dp)
                Spacer(Modifier.width(14.dp))
                if (canWrite) {
                    KSlider(
                        value = controller.brightness.toFloat(),
                        onChange = { controller.applyBrightness(it.toInt()) },
                        range = 1f..255f,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Box(
                        Modifier
                            .weight(1f)
                            .pressable({ com.mc88.vela.system.Permissions.openWriteSettings(context) }, scaleDown = 0.98f)
                            .padding(vertical = 10.dp)
                    ) {
                        KText("Allow brightness control", size = 15.sp, color = t.muted)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Box(
                Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(t.muted.copy(alpha = 0.5f))
            )
        }
    }
}

@Composable
private fun TileView(tile: Tile, modifier: Modifier) {
    val t = LocalVela.current
    val bg by animateColorAsState(if (tile.active) t.accent else t.surface, label = "tileBg")
    val fg by animateColorAsState(if (tile.active) t.onAccent else t.ink, label = "tileFg")
    val sub by animateColorAsState(if (tile.active) t.onAccent.copy(alpha = 0.7f) else t.muted, label = "tileSub")
    Row(
        modifier
            .pressable(tile.action, scaleDown = 0.95f)
            .height(68.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(bg)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        KIconView(tile.icon, tint = fg, dp = 24.dp)
        Spacer(Modifier.width(12.dp))
        Column {
            KText(tile.label, size = 14.sp, weight = FW.Medium, color = fg, maxLines = 1)
            KText(tile.sub, size = 12.sp, color = sub, maxLines = 1)
        }
    }
}
