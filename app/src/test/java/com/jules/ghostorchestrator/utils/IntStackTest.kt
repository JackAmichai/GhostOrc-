package com.jules.ghostorchestrator.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test
import java.util.EmptyStackException

class IntStackTest {

    @Test
    fun testPushPop() {
        val stack = IntStack()
        stack.push(10)
        stack.push(20)

        assertEquals(20, stack.pop())
        assertEquals(10, stack.pop())
    }

    @Test
    fun testPeek() {
        val stack = IntStack()
        stack.push(10)
        assertEquals(10, stack.peek())
        assertEquals(10, stack.pop())
    }

    @Test
    fun testIsEmpty() {
        val stack = IntStack()
        assertTrue(stack.isEmpty())
        stack.push(1)
        assertFalse(stack.isEmpty())
        stack.pop()
        assertTrue(stack.isEmpty())
    }

    @Test
    fun testClear() {
        val stack = IntStack()
        stack.push(1)
        stack.push(2)
        stack.clear()
        assertTrue(stack.isEmpty())
        assertEquals(0, stack.size())
    }

    @Test
    fun testResize() {
        val stack = IntStack(2)
        stack.push(1)
        stack.push(2)
        stack.push(3) // Should resize here

        assertEquals(3, stack.size())
        assertEquals(3, stack.pop())
        assertEquals(2, stack.pop())
        assertEquals(1, stack.pop())
    }

    @Test(expected = EmptyStackException::class)
    fun testPopEmpty() {
        val stack = IntStack()
        stack.pop()
    }

    @Test(expected = EmptyStackException::class)
    fun testPeekEmpty() {
        val stack = IntStack()
        stack.peek()
    }
}
