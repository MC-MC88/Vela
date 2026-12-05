package com.mc88.vela.utils

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap

data class AppInfo(val label: String, val packageName: String, val icon: android.graphics.drawable.Drawable)

fun getInstalledApps(context: Context, hiddenApps: Set<String>): List<AppInfo> {
    val pm = context.packageManager
    return pm.getInstalledApplications(PackageManager.GET_META_DATA)
        .filter { pm.getLaunchIntentForPackage(it.packageName) != null && !hiddenApps.contains(it.packageName) }
        .map { AppInfo(pm.getApplicationLabel(it).toString(), it.packageName, it.loadIcon(pm)) }
        .sortedBy { it.label }
}

fun launchApp(context: Context, packageName: String) {
    val intent = context.packageManager.getLaunchIntentForPackage(packageName)
    intent?.let { context.startActivity(it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}

fun getIconShape(shape: Int): Shape {
    return when (shape) {
        1 -> RoundedCornerShape(12.dp)
        2 -> RoundedCornerShape(24.dp)
        else -> CircleShape
    }
}

@Composable
fun MonochromeIcon(
    appInfo: AppInfo,
    color: Color,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    val bitmap = appInfo.icon.toBitmap(128, 128).asImageBitmap()
    Image(
        bitmap = bitmap,
        contentDescription = appInfo.label,
        colorFilter = ColorFilter.tint(color),
        modifier = modifier
            .size(56.dp)
            .clip(shape)
    )
}
