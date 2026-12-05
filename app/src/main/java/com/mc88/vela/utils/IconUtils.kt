package com.mc88.vela.utils

import android.content.pm.PackageManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun MonochromeIcon(
    appInfo: AppInfo,
    color: Color,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    
    val bitmapState = produceState<androidx.compose.ui.graphics.ImageBitmap?>(initialValue = null, appInfo.packageName) {
        value = withContext(Dispatchers.IO) {
            try {
                val drawable = context.packageManager.getApplicationIcon(appInfo.packageName)
                val bitmap = drawable.toBitmap(width = 128, height = 128)
                val colorMatrix = ColorMatrix().apply { setToSaturation(0f) }
                val canvas = android.graphics.Canvas(bitmap)
                val paint = android.graphics.Paint().apply {
                    this.colorFilter = android.graphics.ColorMatrixColorFilter(colorMatrix)
                }
                canvas.drawBitmap(bitmap, 0f, 0f, paint)
                bitmap.asImageBitmap()
            } catch (e: PackageManager.NameNotFoundException) {
                null
            }
        }
    }

    if (bitmapState.value != null) {
        Image(
            bitmap = bitmapState.value!!,
            contentDescription = appInfo.label,
            colorFilter = ColorFilter.tint(color),
            modifier = modifier
                .size(56.dp)
                .clip(shape)
        )
    }
}
