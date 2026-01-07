package com.jules.ghostorchestrator.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.provider.Settings
import android.widget.Toast
import com.jules.ghostorchestrator.service.GhostAutomationService
import com.jules.ghostorchestrator.service.GhostTestExecutor

class FloatingButtonService : Service() {

    override fun onBind(intent: Intent): IBinder? {
        return null
    }

    // Assumption: The Floating Button UI setup (WindowManager, etc.) would be here or called here.
    // For this task, we focus on the triggerGhostTest logic as requested.

    fun onFloatingButtonClick() {
        triggerGhostTest()
    }

    private fun triggerGhostTest() {
        val service = GhostAutomationService.getInstance()

        if (service == null) {
            Toast.makeText(this, "⚠️ Enable Accessibility Service in Settings first!", Toast.LENGTH_LONG).show()

            // Open Accessibility Settings directly for the user
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            return
        }

        // Execute the test
        val executor = GhostTestExecutor(this, service)
        executor.executeGhostTest()
    }
}
