package com.jules.ghostorchestrator.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.content.ComponentName
import android.text.TextUtils
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.jules.ghostorchestrator.R
import com.jules.ghostorchestrator.service.FloatingButtonService
import com.jules.ghostorchestrator.service.GhostAutomationService

class MainActivity : AppCompatActivity() {

    private lateinit var tvAccessibilityStatus: TextView
    private lateinit var btnEnableAccessibility: Button
    private lateinit var tvOverlayStatus: TextView
    private lateinit var btnEnableOverlay: Button
    private lateinit var btnStartService: Button

    private var wasStartEnabled = false
    private val pulseInterpolator = android.view.animation.OvershootInterpolator()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvAccessibilityStatus = findViewById(R.id.tv_accessibility_status)
        btnEnableAccessibility = findViewById(R.id.btn_enable_accessibility)
        tvOverlayStatus = findViewById(R.id.tv_overlay_status)
        btnEnableOverlay = findViewById(R.id.btn_enable_overlay)
        btnStartService = findViewById(R.id.btn_start_service)

        btnEnableAccessibility.setOnClickListener {
            it.performHapticFeedback(android.view.HapticFeedbackConstants.CONTEXT_CLICK)
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        btnEnableOverlay.setOnClickListener {
            it.performHapticFeedback(android.view.HapticFeedbackConstants.CONTEXT_CLICK)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName"))
                startActivity(intent)
            }
        }

        btnStartService.setOnClickListener {
            it.performHapticFeedback(android.view.HapticFeedbackConstants.CONTEXT_CLICK)
            startFloatingService()
        }
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }

    private fun updateUI() {
        val isAccessibilityEnabled = isAccessibilityServiceEnabled()
        val isOverlayEnabled = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(this)
        } else {
            true
        }

        if (isAccessibilityEnabled) {
            tvAccessibilityStatus.text = getString(R.string.accessibility_enabled)
            tvAccessibilityStatus.setTextColor(getColor(R.color.green_success))
            btnEnableAccessibility.isEnabled = false
            // Palette UX: Visual confirmation and explicit a11y description
            btnEnableAccessibility.text = "${getString(R.string.enable_accessibility)} ✅"
            btnEnableAccessibility.contentDescription = getString(R.string.desc_accessibility_granted)
        } else {
            tvAccessibilityStatus.text = getString(R.string.accessibility_disabled)
            tvAccessibilityStatus.setTextColor(getColor(R.color.red_error))
            btnEnableAccessibility.isEnabled = true
            btnEnableAccessibility.text = getString(R.string.enable_accessibility)
            btnEnableAccessibility.contentDescription = getString(R.string.desc_enable_accessibility)
        }

        if (isOverlayEnabled) {
            tvOverlayStatus.text = getString(R.string.overlay_enabled)
            tvOverlayStatus.setTextColor(getColor(R.color.green_success))
            btnEnableOverlay.isEnabled = false
            // Palette UX: Visual confirmation and explicit a11y description
            btnEnableOverlay.text = "${getString(R.string.enable_overlay)} ✅"
            btnEnableOverlay.contentDescription = getString(R.string.desc_overlay_granted)
        } else {
            tvOverlayStatus.text = getString(R.string.overlay_disabled)
            tvOverlayStatus.setTextColor(getColor(R.color.red_error))
            btnEnableOverlay.isEnabled = true
            btnEnableOverlay.text = getString(R.string.enable_overlay)
            btnEnableOverlay.contentDescription = getString(R.string.desc_enable_overlay)
        }

        val canStart = isAccessibilityEnabled && isOverlayEnabled

        if (canStart && !wasStartEnabled) {
            // Palette UX: Pulse animation and haptic feedback when becoming enabled
            btnStartService.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS)
            btnStartService.animate()
                .scaleX(1.1f)
                .scaleY(1.1f)
                .setDuration(200)
                .setInterpolator(pulseInterpolator)
                .withEndAction {
                    btnStartService.animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .setDuration(200)
                        .start()
                }
                .start()
        }
        wasStartEnabled = canStart

        btnStartService.isEnabled = canStart
        btnStartService.contentDescription = if (canStart) {
            getString(R.string.desc_start_service)
        } else {
            getString(R.string.desc_start_service_disabled)
        }
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        // This is a rough check. A more robust check involves parsing Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        // However, since we can't easily query the exact service status without more complex code,
        // we will check if the service instance is alive (which only happens if it's connected).
        // BUT, on fresh start, instance is null even if enabled.
        // So we fallback to checking the system settings.

        val expectedComponentName = ComponentName(this, GhostAutomationService::class.java)
        val enabledServicesSetting = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
        val stringColonSplitter = TextUtils.SimpleStringSplitter(':')
        stringColonSplitter.setString(enabledServicesSetting)
        while (stringColonSplitter.hasNext()) {
            val componentNameString = stringColonSplitter.next()
            val enabledService = ComponentName.unflattenFromString(componentNameString)
            if (enabledService != null && enabledService == expectedComponentName)
                return true
        }
        return false
    }

    private fun startFloatingService() {
        val intent = Intent(this, FloatingButtonService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }
}
