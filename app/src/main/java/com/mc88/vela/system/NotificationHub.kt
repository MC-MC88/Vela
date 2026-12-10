package com.mc88.vela.system

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.compose.runtime.mutableStateOf

data class Note(
    val key: String,
    val app: String,
    val title: String,
    val text: String,
    val open: PendingIntent?,
    val clearable: Boolean,
    val time: Long
)

object NotificationHub {
    val items = mutableStateOf<List<Note>>(emptyList())
    var service: VelaNotificationService? = null

    fun enabled(context: Context): Boolean =
        Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
            ?.contains(context.packageName) == true

    fun dismiss(key: String) {
        runCatching { service?.cancelNotification(key) }
    }

    fun clearAll() {
        runCatching { service?.cancelAllNotifications() }
    }

    fun open(note: Note) {
        runCatching { note.open?.send() }
    }
}

class VelaNotificationService : NotificationListenerService() {
    override fun onListenerConnected() {
        NotificationHub.service = this
        refresh()
    }

    override fun onListenerDisconnected() {
        NotificationHub.service = null
        NotificationHub.items.value = emptyList()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        refresh()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        refresh()
    }

    private fun refresh() {
        val active = runCatching { activeNotifications }.getOrNull().orEmpty()
        NotificationHub.items.value = active.mapNotNull { toNote(it) }.sortedByDescending { it.time }
    }

    private fun toNote(sbn: StatusBarNotification): Note? {
        val n = sbn.notification
        if (sbn.packageName == packageName) return null
        if ((n.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return null
        if ((n.flags and Notification.FLAG_ONGOING_EVENT) != 0) return null
        val extras = n.extras
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = (extras.getCharSequence(Notification.EXTRA_BIG_TEXT) ?: extras.getCharSequence(Notification.EXTRA_TEXT))?.toString().orEmpty()
        if (title.isBlank() && text.isBlank()) return null
        val label = runCatching {
            packageManager.getApplicationLabel(packageManager.getApplicationInfo(sbn.packageName, 0)).toString()
        }.getOrDefault(sbn.packageName)
        return Note(sbn.key, label, title, text, n.contentIntent, sbn.isClearable, sbn.postTime)
    }
}
