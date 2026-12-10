package com.mc88.vela.ui.components

import com.mc88.vela.data.Lang
import com.mc88.vela.system.Sounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Shape
import com.mc88.vela.ui.theme.FW
import com.mc88.vela.ui.theme.LocalFonts
import com.mc88.vela.ui.theme.LocalVela
import kotlin.math.roundToInt

@Composable
fun KText(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    size: TextUnit = 14.sp,
    weight: FW = FW.Regular,
    color: Color = LocalVela.current.ink,
    align: TextAlign = TextAlign.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    lineHeight: TextUnit = TextUnit.Unspecified
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = TextStyle(
            color = color,
            fontSize = size,
            fontFamily = LocalFonts.current[weight],
            textAlign = align,
            letterSpacing = letterSpacing,
            lineHeight = lineHeight
        ),
        overflow = TextOverflow.Ellipsis,
        maxLines = maxLines
    )
}

@Composable
fun KText(
    text: String,
    modifier: Modifier = Modifier,
    size: TextUnit = 14.sp,
    weight: FW = FW.Regular,
    color: Color = LocalVela.current.ink,
    align: TextAlign = TextAlign.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    lineHeight: TextUnit = TextUnit.Unspecified
) {
    KText(AnnotatedString(Lang.tr(text)), modifier, size, weight, color, align, maxLines, letterSpacing, lineHeight)
}

fun Modifier.pressable(
    onTap: () -> Unit,
    onLong: (() -> Unit)? = null,
    scaleDown: Float = 0.94f
): Modifier = composed {
    val tap by rememberUpdatedState(onTap)
    val long by rememberUpdatedState(onLong)
    var pressed by remember { mutableStateOf(false) }
    val s by animateFloatAsState(
        if (pressed) scaleDown else 1f,
        spring(dampingRatio = 0.55f, stiffness = 600f),
        label = "press"
    )
    this
        .graphicsLayer {
            scaleX = s
            scaleY = s
        }
        .pointerInput(Unit) {
            detectTapGestures(
                onPress = {
                    pressed = true
                    tryAwaitRelease()
                    pressed = false
                },
                onLongPress = { long?.invoke() },
                onTap = { tap() }
            )
        }
}

@Composable
fun KSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    val t = LocalVela.current
    val x by animateDpAsState(if (checked) 21.dp else 3.dp, spring(dampingRatio = 0.7f, stiffness = 500f), label = "knob")
    val track by animateColorAsState(if (checked) t.accent else t.surfaceHigh, label = "track")
    val knob by animateColorAsState(if (checked) t.onAccent else t.muted, label = "knobColor")
    Box(
        Modifier
            .size(width = 50.dp, height = 30.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(track)
            .pointerInput(checked) { detectTapGestures { onChange(!checked) } }
    ) {
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .offset(x = x)
                .size(24.dp)
                .clip(CircleShape)
                .background(knob)
        )
    }
}

@Composable
fun KSlider(
    value: Float,
    onChange: (Float) -> Unit,
    range: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier
) {
    val t = LocalVela.current
    val cb by rememberUpdatedState(onChange)
    var width by remember { mutableFloatStateOf(1f) }
    val knobPx = with(LocalDensity.current) { 22.dp.toPx() }
    val frac = ((value - range.start) / (range.endInclusive - range.start)).coerceIn(0f, 1f)
    Box(
        modifier
            .height(36.dp)
            .onSizeChanged { width = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(range) {
                detectTapGestures { o ->
                    val f = ((o.x - knobPx / 2) / (width - knobPx)).coerceIn(0f, 1f)
                    cb(range.start + f * (range.endInclusive - range.start))
                }
            }
            .pointerInput(range) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val f = ((change.position.x - knobPx / 2) / (width - knobPx)).coerceIn(0f, 1f)
                    cb(range.start + f * (range.endInclusive - range.start))
                }
            }
    ) {
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape)
                .background(t.surfaceHigh)
        )
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth(frac)
                .height(4.dp)
                .clip(CircleShape)
                .background(t.accent)
        )
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .offset { androidx.compose.ui.unit.IntOffset(((width - knobPx) * frac).roundToInt(), 0) }
                .size(22.dp)
                .clip(CircleShape)
                .background(t.accent)
        )
    }
}

