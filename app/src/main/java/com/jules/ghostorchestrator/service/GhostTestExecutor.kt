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

                // Optimization: Recycle root if it's not the input node to save memory
                if (rootNode != inputNode) {
                    rootNode.recycle()
                }

                // Step 4: Type Message
                val testMessage = "What is the capital of France? Answer in 5 words."
                val typed = AutomationActions.typeText(inputNode, testMessage)
                inputNode.recycle()
                if (!typed) {
                    showToast("❌ Failed to type text")
                    return@launch
                }

                delay(1000) // Small delay to let UI update

                // Step 5: Find & Click Send
                // Refresh root node as typing might have changed layout
                val updatedRoot = accessibilityService.rootInActiveWindow
                val sendNode = NodeScanner.findNodeByHeuristics(
                    root = updatedRoot,
                    hints = AIAppRegistry.CHATGPT.sendButtonHints,
                    checkClickable = true
                )

                if (sendNode == null) {
                    showToast("❌ Send button not found")
                    updatedRoot?.recycle()
                    return@launch
                }

                // Optimization: Recycle root if it's not the send node
                if (updatedRoot != null && updatedRoot != sendNode) {
                    updatedRoot.recycle()
                }

                val clicked = AutomationActions.clickNode(sendNode)
                sendNode.recycle()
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
                finalRoot?.recycle()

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
}
