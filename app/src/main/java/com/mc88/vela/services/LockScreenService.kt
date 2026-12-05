package com.mc88.vela.services

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.os.PowerManager
import android.content.Context

class LockScreenService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    
    override fun onInterrupt() {}
    
    fun lockScreen() {
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        if (powerManager.isInteractive) {
            powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Vela:Lock").acquire(1000)
            val devicePolicyManager = getSystemService(Context.DEVICE_POLICY_SERVICE) as android.app.admin.DevicePolicyManager
            try {
                devicePolicyManager.lockNow()
            } catch (e: Exception) {
                performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
            }
        }
    }
}
