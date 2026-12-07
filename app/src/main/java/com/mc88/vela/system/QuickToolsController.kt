package com.mc88.vela.system

import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class QuickToolsController(private val context: Context) {
    private val cm = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager

    private val torchId: String? = runCatching {
        cm.cameraIdList.firstOrNull {
            cm.getCameraCharacteristics(it).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        }
    }.getOrNull()

    var torchOn by mutableStateOf(false)
        private set
    var wifi by mutableStateOf(false)
        private set
    var bluetooth by mutableStateOf(false)
        private set
    var airplane by mutableStateOf(false)
        private set
    var silent by mutableStateOf(false)
        private set
    var rotate by mutableStateOf(true)
        private set
    var brightness by mutableIntStateOf(128)
        private set

    init {
        if (torchId != null) {
            cm.registerTorchCallback(object : CameraManager.TorchCallback() {
                override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
                    if (cameraId == torchId) torchOn = enabled
                }
            }, Handler(Looper.getMainLooper()))
        }
        refresh()
    }

    fun refresh() {
        val cr = context.contentResolver
        wifi = runCatching {
            (context.getSystemService(Context.WIFI_SERVICE) as WifiManager).isWifiEnabled
        }.getOrDefault(false)
        bluetooth = runCatching {
            (context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager).adapter?.isEnabled == true
        }.getOrDefault(false)
        airplane = Settings.Global.getInt(cr, Settings.Global.AIRPLANE_MODE_ON, 0) == 1
        silent = (context.getSystemService(Context.AUDIO_SERVICE) as AudioManager).ringerMode != AudioManager.RINGER_MODE_NORMAL
        rotate = Settings.System.getInt(cr, Settings.System.ACCELEROMETER_ROTATION, 1) == 1
        brightness = Settings.System.getInt(cr, Settings.System.SCREEN_BRIGHTNESS, 128)
    }

    fun toggleTorch() {
        val id = torchId ?: return
        runCatching { cm.setTorchMode(id, !torchOn) }
    }

    fun toggleSilent() {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val target = if (am.ringerMode == AudioManager.RINGER_MODE_NORMAL) AudioManager.RINGER_MODE_VIBRATE else AudioManager.RINGER_MODE_NORMAL
        try {
            am.ringerMode = target
        } catch (e: SecurityException) {
            SystemActions.open(context, Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
        }
        refresh()
    }

    fun toggleRotate() {
        if (!Permissions.writeSettings(context)) {
            Permissions.openWriteSettings(context)
            return
        }
        Settings.System.putInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, if (rotate) 0 else 1)
        refresh()
    }

    fun applyBrightness(value: Int) {
        if (!Permissions.writeSettings(context)) return
        val v = value.coerceIn(1, 255)
        Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS_MODE, Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL)
        Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, v)
        brightness = v
    }

    fun openInternet() {
        if (Build.VERSION.SDK_INT >= 29) {
            SystemActions.start(context, Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY))
        } else {
            SystemActions.open(context, Settings.ACTION_WIFI_SETTINGS)
        }
    }

    fun openHotspot() {
        val tether = Intent()
            .setClassName("com.android.settings", "com.android.settings.TetherSettings")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(tether)
        } catch (e: Exception) {
            SystemActions.open(context, Settings.ACTION_WIRELESS_SETTINGS)
        }
    }

    fun openBluetooth() = SystemActions.open(context, Settings.ACTION_BLUETOOTH_SETTINGS)

    fun openMobileData() = SystemActions.open(context, Settings.ACTION_DATA_ROAMING_SETTINGS)

    fun openAirplane() = SystemActions.open(context, Settings.ACTION_AIRPLANE_MODE_SETTINGS)

    fun openLocation() = SystemActions.open(context, Settings.ACTION_LOCATION_SOURCE_SETTINGS)
}