@Composable
fun KChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val t = LocalVela.current
    val bg by animateColorAsState(if (selected) t.accent else t.surface, label = "chipBg")
    val fg by animateColorAsState(if (selected) t.onAccent else t.ink, label = "chipFg")
    val context = LocalContext.current
    Box(
        modifier
            .pressable({
                Sounds.play(context, Sounds.TICK)
                onClick()
            }, scaleDown = 0.96f)
            .height(44.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        KText(label, size = 14.sp, weight = FW.Medium, color = fg, maxLines = 1)
    }
}

@Composable
fun KButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, filled: Boolean = true) {
    val t = LocalVela.current
    Box(
        modifier
            .pressable(onClick, scaleDown = 0.97f)
            .height(54.dp)
            .clip(RoundedCornerShape(27.dp))
            .background(if (filled) t.accent else t.surfaceHigh),
        contentAlignment = Alignment.Center
    ) {
        KText(text, size = 16.sp, weight = FW.Medium, color = if (filled) t.onAccent else t.ink, maxLines = 1)
    }
}

@Composable
fun KIconButton(icon: KIcon, onClick: () -> Unit, modifier: Modifier = Modifier, filled: Boolean = false) {
    val t = LocalVela.current
    Box(
        modifier
            .pressable(onClick)
            .size(44.dp)
            .clip(CircleShape)
            .background(if (filled) t.surfaceHigh else Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        KIconView(icon, tint = t.ink, dp = 22.dp)
    }
}

@Composable
fun SectionTitle(text: String) {
    val t = LocalVela.current
    KText(
        text,
        size = 13.sp,
        weight = FW.Medium,
        color = t.accent,
        modifier = Modifier.padding(top = 28.dp, bottom = 10.dp, start = 4.dp),
        letterSpacing = 0.6.sp
    )
}

@Composable
fun SettingCard(content: @Composable () -> Unit) {
    val t = LocalVela.current
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(t.surface)
            .padding(horizontal = 18.dp, vertical = 6.dp)
    ) { content() }
}

@Composable
fun SettingRow(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    isNew: Boolean = false,
    trailing: @Composable () -> Unit = {}
) {
    val t = LocalVela.current
    val base = if (onClick != null) modifier.pressable(onClick, scaleDown = 0.985f) else modifier
    Row(
        base
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                KText(title, size = 16.sp, weight = FW.Regular)
                if (isNew) {
                    Spacer(Modifier.width(8.dp))
                    NewBadge()
                }
            }
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                KText(subtitle, size = 13.sp, color = t.muted)
            }
        }
        Spacer(Modifier.width(12.dp))
        trailing()
    }
}

@Composable
fun ToggleRow(title: String, subtitle: String?, checked: Boolean, isNew: Boolean = false, onChange: (Boolean) -> Unit) {
    val context = LocalContext.current
    val change: (Boolean) -> Unit = {
        Sounds.play(context, if (it) Sounds.ON else Sounds.OFF)
        onChange(it)
    }
    SettingRow(title, subtitle, onClick = { change(!checked) }, isNew = isNew) {
        KSwitch(checked, change)
    }
}

@Composable
fun NewBadge() {
    val t = LocalVela.current
    Box(
        Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(t.accent)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        KText("NEW", size = 10.sp, weight = FW.Medium, color = t.onAccent)
    }
}

@Composable
fun Divider() {
    val t = LocalVela.current
    Box(
        Modifier
            .fillMaxWidth()
            .height(0.5.dp)
            .background(t.line)
    )
}

@Composable
fun SelectBorder(selected: Boolean, shape: Shape): Modifier {
    val t = LocalVela.current
    return Modifier.border(if (selected) 2.dp else 0.5.dp, if (selected) t.accent else t.line, shape)
}

@Composable
fun Pill(text: String, modifier: Modifier = Modifier) {
    val t = LocalVela.current
    Row(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(t.accent)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        KText(text, size = 13.sp, weight = FW.Medium, color = t.onAccent)
    }
}

fun Dp.half(): Dp = this / 2

@Composable
fun Modifier.staggerIn(active: Boolean, index: Int, distance: Float = 56f): Modifier {
    val a = remember { Animatable(0f) }
    LaunchedEffect(active) {
        if (active) {
            delay(100L + index * 90L)
            a.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
        } else {
            a.snapTo(0f)
        }
    }
    return this.graphicsLayer {
        alpha = a.value
        translationY = (1f - a.value) * distance
    }
}
