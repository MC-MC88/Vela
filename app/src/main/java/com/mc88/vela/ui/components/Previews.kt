package com.mc88.vela.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mc88.vela.ui.theme.FW
import com.mc88.vela.ui.theme.VelaTheme
import com.mc88.vela.ui.theme.LocalVela
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ThemeCard(th: VelaTheme, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, height: Int = 164) {
    val t = LocalVela.current
    val shape = RoundedCornerShape(26.dp)
    Column(modifier.pressable(onClick, scaleDown = 0.96f), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(height.dp)
                .clip(shape)
                .background(th.bg)
                .border(if (selected) 2.5.dp else 0.5.dp, if (selected) t.accent else t.line, shape)
        ) {
            Column(Modifier.padding(14.dp)) {
                Box(
                    Modifier
                        .size(width = 24.dp, height = 5.dp)
                        .clip(CircleShape)
                        .background(th.muted)
                )
                Spacer(Modifier.height(8.dp))
                KText("09", size = 30.sp, weight = FW.Thin, color = th.ink, lineHeight = 28.sp)
                KText("41", size = 30.sp, weight = FW.Thin, color = th.accent, lineHeight = 28.sp)
                Spacer(Modifier.height(10.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(20.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(th.surface)
                )
            }
            Row(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(4) {
                    Box(
                        Modifier
                            .size(16.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(th.surfaceHigh)
                    )
                }
            }
            if (selected) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(t.accent),
                    contentAlignment = Alignment.Center
                ) {
                    KIconView(KIcon.Check, tint = t.onAccent, dp = 13.dp)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        KText(th.name, size = 13.sp, weight = FW.Medium, color = if (selected) t.ink else t.muted)
    }
}

@Composable
fun ClockPreview(style: Int, label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val t = LocalVela.current
    val shape = RoundedCornerShape(22.dp)
    Column(modifier.pressable(onClick, scaleDown = 0.96f), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(112.dp)
                .clip(shape)
                .background(t.surface)
                .border(if (selected) 2.5.dp else 0.5.dp, if (selected) t.accent else t.line, shape),
            contentAlignment = Alignment.Center
        ) {
            when (style) {
                0 -> Column(horizontalAlignment = Alignment.Start) {
                    KText("09", size = 36.sp, weight = FW.Thin, lineHeight = 32.sp)
                    KText("41", size = 36.sp, weight = FW.Thin, color = t.accent, lineHeight = 32.sp)
                }
                1 -> KText(
                    buildAnnotatedString {
                        append("09")
                        withStyle(SpanStyle(color = t.accent)) { append(":") }
                        append("41")
                    },
                    size = 30.sp,
                    weight = FW.Thin
                )
                else -> Canvas(Modifier.size(64.dp)) {
                    val c = center
                    val r = size.minDimension / 2f
                    drawCircle(t.ink.copy(alpha = 0.2f), r, c, style = Stroke(1.5.dp.toPx()))
                    for (i in 0 until 4) {
                        val a = Math.toRadians(i * 90.0)
                        val ca = cos(a).toFloat()
                        val sa = sin(a).toFloat()
                        drawLine(
                            t.muted,
                            Offset(c.x + ca * (r - 3.dp.toPx()), c.y + sa * (r - 3.dp.toPx())),
                            Offset(c.x + ca * (r - 8.dp.toPx()), c.y + sa * (r - 8.dp.toPx())),
                            strokeWidth = 1.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                    val ha = Math.toRadians(9.0 * 30.0 + 41 / 2.0 - 90.0)
                    val ma = Math.toRadians(41.0 * 6.0 - 90.0)
                    drawLine(t.ink, c, Offset(c.x + cos(ha).toFloat() * r * 0.45f, c.y + sin(ha).toFloat() * r * 0.45f), 3.dp.toPx(), StrokeCap.Round)
                    drawLine(t.accent, c, Offset(c.x + cos(ma).toFloat() * r * 0.68f, c.y + sin(ma).toFloat() * r * 0.68f), 2.dp.toPx(), StrokeCap.Round)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        KText(label, size = 13.sp, weight = FW.Medium, color = if (selected) t.ink else t.muted)
    }
}

@Composable
fun LayoutPreview(mode: String, modifier: Modifier = Modifier) {
    val t = LocalVela.current
    Canvas(modifier.size(width = 68.dp, height = 116.dp)) {
        val r = CornerRadius(14.dp.toPx())
        drawRoundRect(t.ink.copy(alpha = 0.4f), cornerRadius = r, style = Stroke(1.5.dp.toPx()))
        val d = 1.dp.toPx()
        if (mode == "drawer") {
            drawRoundRect(t.ink, Offset(10 * d, 14 * d), Size(26 * d, 7 * d), CornerRadius(3.5f * d))
            drawRoundRect(t.accent, Offset(10 * d, 24 * d), Size(18 * d, 7 * d), CornerRadius(3.5f * d))
            drawRoundRect(t.surfaceHigh, Offset(10 * d, 40 * d), Size(48 * d, 16 * d), CornerRadius(5 * d))
            for (i in 0 until 3) {
                drawRoundRect(t.surfaceHigh, Offset((10 + i * 16) * d, 64 * d), Size(12 * d, 12 * d), CornerRadius(4 * d))
            }
            drawRoundRect(t.surfaceHigh, Offset(8 * d, 85 * d), Size(52 * d, 8 * d), CornerRadius(4 * d))
            drawRoundRect(t.accent, Offset(8 * d, 97 * d), Size(52 * d, 12 * d), CornerRadius(6 * d))
        } else {
            for (row in 0 until 5) {
                for (col in 0 until 4) {
                    drawRoundRect(
                        if (row == 0 && col < 2) t.accent else t.surfaceHigh,
                        Offset((9 + col * 14) * d, (12 + row * 17) * d),
                        Size(10 * d, 10 * d),
                        CornerRadius(3.5f * d)
                    )
                }
            }
            drawRoundRect(t.accent, Offset(8 * d, 99 * d), Size(52 * d, 10 * d), CornerRadius(5 * d))
        }
    }
}
