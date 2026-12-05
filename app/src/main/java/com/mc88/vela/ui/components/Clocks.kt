package com.mc88.vela.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun VelaClock(style: Int, color: Color, fontSizeScale: Float) {
    var time by remember { mutableStateOf("00:00") }
    var date by remember { mutableStateOf("") }
    
    LaunchedEffect(Unit) {
        while (true) {
            val now = Calendar.getInstance().time
            time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
            date = SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(now)
            delay(1000)
        }
    }

    val baseSize = 84.sp * fontSizeScale

    if (style == 0) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(date, color = color.copy(alpha = 0.6f), fontSize = 16.sp * fontSizeScale, fontWeight = FontWeight.Medium)
            Text(time, color = color, fontSize = baseSize, fontWeight = FontWeight.Thin, letterSpacing = (-2).sp)
        }
    } else if (style == 1) {
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            val parts = time.split(":")
            val hour = parts.getOrNull(0) ?: "00"
            val minute = parts.getOrNull(1) ?: "00"
            
            Text(hour, color = color, fontSize = baseSize, fontWeight = FontWeight.Light)
            Text(minute, color = color, fontSize = baseSize, fontWeight = FontWeight.ExtraBold)
            Text(date, color = color.copy(alpha = 0.6f), fontSize = 14.sp * fontSizeScale)
        }
    } else {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            Text(time, color = color, fontSize = baseSize, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.width(8.dp))
            Text(date, color = color.copy(alpha = 0.6f), fontSize = 14.sp * fontSizeScale, modifier = Modifier.padding(bottom = 16.dp))
        }
    }
}
