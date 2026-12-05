package com.mc88.vela.utils

import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap

@Composable
fun MonochromeIcon(
    context: Context,
    packageName: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val packageManager = context.packageManager
    try {
        val drawable = packageManager.getApplicationIcon(packageName)
        val bitmap = drawable.toBitmap(width = 96, height = 96)
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = null,
            modifier = modifier,
            colorFilter = ColorFilter.tint(color)
        )
    } catch (e: PackageManager.NameNotFoundException) {
    }
}
