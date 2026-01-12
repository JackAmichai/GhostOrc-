package com.jules.ghostorchestrator.service

import android.content.Context
import android.content.Intent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast
import com.jules.ghostorchestrator.registry.AIAppRegistry
import com.jules.ghostorchestrator.utils.AutomationActions
import com.jules.ghostorchestrator.utils.NodeScanner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber

class GhostTestExecutor(
    private val context: Context,
    private val accessibilityService: GhostAutomationService,
    private val onResult: ((String) -> Unit)? = null,
    private val onComplete: (() -> Unit)? = null
) {

    fun executeGhostTest() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                try {
                    // Step 1: Launch ChatGPT
                val launchIntent = context.packageManager.getLaunchIntentForPackage("com.openai.chatgpt")
                if (launchIntent == null) {
                    showToast("❌ ChatGPT app not found")
                    return@launch
                }
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)

                // Step 2: Wait for Launch & Find Input
                // Optimization: Replaced fixed delay with polling to react immediately when app is ready
                showToast("🔍 Waiting for app...")
                val inputNode = waitForNode(
                    timeoutMs = AIAppRegistry.CHATGPT.launchDelayMs + 5000,
                    description = "Input field"
                ) { root ->
                    NodeScanner.findNodeByHeuristics(
                        root = root,
                        hints = AIAppRegistry.CHATGPT.inputHints,
                        checkEditable = true,
                        maxDepth = 50
                    )
                }

                if (inputNode == null) {
                    showToast("❌ Input field not found (Timeout).")
                    return@launch
                }

                // Step 4: Type Message
                val testMessage = "What is the capital of France? Answer in 5 words."
                val typed = AutomationActions.typeText(inputNode, testMessage)
                if (!typed) {
                    showToast("❌ Failed to type text")
                    return@launch
                }

                // Step 5: Find & Click Send
                // Optimization: Polling allows catching the button as soon as it appears
                val sendNode = waitForNode(
                    timeoutMs = 5000,
                    description = "Send button"
                ) { root ->
                    NodeScanner.findNodeByHeuristics(
                        root = root,
                        hints = AIAppRegistry.CHATGPT.sendButtonHints,
                        checkClickable = true
                    )
                }

                if (sendNode == null) {
                    showToast("❌ Send button not found")
                    return@launch
                }

                val clicked = AutomationActions.clickNode(sendNode)
                if (!clicked) {
                    showToast("❌ Failed to click send")
                    return@launch
                }

                showToast("⏳ Message sent! Waiting for response...")

                // Step 6: Wait & Scrape
                // In Phase 0, we use a dumb delay. In Phase 3, we use smart monitoring.
                delay(AIAppRegistry.CHATGPT.responseDelayMs + 2000)

                val finalRoot = accessibilityService.rootInActiveWindow
                val allText = NodeScanner.scrapeAllText(finalRoot)

                // Simple logic: The last long text is likely the answer
                val lastResponse = allText.lastOrNull { it.length > 10 && it != testMessage }

                // Step 7: Report Success
                withContext(Dispatchers.Main) {
                    // SENTINEL: Redacted sensitive content from logs
                    Timber.i("👻 TEST SUCCESS! Scraped Text Length: ${lastResponse?.length ?: 0}")
                    Toast.makeText(context, "RESULT: $lastResponse", Toast.LENGTH_LONG).show()
                    onResult?.invoke(lastResponse ?: "No response found")
                }

                delay(3000) // Let user read toast

                // Step 8: cleanup
                AutomationActions.pressHome(accessibilityService)

                } catch (e: Exception) {
                    Timber.e(e, "Ghost Test Failed")
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "CRASH: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            } finally {
                withContext(Dispatchers.Main) {
                    onComplete?.invoke()
                }
            }
        }
    }

    private suspend fun showToast(message: String) {
        withContext(Dispatchers.Main) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    private suspend fun waitForNode(
        timeoutMs: Long,
        description: String,
        heuristics: (AccessibilityNodeInfo) -> AccessibilityNodeInfo?
    ): AccessibilityNodeInfo? {
        val startTime = System.currentTimeMillis()
        var attempt = 1

        while (System.currentTimeMillis() - startTime < timeoutMs) {
            val root = accessibilityService.rootInActiveWindow
            if (root != null) {
                val result = heuristics(root)
                if (result != null) {
                    // If the result is a different object than root, we should recycle root to avoid leaks
                    // during this polling process. If result IS root, the caller is responsible.
                    if (result !== root) {
                        root.recycle()
                    }
                    return result
                }
                // No match found in this frame, recycle root and retry
                root.recycle()
            }

            if (attempt % 5 == 0) {
                 Timber.v("Waiting for $description...")
            }
            delay(200) // Poll every 200ms
            attempt++
        }
        Timber.w("Timeout waiting for: $description")
        return null
    }
}
