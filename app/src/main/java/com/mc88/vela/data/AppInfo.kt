package com.mc88.vela.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.MediaStore

data class AppInfo(
    val id: String,
    val packageName: String,
    val className: String,
    val label: String
) {
    val initial: Char
        get() {
            val c = label.firstOrNull { it.isLetterOrDigit() }?.uppercaseChar() ?: return '#'
            return if (c.isLetter()) c else '#'
        }
}

object AppRepository {
    fun load(context: Context): List<AppInfo> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return pm.queryIntentActivities(intent, 0)
            .mapNotNull { ri ->
                val ai = ri.activityInfo ?: return@mapNotNull null
                if (ai.packageName == context.packageName) return@mapNotNull null
                AppInfo(
                    id = ComponentName(ai.packageName, ai.name).flattenToString(),
                    packageName = ai.packageName,
                    className = ai.name,
                    label = ri.loadLabel(pm).toString()
                )
            }
            .distinctBy { it.id }
            .sortedBy { it.label.lowercase() }
    }
}

object DefaultApps {
    fun resolve(context: Context, apps: List<AppInfo>): List<String> {
        val pm = context.packageManager
        val intents = listOf(
            Intent(Intent.ACTION_DIAL),
            Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")),
            Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com")),
            Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
        )
        val out = ArrayList<String>()
        for (i in intents) {
            val pkg = pm.resolveActivity(i, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo?.packageName ?: continue
            if (pkg == "android") continue
            val app = apps.firstOrNull { it.packageName == pkg } ?: continue
            if (app.id !in out) out.add(app.id)
        }
        return out
    }
}

fun sortApps(apps: List<AppInfo>, mode: String, order: List<String>): List<AppInfo> {
    if (mode != "custom") return apps.sortedBy { it.label.lowercase() }
    val idx = HashMap<String, Int>()
    order.forEachIndexed { i, id -> idx[id] = i }
    return apps.sortedWith(
        compareBy<AppInfo>({ idx[it.id] ?: Int.MAX_VALUE }, { it.label.lowercase() })
    )
}
