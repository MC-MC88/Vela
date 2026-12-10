package com.mc88.vela.ui.home

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mc88.vela.data.AppInfo
import com.mc88.vela.data.Folder
import com.mc88.vela.ui.components.AppItem
import com.mc88.vela.ui.components.FolderItem
import com.mc88.vela.ui.components.KIcon
import com.mc88.vela.ui.components.KIconView
import com.mc88.vela.ui.components.KText
import com.mc88.vela.ui.components.pressable
import com.mc88.vela.ui.theme.LocalVela
import com.mc88.vela.ui.theme.LocalSettings

fun cellKey(cell: HomeCell): String = when (cell) {
    is HomeCell.AppCell -> cell.app.id
    is HomeCell.FolderCell -> "folder:" + cell.folder.id
}

fun layoutPages(cells: List<HomeCell>, cap: Int, map: Map<String, Int>, extra: Int): List<List<HomeCell>> {
    val wanted = maxOf(extra, map.values.maxOrNull() ?: 0)
    val buckets = MutableList(wanted) { mutableListOf<HomeCell>() }
    val loose = ArrayList<HomeCell>()
    for (cell in cells) {
        val n = map[cellKey(cell)]
        if (n != null && n >= 1 && n <= buckets.size && buckets[n - 1].size < cap) buckets[n - 1].add(cell) else loose.add(cell)
    }
    for (cell in loose) {
        val target = buckets.firstOrNull { it.size < cap } ?: mutableListOf<HomeCell>().also { buckets.add(it) }
        target.add(cell)
    }
    return buckets
}

sealed class HomeCell {
    class AppCell(val app: AppInfo) : HomeCell()
    class FolderCell(val folder: Folder, val apps: List<AppInfo>) : HomeCell()
}

@Composable
private fun CellView(
    cell: HomeCell,
    onLaunch: (AppInfo, Rect) -> Unit,
    onMenu: (AppInfo) -> Unit,
    onFolder: (Folder) -> Unit,
    modifier: Modifier
) {
    val s = LocalSettings.current
    when (cell) {
        is HomeCell.AppCell -> AppItem(cell.app, s.uiLabels, onLaunch, onMenu, modifier)
        is HomeCell.FolderCell -> FolderItem(cell.folder, cell.apps, s.uiLabels, { onFolder(cell.folder) }, modifier)
    }
}

@Composable
fun HomeLayer(
    favCells: List<HomeCell>,
    pageCells: List<HomeCell>,
    dock: List<AppInfo>,
    homeSignal: Int,
    onLaunch: (AppInfo, Rect) -> Unit,
    onMenu: (AppInfo) -> Unit,
    onFolder: (Folder) -> Unit,
    onClock: () -> Unit,
    onVault: () -> Unit,
    onSearch: () -> Unit,
    onTools: () -> Unit,
    onDoubleTap: () -> Unit,
    onLongPressEmpty: () -> Unit,
    onTapEmpty: () -> Unit
) {
    val s = LocalSettings.current
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(s.doubleTapLock) {
                    detectTapGestures(
                        onDoubleTap = { if (s.doubleTapLock) onDoubleTap() },
                        onLongPress = { onLongPressEmpty() },
                        onTap = { onTapEmpty() }
                    )
                }
        )
        if (s.layoutMode == "home") {
            PagedHome(pageCells, dock, homeSignal, onLaunch, onMenu, onFolder, onClock, onVault, onSearch, onTools)
        } else {
            val extra = if (s.seniorMode) 48.dp else 0.dp
            HomeFace(favCells, true, s.uiIconSize.dp + 118.dp + extra, onLaunch, onMenu, onFolder, onClock, onVault)
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 12.dp)
            ) {
                BottomBar(dock, onLaunch, onMenu, onSearch, onTools)
            }
        }
    }
}

@Composable
private fun BottomBar(
    dock: List<AppInfo>,
    onLaunch: (AppInfo, Rect) -> Unit,
    onMenu: (AppInfo) -> Unit,
    onSearch: () -> Unit,
    onTools: () -> Unit
) {
    val s = LocalSettings.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (s.showSearch || s.showToolsButton) {
            Row(
                Modifier
                    .padding(horizontal = 18.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (s.showSearch) SearchPill(onSearch, Modifier.weight(1f)) else Spacer(Modifier.weight(1f))
                if (s.showToolsButton) ToolsButton(onTools)
            }
            Spacer(Modifier.height(12.dp))
        }
        Dock(dock.take(s.uiDock), onLaunch, onMenu)
    }
}

@Composable
fun SearchPill(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val t = LocalVela.current
    val s = LocalSettings.current
    val shape = RoundedCornerShape(30.dp)
    Row(
        modifier
            .pressable(onClick, scaleDown = 0.98f)
            .height(if (s.seniorMode) 60.dp else 52.dp)
            .clip(shape)
            .background(t.panel)
            .border(0.5.dp, t.line, shape)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        KIconView(KIcon.Search, tint = t.muted, dp = 20.dp)
        Spacer(Modifier.width(12.dp))
        KText("Search apps", size = 16.sp, color = t.muted, maxLines = 1, modifier = Modifier.weight(1f))
        KIconView(KIcon.Grid, tint = t.muted, dp = 20.dp)
    }
}

