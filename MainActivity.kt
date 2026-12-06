package com.mc88.vela

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import com.mc88.vela.data.LauncherViewModel
import com.mc88.vela.data.SettingsStore
import com.mc88.vela.system.QuickToolsController
import com.mc88.vela.ui.VelaRoot

class MainActivity : ComponentActivity() {
    private var homeSignal by mutableIntStateOf(0)
    private var resumeTick by mutableIntStateOf(0)
    private val vm: LauncherViewModel by viewModels()
    private lateinit var settings: SettingsStore
    private lateinit var tools: QuickToolsController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        settings = SettingsStore(applicationContext)
        tools = QuickToolsController(applicationContext)
        setContent {
            VelaRoot(vm, settings, tools, homeSignal, resumeTick)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        homeSignal++
    }

    override fun onResume() {
        super.onResume()
        resumeTick++
    }
}
