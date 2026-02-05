package com.jules.ghostorchestrator.utils

import android.view.accessibility.AccessibilityNodeInfo
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`

class NodeScannerDoSTest {

    @Test
    fun scrapeAllText_shouldNotThrowStackOverflow_onDeepTree() {
        // Create a deep chain of nodes
        val depth = 15000 // Increase depth to force StackOverflow
        val nodes = Array(depth + 1) { mock(AccessibilityNodeInfo::class.java) }

        for (i in 0 until depth) {
            val currentNode = nodes[i]
            val nextNode = nodes[i + 1]

            `when`(currentNode.childCount).thenReturn(1)
            `when`(currentNode.getChild(0)).thenReturn(nextNode)
            // Add some text to verify it's collected
            `when`(currentNode.text).thenReturn("Node $i")
            `when`(currentNode.isPassword).thenReturn(false)
        }

        // Last node stops
        `when`(nodes[depth].childCount).thenReturn(0)
        `when`(nodes[depth].text).thenReturn("Node $depth")

        // Act
        // This should throw StackOverflowError if recursive
        val results = NodeScanner.scrapeAllText(nodes[0])

        // Assert
        assert(results.size == depth + 1)
        assert(results.last() == "Node $depth")
    }
}
