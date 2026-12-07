package com.mc88.vela.ui.arrange

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.mc88.vela.data.AppInfo
import com.mc88.vela.data.sortApps
import com.mc88.vela.ui.components.AppGlyph
import com.mc88.vela.ui.components.KButton
import com.mc88.vela.ui.components.KChip
import com.mc88.vela.ui.components.KIcon
import com.mc88.vela.ui.components.KIconButton
import com.mc88.vela.ui.components.KIconView
import com.mc88.vela.ui.components.KText
import com.mc88.vela.ui.theme.FW
import com.mc88.vela.ui.theme.LocalVela
import com.mc88.vela.ui.theme.LocalSettings

private fun <T> swap(list: List<T>, a: Int, b: Int): List<T> {
    val m = list.toMutableList()
    val x = m[a]
    m[a] = m[b]
    m[b] = x
    return m
}

@Composable
fun ArrangeScreen(apps: List<AppInfo>, onClose: () -> Unit) {
    val t = LocalVela.current
    val s = LocalSettings.current
    var tab by remember { mutableIntStateOf(0) }
    val byId = remember(apps) { apps.associateBy { it.id } }
    val items = when (tab) {
        0 -> sortApps(apps, s.sortMode, s.appOrder)
        1 -> s.favorites.mapNotNull { byId[it] }
        else -> s.dock.mapNotNull { byId[it] }
    }
    Column(
        Modifier
            .fillMaxSize()
            .background(t.bg)
            .pointerInput(Unit) { detectTapGestures { } }
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 20.dp, top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            KIconButton(KIcon.Back, onClick = onClose, filled = true)
            Spacer(Modifier.width(14.dp))
            KText("Arrange apps", size = 28.sp, weight = FW.Light)
        }
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KChip("All apps", tab == 0, { tab = 0 }, Modifier.weight(1f))
            KChip("Favorites", tab == 1, { tab = 1 }, Modifier.weight(1f))
            KChip("Dock", tab == 2, { tab = 2 }, Modifier.weight(1f))
        }
        KText(
            "Hold the handle on the right and drag to move an app.",
            size = 13.sp,
            color = t.muted,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
        )
        if (items.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth().padding(top = 60.dp), contentAlignment = Alignment.TopCenter) {
                KText(
                    if (tab == 1) "Pin apps to home to arrange them here." else "Nothing here yet.",
                    size = 15.sp,
                    color = t.muted
                )
            }
        } else {
            DragList(
                source = items,
                onReorder = { ids ->
                    when (tab) {
                        0 -> {
                            s.sortMode = "custom"
                            s.appOrder = ids
                        }
                        1 -> {
                            s.favorites = ids
                        }
                        else -> {
                            s.dock = ids
                        }
                    }
                },
                modifier = Modifier.weight(1f)
            )
        }
        if (tab == 0) {
            Box(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                KButton("Reset to A–Z", { s.sortMode = "alpha" }, Modifier.fillMaxWidth(), filled = false)
            }
        }
    }
}

@Composable
private fun DragList(source: List<AppInfo>, onReorder: (List<String>) -> Unit, modifier: Modifier) {
    val t = LocalVela.current
    val rowPx = with(LocalDensity.current) { 68.dp.toPx() }
    var local by remember(source) { mutableStateOf(source) }
    var dragIndex by remember { mutableIntStateOf(-1) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    LazyColumn(modifier.padding(horizontal = 20.dp)) {
        items(local, key = { it.id }) { app ->
            val dragging = dragIndex >= 0 && local.getOrNull(dragIndex)?.id == app.id
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .zIndex(if (dragging) 1f else 0f)
                    .graphicsLayer { translationY = if (dragging) dragOffset else 0f }
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (dragging) t.surfaceHigh else t.bg)
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppGlyph(app, 46.dp)
                Spacer(Modifier.width(16.dp))
                KText(app.label, size = 16.sp, maxLines = 1, modifier = Modifier.weight(1f))
                Box(
                    Modifier
                        .size(56.dp)
                        .pointerInput(app.id) {
                            detectDragGestures(
                                onDragStart = {
                                    dragIndex = local.indexOfFirst { it.id == app.id }
                                    dragOffset = 0f
                                },
                                onDragEnd = {
                                    dragIndex = -1
                                    dragOffset = 0f
                                    onReorder(local.map { it.id })
                                },
                                onDragCancel = {
                                    dragIndex = -1
                                    dragOffset = 0f
                                },
                                onDrag = { change, amount ->
                                    change.consume()
                                    dragOffset += amount.y
                                    var i = dragIndex
                                    while (i >= 0 && dragOffset > rowPx * 0.5f && i < local.lastIndex) {
                                        local = swap(local, i, i + 1)
                                        i++
                                        dragOffset -= rowPx
                                    }
                                    while (i >= 0 && dragOffset < -rowPx * 0.5f && i > 0) {
                                        local = swap(local, i, i - 1)
                                        i--
                                        dragOffset += rowPx
                                    }
                                    dragIndex = i
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    KIconView(KIcon.Drag, tint = t.muted, dp = 24.dp)
                }
            }
        }
    }
}
