package com.jules.ghostorchestrator.utils

import org.junit.Assert.*
import org.junit.Test
import java.util.NoSuchElementException

class IntStackTest {

    @Test
    fun testPushAndPop() {
        val stack = NodeScanner.IntStack()
        stack.push(1)
        stack.push(2)
        stack.push(3)

        assertEquals(3, stack.pop())
        assertEquals(2, stack.pop())
        assertEquals(1, stack.pop())
    }

    @Test
    fun testPeek() {
        val stack = NodeScanner.IntStack()
        stack.push(42)
        assertEquals(42, stack.peek())
        assertEquals(42, stack.pop()) // Should still be there to pop
    }

    @Test
    fun testIsEmpty() {
        val stack = NodeScanner.IntStack()
        assertTrue(stack.isEmpty())
        stack.push(1)
        assertFalse(stack.isEmpty())
        stack.pop()
        assertTrue(stack.isEmpty())
    }

    @Test
    fun testResize() {
        val stack = NodeScanner.IntStack(2)
        stack.push(1)
        stack.push(2)
        stack.push(3) // Trigger resize
        stack.push(4)

        assertEquals(4, stack.pop())
        assertEquals(3, stack.pop())
        assertEquals(2, stack.pop())
        assertEquals(1, stack.pop())
    }

    @Test(expected = NoSuchElementException::class)
    fun testPopEmpty() {
        val stack = NodeScanner.IntStack()
        stack.pop()
    }

    @Test
    fun testClear() {
        val stack = NodeScanner.IntStack()
        stack.push(1)
        stack.clear()
        assertTrue(stack.isEmpty())
    }
}
