package com.jules.ghostorchestrator.utils

import org.junit.Test
import org.junit.Assert.*

class HeuristicTest {
    @Test
    fun testStringMatching() {
        val hints = listOf("Send", "Submit")
        val text = "Send Message"
        val matches = hints.any { text.contains(it, ignoreCase = true) }
        assertTrue(matches)
    }

    @Test
    fun testStringNoMatch() {
        val hints = listOf("Send", "Submit")
        val text = "Cancel"
        val matches = hints.any { text.contains(it, ignoreCase = true) }
        assertFalse(matches)
    }
}
