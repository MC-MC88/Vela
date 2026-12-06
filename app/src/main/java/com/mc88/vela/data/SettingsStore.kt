package com.mc88.vela.data

import android.content.Context
import android.content.SharedPreferences
import android.text.format.DateFormat
import androidx.compose.runtime.mutableStateOf
import kotlin.reflect.KProperty

class Pref<T>(
    private val sp: SharedPreferences,
    private val key: String,
    default: T,
    private val read: (SharedPreferences, String, T) -> T,
    private val write: (SharedPreferences.Editor, String, T) -> Unit
) {
    private val state = mutableStateOf(read(sp, key, default))

    operator fun getValue(thisRef: Any?, property: KProperty<*>): T = state.value

    operator fun setValue(thisRef: Any?, property: KProperty<*>, value: T) {
        state.value = value
        val editor = sp.edit()
        write(editor, key, value)
        editor.apply()
    }
}

class SettingsStore(context: Context) {
    private val sp = context.getSharedPreferences("vela_settings", Context.MODE_PRIVATE)

    private fun bool(key: String, d: Boolean) =
        Pref(sp, key, d, { s, k, v -> s.getBoolean(k, v) }, { e, k, v -> e.putBoolean(k, v) })

    private fun int(key: String, d: Int) =
        Pref(sp, key, d, { s, k, v -> s.getInt(k, v) }, { e, k, v -> e.putInt(k, v) })

    private fun str(key: String, d: String) =
        Pref(sp, key, d, { s, k, v -> s.getString(k, v) ?: v }, { e, k, v -> e.putString(k, v) })

    private fun list(key: String) = Pref<List<String>>(
        sp, key, emptyList(),
        { s, k, d ->
            val raw = s.getString(k, null)
            if (raw == null) d else if (raw.isEmpty()) emptyList() else raw.split("|")
        },
        { e, k, v -> e.putString(k, v.joinToString("|")) }
    )

    var setupDone by bool("setupDone", false)
    var themeId by str("themeId", "graphite")
    var layoutMode by str("layoutMode", "drawer")
    var clockStyle by int("clockStyle", 0)
    var clock24 by bool("clock24", DateFormat.is24HourFormat(context))
    var fontId by str("fontId", "sans")
    var iconShape by str("iconShape", "squircle")
    var iconSize by int("iconSize", 56)
    var iconBg by bool("iconBg", true)
    var showLabels by bool("showLabels", true)
    var columns by int("columns", 4)
    var scrim by int("scrim", 35)
    var doubleTapLock by bool("doubleTapLock", true)
    var haptics by bool("haptics", true)
    var widgetEvent by bool("widgetEvent", true)
    var widgetBattery by bool("widgetBattery", true)
    var widgetNote by bool("widgetNote", true)
    var note by str("note", "")
    var pinHash by str("pinHash", "")
    var dockInit by bool("dockInit", false)
    var dock by list("dock")
    var favorites by list("favorites")
    var hidden by list("hidden")

    fun hideApp(id: String) {
        if (id !in hidden) hidden = hidden + id
        dock = dock - id
        favorites = favorites - id
    }

    fun unhideApp(id: String) {
        hidden = hidden - id
    }

    fun toggleFavorite(id: String) {
        favorites = if (id in favorites) favorites - id else favorites + id
    }

    fun toggleDock(id: String): Boolean {
        if (id in dock) {
            dock = dock - id
            return true
        }
        if (dock.size >= columns) return false
        dock = dock + id
        return true
    }
}
