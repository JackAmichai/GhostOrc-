package com.ghostorchestrator.service

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.accessibility.AccessibilityNodeInfo
import kotlinx.coroutines.delay
import timber.log.Timber

object AutomationActions {

    /**
     * Type text into an editable node
     */
    fun typeText(node: AccessibilityNodeInfo, text: String): Boolean {
        return try {
            // First, focus the node
            node.performAction(AccessibilityNodeInfo.ACTION_FOCUS)

            // Clear existing text
            val clearArgs = Bundle().apply {
                putCharSequence(
                    AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,
                    ""
                )
            }
            node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, clearArgs)

            // Type new text
            val args = Bundle().apply {
                putCharSequence(
                    AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,
                    text
                )
            }
            val success = node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)

            Timber.d("Type text '${text.take(50)}...' - Success: $success")
            success
        } catch (e: Exception) {
            Timber.e(e, "Failed to type text")
            false
        }
    }

    /**
     * Click a node
     */
    fun clickNode(node: AccessibilityNodeInfo): Boolean {
        return try {
            val success = node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            Timber.d("Click node - Success: $success")
            success
        } catch (e: Exception) {
            Timber.e(e, "Failed to click node")
            false
        }
    }

    /**
     * Press the back button
     */
    fun pressBack(service: AccessibilityService): Boolean {
        return try {
            val success = service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK)
            Timber.d("Press back - Success: $success")
            success
        } catch (e: Exception) {
            Timber.e(e, "Failed to press back")
            false
        }
    }

    /**
     * Press the home button
     */
    fun pressHome(service: AccessibilityService): Boolean {
        return try {
            val success = service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME)
            Timber.d("Press home - Success: $success")
            success
        } catch (e: Exception) {
            Timber.e(e, "Failed to press home")
            false
        }
    }

    /**
     * Launch an app by package name
     */
    fun launchApp(context: Context, packageName: String): Boolean {
        return try {
            val intent = context.packageManager.getLaunchIntentForPackage(packageName)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                Timber.d("Launched app: $packageName")
                true
            } else {
                Timber.w("No launch intent found for $packageName")
                false
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to launch app $packageName")
            false
        }
    }

    /**
     * Check if an app is installed
     */
    fun isAppInstalled(context: Context, packageName: String): Boolean {
        return try {
            context.packageManager.getPackageInfo(packageName, 0)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    /**
     * Wait for window to stabilize after launching app
     */
    suspend fun waitForWindowStable(timeoutMs: Long = 5000): Boolean {
        // In real implementation, monitor accessibility events
        // For now, simple delay
        delay(timeoutMs)

        return true
    }
}
