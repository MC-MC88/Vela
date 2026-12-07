package com.mc88.vela.ui.menu

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mc88.vela.data.AppInfo
import com.mc88.vela.data.Folder
import com.mc88.vela.ui.components.AppGlyph
import com.mc88.vela.ui.components.KIcon
import com.mc88.vela.ui.components.KIconView
import com.mc88.vela.ui.components.KText
import com.mc88.vela.ui.components.pressable
import com.mc88.vela.ui.theme.FW
import com.mc88.vela.ui.theme.LocalVela

@Composable
private fun SheetFrame(scope: AnimatedVisibilityScope, onDismiss: () -> Unit, content: @Composable () -> Unit) {
    val t = LocalVela.current
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .pointerInput(Unit) { detectTapGestures { onDismiss() } }
        )
        with(scope) {
            Column(
                Modifier
                    .align(Alignment.BottomCenter)
                    .animateEnterExit(
                        enter = slideInVertically(spring(dampingRatio = 0.82f, stiffness = 420f)) { it } + fadeIn(tween(160)),
                        exit = slideOutVertically(tween(180)) { it } + fadeOut(tween(140))
                    )
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(12.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(t.surface)
                    .pointerInput(Unit) { detectTapGestures { } }
                    .padding(vertical = 10.dp)
            ) { content() }
        }
    }
}

@Composable
fun AnimatedVisibilityScope.AppMenu(
    app: AppInfo,
    inDock: Boolean,
    inFavorites: Boolean,
    showFavorites: Boolean,
    inFolder: Boolean,
    onDismiss: () -> Unit,
    onToggleDock: () -> Unit,
    onToggleFavorite: () -> Unit,
    onFolder: () -> Unit,
    onHide: () -> Unit,
    onInfo: () -> Unit,
    onUninstall: () -> Unit
) {
    SheetFrame(this, onDismiss) {
        Row(
            Modifier.padding(horizontal = 22.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppGlyph(app, 48.dp)
            Spacer(Modifier.width(16.dp))
            KText(app.label, size = 20.sp, weight = FW.Medium, maxLines = 1)
        }
        if (showFavorites) {
            MenuRow(KIcon.Home, if (inFavorites) "Remove from home" else "Pin to home", onToggleFavorite)
        }
        MenuRow(KIcon.Dock, if (inDock) "Remove from dock" else "Add to dock", onToggleDock)
        MenuRow(KIcon.Folder, if (inFolder) "Remove from folder" else "Add to folder", onFolder)
        MenuRow(KIcon.EyeOff, "Hide app", onHide)
        MenuRow(KIcon.Info, "App info", onInfo)
        MenuRow(KIcon.Trash, "Uninstall", onUninstall)
    }
}

@Composable
fun AnimatedVisibilityScope.FolderPicker(
    app: AppInfo,
    folders: List<Folder>,
    onDismiss: () -> Unit,
    onPick: (Folder) -> Unit,
    onNew: () -> Unit
) {
    val t = LocalVela.current
    SheetFrame(this, onDismiss) {
        Row(
            Modifier.padding(horizontal = 22.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppGlyph(app, 48.dp)
            Spacer(Modifier.width(16.dp))
            Column {
                KText("Add to folder", size = 20.sp, weight = FW.Medium)
                KText(app.label, size = 14.sp, color = t.muted, maxLines = 1)
            }
        }
        folders.forEach { f ->
            MenuRow(KIcon.Folder, f.name.ifBlank { "Folder" } + "  ·  " + f.apps.size, { onPick(f) })
        }
        MenuRow(KIcon.Plus, "New folder", onNew)
    }
}

@Composable
private fun MenuRow(icon: KIcon, label: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .pressable(onClick, scaleDown = 0.98f)
            .height(56.dp)
            .padding(horizontal = 22.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        KIconView(icon, dp = 22.dp)
        Spacer(Modifier.width(18.dp))
        KText(label, size = 16.sp, maxLines = 1)
    }
}
