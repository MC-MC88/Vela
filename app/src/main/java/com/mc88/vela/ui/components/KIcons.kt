package com.mc88.vela.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mc88.vela.ui.theme.LocalVela
import kotlin.math.cos
import kotlin.math.sin

enum class KIcon {
    Torch, Wifi, Bluetooth, Data, Airplane, Silent, Rotate, Screenshot, Location, Lock,
    Sliders, Sun, Info, Home, Dock, EyeOff, Trash, Search, Close, Calendar, Battery,
    Note, Chevron, Check, Back, Contrast, Shield, Clock, Grid, Plus, Image,
    Folder, Camera, Video, Magnifier, Hotspot, Drag, Eye
}

@Composable
fun KIconView(icon: KIcon, modifier: Modifier = Modifier, tint: Color = LocalVela.current.ink, dp: Dp = 22.dp) {
    Canvas(modifier.size(dp)) {
        scale(this.size.minDimension / 24f, Offset.Zero) { drawKIcon(icon, tint) }
    }
}

private const val SW = 1.8f

private fun stroke() = Stroke(SW, cap = StrokeCap.Round, join = StrokeJoin.Round)

private fun DrawScope.ln(c: Color, x1: Float, y1: Float, x2: Float, y2: Float) {
    drawLine(c, Offset(x1, y1), Offset(x2, y2), strokeWidth = SW, cap = StrokeCap.Round)
}

private fun DrawScope.pl(c: Color, closed: Boolean, vararg p: Float) {
    val path = Path()
    path.moveTo(p[0], p[1])
    var i = 2
    while (i < p.size) {
        path.lineTo(p[i], p[i + 1])
        i += 2
    }
    if (closed) path.close()
    drawPath(path, c, style = stroke())
}

private fun DrawScope.ci(c: Color, x: Float, y: Float, r: Float, fill: Boolean = false) {
    if (fill) drawCircle(c, r, Offset(x, y)) else drawCircle(c, r, Offset(x, y), style = stroke())
}

private fun DrawScope.rr(c: Color, x: Float, y: Float, w: Float, h: Float, r: Float) {
    drawRoundRect(c, Offset(x, y), Size(w, h), CornerRadius(r, r), style = stroke())
}

private fun DrawScope.ar(c: Color, cx: Float, cy: Float, r: Float, start: Float, sweep: Float) {
    drawArc(c, start, sweep, false, Offset(cx - r, cy - r), Size(r * 2, r * 2), style = stroke())
}

