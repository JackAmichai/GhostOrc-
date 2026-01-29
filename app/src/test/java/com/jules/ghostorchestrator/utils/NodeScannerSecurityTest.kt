package com.jules.ghostorchestrator.utils

import android.view.accessibility.AccessibilityNodeInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowAccessibilityNodeInfo
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class NodeScannerSecurityTest {

    @Test
    fun scrapeAllText_shouldSkipPasswordFields() {
        // Arrange
        val root = AccessibilityNodeInfo.obtain()
        val normalChild = AccessibilityNodeInfo.obtain()
        val passwordChild = AccessibilityNodeInfo.obtain()

        normalChild.text = "Hello World"
        normalChild.isPassword = false

        passwordChild.text = "SuperSecret123"
        passwordChild.isPassword = true

        shadowOf(root).addChild(normalChild)
        shadowOf(root).addChild(passwordChild)

        // Act
        val result = NodeScanner.scrapeAllText(root)

        // Assert
        // Should contain "Hello World" but NOT "SuperSecret123"
        assertEquals(1, result.size)
        assertEquals("Hello World", result[0])
    }

    @Test
    fun findLastText_shouldSkipPasswordFields() {
        // Arrange
        val root = AccessibilityNodeInfo.obtain()
        val passwordChild = AccessibilityNodeInfo.obtain()

        passwordChild.text = "Secret123"
        passwordChild.isPassword = true

        shadowOf(root).addChild(passwordChild)

        // Act
        val result = NodeScanner.findLastText(root, { text ->
            text.toString() == "Secret123"
        })

        // Assert
        assertNull(result)
    }

    @Test
    fun findNodeRecursive_shouldNotMatchPasswordText() {
        // Arrange
        val root = AccessibilityNodeInfo.obtain()
        val passwordChild = AccessibilityNodeInfo.obtain()

        passwordChild.text = "Secret"
        passwordChild.contentDescription = "Login Field"
        passwordChild.isPassword = true

        shadowOf(root).addChild(passwordChild)

        // Act
        // findNodeRecursive is private, but findNodeByHeuristics falls back to it
        // if findAccessibilityNodeInfosByText returns empty.
        // In Robolectric, findAccessibilityNodeInfosByText might return empty by default unless we prep it.
        // So this should trigger recursive search.
        val result = NodeScanner.findNodeByHeuristics(root, listOf("Secret"))

        // Assert
        assertNull(result)
    }

    @Test
    fun findNodeByHeuristics_shouldRejectPasswordNode_ifOnlyTextMatches() {
        // This test requires findAccessibilityNodeInfosByText to find the node.
        // Robolectric's AccessibilityNodeInfo implementation supports this natively
        // if the node has the text.

        // Arrange
        val root = AccessibilityNodeInfo.obtain()
        val passwordChild = AccessibilityNodeInfo.obtain()

        passwordChild.text = "Secret"
        passwordChild.contentDescription = "Login Field"
        passwordChild.isPassword = true
        passwordChild.isEditable = true
        passwordChild.isClickable = true

        shadowOf(root).addChild(passwordChild)

        // Act
        val result = NodeScanner.findNodeByHeuristics(root, listOf("Secret"))

        // Assert
        // Even if system finds it (because text matches "Secret"),
        // our heuristic should reject it because it is a password field
        // and the match was on 'text' (since contentDescription doesn't match).
        assertNull(result)
    }

    @Test
    fun findNodeByHeuristics_shouldAcceptPasswordNode_ifContentDescriptionMatches() {
        // Arrange
        val root = AccessibilityNodeInfo.obtain()
        val passwordChild = AccessibilityNodeInfo.obtain()

        passwordChild.text = "...."
        passwordChild.contentDescription = "Password Input"
        passwordChild.isPassword = true
        passwordChild.isEditable = true
        passwordChild.isClickable = true

        shadowOf(root).addChild(passwordChild)

        // Act
        // Searching for "Password" should match contentDescription.
        val result = NodeScanner.findNodeByHeuristics(root, listOf("Password"))

        // Assert
        // This should pass because we match on contentDescription.
        // Note: Robolectric's findAccessibilityNodeInfosByText matches on both text and contentDescription.
        assertEquals(passwordChild, result)
    }
}
