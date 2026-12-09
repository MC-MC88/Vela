package com.mc88.vela.ui.components

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mc88.vela.data.AppInfo
import com.mc88.vela.data.ColorIcon
import com.mc88.vela.data.Folder
import com.mc88.vela.data.IconStore
import com.mc88.vela.ui.theme.FW
import com.mc88.vela.ui.theme.LocalVela
import com.mc88.vela.ui.theme.LocalSettings
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

val SquircleShape: Shape = GenericShape { size, _ ->
    val a = size.width / 2f
    val b = size.height / 2f
    val steps = 96
    for (i in 0..steps) {
        val t = i * 2.0 * PI / steps
        val c = cos(t)
        val s = sin(t)
        val x = a + a * sign(c) * abs(c).pow(0.5)
        val y = b + b * sign(s) * abs(s).pow(0.5)
        if (i == 0) moveTo(x.toFloat(), y.toFloat()) else lineTo(x.toFloat(), y.toFloat())
    }
    close()
}

class ShapeOption(val id: String, val name: String, val shape: Shape)

object IconShapes {
    val all = listOf(
        ShapeOption("circle", "Circle", CircleShape),
        ShapeOption("squircle", "Squircle", SquircleShape),
        ShapeOption("rounded", "Rounded", RoundedCornerShape(26)),
        ShapeOption("square", "Square", RoundedCornerShape(10)),
        ShapeOption("leaf", "Leaf", RoundedCornerShape(topStartPercent = 50, topEndPercent = 14, bottomEndPercent = 50, bottomStartPercent = 14))
    )

    fun byId(id: String): Shape = (all.firstOrNull { it.id == id } ?: all[1]).shape
}

@Composable
fun AppGlyph(app: AppInfo, size: Dp, modifier: Modifier = Modifier, bare: Boolean = false) {
    val s = LocalSettings.current
    if (s.naturalIcons) NaturalGlyph(app, size, modifier) else MonoGlyph(app, size, modifier, bare)
}

@Composable
private fun MonoGlyph(app: AppInfo, size: Dp, modifier: Modifier, bare: Boolean) {
    val t = LocalVela.current
    val s = LocalSettings.current
    val context = LocalContext.current
    var mask by remember(app.id) { mutableStateOf(IconStore.peek(app.id)) }
    LaunchedEffect(app.id) { if (mask == null) mask = IconStore.mask(context, app) }
    val alpha by animateFloatAsState(if (mask != null) 1f else 0f, label = "glyphAlpha")
    val shape = IconShapes.byId(s.iconShape)
    val tile = s.iconBg && !bare
    val base = if (tile) {
        Modifier
            .clip(shape)
            .background(t.panel)
            .border(0.5.dp, t.line, shape)
    } else Modifier
    Box(modifier.size(size).then(base), contentAlignment = Alignment.Center) {
        val m = mask
        if (m != null) {
            val k = if (tile) 1f else if (bare) 1.1f else 1.22f
            Image(
                bitmap = m,
                contentDescription = null,
                colorFilter = ColorFilter.tint(t.ink),
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        this.alpha = alpha
                        scaleX = k
                        scaleY = k
                    }
            )
        }
    }
}

@Composable
private fun NaturalGlyph(app: AppInfo, size: Dp, modifier: Modifier) {
    val t = LocalVela.current
    val s = LocalSettings.current
    val context = LocalContext.current
    var icon by remember(app.id) { mutableStateOf(IconStore.peekColor(app.id)) }
    LaunchedEffect(app.id) { if (icon == null) icon = IconStore.color(context, app) }
    val alpha by animateFloatAsState(if (icon != null) 1f else 0f, label = "naturalAlpha")
    val shape = IconShapes.byId(s.iconShape)
    Box(
        modifier
            .size(size)
            .clip(shape)
            .background(t.surface),
        contentAlignment = Alignment.Center
    ) {
        val ic = icon
        if (ic != null) {
            Image(
                bitmap = ic.bitmap,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        this.alpha = alpha
                        val k = if (ic.adaptive) 1.5f else 0.9f
                        scaleX = k
                        scaleY = k
                    }
            )
        }
    }
}

@Composable
fun AppItem(
    app: AppInfo,
    showLabel: Boolean,
    onLaunch: (AppInfo, Rect) -> Unit,
    onMenu: (AppInfo) -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp? = null
) {
    val t = LocalVela.current
    val s = LocalSettings.current
    val haptics = LocalHapticFeedback.current
    var bounds by remember { mutableStateOf(Rect.Zero) }
    Column(
        modifier
            .pressable(
                onTap = { onLaunch(app, bounds) },
                onLong = {
                    if (s.haptics) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onMenu(app)
                }
            )
            .padding(vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AppGlyph(app, iconSize ?: s.uiIconSize.dp, Modifier.onGloballyPositioned { bounds = it.boundsInRoot() })
        if (showLabel) {
            Spacer(Modifier.height(6.dp))
            KText(
                app.label,
                size = 12.sp,
                color = t.ink,
                maxLines = 1,
                align = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
        }
    }
}

@Composable
fun FolderItem(
    folder: Folder,
    apps: List<AppInfo>,
    showLabel: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val t = LocalVela.current
    val s = LocalSettings.current
    val size = s.uiIconSize.dp
    val shape = IconShapes.byId(s.iconShape)
    Column(
        modifier
            .pressable(onClick)
            .padding(vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .size(size)
                .clip(shape)
                .background(t.surfaceHigh)
                .border(0.5.dp, t.line, shape),
            contentAlignment = Alignment.Center
        ) {
            val mini = size * 0.34f
            val gap = size * 0.06f
            Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                apps.take(4).chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                        row.forEach { AppGlyph(it, mini, bare = true) }
                    }
                }
            }
        }
        if (showLabel) {
            Spacer(Modifier.height(6.dp))
            KText(
                folder.name.ifBlank { "Folder" },
                size = 12.sp,
                color = t.ink,
                maxLines = 1,
                align = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
        }
    }
}

@Composable
fun VelaLogo(
    modifier: Modifier = Modifier,
    progress: Float = 1f,
    showBackground: Boolean = true,
    dark: Color = Color(0xFF121212),
    ink: Color = Color(0xFFF2F2F2),
    spark: Color = Color(0xFFC8F169)
) {
    Canvas(modifier) {
        val u = size.minDimension / 108f
        if (showBackground) drawRoundRect(dark, cornerRadius = CornerRadius(30f * u, 30f * u))
        val hull = (progress / 0.35f).coerceIn(0f, 1f)
        val sail = ((progress - 0.2f) / 0.5f).coerceIn(0f, 1f)
        val sp = ((progress - 0.7f) / 0.3f).coerceIn(0f, 1f)
        drawLine(ink, Offset(36f * u, 84f * u), Offset((36f + 46f * hull) * u, 84f * u), 5f * u, StrokeCap.Round)
        val path = Path().apply {
            moveTo(46f * u, 24f * u)
            lineTo(46f * u, 76f * u)
            lineTo(78f * u, 76f * u)
            cubicTo(76f * u, 52f * u, 64f * u, 36f * u, 46f * u, 24f * u)
            close()
        }
        withTransform({ scale(sail, sail, Offset(46f * u, 76f * u)) }) {
            drawPath(path, ink.copy(alpha = sail))
        }
        drawCircle(spark, 5.5f * u * sp, Offset(32f * u, 38f * u))
    }
}
