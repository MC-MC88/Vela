package com.mc88.vela.services

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class LockScreenService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
    
    fun lockDevice() {
        performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
    }
}
