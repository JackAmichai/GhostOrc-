package com.jules.ghostorchestrator.utils

import android.view.accessibility.AccessibilityNodeInfo
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito.*
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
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
        val result = NodeScanner.findLastText(root, { text ->
            text.toString() == "Secret123"
        })

        // Assert
        assertEquals(null, result)
        verify(passwordChild).recycle()
    }

    @Test
    fun findNodeRecursive_shouldNotMatchPasswordText() {
        // Arrange
        val root = mock(AccessibilityNodeInfo::class.java)
        val passwordChild = mock(AccessibilityNodeInfo::class.java)

        `when`(root.childCount).thenReturn(1)
        `when`(root.getChild(0)).thenReturn(passwordChild)

        // Password field has "Secret" in text (simulating leak or toggle)
        `when`(passwordChild.text).thenReturn("Secret")
        `when`(passwordChild.contentDescription).thenReturn("Login Field")
        `when`(passwordChild.isPassword).thenReturn(true)
        `when`(passwordChild.childCount).thenReturn(0)

        // Act - Search for "Secret"
        // This relies on findNodeRecursive being called (usually when system search fails,
        // but here we can't easily force system search failure without mocking it,
        // so we can test findNodeRecursive logic by forcing system search to return empty in a full test,
        // OR by using reflection/refactoring.
        // However, findNodeByHeuristics calls findNodeRecursive.
        // We will mock system search to return empty to force recursive search.
        `when`(root.findAccessibilityNodeInfosByText("Secret")).thenReturn(emptyList())

        // We need to expose findNodeRecursive or test via findNodeByHeuristics
        val result = NodeScanner.findNodeByHeuristics(root, listOf("Secret"))

        // Assert
        // Should NOT find the node because it's a password field and we searched for its text value
        assertEquals(null, result)
        verify(passwordChild).recycle()
    }

    @Test
    fun findNodeByHeuristics_shouldRejectPasswordNode_ifOnlyTextMatches() {
        // Arrange
        val root = mock(AccessibilityNodeInfo::class.java)
        val passwordChild = mock(AccessibilityNodeInfo::class.java)

        // System search finds the node (simulating match on text)
        `when`(root.findAccessibilityNodeInfosByText("Secret")).thenReturn(listOf(passwordChild))

        `when`(passwordChild.text).thenReturn("Secret")
        `when`(passwordChild.contentDescription).thenReturn("Login Field") // No "Secret" here
        `when`(passwordChild.isPassword).thenReturn(true)
        `when`(passwordChild.isEditable).thenReturn(true) // Matches defaults
        `when`(passwordChild.isClickable).thenReturn(true) // Matches defaults

        // Act
        val result = NodeScanner.findNodeByHeuristics(root, listOf("Secret"))

        // Assert
        assertEquals(null, result)
        verify(passwordChild).recycle()
    }

    @Test
    fun findNodeByHeuristics_shouldAcceptPasswordNode_ifContentDescriptionMatches() {
        // Arrange
        val root = mock(AccessibilityNodeInfo::class.java)
        val passwordChild = mock(AccessibilityNodeInfo::class.java)

        // System search finds the node
        `when`(root.findAccessibilityNodeInfosByText("Password")).thenReturn(listOf(passwordChild))

        `when`(passwordChild.text).thenReturn("....") // Masked
        `when`(passwordChild.contentDescription).thenReturn("Password Input") // Contains "Password"
        `when`(passwordChild.isPassword).thenReturn(true)
        `when`(passwordChild.isEditable).thenReturn(true)
        `when`(passwordChild.isClickable).thenReturn(true)

        // Act
        val result = NodeScanner.findNodeByHeuristics(root, listOf("Password"))

        // Assert
        assertEquals(passwordChild, result)
        // Should NOT be recycled if returned
        verify(passwordChild, never()).recycle()
    }
}
