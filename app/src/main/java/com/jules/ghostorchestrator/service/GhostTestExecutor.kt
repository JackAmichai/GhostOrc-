package com.jules.ghostorchestrator.service

import android.content.Context
import android.content.Intent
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
                showToast("🔍 Waiting for ChatGPT input...")

                // PERFORMANCE: Use polling with timeout instead of fixed delay
                // This allows the test to proceed immediately once the app is ready,
                // saving seconds on fast devices/launches.
                val inputNode = waitForNode(
                    hints = AIAppRegistry.CHATGPT.inputHints,
                    checkEditable = true,
                    timeoutMs = AIAppRegistry.CHATGPT.launchDelayMs + 5000,
                    maxDepth = 50
                )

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
                // PERFORMANCE: Polling wait allows skipping arbitrary delay
                val sendNode = waitForNode(
                    hints = AIAppRegistry.CHATGPT.sendButtonHints,
                    checkClickable = true,
                    timeoutMs = 5000
                )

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

    /**
     * Polls for a node matching the given criteria.
     * Prevents race conditions and eliminates wasteful fixed delays.
     */
    private suspend fun waitForNode(
        hints: List<String>,
        checkEditable: Boolean = false,
        checkClickable: Boolean = false,
        timeoutMs: Long = 10000L,
        intervalMs: Long = 500L,
        maxDepth: Int = 100
    ): android.view.accessibility.AccessibilityNodeInfo? {
        val endTime = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < endTime) {
            val root = accessibilityService.rootInActiveWindow
            if (root != null) {
                val node = NodeScanner.findNodeByHeuristics(
                    root = root,
                    hints = hints,
                    checkEditable = checkEditable,
                    checkClickable = checkClickable,
                    maxDepth = maxDepth
                )

                if (node != null) {
                    // MEMORY: Explicitly recycle root if it's not the returned node
                    // (NodeScanner does not recycle root)
                    if (root != node) {
                        root.recycle()
                    }
                    return node
                }
                // Node not found, recycle root to prevent leak
                root.recycle()
            }
            delay(intervalMs)
        }
        return null
    }
}
