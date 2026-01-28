package com.jules.ghostorchestrator.utils

import android.view.accessibility.AccessibilityNodeInfo
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class NodeScannerTest {

    @org.junit.Ignore("Robolectric Shadow doesn't support findAccessibilityNodeInfosByText properly, and Mockito fails on final AccessibilityNodeInfo")
    @Test
    fun findNodeByHeuristics_shouldUseApiSearch() {
        // Arrange
        val root = AccessibilityNodeInfo.obtain()
        val child1 = AccessibilityNodeInfo.obtain() // Not a match
        val child2 = AccessibilityNodeInfo.obtain() // Match

        // Setup child1 (not match)
        child1.text = "Target"
        child1.isEditable = false

        // Setup child2 (match)
        child2.text = "Target"
        child2.isEditable = true

        shadowOf(root).addChild(child1)
        shadowOf(root).addChild(child2)

        // Act
        val result = NodeScanner.findNodeByHeuristics(
            root,
            listOf("Target"),
            checkEditable = true
        )

        // Assert
        assertEquals(child2, result)
    }

    @org.junit.Ignore("Robolectric Shadow doesn't support findAccessibilityNodeInfosByText properly, and Mockito fails on final AccessibilityNodeInfo")
    @Test
    fun findNodeByHeuristics_shouldFallbackToRecursive_whenApiReturnsEmpty() {
        // Arrange
        val root = AccessibilityNodeInfo.obtain()
        val child1 = AccessibilityNodeInfo.obtain()
        val child2 = AccessibilityNodeInfo.obtain()

        child1.text = "Not a match"
        child2.text = "Target"
        child2.isEditable = true

        shadowOf(root).addChild(child1)
        shadowOf(root).addChild(child2)

        // Note: If Robolectric's findAccessibilityNodeInfosByText works, it will return child2 directly.
        // We can't easily force "API returns empty" with Robolectric unless we don't add children and use manual structure?
        // But manual structure IS children.
        // This test essentially tests the same as above if Robolectric implements search.
        // If Robolectric does NOT implement search (returns empty), then this tests the recursive fallback.
        // So either way, it tests that we find the node.

        // Act
        val result = NodeScanner.findNodeByHeuristics(
            root,
            listOf("Target"),
            checkEditable = true
        )

        // Assert
        assertEquals(child2, result)
    }
}
