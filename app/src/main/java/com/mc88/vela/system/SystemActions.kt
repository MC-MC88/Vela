package com.mc88.vela.system

import android.Manifest
import android.app.role.RoleManager
import android.content.ComponentName
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.provider.Settings
import android.view.View
import androidx.compose.ui.geometry.Rect
import androidx.core.app.ActivityOptionsCompat
import androidx.core.content.ContextCompat
import com.mc88.vela.data.AppInfo
import java.security.MessageDigest

object SystemActions {
    fun launch(context: Context, view: View?, app: AppInfo, bounds: Rect?) {
        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setComponent(ComponentName(app.packageName, app.className))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        val options = if (view != null && bounds != null && bounds.width > 0f) {
            ActivityOptionsCompat.makeScaleUpAnimation(
                view,
                bounds.left.toInt(),
                bounds.top.toInt(),
                bounds.width.toInt(),
                bounds.height.toInt()
            ).toBundle()
        } else null
        runCatching { context.startActivity(intent, options) }
    }

    fun appInfo(context: Context, pkg: String) {
        start(context, Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$pkg")))
    }

    fun uninstall(context: Context, pkg: String) {
        start(context, Intent(Intent.ACTION_DELETE, Uri.parse("package:$pkg")))
    }

    fun openClock(context: Context) {
        start(context, Intent(AlarmClock.ACTION_SHOW_ALARMS))
    }

    fun open(context: Context, action: String) {
        start(context, Intent(action))
    }

    fun setWallpaper(context: Context, uri: android.net.Uri) {
        val app = context.applicationContext
        val main = android.os.Handler(android.os.Looper.getMainLooper())
        Thread {
            val ok = runCatching {
                app.contentResolver.openInputStream(uri)?.use { android.app.WallpaperManager.getInstance(app).setStream(it) }
            }.isSuccess
            main.post { android.widget.Toast.makeText(app, com.mc88.vela.data.Lang.t(if (ok) "Wallpaper updated" else "Could not set the wallpaper"), android.widget.Toast.LENGTH_SHORT).show() }
        }.start()
    }

    fun start(context: Context, intent: Intent) {
        runCatching { context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    }
}

object Permissions {
    fun calendar(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED

    fun writeSettings(context: Context): Boolean = Settings.System.canWrite(context)

    fun accessibility(context: Context): Boolean {
        if (VelaAccessibilityService.instance != null) return true
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        val cn = ComponentName(context, VelaAccessibilityService::class.java)
        return enabled.split(':').any {
            it.equals(cn.flattenToString(), true) || it.equals(cn.flattenToShortString(), true)
        }
    }

    fun isDefaultHome(context: Context): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val res = context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        return res?.activityInfo?.packageName == context.packageName
    }

    fun homeIntent(context: Context): Intent {
        if (Build.VERSION.SDK_INT >= 29) {
            val rm = context.getSystemService(RoleManager::class.java)
            if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME) && !rm.isRoleHeld(RoleManager.ROLE_HOME)) {
                return rm.createRequestRoleIntent(RoleManager.ROLE_HOME)
            }
        }
        return Intent(Settings.ACTION_HOME_SETTINGS)
    }

    fun openWriteSettings(context: Context) {
        SystemActions.start(
            context,
            Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:${context.packageName}"))
        )
    }

    fun openAccessibility(context: Context) {
        SystemActions.open(context, Settings.ACTION_ACCESSIBILITY_SETTINGS)
    }
}

object Pin {
    fun hash(pin: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest("mc88.vela.$pin".toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}

data class CalEvent(val title: String, val begin: Long, val end: Long, val allDay: Boolean)

object CalendarReader {
    fun next(context: Context): CalEvent? {
        val now = System.currentTimeMillis()
        val builder = CalendarContract.Instances.CONTENT_URI.buildUpon()
        ContentUris.appendId(builder, now)
        ContentUris.appendId(builder, now + 7L * 24L * 3600L * 1000L)
        val projection = arrayOf(
            CalendarContract.Instances.TITLE,
            CalendarContract.Instances.BEGIN,
            CalendarContract.Instances.END,
            CalendarContract.Instances.ALL_DAY
        )
        return runCatching {
            context.contentResolver.query(builder.build(), projection, null, null, "begin ASC")?.use { c ->
                var result: CalEvent? = null
                while (c.moveToNext()) {
                    val end = c.getLong(2)
                    if (end > now) {
                        result = CalEvent(c.getString(0) ?: "Event", c.getLong(1), end, c.getInt(3) == 1)
                        break
                    }
                }
                result
            }
        }.getOrNull()
    }
}
