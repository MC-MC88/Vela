package com.mc88.vela.system

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.SharedPreferences
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

class NavBar(private val service: AccessibilityService) {
    private val windows = service.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val prefs = service.getSharedPreferences("vela_settings", Context.MODE_PRIVATE)
    private var root: LinearLayout? = null
    private var onVela = false

    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key != null && key.startsWith("nav")) rebuild()
    }

    fun start() {
        prefs.registerOnSharedPreferenceChangeListener(listener)
        rebuild()
    }

    fun stop() {
        prefs.unregisterOnSharedPreferenceChangeListener(listener)
        remove()
    }

    fun appChanged(packageName: String) {
        onVela = packageName == service.packageName
        applyVisibility()
    }

    private fun applyVisibility() {
        root?.visibility = if (onVela && prefs.getBoolean("navHideVela", true)) View.GONE else View.VISIBLE
    }

    private fun remove() {
        root?.let { runCatching { windows.removeView(it) } }
        root = null
    }

    private fun dp(value: Int): Int = (value * service.resources.displayMetrics.density).toInt()

    private fun rebuild() {
        remove()
        if (!prefs.getBoolean("navOn", false)) return
        val position = prefs.getInt("navPos", 2)
        val size = dp(when (prefs.getInt("navSize", 1)) { 0 -> 44; 2 -> 68; else -> 56 })
        val shapeStyle = prefs.getInt("navShape", 0)
        val strength = intArrayOf(0x55, 0x99, 0xDD)[prefs.getInt("navOpacity", 1).coerceIn(0, 2)]
        val bar = LinearLayout(service).apply {
            orientation = if (position == 0) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(6), dp(6), dp(6), dp(6))
            background = GradientDrawable().apply {
                setColor(Color.argb(strength, 12, 12, 12))
                cornerRadius = dp(30).toFloat()
            }
        }
        val items = listOf(
            Triple("Back", "Back", AccessibilityService.GLOBAL_ACTION_BACK),
            Triple("Home", "Home", AccessibilityService.GLOBAL_ACTION_HOME),
            Triple("Recents", "Recent apps", AccessibilityService.GLOBAL_ACTION_RECENTS)
        )
        val defaults = mapOf("Back" to "◁", "Home" to "○", "Recents" to "□")
        for ((id, description, action) in items) {
            val picture = NavImages.file(service, id.lowercase())
            val view: View = if (prefs.getBoolean("navImg$id", false) && picture.exists()) {
                ImageView(service).apply {
                    setImageBitmap(BitmapFactory.decodeFile(picture.path))
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    setPadding(dp(6), dp(6), dp(6), dp(6))
                }
            } else {
                TextView(service).apply {
                    text = prefs.getString("navSym$id", defaults[id])
                    setTextColor(Color.WHITE)
                    setTextSize(TypedValue.COMPLEX_UNIT_PX, size * 0.46f)
                    gravity = Gravity.CENTER
                }
            }
            view.background = GradientDrawable().apply {
                setColor(Color.argb(0x2E, 255, 255, 255))
                when (shapeStyle) {
                    0 -> this.shape = GradientDrawable.OVAL
                    1 -> cornerRadius = dp(16).toFloat()
                    else -> cornerRadius = dp(6).toFloat()
                }
            }
            view.clipToOutline = true
            view.contentDescription = description
            view.isClickable = true
            view.setOnClickListener {
                it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                service.performGlobalAction(action)
            }
            bar.addView(view, LinearLayout.LayoutParams(size, size).apply { setMargins(dp(3), dp(3), dp(3), dp(3)) })
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = when (position) {
                0 -> Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
                1 -> Gravity.START or Gravity.CENTER_VERTICAL
                else -> Gravity.END or Gravity.CENTER_VERTICAL
            }
            if (position == 0) y = dp(28) else x = dp(4)
        }
        runCatching { windows.addView(bar, params) }.onSuccess { root = bar }
        applyVisibility()
    }
}
