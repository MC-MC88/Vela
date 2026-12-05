package com.mc88.vela.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mc88.vela.utils.AppInfo
import com.mc88.vela.utils.MonochromeIcon
import com.mc88.vela.utils.getIconShape
import com.mc88.vela.utils.launchApp

@Composable
fun AppDrawer(
    apps: List<AppInfo>,
    accent: Color,
    shape: Int,
    fontSize: Float,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.95f))
            .padding(24.dp)
    ) {
        Text(
            "All Apps",
            color = accent,
            fontSize = 24.sp,
            fontWeight = FontWeight.Thin,
            modifier = Modifier.clickable { onDismiss() }
        )
        Spacer(modifier = Modifier.height(24.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            items(apps) { app ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { launchApp(context, app.packageName) }
                ) {
                    MonochromeIcon(app, accent, getIconShape(shape))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(app.label, color = accent, fontSize = 11.sp * fontSize, maxLines = 1)
                }
            }
        }
    }
}