private fun DrawScope.drawKIcon(icon: KIcon, c: Color) {
    when (icon) {
        KIcon.Torch -> {
            pl(c, true, 8f, 3f, 16f, 3f, 16f, 7f, 14.5f, 9.5f, 14.5f, 21f, 9.5f, 21f, 9.5f, 9.5f, 8f, 7f)
            ln(c, 12f, 12.5f, 12f, 15f)
        }
        KIcon.Wifi -> {
            ar(c, 12f, 19.5f, 5.5f, 225f, 90f)
            ar(c, 12f, 19.5f, 10f, 225f, 90f)
            ar(c, 12f, 19.5f, 14.5f, 225f, 90f)
            ci(c, 12f, 19.5f, 1.3f, true)
        }
        KIcon.Bluetooth -> pl(c, false, 7f, 8f, 17f, 16f, 12f, 21f, 12f, 3f, 17f, 8f, 7f, 16f)
        KIcon.Data -> {
            ln(c, 8f, 19f, 8f, 5f)
            pl(c, false, 5f, 8f, 8f, 5f, 11f, 8f)
            ln(c, 16f, 5f, 16f, 19f)
            pl(c, false, 13f, 16f, 16f, 19f, 19f, 16f)
        }
        KIcon.Airplane -> pl(
            c, true,
            12f, 2f, 13.5f, 5f, 13.5f, 10f, 21f, 15f, 21f, 17f, 13.5f, 14.5f, 13.5f, 19f,
            16f, 21f, 16f, 22f, 12f, 21f, 8f, 22f, 8f, 21f, 10.5f, 19f, 10.5f, 14.5f,
            3f, 17f, 3f, 15f, 10.5f, 10f, 10.5f, 5f
        )
        KIcon.Silent -> {
            pl(c, true, 4f, 9f, 8f, 9f, 13f, 5f, 13f, 19f, 8f, 15f, 4f, 15f)
            ln(c, 16f, 9f, 21f, 15f)
            ln(c, 21f, 9f, 16f, 15f)
        }
        KIcon.Rotate -> {
            ar(c, 12f, 12f, 7f, 40f, 260f)
            ln(c, 15.5f, 5.94f, 14.13f, 2.18f)
            ln(c, 15.5f, 5.94f, 11.56f, 6.63f)
        }
        KIcon.Screenshot -> {
            pl(c, false, 4f, 9f, 4f, 4f, 9f, 4f)
            pl(c, false, 15f, 4f, 20f, 4f, 20f, 9f)
            pl(c, false, 20f, 15f, 20f, 20f, 15f, 20f)
            pl(c, false, 9f, 20f, 4f, 20f, 4f, 15f)
            ci(c, 12f, 12f, 2.6f)
        }
        KIcon.Location -> {
            val p = Path()
            p.moveTo(12f, 21f)
            p.cubicTo(8f, 17.5f, 5f, 13.8f, 5f, 10f)
            p.cubicTo(5f, 6.1f, 8.1f, 3f, 12f, 3f)
            p.cubicTo(15.9f, 3f, 19f, 6.1f, 19f, 10f)
            p.cubicTo(19f, 13.8f, 16f, 17.5f, 12f, 21f)
            p.close()
            drawPath(p, c, style = stroke())
            ci(c, 12f, 10f, 2.6f)
        }
        KIcon.Lock -> {
            rr(c, 5f, 11f, 14f, 10f, 2.5f)
            val p = Path()
            p.moveTo(8f, 11f)
            p.lineTo(8f, 8f)
            p.cubicTo(8f, 3.5f, 16f, 3.5f, 16f, 8f)
            p.lineTo(16f, 11f)
            drawPath(p, c, style = stroke())
            ci(c, 12f, 16f, 1.2f, true)
        }
        KIcon.Sliders -> {
            ln(c, 4f, 6f, 13f, 6f)
            ln(c, 17f, 6f, 20f, 6f)
            ci(c, 15f, 6f, 2f)
            ln(c, 4f, 12f, 6f, 12f)
            ln(c, 10f, 12f, 20f, 12f)
            ci(c, 8f, 12f, 2f)
            ln(c, 4f, 18f, 14f, 18f)
            ln(c, 18f, 18f, 20f, 18f)
            ci(c, 16f, 18f, 2f)
        }
        KIcon.Sun -> {
            ci(c, 12f, 12f, 4f)
            for (k in 0..7) {
                val a = Math.toRadians(k * 45.0)
                val ca = cos(a).toFloat()
                val sa = sin(a).toFloat()
                ln(c, 12f + 7f * ca, 12f + 7f * sa, 12f + 9.5f * ca, 12f + 9.5f * sa)
            }
        }
        KIcon.Info -> {
            ci(c, 12f, 12f, 9f)
            ln(c, 12f, 11f, 12f, 16.5f)
            ci(c, 12f, 7.8f, 1f, true)
        }
        KIcon.Home -> pl(c, true, 5f, 10.5f, 12f, 4.5f, 19f, 10.5f, 19f, 20f, 5f, 20f)
        KIcon.Dock -> {
            rr(c, 4f, 5f, 16f, 14f, 3f)
            ln(c, 8f, 15f, 16f, 15f)
        }
        KIcon.EyeOff -> {
            val p = Path()
            p.moveTo(2.5f, 12f)
            p.cubicTo(5f, 7.5f, 8.5f, 6f, 12f, 6f)
            p.cubicTo(15.5f, 6f, 19f, 7.5f, 21.5f, 12f)
            p.cubicTo(19f, 16.5f, 15.5f, 18f, 12f, 18f)
            p.cubicTo(8.5f, 18f, 5f, 16.5f, 2.5f, 12f)
            p.close()
            drawPath(p, c, style = stroke())
            ci(c, 12f, 12f, 2.8f)
            ln(c, 4f, 4f, 20f, 20f)
        }
        KIcon.Trash -> {
            ln(c, 4f, 7f, 20f, 7f)
            pl(c, false, 6f, 7f, 7f, 20f, 17f, 20f, 18f, 7f)
            pl(c, false, 9f, 7f, 9f, 4f, 15f, 4f, 15f, 7f)
            ln(c, 10f, 11f, 10f, 16f)
            ln(c, 14f, 11f, 14f, 16f)
        }
        KIcon.Search -> {
            ci(c, 11f, 11f, 6.5f)
            ln(c, 16f, 16f, 21f, 21f)
        }
        KIcon.Close -> {
            ln(c, 6f, 6f, 18f, 18f)
            ln(c, 18f, 6f, 6f, 18f)
        }
        KIcon.Calendar -> {
            rr(c, 4f, 5f, 16f, 15f, 3f)
            ln(c, 4f, 10f, 20f, 10f)
            ln(c, 8f, 3f, 8f, 7f)
            ln(c, 16f, 3f, 16f, 7f)
        }
        KIcon.Battery -> {
            rr(c, 3f, 7f, 16f, 10f, 2.5f)
            ln(c, 21f, 10.5f, 21f, 13.5f)
        }
        KIcon.Note -> {
            pl(c, true, 6f, 3f, 14f, 3f, 19f, 8f, 19f, 21f, 6f, 21f)
            ln(c, 9f, 12f, 16f, 12f)
            ln(c, 9f, 16f, 14f, 16f)
        }
        KIcon.Chevron -> pl(c, false, 9f, 5f, 16f, 12f, 9f, 19f)
        KIcon.Check -> pl(c, false, 5f, 12.5f, 10f, 17.5f, 19f, 7f)
        KIcon.Back -> pl(c, false, 15f, 5f, 8f, 12f, 15f, 19f)
        KIcon.Contrast -> {
            ci(c, 12f, 12f, 9f)
            drawArc(c, 90f, 180f, true, Offset(3f, 3f), Size(18f, 18f))
        }
        KIcon.Shield -> {
            val p = Path()
            p.moveTo(12f, 3f)
            p.lineTo(19.5f, 6f)
            p.lineTo(19.5f, 12f)
            p.cubicTo(19.5f, 16.5f, 16.5f, 19.5f, 12f, 21.5f)
            p.cubicTo(7.5f, 19.5f, 4.5f, 16.5f, 4.5f, 12f)
            p.lineTo(4.5f, 6f)
            p.close()
            drawPath(p, c, style = stroke())
            pl(c, false, 8.5f, 12f, 11f, 14.5f, 15.5f, 9.5f)
        }
        KIcon.Clock -> {
            ci(c, 12f, 12f, 9f)
            pl(c, false, 12f, 7f, 12f, 12f, 15.5f, 14f)
        }
        KIcon.Grid -> {
            rr(c, 4f, 4f, 6.5f, 6.5f, 1.5f)
            rr(c, 13.5f, 4f, 6.5f, 6.5f, 1.5f)
            rr(c, 4f, 13.5f, 6.5f, 6.5f, 1.5f)
            rr(c, 13.5f, 13.5f, 6.5f, 6.5f, 1.5f)
        }
        KIcon.Plus -> {
            ln(c, 12f, 5f, 12f, 19f)
            ln(c, 5f, 12f, 19f, 12f)
        }
        KIcon.Image -> {
            rr(c, 3f, 4f, 18f, 16f, 3f)
            ci(c, 8.5f, 9.5f, 1.8f)
            pl(c, false, 4f, 18f, 10f, 12f, 14f, 16f, 17f, 13f, 20f, 16f)
        }
        KIcon.Folder -> pl(c, true, 3f, 18.5f, 3f, 6f, 9f, 6f, 11.5f, 8.5f, 21f, 8.5f, 21f, 18.5f)
        KIcon.Camera -> {
            rr(c, 3f, 7f, 18f, 13f, 3f)
            ci(c, 12f, 13.5f, 3.5f)
            pl(c, false, 8f, 7f, 9.5f, 4f, 14.5f, 4f, 16f, 7f)
        }
        KIcon.Video -> {
            rr(c, 3f, 6f, 13f, 12f, 3f)
            pl(c, true, 16f, 10.5f, 21f, 7.5f, 21f, 16.5f, 16f, 13.5f)
        }
        KIcon.Magnifier -> {
            ci(c, 10.5f, 10.5f, 6.5f)
            ln(c, 15.5f, 15.5f, 21f, 21f)
            ln(c, 8f, 10.5f, 13f, 10.5f)
            ln(c, 10.5f, 8f, 10.5f, 13f)
        }
        KIcon.Hotspot -> {
            ci(c, 12f, 12f, 1.8f, true)
            ar(c, 12f, 12f, 5f, 135f, 90f)
            ar(c, 12f, 12f, 9f, 135f, 90f)
            ar(c, 12f, 12f, 5f, -45f, 90f)
            ar(c, 12f, 12f, 9f, -45f, 90f)
            ln(c, 12f, 14f, 12f, 21f)
        }
        KIcon.Drag -> {
            ci(c, 9f, 6f, 1.5f, true)
            ci(c, 15f, 6f, 1.5f, true)
            ci(c, 9f, 12f, 1.5f, true)
            ci(c, 15f, 12f, 1.5f, true)
            ci(c, 9f, 18f, 1.5f, true)
            ci(c, 15f, 18f, 1.5f, true)
        }
        KIcon.Eye -> {
            val p = Path()
            p.moveTo(2.5f, 12f)
            p.cubicTo(5f, 7.5f, 8.5f, 6f, 12f, 6f)
            p.cubicTo(15.5f, 6f, 19f, 7.5f, 21.5f, 12f)
            p.cubicTo(19f, 16.5f, 15.5f, 18f, 12f, 18f)
            p.cubicTo(8.5f, 18f, 5f, 16.5f, 2.5f, 12f)
            p.close()
            drawPath(p, c, style = stroke())
            ci(c, 12f, 12f, 2.8f)
        }
    }
}