@Composable
private fun ToolsButton(onClick: () -> Unit) {
    val t = LocalVela.current
    val s = LocalSettings.current
    val d = if (s.seniorMode) 60.dp else 52.dp
    Box(
        Modifier
            .pressable(onClick, scaleDown = 0.92f)
            .size(d)
            .clip(CircleShape)
            .background(t.accent),
        contentAlignment = Alignment.Center
    ) {
        KIconView(KIcon.Sliders, tint = t.onAccent, dp = if (s.seniorMode) 30.dp else 24.dp)
    }
}

@Composable
private fun HomeFace(
    cells: List<HomeCell>,
    showFavorites: Boolean,
    bottomReserve: Dp,
    onLaunch: (AppInfo, Rect) -> Unit,
    onMenu: (AppInfo) -> Unit,
    onFolder: (Folder) -> Unit,
    onClock: () -> Unit,
    onVault: () -> Unit
) {
    val s = LocalSettings.current
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val compact = s.seniorMode && maxHeight < 720.dp
        val rows = if (s.seniorMode) 1 else if (maxHeight > 760.dp) 2 else 1
        val cols = s.uiColumns
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 22.dp)
                .padding(bottom = bottomReserve + navBottom)
        ) {
            Spacer(Modifier.height(18.dp))
            if (s.showClock) ClockView(onTap = onClock, onLong = onVault)
            if (!compact) {
                Spacer(Modifier.height(18.dp))
                WidgetStack()
            }
            Spacer(Modifier.weight(1f))
            if (showFavorites && cells.isNotEmpty()) {
                cells.take(rows * cols).chunked(cols).forEach { row ->
                    Row(Modifier.fillMaxWidth()) {
                        row.forEach { cell -> CellView(cell, onLaunch, onMenu, onFolder, Modifier.weight(1f)) }
                        repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            } else if (showFavorites) {
                KText(
                    "Long-press any app to pin it here",
                    size = 13.sp,
                    color = LocalVela.current.muted,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun Dock(dock: List<AppInfo>, onLaunch: (AppInfo, Rect) -> Unit, onMenu: (AppInfo) -> Unit) {
    val t = LocalVela.current
    val s = LocalSettings.current
    val shape = RoundedCornerShape(32.dp)
    val frame = if (s.dockFrame) Modifier.clip(shape).background(t.panel).border(0.5.dp, t.line, shape) else Modifier
    Row(
        Modifier
            .padding(horizontal = 18.dp)
            .fillMaxWidth()
            .then(frame)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (dock.isEmpty()) {
            Box(Modifier.padding(vertical = 18.dp)) {
                KText("Long-press an app to add it to your dock", size = 13.sp, color = t.muted)
            }
        }
        val dockIcon = if (s.seniorMode) null else when (s.dockSlots) {
            6 -> minOf(s.uiIconSize, 46).dp
            5 -> minOf(s.uiIconSize, 52).dp
            else -> null
        }
        dock.forEach { app -> AppItem(app, s.seniorMode, onLaunch, onMenu, iconSize = dockIcon) }
    }
}

@Composable
private fun PagedHome(
    cells: List<HomeCell>,
    dock: List<AppInfo>,
    homeSignal: Int,
    onLaunch: (AppInfo, Rect) -> Unit,
    onMenu: (AppInfo) -> Unit,
    onFolder: (Folder) -> Unit,
    onClock: () -> Unit,
    onVault: () -> Unit,
    onSearch: () -> Unit,
    onTools: () -> Unit
) {
    val s = LocalSettings.current
    val t = LocalVela.current
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val reserve = s.uiIconSize.dp + 146.dp + (if (s.seniorMode) 48.dp else 0.dp)
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val cols = s.uiColumns
        val cellH = s.uiIconSize.dp + (if (s.uiLabels) 30.dp else 6.dp) + 14.dp
        val avail = maxHeight - statusTop - 24.dp - reserve - navBottom
        val rows = maxOf(1, (avail / cellH).toInt())
        val cap = cols * rows
        LaunchedEffect(cap) { s.pageCap = cap }
        val pages = layoutPages(cells, cap, s.pageMap, s.pageExtra)
        val pageCount = 1 + pages.size + (if (s.notifPage) 1 else 0)
        val pager = rememberPagerState(initialPage = s.startPage.coerceIn(0, pageCount - 1), pageCount = { pageCount })
        LaunchedEffect(homeSignal) {
            if (homeSignal > 0) pager.animateScrollToPage(s.startPage.coerceIn(0, pageCount - 1))
        }
        HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
            if (page == 0) {
                HomeFace(emptyList(), false, reserve, onLaunch, onMenu, onFolder, onClock, onVault)
            } else if (s.notifPage && page == pageCount - 1) {
                NotificationsPage(reserve)
            } else {
                Column(
                    Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(top = 24.dp)
                        .padding(horizontal = 14.dp)
                ) {
                    pages[page - 1].chunked(cols).forEach { row ->
                        Row(Modifier.fillMaxWidth()) {
                            row.forEach { cell -> CellView(cell, onLaunch, onMenu, onFolder, Modifier.weight(1f)) }
                            repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                Modifier.height(26.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0 until pageCount) {
                    val w by animateDpAsState(if (pager.currentPage == i) 18.dp else 6.dp, label = "dot")
                    Box(
                        Modifier
                            .width(w)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(if (pager.currentPage == i) t.accent else t.muted.copy(alpha = 0.5f))
                    )
                }
            }
            BottomBar(dock, onLaunch, onMenu, onSearch, onTools)
        }
    }
}
