package com.jules.ghostorchestrator.utils

import android.view.accessibility.AccessibilityNodeInfo
import org.junit.Assert.*
import org.junit.Test
import org.mockito.Mockito.*
import java.util.Collections

class NodeScannerTest {

    @Test
    fun findNodeRecursive_shouldRecycleUnusedNodes() {
        // Arrange
        val root = mock(AccessibilityNodeInfo::class.java)
        val child1 = mock(AccessibilityNodeInfo::class.java)
        val child2 = mock(AccessibilityNodeInfo::class.java)

        `when`(root.childCount).thenReturn(2)
        `when`(root.getChild(0)).thenReturn(child1)
        `when`(root.getChild(1)).thenReturn(child2)

        // Mock text to not match first child, but match second
        `when`(child1.text).thenReturn("Not a match")
        `when`(child2.text).thenReturn("Target")

        // Act
        val result = NodeScanner.findNodeByHeuristics(root, listOf("Target"))

        // Assert
        assertEquals(child2, result)

        // Verify child1 was recycled because it wasn't the target
        verify(child1).recycle()
        // Verify child2 was NOT recycled because it is the target
        verify(child2, never()).recycle()
    }
}
