package com.jules.ghostorchestrator.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.NoSuchElementException

class IntStackTest {

    @Test
    fun testPushAndPop() {
        val stack = NodeScanner.IntStack()
        stack.push(10)
        stack.push(20)

        assertEquals(20, stack.pop())
        assertEquals(10, stack.pop())
    }

    @Test
    fun testPeek() {
        val stack = NodeScanner.IntStack()
        stack.push(5)
        assertEquals(5, stack.peek())
        assertEquals(5, stack.pop()) // Ensure peek didn't remove it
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
    fun testClear() {
        val stack = NodeScanner.IntStack()
        stack.push(1)
        stack.push(2)
        stack.clear()
        assertTrue(stack.isEmpty())
    }

    @Test
    fun testDynamicResizing() {
        val stack = NodeScanner.IntStack(initialCapacity = 2)
        stack.push(1)
        stack.push(2)
        // Should trigger resize
        stack.push(3)

        assertEquals(3, stack.pop())
        assertEquals(2, stack.pop())
        assertEquals(1, stack.pop())
    }

    @Test(expected = NoSuchElementException::class)
    fun testPopEmptyThrows() {
        val stack = NodeScanner.IntStack()
        stack.pop()
    }

    @Test(expected = NoSuchElementException::class)
    fun testPeekEmptyThrows() {
        val stack = NodeScanner.IntStack()
        stack.peek()
    }
}
