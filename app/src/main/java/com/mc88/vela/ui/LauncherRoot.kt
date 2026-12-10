package com.mc88.vela.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Velocity
import com.mc88.vela.data.AppInfo
import com.mc88.vela.data.DefaultApps
import com.mc88.vela.data.Folder
import com.mc88.vela.data.sortApps
import com.mc88.vela.data.LauncherViewModel
import com.mc88.vela.system.VelaAccessibilityService
import com.mc88.vela.system.QuickToolsController
import com.mc88.vela.system.SystemActions
import com.mc88.vela.ui.drawer.DrawerContent
import com.mc88.vela.ui.arrange.ArrangeScreen
import com.mc88.vela.ui.pages.PagesScreen
import com.mc88.vela.ui.folders.FolderOverlay
import com.mc88.vela.ui.home.HomeCell
import com.mc88.vela.ui.home.HomeLayer
import com.mc88.vela.ui.menu.AppMenu
import com.mc88.vela.ui.menu.FolderPicker
import com.mc88.vela.ui.tools.MagnifierScreen
import com.mc88.vela.ui.settings.SettingsScreen
import com.mc88.vela.ui.theme.LocalVela
import com.mc88.vela.ui.theme.LocalSettings
import com.mc88.vela.ui.tools.QuickToolsPanel
import com.mc88.vela.ui.vault.VaultOverlay
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun LauncherRoot(vm: LauncherViewModel, tools: QuickToolsController, homeSignal: Int) {
    val t = LocalVela.current
    val s = LocalSettings.current
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current

    val drawerP = remember { Animatable(0f) }
    val toolsP = remember { Animatable(0f) }
    var drawerFocus by remember { mutableStateOf(false) }
    var menuApp by remember { mutableStateOf<AppInfo?>(null) }
    var lastMenu by remember { mutableStateOf<AppInfo?>(null) }
    var settingsOpen by remember { mutableStateOf(false) }
    var vaultOpen by remember { mutableStateOf(false) }
    var pendingHide by remember { mutableStateOf<AppInfo?>(null) }
    var pickerApp by remember { mutableStateOf<AppInfo?>(null) }
    var lastPicker by remember { mutableStateOf<AppInfo?>(null) }
    var folderOpenId by remember { mutableStateOf<String?>(null) }
    var folderFocus by remember { mutableStateOf(false) }
    var lastFolder by remember { mutableStateOf<Folder?>(null) }
    var magnifierOpen by remember { mutableStateOf(false) }
    var arrangeOpen by remember { mutableStateOf(false) }
    var pagesOpen by remember { mutableStateOf(false) }

    val allApps = vm.apps
    val hiddenIds = s.hidden
    val visible = remember(allApps, hiddenIds) { allApps.filter { it.id !in hiddenIds } }
    val byId = remember(allApps) { allApps.associateBy { it.id } }
    val sorted = remember(visible, s.sortMode, s.appOrder) { sortApps(visible, s.sortMode, s.appOrder) }
    val dockApps = s.dock.mapNotNull { byId[it] }.filter { it.id !in hiddenIds }
    val favApps = s.favorites.mapNotNull { byId[it] }.filter { it.id !in hiddenIds }
    val folders = s.folders
    val inFolder = folders.flatMap { it.apps }.toSet()
    val folderCells: List<HomeCell> = folders.mapNotNull { f ->
        val list = f.apps.mapNotNull { byId[it] }.filter { it.id !in hiddenIds }
        if (list.isEmpty()) null else HomeCell.FolderCell(f, list)
    }
    val favCells: List<HomeCell> = folderCells + favApps.filter { it.id !in inFolder }.map { HomeCell.AppCell(it) }
    val pageCells: List<HomeCell> = folderCells + sorted.filter { it.id !in inFolder }.map { HomeCell.AppCell(it) }

    val sheetSpring = spring<Float>(dampingRatio = 0.88f, stiffness = 380f)

    fun settleDrawer(v: Float) {
        scope.launch {
            val target = when {
                v < -900f -> 1f
                v > 900f -> 0f
                drawerP.value > 0.35f -> 1f
                else -> 0f
            }
            drawerP.animateTo(target, sheetSpring)
        }
    }

    fun settleTools(v: Float) {
        scope.launch {
            val target = when {
                v > 900f -> 1f
                v < -900f -> 0f
                toolsP.value > 0.4f -> 1f
                else -> 0f
            }
            toolsP.animateTo(target, sheetSpring)
        }
    }

    fun closeTools() {
        scope.launch { toolsP.animateTo(0f, sheetSpring) }
    }

    fun closeDrawer() {
        scope.launch { drawerP.animateTo(0f, sheetSpring) }
    }

    fun openDrawer(focus: Boolean) {
        drawerFocus = focus
        scope.launch { drawerP.animateTo(1f, spring(dampingRatio = 0.9f, stiffness = 320f)) }
    }

    fun lockPhone() {
        if (!VelaAccessibilityService.lock()) {
            Toast.makeText(context, com.mc88.vela.data.Lang.t("Turn on Vela in Accessibility to lock with a double tap"), Toast.LENGTH_LONG).show()
        }
    }

    fun hideApp(app: AppInfo) {
        s.hideApp(app.id)
        Toast.makeText(context, com.mc88.vela.data.Lang.t("Hidden. Long-press the clock to open the vault."), Toast.LENGTH_SHORT).show()
    }

    val launchApp: (AppInfo, Rect) -> Unit = { app, rect ->
        SystemActions.launch(context, view, app, rect)
        scope.launch {
            delay(300)
            drawerP.snapTo(0f)
            toolsP.snapTo(0f)
        }
    }

    val openMenu: (AppInfo) -> Unit = { app ->
        lastMenu = app
        menuApp = app
    }

    LaunchedEffect(allApps, s.dockInit) {
        if (allApps.isNotEmpty() && !s.dockInit) {
            val ids = withContext(Dispatchers.Default) { DefaultApps.resolve(context, allApps) }
            s.dock = ids.take(s.uiDock)
            s.dockInit = true
        }
    }

    LaunchedEffect(folderOpenId, folders) {
        val f = folders.firstOrNull { it.id == folderOpenId }
        if (f != null) lastFolder = f else if (folderOpenId != null) folderOpenId = null
    }

    LaunchedEffect(homeSignal) {
        if (homeSignal > 0) {
            menuApp = null
            pickerApp = null
            folderOpenId = null
            magnifierOpen = false
            arrangeOpen = false
            pagesOpen = false
            vaultOpen = false
            settingsOpen = false
            launch { drawerP.animateTo(0f, sheetSpring) }
            toolsP.animateTo(0f, sheetSpring)
        }
    }

    BackHandler {
        when {
            magnifierOpen -> magnifierOpen = false
            menuApp != null -> menuApp = null
            pickerApp != null -> pickerApp = null
            vaultOpen -> vaultOpen = false
            pagesOpen -> pagesOpen = false
            arrangeOpen -> arrangeOpen = false
            settingsOpen -> settingsOpen = false
            folderOpenId != null -> folderOpenId = null
            toolsP.value > 0f -> closeTools()
            drawerP.value > 0f -> closeDrawer()
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val heightPx = with(density) { maxHeight.toPx() }

        val dragState = rememberDraggableState { d ->
            if (drawerP.value > 0f || (toolsP.value == 0f && d < 0f && !(s.layoutMode == "home" && !s.showSearch))) {
                val np = (drawerP.value - d / (heightPx * 0.7f)).coerceIn(0f, 1f)
                scope.launch(start = CoroutineStart.UNDISPATCHED) { drawerP.snapTo(np) }
            } else {
                val np = (toolsP.value + d / (heightPx * 0.45f)).coerceIn(0f, 1f)
                scope.launch(start = CoroutineStart.UNDISPATCHED) { toolsP.snapTo(np) }
            }
        }

        Box(
            Modifier
                .fillMaxSize()
                .background(t.bg.copy(alpha = s.scrim / 100f))
        )

        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val p = maxOf(drawerP.value, toolsP.value)
                    val k = 1f - 0.06f * p
                    scaleX = k
                    scaleY = k
                    alpha = 1f - 0.75f * p
                }
                .draggable(
                    state = dragState,
                    orientation = Orientation.Vertical,
                    onDragStopped = { v ->
                        if (drawerP.value > 0f) {
                            if (drawerFocus && drawerP.value < 0.2f) drawerFocus = false
                            settleDrawer(v)
                        } else if (toolsP.value > 0f) settleTools(v)
                    },
                    onDragStarted = { drawerFocus = false }
                )
        ) {
            HomeLayer(
                favCells = favCells,
                pageCells = pageCells,
                dock = dockApps,
                homeSignal = homeSignal,
                onLaunch = launchApp,
                onMenu = openMenu,
                onFolder = { f ->
                    folderFocus = false
                    folderOpenId = f.id
                },
                onTools = { scope.launch { toolsP.animateTo(1f, sheetSpring) } },
                onClock = { SystemActions.openClock(context) },
                onVault = {
                    if (s.haptics) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    vaultOpen = true
                },
                onSearch = { openDrawer(true) },
                onDoubleTap = { lockPhone() },
                onLongPressEmpty = {
                    if (s.haptics) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    settingsOpen = true
                },
                onTapEmpty = {}
            )
        }

        val drawerVisible by remember { derivedStateOf { drawerP.value > 0.001f } }
        if (drawerVisible) {
            val nested = remember(heightPx) {
                object : NestedScrollConnection {
                    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                        if (available.y < 0f && drawerP.value < 1f) {
                            val np = (drawerP.value - available.y / (heightPx * 0.7f)).coerceIn(0f, 1f)
                            scope.launch(start = CoroutineStart.UNDISPATCHED) { drawerP.snapTo(np) }
                            return Offset(0f, available.y)
                        }
                        return Offset.Zero
                    }

                    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                        if (available.y > 0f && source == NestedScrollSource.Drag) {
                            val np = (drawerP.value - available.y / (heightPx * 0.7f)).coerceIn(0f, 1f)
                            scope.launch(start = CoroutineStart.UNDISPATCHED) { drawerP.snapTo(np) }
                            return Offset(0f, available.y)
                        }
                        return Offset.Zero
                    }

                    override suspend fun onPreFling(available: Velocity): Velocity {
                        val p = drawerP.value
                        if (p > 0.001f && p < 0.999f) {
                            settleDrawer(available.y)
                            return available
                        }
                        return Velocity.Zero
                    }
                }
            }
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val p = drawerP.value
                        alpha = p.coerceIn(0f, 1f)
                        translationY = (1f - p) * size.height * 0.1f
                        val k = 0.94f + 0.06f * p
                        scaleX = k
                        scaleY = k
                    }
            ) {
                DrawerContent(
                    apps = sorted,
                    searchOnly = s.layoutMode == "home",
                    autoFocus = drawerFocus,
                    nested = nested,
                    onLaunch = launchApp,
                    onMenu = openMenu
                )
            }
        }

        val toolsVisible by remember { derivedStateOf { toolsP.value > 0.001f } }
        if (toolsVisible) {
            QuickToolsPanel(
                progress = { toolsP.value },
                controller = tools,
                onDrag = { d ->
                    val np = (toolsP.value + d / (heightPx * 0.45f)).coerceIn(0f, 1f)
                    scope.launch(start = CoroutineStart.UNDISPATCHED) { toolsP.snapTo(np) }
                },
                onDragStop = { v -> settleTools(v) },
                onClose = { closeTools() },
                onSettings = {
                    closeTools()
                    settingsOpen = true
                },
                onScreenshot = {
                    scope.launch {
                        toolsP.animateTo(0f, sheetSpring)
                        delay(350)
                        if (!VelaAccessibilityService.screenshot()) {
                            Toast.makeText(context, com.mc88.vela.data.Lang.t("Turn on Vela in Accessibility to take screenshots"), Toast.LENGTH_LONG).show()
                        }
                    }
                },
                onLock = {
                    closeTools()
                    lockPhone()
                },
                onMagnifier = {
                    closeTools()
                    magnifierOpen = true
                }
            )
        }

        AnimatedVisibility(
            visible = folderOpenId != null,
            enter = fadeIn(tween(200)) + scaleIn(tween(300, easing = FastOutSlowInEasing), initialScale = 0.92f),
            exit = fadeOut(tween(160)) + scaleOut(tween(200), targetScale = 0.94f)
        ) {
            val f = folders.firstOrNull { it.id == folderOpenId } ?: lastFolder
            if (f != null) {
                FolderOverlay(
                    folder = f,
                    apps = f.apps.mapNotNull { byId[it] }.filter { it.id !in hiddenIds },
                    focusName = folderFocus,
                    onClose = { folderOpenId = null },
                    onLaunch = { app, rect ->
                        folderOpenId = null
                        launchApp(app, rect)
                    },
                    onMenu = openMenu,
                    onRename = { name -> s.renameFolder(f.id, name) },
                    onDissolve = {
                        s.deleteFolder(f.id)
                        folderOpenId = null
                    }
                )
            }
        }

        AnimatedVisibility(
            visible = menuApp != null,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(160))
        ) {
            val app = lastMenu
            if (app != null) {
                AppMenu(
                    app = app,
                    inDock = app.id in s.dock,
                    inFavorites = app.id in s.favorites,
                    showFavorites = s.layoutMode != "home",
                    inFolder = app.id in inFolder,
                    onFolder = {
                        menuApp = null
                        if (app.id in inFolder) {
                            s.removeFromFolder(app.id)
                        } else {
                            lastPicker = app
                            pickerApp = app
                        }
                    },
                    onDismiss = { menuApp = null },
                    onToggleDock = {
                        if (!s.toggleDock(app.id)) {
                            Toast.makeText(context, com.mc88.vela.data.Lang.t("Your dock is full"), Toast.LENGTH_SHORT).show()
                        }
                        menuApp = null
                    },
                    onToggleFavorite = {
                        s.toggleFavorite(app.id)
                        menuApp = null
                    },
                    onHide = {
                        menuApp = null
                        if (s.pinHash.isEmpty()) {
                            pendingHide = app
                            vaultOpen = true
                        } else hideApp(app)
                    },
                    onInfo = {
                        menuApp = null
                        SystemActions.appInfo(context, app.packageName)
                    },
                    onUninstall = {
                        menuApp = null
                        SystemActions.uninstall(context, app.packageName)
                    }
                )
            }
        }

        AnimatedVisibility(
            visible = pickerApp != null,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(160))
        ) {
            val app = lastPicker
            if (app != null) {
                FolderPicker(
                    app = app,
                    folders = folders,
                    onDismiss = { pickerApp = null },
                    onPick = { f ->
                        s.addToFolder(f.id, app.id)
                        pickerApp = null
                    },
                    onNew = {
                        val id = s.createFolder(app.id)
                        pickerApp = null
                        folderFocus = true
                        folderOpenId = id
                    }
                )
            }
        }

        AnimatedVisibility(
            visible = settingsOpen,
            enter = slideInHorizontally(tween(380, easing = FastOutSlowInEasing)) { it } + fadeIn(tween(240)),
            exit = slideOutHorizontally(tween(300, easing = FastOutSlowInEasing)) { it } + fadeOut(tween(200))
        ) {
            SettingsScreen(
                onClose = { settingsOpen = false },
                onOpenVault = { vaultOpen = true },
                onArrange = { arrangeOpen = true },
                onPages = { pagesOpen = true }
            )
        }

        AnimatedVisibility(
            visible = pagesOpen,
            enter = slideInHorizontally(tween(380, easing = FastOutSlowInEasing)) { it } + fadeIn(tween(240)),
            exit = slideOutHorizontally(tween(300, easing = FastOutSlowInEasing)) { it } + fadeOut(tween(200))
        ) {
            PagesScreen(cells = pageCells, onClose = { pagesOpen = false })
        }

        AnimatedVisibility(
            visible = arrangeOpen,
            enter = slideInHorizontally(tween(380, easing = FastOutSlowInEasing)) { it } + fadeIn(tween(240)),
            exit = slideOutHorizontally(tween(300, easing = FastOutSlowInEasing)) { it } + fadeOut(tween(200))
        ) {
            ArrangeScreen(apps = visible, onClose = { arrangeOpen = false })
        }

        AnimatedVisibility(
            visible = vaultOpen,
            enter = fadeIn(tween(260)) + scaleIn(tween(320, easing = FastOutSlowInEasing), initialScale = 0.94f),
            exit = fadeOut(tween(200)) + scaleOut(tween(220), targetScale = 0.96f)
        ) {
            VaultOverlay(
                apps = allApps,
                pending = pendingHide,
                onPendingDone = {
                    pendingHide?.let { hideApp(it) }
                    pendingHide = null
                    vaultOpen = false
                },
                onClose = {
                    pendingHide = null
                    vaultOpen = false
                },
                onLaunch = launchApp
            )
        }

        AnimatedVisibility(
            visible = magnifierOpen,
            enter = fadeIn(tween(240)) + scaleIn(tween(300, easing = FastOutSlowInEasing), initialScale = 0.94f),
            exit = fadeOut(tween(200)) + scaleOut(tween(220), targetScale = 0.96f)
        ) {
            MagnifierScreen(onClose = { magnifierOpen = false })
        }
    }
}
