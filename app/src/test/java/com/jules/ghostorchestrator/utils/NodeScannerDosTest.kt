package com.jules.ghostorchestrator.utils

import android.view.accessibility.AccessibilityNodeInfo
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class NodeScannerDosTest {

    @Test
    fun scrapeAllText_shouldCrashWithStackOverflow_onDeepTree() {
        val root = AccessibilityNodeInfo.obtain()
        var current = root

        // Build a deep tree iteratively to avoid SO during setup
        // 5000 is usually enough to trigger SO on default JVM stack (1MB)
        for (i in 0 until 5000) {
            val child = AccessibilityNodeInfo.obtain()
            // Add some text to make sure it processes the node
            child.text = "Node $i"
            shadowOf(current).addChild(child)
            current = child
        }

        // This should NOT crash now
        val results = NodeScanner.scrapeAllText(root)

        // Root doesn't have text, but children do.
        // We added 5000 children. root -> child0 -> child1 ...
        // scrapeAllText collects non-empty text.
        // We set text on children.
        // Should find 5000 texts.

        assert(results.size == 5000)
    }
}
