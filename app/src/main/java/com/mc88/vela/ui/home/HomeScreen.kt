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
import com.mc88.vela.ui.components.AppItem
import com.mc88.vela.ui.components.KIcon
import com.mc88.vela.ui.components.KIconView
import com.mc88.vela.ui.components.KText
import com.mc88.vela.ui.components.pressable
import com.mc88.vela.ui.theme.LocalVela
import com.mc88.vela.ui.theme.LocalSettings

@Composable
fun HomeLayer(
    visibleApps: List<AppInfo>,
    favorites: List<AppInfo>,
    dock: List<AppInfo>,
    homeSignal: Int,
    onLaunch: (AppInfo, Rect) -> Unit,
    onMenu: (AppInfo) -> Unit,
    onClock: () -> Unit,
    onVault: () -> Unit,
    onSearch: () -> Unit,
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
            PagedHome(visibleApps, dock, homeSignal, onLaunch, onMenu, onClock, onVault, onSearch)
        } else {
            HomeFace(favorites, true, s.iconSize.dp + 118.dp, onLaunch, onMenu, onClock, onVault)
            Column(
                Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SearchPill(onSearch)
                Spacer(Modifier.height(12.dp))
                Dock(dock, onLaunch, onMenu)
            }
        }
    }
}

@Composable
fun SearchPill(onClick: () -> Unit) {
    val t = LocalVela.current
    val shape = RoundedCornerShape(26.dp)
    Row(
        Modifier
            .padding(horizontal = 18.dp)
            .fillMaxWidth()
            .pressable(onClick, scaleDown = 0.98f)
            .height(52.dp)
            .clip(shape)
            .background(t.surface.copy(alpha = 0.92f))
            .border(0.5.dp, t.line, shape)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        KIconView(KIcon.Search, tint = t.muted, dp = 20.dp)
        Spacer(Modifier.width(12.dp))
        KText("Search apps", size = 16.sp, color = t.muted, modifier = Modifier.weight(1f))
        KIconView(KIcon.Grid, tint = t.muted, dp = 20.dp)
    }
}

@Composable
private fun HomeFace(
    favorites: List<AppInfo>,
    showFavorites: Boolean,
    bottomReserve: Dp,
    onLaunch: (AppInfo, Rect) -> Unit,
    onMenu: (AppInfo) -> Unit,
    onClock: () -> Unit,
    onVault: () -> Unit
) {
    val s = LocalSettings.current
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val rows = if (maxHeight > 760.dp) 2 else 1
        val cols = s.columns
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 22.dp)
                .padding(bottom = bottomReserve + navBottom)
        ) {
            Spacer(Modifier.height(18.dp))
            ClockView(onTap = onClock, onLong = onVault)
            Spacer(Modifier.height(18.dp))
            WidgetStack()
            Spacer(Modifier.weight(1f))
            if (showFavorites && favorites.isNotEmpty()) {
                favorites.take(rows * cols).chunked(cols).forEach { row ->
                    Row(Modifier.fillMaxWidth()) {
                        row.forEach { app ->
                            AppItem(app, s.showLabels, onLaunch, onMenu, Modifier.weight(1f))
                        }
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
    val shape = RoundedCornerShape(32.dp)
    Row(
        Modifier
            .padding(horizontal = 18.dp)
            .fillMaxWidth()
            .clip(shape)
            .background(t.surface.copy(alpha = 0.92f))
            .border(0.5.dp, t.line, shape)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (dock.isEmpty()) {
            Box(Modifier.padding(vertical = 18.dp)) {
                KText("Long-press an app to add it to your dock", size = 13.sp, color = t.muted)
            }
        }
        dock.forEach { app -> AppItem(app, false, onLaunch, onMenu) }
    }
}

@Composable
private fun PagedHome(
    apps: List<AppInfo>,
    dock: List<AppInfo>,
    homeSignal: Int,
    onLaunch: (AppInfo, Rect) -> Unit,
    onMenu: (AppInfo) -> Unit,
    onClock: () -> Unit,
    onVault: () -> Unit,
    onSearch: () -> Unit
) {
    val s = LocalSettings.current
    val t = LocalVela.current
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val reserve = s.iconSize.dp + 146.dp
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val cols = s.columns
        val cellH = s.iconSize.dp + (if (s.showLabels) 30.dp else 6.dp) + 14.dp
        val avail = maxHeight - statusTop - 24.dp - reserve - navBottom
        val rows = maxOf(1, (avail / cellH).toInt())
        val pages = apps.chunked(cols * rows)
        val pageCount = 1 + pages.size
        val pager = rememberPagerState(pageCount = { pageCount })
        LaunchedEffect(homeSignal) {
            if (homeSignal > 0) pager.animateScrollToPage(0)
        }
        HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
            if (page == 0) {
                HomeFace(emptyList(), false, reserve, onLaunch, onMenu, onClock, onVault)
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
                            row.forEach { app ->
                                AppItem(app, s.showLabels, onLaunch, onMenu, Modifier.weight(1f))
                            }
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
            SearchPill(onSearch)
            Spacer(Modifier.height(12.dp))
            Dock(dock, onLaunch, onMenu)
        }
    }
}
