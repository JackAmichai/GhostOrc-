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
    fun findLastText_shouldReturnLastMatchingText() {
        // Arrange
        val root = mock(AccessibilityNodeInfo::class.java)
        val child1 = mock(AccessibilityNodeInfo::class.java)
        val child2 = mock(AccessibilityNodeInfo::class.java)
        val child3 = mock(AccessibilityNodeInfo::class.java)

        // Structure: root -> [child1, child2, child3]
        `when`(root.childCount).thenReturn(3)
        `when`(root.getChild(0)).thenReturn(child1)
        `when`(root.getChild(1)).thenReturn(child2)
        `when`(root.getChild(2)).thenReturn(child3)

        `when`(child1.text).thenReturn("First Match")
        `when`(child2.text).thenReturn("No Match")
        `when`(child3.text).thenReturn("Last Match")

        val predicate: (CharSequence) -> Boolean = { it.contains("Match") }

        // Act
        val result = NodeScanner.findLastText(root, predicate)

        // Assert
        assertEquals("Last Match", result)

        // Verify recycling
        verify(child1).recycle()
        verify(child2).recycle()
        verify(child3).recycle()
    }
}
