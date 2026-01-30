package com.jules.ghostorchestrator.utils

import android.view.accessibility.AccessibilityNodeInfo
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.Mockito.*

class NodeScannerRecursionTest {

    @Test
    fun scrapeAllText_shouldCollectTextFromDeepStructure() {
        // Arrange
        val root = mock(AccessibilityNodeInfo::class.java)
        val child1 = mock(AccessibilityNodeInfo::class.java)
        val child2 = mock(AccessibilityNodeInfo::class.java)
        val child1_1 = mock(AccessibilityNodeInfo::class.java)

        // Root has 2 children
        `when`(root.childCount).thenReturn(2)
        `when`(root.getChild(0)).thenReturn(child1)
        `when`(root.getChild(1)).thenReturn(child2)
        `when`(root.text).thenReturn("Root")
        `when`(root.isPassword).thenReturn(false)

        // Child 1 has 1 child
        `when`(child1.childCount).thenReturn(1)
        `when`(child1.getChild(0)).thenReturn(child1_1)
        `when`(child1.text).thenReturn("Child1")
        `when`(child1.isPassword).thenReturn(false)

        // Child 1_1 has 0 children
        `when`(child1_1.childCount).thenReturn(0)
        `when`(child1_1.text).thenReturn("Child1_1")
        `when`(child1_1.isPassword).thenReturn(false)

        // Child 2 has 0 children
        `when`(child2.childCount).thenReturn(0)
        `when`(child2.text).thenReturn("Child2")
        `when`(child2.isPassword).thenReturn(false)

        // Act
        val result = NodeScanner.scrapeAllText(root)

        // Assert
        // Expected order: Root, Child1, Child1_1, Child2 (Pre-order DFS)
        val expected = listOf("Root", "Child1", "Child1_1", "Child2")
        assertEquals(expected, result)

        // Verify recycling
        verify(child1).recycle()
        verify(child1_1).recycle()
        verify(child2).recycle()
    }
}
