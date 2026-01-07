package com.jules.ghostorchestrator.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class GhostAutomationService : AccessibilityService() {
    companion object {
        private var instance: GhostAutomationService? = null
        fun getInstance(): GhostAutomationService? = instance
    }

    override fun onServiceConnected() {
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    override fun onDestroy() {
        super.onDestroy()
        instance = null
    }
}
