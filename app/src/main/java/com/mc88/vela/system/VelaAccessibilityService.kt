package com.mc88.vela.system

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

class VelaAccessibilityService : AccessibilityService() {

    private var bar: NavBar? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        bar = NavBar(this).also { it.start() }
    }

    override fun onUnbind(intent: Intent?): Boolean {
        instance = null
        bar?.stop()
        bar = null
        return super.onUnbind(intent)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val pkg = event?.packageName?.toString() ?: return
        if (pkg != "com.android.systemui") bar?.appChanged(pkg)
    }

    override fun onInterrupt() {}

    companion object {
        @Volatile
        var instance: VelaAccessibilityService? = null

        fun lock(): Boolean =
            instance?.performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN) ?: false

        fun screenshot(): Boolean =
            instance?.performGlobalAction(GLOBAL_ACTION_TAKE_SCREENSHOT) ?: false
    }
}
