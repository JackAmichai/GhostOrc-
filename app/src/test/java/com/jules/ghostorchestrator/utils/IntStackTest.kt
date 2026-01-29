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

        assertEquals(3, stack.size)
        assertEquals(3, stack.peek())

        assertEquals(3, stack.pop())
        assertEquals(2, stack.size)
        assertEquals(2, stack.peek())

        assertEquals(2, stack.pop())
        assertEquals(1, stack.pop())
        assertEquals(0, stack.size)
    }

    @Test
    fun testResize() {
        val stack = NodeScanner.IntStack(initialCapacity = 2)
        stack.push(1)
        stack.push(2)
        stack.push(3) // Should trigger resize

        assertEquals(3, stack.size)
        assertEquals(3, stack.pop())
        assertEquals(2, stack.pop())
        assertEquals(1, stack.pop())
    }

    @Test(expected = NoSuchElementException::class)
    fun testPopEmpty() {
        val stack = NodeScanner.IntStack()
        stack.pop()
    }

    @Test(expected = NoSuchElementException::class)
    fun testPeekEmpty() {
        val stack = NodeScanner.IntStack()
        stack.peek()
    }

    @Test
    fun testClear() {
        val stack = NodeScanner.IntStack()
        stack.push(1)
        stack.clear()
        assertEquals(0, stack.size)
        assertTrue(stack.isEmpty())
    }
}
