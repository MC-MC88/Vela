package com.mc88.vela.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mc88.vela.ui.components.KText
import com.mc88.vela.ui.components.pressable
import com.mc88.vela.ui.theme.FW
import com.mc88.vela.ui.theme.LocalVela
import com.mc88.vela.ui.theme.LocalNow
import com.mc88.vela.ui.theme.LocalSettings
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun rememberNow(): State<Long> = produceState(System.currentTimeMillis()) {
    while (true) {
        value = System.currentTimeMillis()
        delay(60_000L - value % 60_000L + 20L)
    }
}

fun fmt(pattern: String, ms: Long): String = SimpleDateFormat(pattern, com.mc88.vela.data.Lang.locale()).format(Date(ms))

@Composable
fun ClockView(onTap: () -> Unit, onLong: () -> Unit, modifier: Modifier = Modifier) {
    val s = LocalSettings.current
    val style = if (s.seniorMode && s.clockStyle == 0) 1 else s.clockStyle
    when (style) {
        1 -> LineClock(onTap, onLong, modifier)
        2 -> AnalogClock(onTap, onLong, modifier)
        else -> StackClock(onTap, onLong, modifier)
    }
}

@Composable
private fun dateLine(now: Long): String {
    val s = LocalSettings.current
    val base = fmt("EEEE, d MMM", now)
    return if (s.clock24) base else base + "  ·  " + fmt("a", now)
}

@Composable
private fun StackClock(onTap: () -> Unit, onLong: () -> Unit, modifier: Modifier) {
    val t = LocalVela.current
    val s = LocalSettings.current
    val now = LocalNow.current
    val hour = fmt(if (s.clock24) "HH" else "hh", now)
    val minute = fmt("mm", now)
    Column(modifier.pressable(onTap, onLong, 0.985f)) {
        KText(dateLine(now), size = 15.sp, weight = FW.Medium, color = t.muted)
        Spacer(Modifier.height(2.dp))
        KText(hour, size = 96.sp, weight = FW.Thin, letterSpacing = (-4).sp, lineHeight = 90.sp)
        KText(minute, size = 96.sp, weight = FW.Thin, color = t.accent, letterSpacing = (-4).sp, lineHeight = 90.sp)
    }
}

@Composable
private fun LineClock(onTap: () -> Unit, onLong: () -> Unit, modifier: Modifier) {
    val t = LocalVela.current
    val s = LocalSettings.current
    val now = LocalNow.current
    val hour = fmt(if (s.clock24) "HH" else "h", now)
    val minute = fmt("mm", now)
    val text = buildAnnotatedString {
        append(hour)
        withStyle(SpanStyle(color = t.accent)) { append(":") }
        append(minute)
    }
    Column(
        modifier
            .fillMaxWidth()
            .pressable(onTap, onLong, 0.985f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        KText(dateLine(now), size = 15.sp, weight = FW.Medium, color = t.muted)
        Spacer(Modifier.height(4.dp))
        KText(text, size = 80.sp, weight = FW.Thin, letterSpacing = (-2).sp)
    }
}

@Composable
private fun AnalogClock(onTap: () -> Unit, onLong: () -> Unit, modifier: Modifier) {
    val t = LocalVela.current
    val now = LocalNow.current
    val h = fmt("H", now).toInt() % 12
    val m = fmt("m", now).toInt()
    Column(
        modifier
            .fillMaxWidth()
            .pressable(onTap, onLong, 0.985f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(Modifier.size(176.dp)) {
            val c = center
            val r = size.minDimension / 2f
            drawCircle(t.ink.copy(alpha = 0.14f), r, c, style = Stroke(1.dp.toPx()))
            for (i in 0 until 12) {
                val a = Math.toRadians(i * 30.0 - 90.0)
                val len = if (i % 3 == 0) 11.dp.toPx() else 5.dp.toPx()
                val ca = cos(a).toFloat()
                val sa = sin(a).toFloat()
                val o = r - 8.dp.toPx()
                drawLine(
                    if (i % 3 == 0) t.ink else t.muted,
                    Offset(c.x + ca * o, c.y + sa * o),
                    Offset(c.x + ca * (o - len), c.y + sa * (o - len)),
                    strokeWidth = if (i % 3 == 0) 2.dp.toPx() else 1.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            val ha = Math.toRadians((h + m / 60.0) * 30.0 - 90.0)
            val ma = Math.toRadians(m * 6.0 - 90.0)
            drawLine(
                t.ink,
                c,
                Offset(c.x + cos(ha).toFloat() * r * 0.46f, c.y + sin(ha).toFloat() * r * 0.46f),
                strokeWidth = 5.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                t.accent,
                c,
                Offset(c.x + cos(ma).toFloat() * r * 0.68f, c.y + sin(ma).toFloat() * r * 0.68f),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(t.bg, 5.dp.toPx(), c)
            drawCircle(t.accent, 3.dp.toPx(), c)
        }
        Spacer(Modifier.height(10.dp))
        KText(dateLine(now), size = 14.sp, weight = FW.Medium, color = t.muted)
    }
}
