package com.mc88.vela.ui.folders

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mc88.vela.data.AppInfo
import com.mc88.vela.data.Folder
import com.mc88.vela.ui.components.AppItem
import com.mc88.vela.ui.components.KButton
import com.mc88.vela.ui.components.KIcon
import com.mc88.vela.ui.components.KIconView
import com.mc88.vela.ui.components.KText
import com.mc88.vela.ui.components.pressable
import com.mc88.vela.ui.theme.FW
import com.mc88.vela.ui.theme.LocalFonts
import com.mc88.vela.ui.theme.LocalVela
import com.mc88.vela.ui.theme.LocalSettings
import kotlinx.coroutines.delay

@Composable
fun FolderOverlay(
    folder: Folder,
    apps: List<AppInfo>,
    focusName: Boolean,
    onClose: () -> Unit,
    onLaunch: (AppInfo, Rect) -> Unit,
    onMenu: (AppInfo) -> Unit,
    onRename: (String) -> Unit,
    onDissolve: () -> Unit
) {
    val t = LocalVela.current
    val s = LocalSettings.current
    val fonts = LocalFonts.current
    val focus = remember { FocusRequester() }
    val shape = RoundedCornerShape(36.dp)
    LaunchedEffect(focusName) {
        if (focusName) {
            delay(350)
            runCatching { focus.requestFocus() }
        }
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .pointerInput(Unit) { detectTapGestures { onClose() } }
            .statusBarsPadding()
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(t.bg)
                .border(0.5.dp, t.line, shape)
                .pointerInput(Unit) { detectTapGestures { } }
                .padding(horizontal = 14.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box {
                    if (folder.name.isEmpty()) KText("Folder name", size = 26.sp, weight = FW.Light, color = t.muted)
                    BasicTextField(
                        value = folder.name,
                        onValueChange = onRename,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = t.ink,
                            fontSize = 26.sp,
                            fontFamily = fonts[FW.Light],
                            textAlign = TextAlign.Center
                        ),
                        cursorBrush = SolidColor(t.accent),
                        modifier = Modifier.focusRequester(focus)
                    )
                }
                Spacer(Modifier.width(10.dp))
                KIconView(KIcon.Folder, tint = t.muted, dp = 20.dp)
            }
            Spacer(Modifier.height(16.dp))
            val cols = s.uiColumns
            apps.chunked(cols).forEach { row ->
                Row(Modifier.fillMaxWidth()) {
                    row.forEach { app -> AppItem(app, s.uiLabels, onLaunch, onMenu, Modifier.weight(1f)) }
                    repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                KButton("Dissolve", onDissolve, Modifier.weight(1f), filled = false)
                KButton("Done", onClose, Modifier.weight(1f))
            }
        }
    }
}
