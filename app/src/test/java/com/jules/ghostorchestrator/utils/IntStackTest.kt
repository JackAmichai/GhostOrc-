package com.jules.ghostorchestrator.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test
import java.util.NoSuchElementException

class IntStackTest {

    @Test
    fun testPushAndPop() {
        val stack = NodeScanner.IntStack()
        assertTrue(stack.isEmpty())

        stack.push(10)
        stack.push(20)

        assertFalse(stack.isEmpty())
        assertEquals(20, stack.pop())
        assertEquals(10, stack.pop())
        assertTrue(stack.isEmpty())
    }

    @Test
    fun testPeek() {
        val stack = NodeScanner.IntStack()
        stack.push(5)
        assertEquals(5, stack.peek())
        // Peek should not remove
        assertEquals(5, stack.pop())
    }

    @Test
    fun testResize() {
        val stack = NodeScanner.IntStack(initialCapacity = 2)
        stack.push(1)
        stack.push(2)
        stack.push(3) // Should trigger resize

        assertEquals(3, stack.pop())
        assertEquals(2, stack.pop())
        assertEquals(1, stack.pop())
    }

    @Test(expected = NoSuchElementException::class)
    fun testPopEmpty() {
        val stack = NodeScanner.IntStack()
        stack.pop()
    }
}
