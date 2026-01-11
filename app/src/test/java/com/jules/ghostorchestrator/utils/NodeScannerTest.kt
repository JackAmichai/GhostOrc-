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
    fun scrapeAllText_shouldFilterShortText() {
        // Arrange
        val root = mock(AccessibilityNodeInfo::class.java)
        val child1 = mock(AccessibilityNodeInfo::class.java)
        val child2 = mock(AccessibilityNodeInfo::class.java)

        `when`(root.childCount).thenReturn(2)
        `when`(root.getChild(0)).thenReturn(child1)
        `when`(root.getChild(1)).thenReturn(child2)

        // Mock text
        `when`(child1.text).thenReturn("Short") // Length 5
        `when`(child2.text).thenReturn("Long enough text") // Length 16

        // Act
        val result = NodeScanner.scrapeAllText(root, minLength = 10)

        // Assert
        assertEquals(1, result.size)
        assertEquals("Long enough text", result[0])

        // Verify children were recycled
        verify(child1).recycle()
        verify(child2).recycle()
    }
}
