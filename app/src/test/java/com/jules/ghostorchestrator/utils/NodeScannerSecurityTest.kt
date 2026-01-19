package com.jules.ghostorchestrator.utils

import android.view.accessibility.AccessibilityNodeInfo
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.Mockito.*

class NodeScannerSecurityTest {

    @Test
    fun scrapeAllText_shouldSkipPasswordFields() {
        // Arrange
        val root = mock(AccessibilityNodeInfo::class.java)
        val normalChild = mock(AccessibilityNodeInfo::class.java)
        val passwordChild = mock(AccessibilityNodeInfo::class.java)

        // Setup tree structure
        `when`(root.childCount).thenReturn(2)
        `when`(root.getChild(0)).thenReturn(normalChild)
        `when`(root.getChild(1)).thenReturn(passwordChild)

        // Setup normal child
        `when`(normalChild.text).thenReturn("Hello World")
        `when`(normalChild.isPassword).thenReturn(false)
        `when`(normalChild.childCount).thenReturn(0)

        // Setup password child
        `when`(passwordChild.text).thenReturn("SuperSecret123")
        `when`(passwordChild.isPassword).thenReturn(true)
        `when`(passwordChild.childCount).thenReturn(0)

        // Act
        val result = NodeScanner.scrapeAllText(root)

        // Assert
        // Should contain "Hello World" but NOT "SuperSecret123"
        assertEquals(1, result.size)
        assertEquals("Hello World", result[0])

        // Verify recycling (good practice from existing tests)
        verify(normalChild).recycle()
        verify(passwordChild).recycle()
    }

    @Test
    fun findLastText_shouldSkipPasswordFields() {
        // Arrange
        val root = mock(AccessibilityNodeInfo::class.java)
        val passwordChild = mock(AccessibilityNodeInfo::class.java)

        `when`(root.childCount).thenReturn(1)
        `when`(root.getChild(0)).thenReturn(passwordChild)

        `when`(passwordChild.text).thenReturn("Secret123")
        `when`(passwordChild.isPassword).thenReturn(true)
        `when`(passwordChild.childCount).thenReturn(0)

        // Act
        val result = NodeScanner.findLastText(root) { text ->
            text.toString() == "Secret123"
        }

        // Assert
        assertEquals(null, result)
        verify(passwordChild).recycle()
    }
}
