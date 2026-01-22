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
    private val onComplete: ((Boolean) -> Unit)? = null
) {

    fun executeGhostTest() {
        CoroutineScope(Dispatchers.IO).launch {
            var isSuccess = false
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

                // Step 2: Wait for Launch
                delay(AIAppRegistry.CHATGPT.launchDelayMs)

                // Step 3: Get Root Node & Find Input
                val rootNode = accessibilityService.rootInActiveWindow
                if (rootNode == null) {
                    showToast("❌ Could not read screen content (Root is null)")
                    return@launch
                }

                showToast("🔍 Scanning for input field...")
                val inputNode = NodeScanner.findNodeByHeuristics(
                    root = rootNode,
                    hints = AIAppRegistry.CHATGPT.inputHints,
                    checkEditable = true,
                    maxDepth = 50
                )

                if (inputNode == null) {
                    showToast("❌ Input field not found. Layout might have changed.")
                    // Debug: print tree to logcat to see what's wrong
                    // SENTINEL: Commented out to prevent PII leakage in logs
                    // NodeScanner.printTree(rootNode)
                    rootNode.recycle()
                    return@launch
                }

                // Step 4: Type Message
                val testMessage = "What is the capital of France? Answer in 5 words."
                val typed = AutomationActions.typeText(inputNode, testMessage)

                // Optimization: Recycle nodes immediately after use to reduce memory pressure
                if (inputNode !== rootNode) {
                    inputNode.recycle()
                }
                rootNode.recycle()

                if (!typed) {
                    showToast("❌ Failed to type text")
                    return@launch
                }

                delay(1000) // Small delay to let UI update

                // Step 5: Find & Click Send
                // Refresh root node as typing might have changed layout
                val updatedRoot = accessibilityService.rootInActiveWindow
                // updatedRoot can be null, NodeScanner handles it, but we need to recycle if it's not null.
                val sendNode = if (updatedRoot != null) {
                    NodeScanner.findNodeByHeuristics(
                        root = updatedRoot,
                        hints = AIAppRegistry.CHATGPT.sendButtonHints,
                        checkClickable = true
                    )
                } else null

                if (sendNode == null) {
                    showToast("❌ Send button not found")
                    updatedRoot?.recycle()
                    return@launch
                }

                val clicked = AutomationActions.clickNode(sendNode)

                // Optimization: Recycle nodes immediately
                if (sendNode !== updatedRoot) {
                    sendNode.recycle()
                }
                updatedRoot?.recycle()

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

                val lastResponse = waitForResult(timeoutMs = maxWaitTime) {
                    val root = accessibilityService.rootInActiveWindow ?: return@waitForResult null

                    // Optimization: Use findLastText to avoid scraping entire tree into a list
                    // This reduces memory pressure and returns as soon as the last match is found
                    val found = NodeScanner.findLastText(root, responsePredicate)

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
