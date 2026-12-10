package com.mc88.vela.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mc88.vela.system.NavImages
import com.mc88.vela.system.Permissions
import com.mc88.vela.ui.components.Divider
import com.mc88.vela.ui.components.KChip
import com.mc88.vela.ui.components.KText
import com.mc88.vela.ui.components.SectionTitle
import com.mc88.vela.ui.components.SettingCard
import com.mc88.vela.ui.components.SettingRow
import com.mc88.vela.ui.components.ToggleRow
import com.mc88.vela.ui.theme.LocalResumeTick
import com.mc88.vela.ui.theme.LocalSettings
import com.mc88.vela.ui.theme.LocalVela

private class Slot(
    val key: String,
    val label: String,
    val default: String,
    val symbol: () -> String,
    val setSymbol: (String) -> Unit,
    val image: () -> Boolean,
    val setImage: (Boolean) -> Unit
)

@Composable
private fun ChipRow(title: String, options: List<String>, selected: Int, onPick: (Int) -> Unit) {
    Column(Modifier.padding(vertical = 14.dp)) {
        KText(title, size = 16.sp)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            options.forEachIndexed { i, name -> KChip(name, selected == i, { onPick(i) }, Modifier.weight(1f)) }
        }
    }
}

@Composable
fun NavSection() {
    val s = LocalSettings.current
    val t = LocalVela.current
    val context = LocalContext.current
    val tick = LocalResumeTick.current
    val accessOk = remember(tick) { Permissions.accessibility(context) }
    var target by remember { mutableStateOf<Slot?>(null) }
    val slots = listOf(
        Slot("back", "Back", "◁", { s.navSymBack }, { s.navSymBack = it }, { s.navImgBack }, { s.navImgBack = it }),
        Slot("home", "Home", "○", { s.navSymHome }, { s.navSymHome = it }, { s.navImgHome }, { s.navImgHome = it }),
        Slot("recents", "Recent apps", "□", { s.navSymRecents }, { s.navSymRecents = it }, { s.navImgRecents }, { s.navImgRecents = it })
    )
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val slot = target
        if (uri != null && slot != null && NavImages.save(context, slot.key, uri)) {
            slot.setImage(true)
            s.navRev = s.navRev + 1
        }
    }

    SectionTitle("FLOATING SHORTCUTS")
    SettingCard {
        ToggleRow("Back, Home and Recents", "Big buttons above every app, to replace the phone's navigation bar", s.navOn, isNew = true) { s.navOn = it }
        if (s.navOn && !accessOk) {
            Divider()
            SettingRow("Turn on Accessibility", "Needed to show the buttons above other apps", onClick = { Permissions.openAccessibility(context) })
        }
        if (s.navOn) {
            Divider()
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val box = when (s.navSize) { 0 -> 44; 2 -> 68; else -> 56 }
                slots.forEach { slot ->
                    Box(
                        Modifier
                            .padding(horizontal = 4.dp)
                            .size(box.dp)
                            .clip(if (s.navShape == 0) CircleShape else RoundedCornerShape(if (s.navShape == 1) 16.dp else 6.dp))
                            .background(t.surfaceHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        KText(if (slot.image()) "🖼" else slot.symbol(), size = (box * 0.42f).sp)
                    }
                }
            }
            Divider()
            ChipRow("Position", listOf("Bottom", "Left", "Right"), s.navPos) { s.navPos = it }
            Divider()
            ChipRow("Size", listOf("Small", "Medium", "Large"), s.navSize) { s.navSize = it }
            Divider()
            ChipRow("Shape", listOf("Circle", "Rounded", "Square"), s.navShape) { s.navShape = it }
            Divider()
            ChipRow("Background", listOf("Soft", "Medium", "Strong"), s.navOpacity) { s.navOpacity = it }
            Divider()
            ToggleRow("Hide inside Vela", "Show the buttons only in other apps", s.navHideVela) { s.navHideVela = it }
            slots.forEach { slot ->
                Divider()
                Column(Modifier.padding(vertical = 14.dp)) {
                    KText("${slot.label} button", size = 16.sp)
                    KText("Type any symbol or emoji, or choose a picture", size = 13.sp, color = t.muted)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(t.surfaceHigh),
                            contentAlignment = Alignment.Center
                        ) {
                            BasicTextField(
                                value = slot.symbol(),
                                onValueChange = {
                                    slot.setSymbol(it.take(4))
                                    slot.setImage(false)
                                    s.navRev = s.navRev + 1
                                },
                                singleLine = true,
                                textStyle = TextStyle(color = t.ink, fontSize = 22.sp, textAlign = TextAlign.Center),
                                cursorBrush = SolidColor(t.accent),
                                modifier = Modifier.width(48.dp)
                            )
                        }
                        KChip("Picture", slot.image(), {
                            target = slot
                            picker.launch("image/*")
                        }, Modifier.weight(1f))
                        KChip("Reset", false, {
                            slot.setSymbol(slot.default)
                            slot.setImage(false)
                            s.navRev = s.navRev + 1
                        }, Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
