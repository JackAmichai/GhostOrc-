package com.ghostorchestrator.service

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import com.ghostorchestrator.data.AIAppRegistry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import timber.log.Timber

class GhostTestExecutor(
    private val context: Context,
    private val accessibilityService: GhostAutomationService
) {

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private fun showToast(message: String) {
        Handler(Looper.getMainLooper()).post {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Execute the Phase 0 proof of concept:
     * 1. Launch ChatGPT
     * 2. Find input field
     * 3. Type "Hello World"
     * 4. Find and click send button
     * 5. Wait for response
     * 6. Scrape response
     * 7. Show toast with result
     * 8. Return home
     */
    fun executeGhostTest() {
        scope.launch {
            try {
                showToast("🤖 Starting Ghost Test...")

                // Step 1: Launch ChatGPT
                val profile = AIAppRegistry.CHATGPT
                showToast("📱 Opening ChatGPT...")
                val launched = AutomationActions.launchApp(context, profile.packageName)

                if (!launched) {
                    showToast("❌ Failed to launch ChatGPT. Is it installed?")
                    return@launch
                }

                // Step 2: Wait for app to stabilize
                delay(profile.launchDelayMs)
                AutomationActions.waitForWindowStable(1000)

                // Step 3: Find input field
                val rootNode = accessibilityService.rootInActiveWindow
                if (rootNode == null) {
                    showToast("❌ Could not access window content")
                    return@launch
                }

                val inputNode = NodeScanner.findNodeByHeuristics(
                    rootNode,
                    profile.inputHints,
                    checkEditable = true,
                    checkClickable = true // Some inputs are clickable wrappers
                )

                if (inputNode == null) {
                    showToast("❌ Input field not found")
                    return@launch
                }

                // Step 4: Type "Hello World"
                showToast("⌨️ Typing message...")
                val typed = AutomationActions.typeText(inputNode, "Hello World")
                inputNode.recycle() // Recycle after use

                if (!typed) {
                    showToast("❌ Failed to type message")
                    return@launch
                }

                delay(1000) // Wait for UI update

                // Step 5: Find and click send button
                // Refresh root node as UI changed
                val rootNodeForSend = accessibilityService.rootInActiveWindow
                val sendNode = NodeScanner.findNodeByHeuristics(
                    rootNodeForSend,
                    profile.sendButtonHints,
                    checkClickable = true
                )

                if (sendNode == null) {
                    showToast("❌ Send button not found")
                    // Try Enter key?
                    // automationActions.pressEnter()
                    return@launch
                }

                showToast("🚀 Sending message...")
                val sent = AutomationActions.clickNode(sendNode)
                sendNode.recycle()

                if (!sent) {
                    showToast("❌ Failed to click send")
                    return@launch
                }

                // Step 6: Wait for response
                showToast("⏳ Waiting for response...")
                delay(profile.responseDelayMs * 2) // Give it some time

                // Step 7: Scrape response
                val rootNodeForRead = accessibilityService.rootInActiveWindow
                val texts = NodeScanner.scrapeAllText(rootNodeForRead)

                // Simple logic: get the last long text that isn't our input
                val lastResponse = texts.filter {
                    !it.equals("Hello World", ignoreCase = true)
                }.lastOrNull() ?: "No response found"

                Timber.d("Scraped texts: $texts")
                showToast("📝 Response: ${lastResponse.take(50)}...")

                delay(3000)

                // Step 8: Return home
                AutomationActions.pressHome(accessibilityService)
                showToast("✅ Test Complete")

            } catch (e: Exception) {
                Timber.e(e, "Error executing ghost test")
                showToast("❌ Error: ${e.message}")
            }
        }
    }
}
