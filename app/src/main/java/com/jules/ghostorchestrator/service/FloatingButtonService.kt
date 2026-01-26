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
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.widget.Button
import android.widget.Toast
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.content.res.ColorStateList
import android.animation.ValueAnimator
import android.animation.Animator
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import timber.log.Timber
import kotlin.math.abs

/**
 * Service that manages the floating overlay button for triggering the Ghost Test.
 */
class FloatingButtonService : Service() {

    private var windowManager: WindowManager? = null
    private var floatingButton: Button? = null
    private var loadingAnimator: Animator? = null

    override fun onBind(intent: Intent): IBinder? {
        return null
    }

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val touchSlop = ViewConfiguration.get(this).scaledTouchSlop

        // Create the button
        floatingButton = Button(this).apply {
            text = "👻"
            textSize = 24f
            contentDescription = "Trigger Ghost Test"

            // Palette UX: Initialize invisible for pop-in animation
            scaleX = 0f
            scaleY = 0f
            alpha = 0f

            // Start Palette UX Improvements
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                tooltipText = "Trigger Ghost Test" // Helper text on long press/hover
            }

            // Note: Size is controlled by WindowManager.LayoutParams below.

            val baseColor = Color.parseColor("#6200EE") // Deep Purple
            val rippleColor = Color.parseColor("#BB86FC") // Lighter Purple

            val backgroundDrawable = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(baseColor)
            }

            // Add ripple effect for touch feedback
            background = RippleDrawable(
                ColorStateList.valueOf(rippleColor),
                backgroundDrawable,
                null
            )

            elevation = 12f // Visual depth
            stateListAnimator = null // Remove default button shadow logic to let elevation work
            // End Palette UX Improvements

            // Security: Prevent tapjacking by discarding touches when obscured
            filterTouchesWhenObscured = true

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

        // Palette: Use fixed size for Circular FAB
        val size = (56 * resources.displayMetrics.density).toInt()

        val params = WindowManager.LayoutParams(
            size, // Width
            size, // Height
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 50
            y = 200
        }

        // Add drag support
        floatingButton?.setOnTouchListener(object : View.OnTouchListener {
            private var initialX = 0
            private var initialY = 0
            private var initialTouchX = 0f
            private var initialTouchY = 0f

            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = params.x
                        initialY = params.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY

                        // Palette UX: Visual feedback ("Squish") and Haptics
                        v.isPressed = true
                        v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                        v.animate()
                            .scaleX(0.92f)
                            .scaleY(0.92f)
                            .setDuration(100)
                            .start()
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = initialX + (event.rawX - initialTouchX).toInt()
                        params.y = initialY + (event.rawY - initialTouchY).toInt()
                        windowManager?.updateViewLayout(floatingButton, params)
                        return true
                    }
                    MotionEvent.ACTION_UP -> {
                        // Palette UX: Restore scale
                        v.isPressed = false
                        v.animate()
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(100)
                            .start()

                        val dx = event.rawX - initialTouchX
                        val dy = event.rawY - initialTouchY
                        if (abs(dx) < touchSlop && abs(dy) < touchSlop) {
                            v.performClick()
                        } else {
                            // Palette UX: Magnetic Edge Snapping
                            // If user drags and releases, snap to the nearest side to keep screen clear
                            val screenWidth = resources.displayMetrics.widthPixels
                            val targetX = if (params.x + params.width / 2 < screenWidth / 2) {
                                0 // Snap to left
                            } else {
                                screenWidth - params.width // Snap to right
                            }

                            val animator = ValueAnimator.ofInt(params.x, targetX)
                            animator.duration = 250
                            animator.interpolator = DecelerateInterpolator()
                            animator.addUpdateListener { animation ->
                                try {
                                    params.x = animation.animatedValue as Int
                                    windowManager?.updateViewLayout(floatingButton, params)
                                } catch (e: Exception) {
                                    // View might be removed during animation
                                }
                            }
                            animator.start()
                        }
                        return true
                    }
                    MotionEvent.ACTION_CANCEL -> {
                        // Palette UX: Restore scale on cancel
                        v.isPressed = false
                        v.animate()
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(100)
                            .start()
                        return true
                    }
                }
                return false
            }
        })

        try {
            windowManager?.addView(floatingButton, params)

            // Palette UX: Pop-in animation
            floatingButton?.animate()
                ?.scaleX(1f)
                ?.scaleY(1f)
                ?.alpha(1f)
                ?.setDuration(300)
                ?.setInterpolator(OvershootInterpolator())
                ?.start()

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
            contentDescription = "Running Ghost Test..."
            announceForAccessibility("Running Ghost Test...")

            // Palette UX: Pulse animation to indicate "Working"
            loadingAnimator?.cancel()
            loadingAnimator = ObjectAnimator.ofPropertyValuesHolder(
                this,
                PropertyValuesHolder.ofFloat("scaleX", 1.0f, 1.1f),
                PropertyValuesHolder.ofFloat("scaleY", 1.0f, 1.1f)
            ).apply {
                duration = 800
                repeatCount = ValueAnimator.INFINITE
                repeatMode = ValueAnimator.REVERSE
                start()
            }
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
                contentDescription = "Trigger Ghost Test"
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
            onComplete = { success ->
                // UX: Stop pulse and reset
                loadingAnimator?.cancel()
                loadingAnimator = null

                // UX: Show success/failure state briefly before resetting
                floatingButton?.apply {
                    alpha = 1.0f
                    scaleX = 1.0f
                    scaleY = 1.0f

                    if (success) {
                        text = "✅"
                        contentDescription = "Test Completed Successfully"
                        announceForAccessibility("Test Completed Successfully")
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                            backgroundTintList = ColorStateList.valueOf(Color.parseColor("#4CAF50")) // Green
                        }

                        // Palette UX: Haptic Feedback
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                            performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                        } else {
                            performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                        }
                    } else {
                        text = "❌"
                        contentDescription = "Test Failed"
                        announceForAccessibility("Test Failed")
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                            backgroundTintList = ColorStateList.valueOf(Color.parseColor("#B00020")) // Error Red
                        }

                        // Palette UX: Haptic Feedback
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                            performHapticFeedback(HapticFeedbackConstants.REJECT)
                        } else {
                            performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                        }
                    }
                }

                // Delay resetting to idle state
                floatingButton?.postDelayed({
                    floatingButton?.apply {
                        text = "👻"
                        isEnabled = true
                        contentDescription = "Trigger Ghost Test"
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                            backgroundTintList = null // Restore original gradient
                        }
                    }
                }, 2000)
            }
        )
        executor.executeGhostTest()
    }
}
