package com.mc88.vela.ui.drawer

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.mc88.vela.data.AppInfo
import com.mc88.vela.ui.components.AppItem
import com.mc88.vela.ui.components.KIcon
import com.mc88.vela.ui.components.KIconButton
import com.mc88.vela.ui.components.KIconView
import com.mc88.vela.ui.components.KText
import com.mc88.vela.ui.theme.FW
import com.mc88.vela.ui.theme.LocalFonts
import com.mc88.vela.ui.theme.LocalVela
import com.mc88.vela.ui.theme.LocalSettings
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun DrawerContent(
    apps: List<AppInfo>,
    searchOnly: Boolean,
    autoFocus: Boolean,
    nested: NestedScrollConnection,
    onLaunch: (AppInfo, Rect) -> Unit,
    onMenu: (AppInfo) -> Unit
) {
    val t = LocalVela.current
    val s = LocalSettings.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    val gridState = rememberLazyGridState()
    val results = remember(apps, query) {
        val q = query.trim()
        if (q.isEmpty()) apps else apps.filter { it.label.contains(q, ignoreCase = true) }
    }
    val showGrid = !searchOnly || query.isNotBlank()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LaunchedEffect(autoFocus, searchOnly) {
        if (autoFocus || searchOnly) {
            delay(80)
            runCatching { focus.requestFocus() }
        }
    }
    DisposableEffect(Unit) {
        onDispose { ViewCompat.getWindowInsetsController(view)?.hide(WindowInsetsCompat.Type.ime()) }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(t.bg.copy(alpha = 0.96f))
            .nestedScroll(nested)
            .pointerInput(Unit) { detectTapGestures { } }
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
        ) {
            SearchField(
                query = query,
                focus = focus,
                onQuery = { query = it },
                onSubmit = { results.firstOrNull()?.let { onLaunch(it, Rect.Zero) } }
            )
            if (showGrid) {
                if (results.isEmpty()) {
                    Box(Modifier.fillMaxSize().padding(top = 60.dp), contentAlignment = Alignment.TopCenter) {
                        KText("No apps match \"$query\"", size = 15.sp, color = t.muted)
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(s.uiColumns),
                        state = gridState,
                        contentPadding = PaddingValues(start = 14.dp, end = 30.dp, top = 8.dp, bottom = navBottom + 40.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(results, key = { it.id }) { app ->
                            AppItem(app, s.uiLabels, onLaunch, onMenu)
                        }
                    }
                }
            } else {
                Box(Modifier.fillMaxSize().padding(top = 80.dp), contentAlignment = Alignment.TopCenter) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        KIconView(KIcon.Search, tint = t.muted, dp = 34.dp)
                        Spacer(Modifier.height(14.dp))
                        KText("Type to find any app", size = 16.sp, color = t.muted)
                    }
                }
            }
        }
        if (showGrid && query.isEmpty() && !searchOnly && s.sortMode == "alpha") {
            val letters = remember(results) { results.map { it.initial }.distinct() }
            if (letters.isNotEmpty()) {
                AlphabetRail(letters) { c ->
                    val idx = results.indexOfFirst { it.initial == c }
                    if (idx >= 0) scope.launch { gridState.scrollToItem(idx) }
                }
            }
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    focus: FocusRequester,
    onQuery: (String) -> Unit,
    onSubmit: () -> Unit
) {
    val t = LocalVela.current
    val fonts = LocalFonts.current
    Row(
        Modifier
            .padding(horizontal = 18.dp, vertical = 12.dp)
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(27.dp))
            .background(t.surface)
            .padding(start = 18.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        KIconView(KIcon.Search, tint = t.muted, dp = 20.dp)
        Spacer(Modifier.width(12.dp))
        Box(Modifier.weight(1f)) {
            if (query.isEmpty()) KText("Search apps", size = 16.sp, color = t.muted)
            BasicTextField(
                value = query,
                onValueChange = onQuery,
                singleLine = true,
                textStyle = TextStyle(color = t.ink, fontSize = 16.sp, fontFamily = fonts[FW.Regular]),
                cursorBrush = SolidColor(t.accent),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
                modifier = Modifier.fillMaxWidth().focusRequester(focus)
            )
        }
        if (query.isNotEmpty()) {
            KIconButton(KIcon.Close, onClick = { onQuery("") })
        }
    }
}

@Composable
private fun AlphabetRail(letters: List<Char>, onLetter: (Char) -> Unit) {
    val t = LocalVela.current
    val haptics = LocalHapticFeedback.current
    var active by remember { mutableStateOf<Char?>(null) }
    var h by remember { mutableIntStateOf(1) }
    Box(Modifier.fillMaxSize()) {
        val a = active
        if (a != null) {
            Box(
                Modifier
                    .align(Alignment.Center)
                    .size(88.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(t.accent),
                contentAlignment = Alignment.Center
            ) {
                KText(a.toString(), size = 44.sp, weight = FW.Light, color = t.onAccent, align = TextAlign.Center)
            }
        }
        Column(
            Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 2.dp)
                .fillMaxHeight(0.62f)
                .width(26.dp)
                .onSizeChanged { h = it.height.coerceAtLeast(1) }
                .pointerInput(letters) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        down.consume()
                        fun pick(y: Float) {
                            val i = ((y / h) * letters.size).toInt().coerceIn(0, letters.lastIndex)
                            val c = letters[i]
                            if (c != active) {
                                active = c
                                onLetter(c)
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        }
                        pick(down.position.y)
                        do {
                            val ev = awaitPointerEvent()
                            ev.changes.forEach {
                                if (it.pressed) {
                                    pick(it.position.y)
                                    it.consume()
                                }
                            }
                        } while (ev.changes.any { it.pressed })
                        active = null
                    }
                },
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            letters.forEach { c ->
                KText(c.toString(), size = 11.sp, weight = FW.Medium, color = if (c == active) t.accent else t.muted)
            }
        }
    }
}
