package com.mc88.vela.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class QuickTool(val name: String, val icon: ImageVector)

@Composable
fun QuickTools(onDismiss: () -> Unit, accentColor: Color) {
    val tools = listOf(
        QuickTool("Wi-Fi", Icons.Default.Wifi),
        QuickTool("Bluetooth", Icons.Default.Bluetooth),
        QuickTool("Torch", Icons.Default.FlashOn),
        QuickTool("Airplane", Icons.Default.AirplanemodeActive),
        QuickTool("Data", Icons.Default.DataUsage),
        QuickTool("Screenshot", Icons.Default.Screenshot),
        QuickTool("Silent", Icons.Default.VolumeOff),
        QuickTool("Rotate", Icons.Default.ScreenRotation)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.8f))
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.padding(32.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(tools) { tool ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(accentColor.copy(alpha = 0.1f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = tool.icon, contentDescription = tool.name, tint = accentColor)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = tool.name, color = accentColor, fontSize = 12.sp)
                }
            }
        }
    }
}
