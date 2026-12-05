package com.mc88.vela.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "vela_settings")

object SettingsKeys {
    val IS_SETUP_DONE = booleanPreferencesKey("is_setup_done")
    val THEME = stringPreferencesKey("theme")
    val CLOCK_STYLE = intPreferencesKey("clock_style")
    val FONT_SIZE = floatPreferencesKey("font_size")
    val ICON_SHAPE = intPreferencesKey("icon_shape")
    val HIDDEN_APPS = stringSetPreferencesKey("hidden_apps")
    val SHOW_DRAWER_BUTTON = booleanPreferencesKey("show_drawer_button")
}

class SettingsManager(private val context: Context) {

    val isSetupDone: Flow<Boolean> = context.dataStore.data.map { it[SettingsKeys.IS_SETUP_DONE] ?: false }
    val theme: Flow<String> = context.dataStore.data.map { it[SettingsKeys.THEME] ?: "GRAPHITE" }
    val clockStyle: Flow<Int> = context.dataStore.data.map { it[SettingsKeys.CLOCK_STYLE] ?: 0 }
    val fontSize: Flow<Float> = context.dataStore.data.map { it[SettingsKeys.FONT_SIZE] ?: 1f }
    val iconShape: Flow<Int> = context.dataStore.data.map { it[SettingsKeys.ICON_SHAPE] ?: 0 }
    val hiddenApps: Flow<Set<String>> = context.dataStore.data.map { it[SettingsKeys.HIDDEN_APPS] ?: emptySet() }
    val showDrawerButton: Flow<Boolean> = context.dataStore.data.map { it[SettingsKeys.SHOW_DRAWER_BUTTON] ?: true }

    suspend fun setSetupDone(done: Boolean) = context.dataStore.edit { it[SettingsKeys.IS_SETUP_DONE] = done }
    suspend fun setTheme(theme: String) = context.dataStore.edit { it[SettingsKeys.THEME] = theme }
    suspend fun setClockStyle(style: Int) = context.dataStore.edit { it[SettingsKeys.CLOCK_STYLE] = style }
    suspend fun setFontSize(size: Float) = context.dataStore.edit { it[SettingsKeys.FONT_SIZE] = size }
    suspend fun setIconShape(shape: Int) = context.dataStore.edit { it[SettingsKeys.ICON_SHAPE] = shape }
    suspend fun setShowDrawerButton(show: Boolean) = context.dataStore.edit { it[SettingsKeys.SHOW_DRAWER_BUTTON] = show }
    
    suspend fun toggleHiddenApp(packageName: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[SettingsKeys.HIDDEN_APPS]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(packageName)) current.remove(packageName) else current.add(packageName)
            prefs[SettingsKeys.HIDDEN_APPS] = current
        }
    }
}
