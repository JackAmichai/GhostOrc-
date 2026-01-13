package com.jules.ghostorchestrator.utils

import android.view.accessibility.AccessibilityNodeInfo
import org.junit.Assert.*
import org.junit.Test
import org.mockito.Mockito.*
import java.util.Collections

class NodeScannerTest {

    @Test
    fun findNodeByHeuristics_shouldUseApiSearch() {
        // Arrange
        val root = mock(AccessibilityNodeInfo::class.java)
        val child1 = mock(AccessibilityNodeInfo::class.java) // Not a match
        val child2 = mock(AccessibilityNodeInfo::class.java) // Match

        // Mock findAccessibilityNodeInfosByText to return our list
        `when`(root.findAccessibilityNodeInfosByText("Target")).thenReturn(listOf(child1, child2))

        // Setup child1 (not match)
        `when`(child1.isEditable).thenReturn(false)
        `when`(child2.isEditable).thenReturn(true) // Matches criteria

        // Act
        val result = NodeScanner.findNodeByHeuristics(
            root,
            listOf("Target"),
            checkEditable = true
        )

        // Assert
        assertEquals(child2, result)

        // Verify child1 was recycled because it wasn't the target
        verify(child1).recycle()
        // Verify child2 was NOT recycled because it is the target
        verify(child2, never()).recycle()

        // Verify manual recursion was NOT used (getChild(0) not called)
        verify(root, never()).getChild(anyInt())
    }

    @Test
    fun findNodeByHeuristics_shouldFallbackToRecursive_whenApiReturnsEmpty() {
        // Arrange
        val root = mock(AccessibilityNodeInfo::class.java)
        val child1 = mock(AccessibilityNodeInfo::class.java)
        val child2 = mock(AccessibilityNodeInfo::class.java)

        // API returns nothing
        `when`(root.findAccessibilityNodeInfosByText("Target")).thenReturn(emptyList())

        // Setup recursion mocks
        `when`(root.childCount).thenReturn(2)
        `when`(root.getChild(0)).thenReturn(child1)
        `when`(root.getChild(1)).thenReturn(child2)

        // Mock text to not match first child, but match second
        `when`(child1.text).thenReturn("Not a match")
        `when`(child2.text).thenReturn("Target")

        // Setup criteria
        `when`(child2.isEditable).thenReturn(true)

        // Act
        val result = NodeScanner.findNodeByHeuristics(
            root,
            listOf("Target"),
            checkEditable = true
        )

        // Assert
        assertEquals(child2, result)

        // Verify child1 was recycled because it wasn't the target
        verify(child1).recycle()
        // Verify child2 was NOT recycled because it is the target
        verify(child2, never()).recycle()
    }

    @Test
    fun scrapeAllText_shouldNotScrapePassword_whenExcludePasswordsIsTrue() {
        // Arrange
        val root = mock(AccessibilityNodeInfo::class.java)
        val passwordNode = mock(AccessibilityNodeInfo::class.java)
        val textNode = mock(AccessibilityNodeInfo::class.java)

        `when`(root.childCount).thenReturn(2)
        `when`(root.getChild(0)).thenReturn(passwordNode)
        `when`(root.getChild(1)).thenReturn(textNode)

        `when`(passwordNode.isPassword).thenReturn(true)
        `when`(passwordNode.text).thenReturn("secret")

        `when`(textNode.isPassword).thenReturn(false)
        `when`(textNode.text).thenReturn("visible")

        // Act
        val result = NodeScanner.scrapeAllText(root, excludePasswords = true)

        // Assert
        assertFalse("Should not contain password text", result.contains("secret"))
        assertTrue("Should contain visible text", result.contains("visible"))
    }

    @Test
    fun scrapeAllText_shouldRespectMinLength() {
        // Arrange
        val root = mock(AccessibilityNodeInfo::class.java)
        val shortNode = mock(AccessibilityNodeInfo::class.java)
        val longNode = mock(AccessibilityNodeInfo::class.java)

        `when`(root.childCount).thenReturn(2)
        `when`(root.getChild(0)).thenReturn(shortNode)
        `when`(root.getChild(1)).thenReturn(longNode)

        `when`(shortNode.text).thenReturn("short") // length 5
        `when`(longNode.text).thenReturn("long enough text") // length 16

        // Act
        val result = NodeScanner.scrapeAllText(root, minLength = 10)

        // Assert
        assertFalse("Should not contain short text", result.contains("short"))
        assertTrue("Should contain long text", result.contains("long enough text"))
    }
}
