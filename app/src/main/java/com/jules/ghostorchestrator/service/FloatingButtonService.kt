package com.jules.ghostorchestrator.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.Toast
import timber.log.Timber

class FloatingButtonService : Service() {

    private var windowManager: WindowManager? = null
    private var floatingButton: View? = null

    override fun onBind(intent: Intent): IBinder? {
        return null
    }

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager

        // Create the button
        floatingButton = Button(this).apply {
            text = "👻"
            textSize = 24f
            contentDescription = "Trigger Ghost Test"
            setBackgroundColor(Color.parseColor("#6200EE")) // Deep Purple
            setTextColor(Color.WHITE)
            setOnClickListener { onFloatingButtonClick() }
        }

        // Define layout parameters
        val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 50
            y = 200
        }

        try {
            windowManager?.addView(floatingButton, params)
        } catch (e: Exception) {
            Timber.e(e, "Failed to add floating button")
            Toast.makeText(this, "⚠️ Overlay permission required!", Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (floatingButton != null) {
            try {
                windowManager?.removeView(floatingButton)
            } catch (e: Exception) {
                Timber.e(e, "Failed to remove floating button")
            }
            floatingButton = null
        }
    }

    private fun onFloatingButtonClick() {
        // UX: Show loading state
        floatingButton?.apply {
            text = "⏳"
            isEnabled = false
            alpha = 0.7f
        }
        triggerGhostTest()
    }

    private fun triggerGhostTest() {
        val service = GhostAutomationService.getInstance()

        if (service == null) {
            Toast.makeText(this, "⚠️ Enable Accessibility Service in Settings first!", Toast.LENGTH_LONG).show()

            // Reset button state immediately since we aren't starting
            floatingButton?.apply {
                text = "👻"
                isEnabled = true
                alpha = 1.0f
            }

            // Open Accessibility Settings directly for the user
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            return
        }

        // Execute the test with completion callback to reset UI
        val executor = GhostTestExecutor(
            context = this,
            accessibilityService = service,
            onResult = null,
            onComplete = {
                floatingButton?.apply {
                    text = "👻"
                    isEnabled = true
                    alpha = 1.0f
                }
            }
        )
        executor.executeGhostTest()
    }
}
