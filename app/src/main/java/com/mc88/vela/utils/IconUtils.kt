package com.mc88.vela.utils

import android.content.pm.PackageManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap

@Composable
fun MonochromeIcon(
    appInfo: AppInfo,
    color: Color,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bitmap = remember(appInfo.packageName) {
        try {
            val drawable = context.packageManager.getApplicationIcon(appInfo.packageName)
            drawable.toBitmap(width = 128, height = 128).asImageBitmap()
        } catch (e: PackageManager.NameNotFoundException) {
            null
        }
    }

    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = appInfo.label,
            colorFilter = ColorFilter.tint(color),
            modifier = modifier
                .size(56.dp)
                .clip(shape)
        )
    }
}
