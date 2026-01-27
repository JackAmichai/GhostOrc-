package com.jules.ghostorchestrator.utils

import android.view.accessibility.AccessibilityNodeInfo
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito.*
import org.robolectric.RobolectricTestRunner
import java.util.Collections

@RunWith(RobolectricTestRunner::class)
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
    fun scrapeAllText_shouldHandleDeepChain() {
        // Arrange: Create a deep chain of nodes to verify iterative traversal prevents StackOverflow
        // Note: We use a smaller depth (500) to keep test fast, but iterative logic scales indefinitely.
        val depth = 500
        val root = mock(AccessibilityNodeInfo::class.java)
        var current = root

        // Build a chain: root -> child -> child ... -> leaf
        for (i in 0 until depth) {
            `when`(current.childCount).thenReturn(1)
            val next = mock(AccessibilityNodeInfo::class.java)
            `when`(current.getChild(0)).thenReturn(next)
            `when`(current.text).thenReturn("Node $i")
            current = next
        }
        // Leaf
        `when`(current.childCount).thenReturn(0)
        `when`(current.text).thenReturn("Leaf")

        // Act
        val result = NodeScanner.scrapeAllText(root)

        // Assert
        assertEquals(depth + 1, result.size)
        assertEquals("Node 0", result[0])
        assertEquals("Leaf", result[depth])
    }
}
