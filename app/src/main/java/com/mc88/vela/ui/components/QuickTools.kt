package com.mc88.vela.ui.components

import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun QuickToolsOverlay(accentColor: Color, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val tools = listOf(
        Triple("Wi-Fi", Icons.Default.Wifi) { context.startActivity(Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)) },
        Triple("Bluetooth", Icons.Default.Bluetooth) { context.startActivity(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)) },
        Triple("Torch", Icons.Default.FlashOn) { },
        Triple("Airplane", Icons.Default.AirplanemodeActive) { context.startActivity(Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS)) },
        Triple("Data", Icons.Default.DataUsage) { context.startActivity(Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)) },
        Triple("Screenshot", Icons.Default.Screenshot) { },
        Triple("Silent", Icons.Default.VolumeOff) { },
        Triple("Rotate", Icons.Default.ScreenRotation) { }
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.85f))
            .clickable { onDismiss() }
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(24.dp)
                .background(Color.DarkGray.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                .padding(16.dp)
        ) {
            tools.chunked(4).forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    row.forEach { (name, icon, action) ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clickable { action.invoke() }
                                .padding(8.dp)
                        ) {
                            Icon(icon, contentDescription = name, tint = accentColor, modifier = Modifier.size(32.dp))
                            Spacer(Modifier.height(4.dp))
                            Text(name, color = accentColor, fontSize = 10.sp)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
