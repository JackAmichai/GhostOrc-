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
    private val onComplete: ((Boolean) -> Unit)? = null
) {

    fun executeGhostTest() {
        CoroutineScope(Dispatchers.IO).launch {
            var isSuccess = false
            // ⚡ Bolt Optimization: Reuse stacks for traversal to reduce allocation in polling loop
            val searchNodeStack = java.util.ArrayDeque<AccessibilityNodeInfo>()
            val searchDepthStack = java.util.ArrayDeque<Int>()

            try {
                try {
                    // Step 1: Launch ChatGPT
                val launchIntent = context.packageManager.getLaunchIntentForPackage(AIAppRegistry.CHATGPT.PACKAGE_NAME)
                if (launchIntent == null) {
                    showToast("❌ ChatGPT app not found")
                    return@launch
                }
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)

                // Step 2 & 3: Wait for Launch & Find Input
                showToast("🔍 Launching & Scanning...")
                val launchTimeout = AIAppRegistry.CHATGPT.launchDelayMs + 5000
                val inputNode = findNodeWithTimeout(
                    hints = AIAppRegistry.CHATGPT.inputHints,
                    checkEditable = true,
                    timeoutMs = launchTimeout,
                    expectedPackage = AIAppRegistry.CHATGPT.PACKAGE_NAME,
                    nodeStack = searchNodeStack,
                    depthStack = searchDepthStack
                )

                if (inputNode == null) {
                    showToast("❌ Input field not found (Timeout).")
                    return@launch
                }

                // Step 4: Type Message
                val testMessage = "What is the capital of France? Answer in 5 words."
                val typed = AutomationActions.typeText(inputNode, testMessage)

                // Optimization: Recycle nodes immediately after use
                inputNode.recycle()

                if (!typed) {
                    showToast("❌ Failed to type text")
                    return@launch
                }

                // Step 5: Find & Click Send (Polling)
                // ⚡ Bolt Optimization: Replaced fixed delay(1000) with polling to reduce latency
                val sendNode = findNodeWithTimeout(
                    hints = AIAppRegistry.CHATGPT.sendButtonHints,
                    checkClickable = true,
                    timeoutMs = 5000,
                    expectedPackage = AIAppRegistry.CHATGPT.PACKAGE_NAME,
                    nodeStack = searchNodeStack,
                    depthStack = searchDepthStack
                )

                if (sendNode == null) {
                    showToast("❌ Send button not found")
                    return@launch
                }

                val clicked = AutomationActions.clickNode(sendNode)

                // Optimization: Recycle nodes immediately
                sendNode.recycle()

                if (!clicked) {
                    showToast("❌ Failed to click send")
                    return@launch
                }

                showToast("⏳ Message sent! Waiting for response...")

                // Step 6: Wait & Scrape
                // Optimization: Replaced fixed delay with polling to reduce wait time (Bolt)
                // We use smart monitoring to return as soon as the response is ready.

                val maxWaitTime = AIAppRegistry.CHATGPT.responseDelayMs + 5000 // Increase timeout for safety

                // Optimization: Lift predicate out of loop to avoid allocation on every poll
                val responsePredicate: (CharSequence) -> Boolean = { text ->
                    // Optimization: Use contentEquals to avoid allocating String via toString()
                    text.length > 10 && !testMessage.contentEquals(text)
                }

                // ⚡ Bolt Optimization: Reuse stacks for traversal to reduce allocation in polling loop
                val nodeStack = java.util.ArrayDeque<AccessibilityNodeInfo>()
                val indexStack = java.util.ArrayDeque<Int>()

                val lastResponse = waitForResult(timeoutMs = maxWaitTime) {
                    val root = accessibilityService.rootInActiveWindow ?: return@waitForResult null

                    // Sentinel Security: Verify package name to prevent Confused Deputy attacks
                    if (root.packageName?.toString() != AIAppRegistry.CHATGPT.PACKAGE_NAME) {
                        root.recycle()
                        return@waitForResult null
                    }

                    // Optimization: Use findLastText to avoid scraping entire tree into a list
                    // This reduces memory pressure and returns as soon as the last match is found
                    val found = NodeScanner.findLastText(root, responsePredicate, nodeStack, indexStack)

                    // Memory Leak Prevention: Must recycle root node after every poll iteration
                    root.recycle()
                    found
                }

                // Step 7: Report Success
                withContext(Dispatchers.Main) {
                    // SENTINEL: Redacted sensitive content from logs
                    Timber.i("👻 TEST SUCCESS! Scraped Text Length: ${lastResponse?.length ?: 0}")
                    // SENTINEL: Redacted sensitive content from UI (Toast) to prevent PII leakage
                    Toast.makeText(context, "RESULT: Found ${lastResponse?.length ?: 0} chars", Toast.LENGTH_SHORT).show()
                    onResult?.invoke(lastResponse ?: "No response found")
                }

                isSuccess = true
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
                    onComplete?.invoke(isSuccess)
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
     * Helper to poll for a specific node using heuristics.
     * Handles root node recycling automatically to prevent memory leaks.
     */
    private suspend fun findNodeWithTimeout(
        hints: List<String>,
        checkEditable: Boolean = false,
        checkClickable: Boolean = false,
        timeoutMs: Long = 5000,
        expectedPackage: String? = null,
        nodeStack: java.util.ArrayDeque<AccessibilityNodeInfo> = java.util.ArrayDeque(),
        depthStack: java.util.ArrayDeque<Int> = java.util.ArrayDeque()
    ): AccessibilityNodeInfo? {
        // ⚡ Bolt Optimization: Poll every 200ms instead of fixed delays to match UI speed
        return waitForResult(timeoutMs, checkIntervalMs = 200) {
            val root = accessibilityService.rootInActiveWindow ?: return@waitForResult null

            // Sentinel Security: Verify package name to prevent Confused Deputy attacks
            if (expectedPackage != null && root.packageName?.toString() != expectedPackage) {
                root.recycle()
                return@waitForResult null
            }

            val node = NodeScanner.findNodeByHeuristics(
                root = root,
                hints = hints,
                checkEditable = checkEditable,
                checkClickable = checkClickable,
                nodeStack = nodeStack,
                depthStack = depthStack
            )

            if (node == null) {
                root.recycle()
            } else if (node !== root) {
                // If we found a node that is NOT the root, we must recycle the root
                // because the caller only cares about 'node'.
                root.recycle()
            }
            // If node === root, we return it. The caller is responsible for recycling it.

            node
        }
    }

    /**
     * Helper to poll for a result until a timeout.
     * Checks the block every [checkIntervalMs]. Returns the result of [block] if not null.
     * Optimization: inline to avoid lambda allocation and function call overhead in loop.
     */
    private suspend inline fun <T> waitForResult(
        timeoutMs: Long,
        checkIntervalMs: Long = 500,
        block: () -> T?
    ): T? {
        val startTime = System.currentTimeMillis()
        while (System.currentTimeMillis() - startTime < timeoutMs) {
            val result = block()
            if (result != null) return result
            delay(checkIntervalMs)
        }
        return null
    }
}
