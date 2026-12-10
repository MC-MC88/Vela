package com.mc88.vela.ui.home

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mc88.vela.system.NotificationHub
import com.mc88.vela.system.SystemActions
import com.mc88.vela.ui.components.KText
import com.mc88.vela.ui.components.pressable
import com.mc88.vela.ui.theme.LocalResumeTick
import com.mc88.vela.ui.theme.LocalSettings
import com.mc88.vela.ui.theme.LocalVela

@Composable
fun NotificationsPage(reserve: Dp) {
    val context = LocalContext.current
    val s = LocalSettings.current
    val t = LocalVela.current
    val tick = LocalResumeTick.current
    val enabled = remember(tick) { NotificationHub.enabled(context) }
    val notes by NotificationHub.items
    val big = if (s.seniorMode) 1.2f else 1f

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(top = 24.dp)
            .padding(horizontal = 18.dp)
            .padding(bottom = reserve)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            KText("Notifications", size = (28 * big).sp, weight = FontWeight.Light, modifier = Modifier.weight(1f))
            if (enabled && notes.isNotEmpty()) {
                ActionPill("Clear all", big) { NotificationHub.clearAll() }
            }
        }
        Spacer(Modifier.height(14.dp))
        if (!enabled) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(t.panel)
                    .padding(20.dp)
            ) {
                KText("See and clear your notifications here", size = (18 * big).sp, weight = FontWeight.Medium)
                Spacer(Modifier.height(8.dp))
                KText(
                    "Turn on notification access for Vela. Notifications stay on your phone. Vela has no internet access.",
                    size = (15 * big).sp,
                    color = t.muted
                )
                Spacer(Modifier.height(14.dp))
                ActionPill("Turn on", big) {
                    SystemActions.start(context, Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"))
                }
                Spacer(Modifier.height(12.dp))
                KText(
                    "If the switch is greyed out, open Vela in App info, tap the three dots and choose Allow restricted settings.",
                    size = 13.sp,
                    color = t.muted
                )
            }
        } else if (notes.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                KText("All clear", size = (22 * big).sp, weight = FontWeight.Light, color = t.muted)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(notes, key = { it.key }) { note ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(t.panel)
                            .pressable({ NotificationHub.open(note) })
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            KText(note.app, size = 12.sp, color = t.muted, maxLines = 1)
                            if (note.title.isNotBlank()) KText(note.title, size = (17 * big).sp, weight = FontWeight.Medium, maxLines = 2)
                            if (note.text.isNotBlank()) KText(note.text, size = (15 * big).sp, color = t.muted, maxLines = 3)
                        }
                        if (note.clearable) {
                            Spacer(Modifier.width(10.dp))
                            Box(
                                Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(t.surfaceHigh)
                                    .pressable({ NotificationHub.dismiss(note.key) }),
                                contentAlignment = Alignment.Center
                            ) {
                                KText("✕", size = 16.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionPill(label: String, scale: Float, onClick: () -> Unit) {
    val t = LocalVela.current
    Box(
        Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(t.accent)
            .pressable({ onClick() })
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        KText(label, size = (15 * scale).sp, weight = FontWeight.Medium, color = t.onAccent)
    }
}
