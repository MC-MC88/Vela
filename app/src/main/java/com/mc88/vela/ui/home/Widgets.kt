package com.mc88.vela.ui.home

import androidx.compose.foundation.layout.size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.Canvas
import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.mc88.vela.system.CalEvent
import com.mc88.vela.system.CalendarReader
import com.mc88.vela.system.Permissions
import com.mc88.vela.ui.components.KIcon
import com.mc88.vela.ui.components.KIconView
import com.mc88.vela.ui.components.KText
import com.mc88.vela.ui.components.pressable
import com.mc88.vela.ui.theme.FW
import com.mc88.vela.ui.theme.LocalFonts
import com.mc88.vela.ui.theme.LocalVela
import com.mc88.vela.ui.theme.LocalNow
import com.mc88.vela.ui.theme.LocalResumeTick
import com.mc88.vela.ui.theme.LocalSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun WidgetStack(modifier: Modifier = Modifier) {
    val s = LocalSettings.current
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (s.widgetEvent) EventWidget()
        val showNote = s.widgetNote && !s.seniorMode
        if (s.widgetBattery || showNote) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (s.widgetBattery) {
                    BatteryWidget(
                        if (showNote) Modifier.width(116.dp).fillMaxHeight() else Modifier.fillMaxWidth()
                    )
                }
                if (showNote) NoteWidget(Modifier.weight(1f).fillMaxHeight())
            }
        }
    }
}

@Composable
private fun WidgetCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val t = LocalVela.current
    Box(
        modifier
            .clip(RoundedCornerShape(24.dp))
            .background(t.surface.copy(alpha = 0.9f))
            .padding(16.dp)
    ) { content() }
}

private fun whenLabel(ev: CalEvent, now: Long, is24: Boolean): String {
    if (ev.allDay) return "All day"
    if (ev.begin <= now) return "Happening now"
    val time = fmt(if (is24) "HH:mm" else "h:mm a", ev.begin)
    val day = fmt("yyyyMMdd", ev.begin)
    return when (day) {
        fmt("yyyyMMdd", now) -> "Today  ·  $time"
        fmt("yyyyMMdd", now + 86_400_000L) -> "Tomorrow  ·  $time"
        else -> fmt("EEE d MMM", ev.begin) + "  ·  " + time
    }
}

@Composable
private fun EventWidget() {
    val t = LocalVela.current
    val s = LocalSettings.current
    val context = LocalContext.current
    val now = LocalNow.current
    val tick = LocalResumeTick.current
    var granted by remember(tick) { mutableStateOf(Permissions.calendar(context)) }
    var event by remember { mutableStateOf<CalEvent?>(null) }
    var loaded by remember { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        granted = ok
        if (!ok) Toast.makeText(context, com.mc88.vela.data.Lang.t("Calendar access is off"), Toast.LENGTH_SHORT).show()
    }
    LaunchedEffect(granted, now, tick) {
        if (granted) {
            event = withContext(Dispatchers.IO) { CalendarReader.next(context) }
            loaded = true
        }
    }
    WidgetCard(
        Modifier
            .fillMaxWidth()
            .pressable(
                onTap = { if (!granted) launcher.launch(Manifest.permission.READ_CALENDAR) },
                scaleDown = 0.985f
            )
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            KIconView(KIcon.Calendar, tint = t.accent, dp = 24.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                when {
                    !granted -> {
                        KText("Show your next event", size = 15.sp, weight = FW.Medium, maxLines = 1)
                        KText("Tap to allow calendar access", size = 13.sp, color = t.muted, maxLines = 1)
                    }
                    event == null -> {
                        KText(if (loaded) "Nothing planned" else "Checking calendar", size = 15.sp, weight = FW.Medium, maxLines = 1)
                        KText("No events in the next 7 days", size = 13.sp, color = t.muted, maxLines = 1)
                    }
                    else -> {
                        val ev = event!!
                        KText(ev.title, size = 15.sp, weight = FW.Medium, maxLines = 1)
                        KText(whenLabel(ev, now, s.clock24), size = 13.sp, color = t.muted, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun BatteryWidget(modifier: Modifier) {
    val t = LocalVela.current
    val batteryStyle = LocalSettings.current.batteryStyle
    val trackColor = t.surfaceHigh
    val fillColor = t.accent
    val context = LocalContext.current
    var level by remember { mutableIntStateOf(-1) }
    var charging by remember { mutableStateOf(false) }
    DisposableEffect(Unit) {
        fun read(i: Intent) {
            val l = i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val sc = i.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
            if (l >= 0 && sc > 0) level = l * 100 / sc
            val st = i.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            charging = st == BatteryManager.BATTERY_STATUS_CHARGING || st == BatteryManager.BATTERY_STATUS_FULL
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, i: Intent?) {
                if (i != null) read(i)
            }
        }
        val sticky = ContextCompat.registerReceiver(
            context, receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED), ContextCompat.RECEIVER_EXPORTED
        )
        if (sticky != null) read(sticky)
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }
    WidgetCard(modifier) {
        Column(verticalArrangement = Arrangement.SpaceBetween) {
            KText(if (charging) "Charging" else "Battery", size = 13.sp, color = t.muted, maxLines = 1)
            Spacer(Modifier.height(6.dp))
            val shown = level.coerceIn(0, 100)
            Row(verticalAlignment = Alignment.CenterVertically) {
                KText(if (level >= 0) "$level%" else "--", size = 30.sp, weight = FW.Light, maxLines = 1, modifier = Modifier.weight(1f))
                if (batteryStyle == 1) {
                    Canvas(Modifier.size(30.dp)) {
                        val w = 4.dp.toPx()
                        val box = Size(size.width - w, size.height - w)
                        val at = Offset(w / 2, w / 2)
                        drawArc(trackColor, 0f, 360f, false, topLeft = at, size = box, style = Stroke(w, cap = StrokeCap.Round))
                        drawArc(fillColor, -90f, 360f * shown / 100f, false, topLeft = at, size = box, style = Stroke(w, cap = StrokeCap.Round))
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            if (batteryStyle == 2) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    repeat(10) { i ->
                        Box(
                            Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(if (i < (shown + 9) / 10) t.accent else t.surfaceHigh)
                        )
                    }
                }
            } else if (batteryStyle == 0) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(t.surfaceHigh)
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(shown / 100f)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(t.accent)
                    )
                }
            }
        }
    }
}

@Composable
private fun NoteWidget(modifier: Modifier) {
    val t = LocalVela.current
    val s = LocalSettings.current
    val fonts = LocalFonts.current
    WidgetCard(modifier) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                KIconView(KIcon.Note, tint = t.accent, dp = 16.dp)
                Spacer(Modifier.width(8.dp))
                KText("Quick note", size = 13.sp, color = t.muted)
            }
            Spacer(Modifier.height(8.dp))
            Box {
                if (s.note.isEmpty()) KText("Write something", size = 15.sp, color = t.muted)
                BasicTextField(
                    value = s.note,
                    onValueChange = { if (it.length <= 140) s.note = it },
                    maxLines = 3,
                    textStyle = TextStyle(color = t.ink, fontSize = 15.sp, fontFamily = fonts[FW.Regular]),
                    cursorBrush = SolidColor(t.accent),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
