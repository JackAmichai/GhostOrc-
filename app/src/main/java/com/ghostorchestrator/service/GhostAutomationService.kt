package com.ghostorchestrator.service

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.view.accessibility.AccessibilityEvent
import timber.log.Timber

class GhostAutomationService : AccessibilityService() {

    companion object {
        private const val TAG = "GhostAutomation"

        // Shared instance for communication
        @Volatile
        private var instance: GhostAutomationService? = null

        fun getInstance(): GhostAutomationService? = instance

        // Note: isServiceEnabled logic often requires checking Settings.Secure or AccessibilityManager
        // For now returning false placeholder or we can implement the check
        fun isServiceEnabled(context: Context): Boolean {
             // Basic implementation: checking if service is running by checking instance (not perfect but simple)
             // A better way is checking enabled services string in Settings
             return instance != null
        }
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        Timber.tag(TAG).d("Service created")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        // Log all accessibility events for debugging
        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                Timber.tag(TAG).d("Window changed: ${event.packageName}")
            }
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> {
                Timber.tag(TAG).v("Content changed in ${event.packageName}")
            }
        }
    }

    override fun onInterrupt() {
        Timber.tag(TAG).w("Service interrupted")
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
        Timber.tag(TAG).d("Service destroyed")
    }
}
