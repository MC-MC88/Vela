package com.mc88.vela.ui.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.scrollBy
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mc88.vela.ui.components.KIcon
import com.mc88.vela.ui.components.KIconButton
import com.mc88.vela.ui.components.KText
import com.mc88.vela.ui.components.pressable
import com.mc88.vela.ui.home.HomeCell
import com.mc88.vela.ui.home.cellKey
import com.mc88.vela.ui.home.layoutPages
import com.mc88.vela.ui.theme.LocalSettings
import com.mc88.vela.ui.theme.LocalVela
import kotlinx.coroutines.delay

@Composable
fun PagesScreen(cells: List<HomeCell>, onClose: () -> Unit) {
    val t = LocalVela.current
    val s = LocalSettings.current
    val haptics = LocalHapticFeedback.current
    val scroll = rememberScrollState()
    val cap = maxOf(1, s.pageCap)
    val pages = layoutPages(cells, cap, s.pageMap, s.pageExtra)
    var picked by remember { mutableStateOf<String?>(null) }
    var dragging by remember { mutableStateOf<String?>(null) }
    var pointer by remember { mutableStateOf(Offset.Zero) }
    var viewport by remember { mutableStateOf(Rect.Zero) }
    val bounds = remember { HashMap<Int, Rect>() }

    fun label(cell: HomeCell): String = when (cell) {
        is HomeCell.AppCell -> cell.app.label
        is HomeCell.FolderCell -> "📁 " + cell.folder.name
    }

    fun move(key: String, target: Int) {
        val map = HashMap<String, Int>()
        pages.forEachIndexed { index, list -> list.forEach { map[cellKey(it)] = index + 1 } }
        map[key] = target
        s.pageMapRaw = map.entries.joinToString(";") { it.key + "=" + it.value }
        s.pageExtra = maxOf(s.pageExtra, pages.size)
        picked = null
    }

    fun pageAt(point: Offset): Int? = bounds.entries.firstOrNull { it.value.contains(point) }?.key

    fun drop() {
        val key = dragging
        val target = pageAt(pointer)
        dragging = null
        if (key == null || target == null) return
        val from = pages.indexOfFirst { list -> list.any { cellKey(it) == key } }
        if (from != target && pages[target].size < cap) move(key, target + 1)
    }

    LaunchedEffect(dragging != null) {
        while (dragging != null) {
            if (pointer.y < viewport.top + 110f) scroll.scrollBy(-22f)
            else if (pointer.y > viewport.bottom - 110f) scroll.scrollBy(22f)
            delay(16)
        }
    }

    val labelOf = HashMap<String, String>()
    cells.forEach { labelOf[cellKey(it)] = label(it) }

    Box(Modifier.fillMaxSize().background(t.bg)) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                KIconButton(KIcon.Back, onClick = onClose, filled = true)
                Spacer(Modifier.width(14.dp))
                KText("Pages", size = 30.sp, weight = FontWeight.Light)
            }
            Column(
                Modifier
                    .weight(1f)
                    .onGloballyPositioned { viewport = it.boundsInRoot() }
                    .verticalScroll(scroll)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                KText(
                    "Press and hold an app, then drag it to another page. You can also tap an app, then tap Move here.",
                    size = 15.sp,
                    color = t.muted
                )
                pages.forEachIndexed { index, list ->
                    val chosen = picked
                    val here = chosen != null && list.any { cellKey(it) == chosen }
                    val hover = dragging != null && pageAt(pointer) == index
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .onGloballyPositioned { bounds[index] = it.boundsInRoot() }
                            .clip(RoundedCornerShape(24.dp))
                            .background(if (hover) t.surfaceHigh else t.surface)
                            .then(if (hover) Modifier.border(2.dp, if (list.size < cap) t.accent else t.muted, RoundedCornerShape(24.dp)) else Modifier)
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            KText("Page ${index + 1}", size = 18.sp, weight = FontWeight.Medium, modifier = Modifier.weight(1f))
                            if (hover && list.size >= cap) KText("Full", size = 14.sp, color = t.muted)
                            else KText("${list.size}/$cap", size = 14.sp, color = t.muted)
                        }
                        if (chosen != null && !here && list.size < cap && dragging == null) {
                            Spacer(Modifier.height(10.dp))
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(t.accent)
                                    .pressable({ move(chosen, index + 1) })
                                    .padding(horizontal = 16.dp, vertical = 9.dp)
                            ) {
                                KText("Move here", size = 15.sp, weight = FontWeight.Medium, color = t.onAccent)
                            }
                        }
                        if (list.isEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            KText("Empty", size = 15.sp, color = t.muted)
                        }
                        list.forEach { cell ->
                            val cellId = cellKey(cell)
                            key(cellId) {
                                var coords by remember { mutableStateOf<LayoutCoordinates?>(null) }
                                Box(
                                    Modifier
                                        .padding(top = 6.dp)
                                        .fillMaxWidth()
                                        .alpha(if (dragging == cellId) 0.3f else 1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (picked == cellId) t.accent else t.surfaceHigh)
                                        .onGloballyPositioned { coords = it }
                                        .pointerInput(cellId) {
                                            detectTapGestures(onTap = { picked = if (picked == cellId) null else cellId })
                                        }
                                        .pointerInput(cellId) {
                                            detectDragGesturesAfterLongPress(
                                                onDragStart = { start ->
                                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    picked = null
                                                    dragging = cellId
                                                    pointer = coords?.localToRoot(start) ?: Offset.Zero
                                                },
                                                onDrag = { change, amount ->
                                                    change.consume()
                                                    pointer += amount
                                                },
                                                onDragEnd = { drop() },
                                                onDragCancel = { dragging = null }
                                            )
                                        }
                                        .padding(horizontal = 14.dp, vertical = 12.dp)
                                ) {
                                    KText(label(cell), size = 16.sp, color = if (picked == cellId) t.onAccent else t.ink, maxLines = 1)
                                }
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(22.dp))
                            .background(t.accent)
                            .pressable({ s.pageExtra = pages.size + 1 })
                            .padding(horizontal = 18.dp, vertical = 11.dp)
                    ) {
                        KText("Add page", size = 15.sp, weight = FontWeight.Medium, color = t.onAccent)
                    }
                    if (pages.isNotEmpty() && pages.last().isEmpty()) {
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(22.dp))
                                .background(t.surface)
                                .pressable({ s.pageExtra = pages.size - 1 })
                                .padding(horizontal = 18.dp, vertical = 11.dp)
                        ) {
                            KText("Remove empty page", size = 15.sp, color = t.ink)
                        }
                    }
                }
                Box(
                    Modifier
                        .clip(RoundedCornerShape(22.dp))
                        .background(t.surface)
                        .pressable({
                            s.pageMapRaw = ""
                            s.pageExtra = 0
                            picked = null
                        })
                        .padding(horizontal = 18.dp, vertical = 11.dp)
                ) {
                    KText("Back to automatic pages", size = 15.sp, color = t.ink)
                }
                Spacer(Modifier.height(24.dp))
            }
        }
        val ghost = dragging
        if (ghost != null) {
            Box(
                Modifier
                    .offset { IntOffset((pointer.x - 120.dp.toPx()).toInt(), (pointer.y - 26.dp.toPx()).toInt()) }
                    .width(240.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(t.accent)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                KText(labelOf[ghost] ?: "", size = 16.sp, weight = FontWeight.Medium, color = t.onAccent, maxLines = 1)
            }
        }
    }
}
