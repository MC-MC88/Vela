package com.mc88.vela.data

import android.content.Context
import android.content.SharedPreferences
import android.text.format.DateFormat
import androidx.compose.runtime.mutableStateOf
import org.json.JSONArray
import org.json.JSONObject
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

data class Folder(val id: String, val name: String, val apps: List<String>)

private fun parseFolders(raw: String): List<Folder> = runCatching {
    val arr = JSONArray(raw)
    (0 until arr.length()).map { i ->
        val o = arr.getJSONObject(i)
        val a = o.getJSONArray("apps")
        Folder(o.getString("id"), o.getString("name"), (0 until a.length()).map { a.getString(it) })
    }
}.getOrDefault(emptyList())

private fun encodeFolders(list: List<Folder>): String {
    val arr = JSONArray()
    list.forEach { f ->
        arr.put(JSONObject().put("id", f.id).put("name", f.name).put("apps", JSONArray(f.apps)))
    }
    return arr.toString()
}

class SettingsStore(context: Context) {
    private val sp = context.getSharedPreferences("vela_settings", Context.MODE_PRIVATE)

    private fun bool(key: String, d: Boolean) =
        Pref(sp, key, d, { s, k, v -> s.getBoolean(k, v) }, { e, k, v -> e.putBoolean(k, v) })

    private fun int(key: String, d: Int) =
        Pref(sp, key, d, { s, k, v -> s.getInt(k, v) }, { e, k, v -> e.putInt(k, v) })

    private fun str(key: String, d: String) =
        Pref(sp, key, d, { s, k, v -> s.getString(k, v) ?: v }, { e, k, v -> e.putString(k, v) })

    private fun list(key: String, def: List<String> = emptyList()) = Pref<List<String>>(
        sp, key, def,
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
    var sortMode by str("sortMode", "alpha")
    var appOrder by list("appOrder")
    var seniorMode by bool("seniorMode", false)
    var naturalIcons by bool("naturalIcons", false)
    var toolsButton by bool("toolsButton", false)
    var toolsStandard by list("toolsStandard", ToolCatalog.standardDefault)
    var toolsSenior by list("toolsSenior", ToolCatalog.seniorDefault)
    var pin by str("pin", "")
    var foldersRaw by str("folders", "[]")
    var showClock by bool("showClock", true)
    var showSearch by bool("showSearch", true)
    var dockFrame by bool("dockFrame", true)
    var dockSlots by int("dockSlots", 4)
    var startPage by int("startPage", 0)
    var batteryStyle by int("batteryStyle", 0)
    private var languagePref by str("language", "system")
    var language: String
        get() = languagePref
        set(value) {
            languagePref = value
            Lang.code = Lang.resolve(value)
        }
    var uiSounds by bool("uiSounds", true)
    var navOn by bool("navOn", false)
    var navPos by int("navPos", 2)
    var navSize by int("navSize", 1)
    var navShape by int("navShape", 0)
    var navOpacity by int("navOpacity", 1)
    var navHideVela by bool("navHideVela", true)
    var navRev by int("navRev", 0)
    var navSymBack by str("navSymBack", "◁")
    var navSymHome by str("navSymHome", "○")
    var navSymRecents by str("navSymRecents", "□")
    var navImgBack by bool("navImgBack", false)
    var navImgHome by bool("navImgHome", false)
    var navImgRecents by bool("navImgRecents", false)
    var notifPage by bool("notifPage", false)
    var pageExtra by int("pageExtra", 0)
    var pageCap by int("pageCap", 12)
    var pageMapRaw by str("pageMap", "")
    val pageMap: Map<String, Int>
        get() {
            val out = HashMap<String, Int>()
            for (part in pageMapRaw.split(";")) {
                val i = part.lastIndexOf('=')
                val n = if (i > 0) part.substring(i + 1).toIntOrNull() else null
                if (n != null) out[part.substring(0, i)] = n
            }
            return out
        }
    var setupMusic by bool("setupMusic", true)

    val folders: List<Folder> get() = parseFolders(foldersRaw)
    val uiIconSize: Int get() = if (seniorMode) 76 else iconSize
    val uiColumns: Int get() = if (seniorMode) 3 else columns
    val uiLabels: Boolean get() = if (seniorMode) true else showLabels
    init {
        Lang.code = Lang.resolve(languagePref)
    }

    val uiDock: Int get() = if (seniorMode) 3 else dockSlots
    val showToolsButton: Boolean get() = seniorMode || toolsButton
    val activeTools: List<String> get() = if (seniorMode) toolsSenior else toolsStandard

    fun toggleTool(id: String) {
        val current = activeTools
        val next = if (id in current) current - id else current + id
        if (seniorMode) toolsSenior = next else toolsStandard = next
    }

    private fun saveFolders(list: List<Folder>) {
        foldersRaw = encodeFolders(list.filter { it.apps.isNotEmpty() })
    }

    fun createFolder(firstApp: String): String {
        val id = System.currentTimeMillis().toString(36)
        val cleaned = folders.map { it.copy(apps = it.apps - firstApp) }
        saveFolders(cleaned + Folder(id, "New folder", listOf(firstApp)))
        return id
    }

    fun addToFolder(folderId: String, appId: String) {
        saveFolders(folders.map { f ->
            if (f.id == folderId) f.copy(apps = (f.apps - appId) + appId) else f.copy(apps = f.apps - appId)
        })
    }

    fun removeFromFolder(appId: String) {
        saveFolders(folders.map { it.copy(apps = it.apps - appId) })
    }

    fun renameFolder(id: String, name: String) {
        saveFolders(folders.map { if (it.id == id) it.copy(name = name.take(24)) else it })
    }

    fun deleteFolder(id: String) {
        saveFolders(folders.filter { it.id != id })
    }

    fun resetPin() {
        pin = ""
        pinHash = ""
        hidden = emptyList()
    }

    fun hideApp(id: String) {
        if (id !in hidden) hidden = hidden + id
        dock = dock - id
        favorites = favorites - id
        removeFromFolder(id)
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
        if (dock.size >= uiDock) return false
        dock = dock + id
        return true
    }
}
