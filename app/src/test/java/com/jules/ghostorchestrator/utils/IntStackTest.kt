package com.jules.ghostorchestrator.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.NoSuchElementException

class IntStackTest {

    @Test
    fun pushAndPop_shouldWorkCorrectly() {
        val stack = NodeScanner.IntStack()
        stack.push(10)
        stack.push(20)

        assertEquals(20, stack.pop())
        assertEquals(10, stack.pop())
    }

    @Test
    fun isEmpty_shouldReturnCorrectState() {
        val stack = NodeScanner.IntStack()
        assertTrue(stack.isEmpty())

        stack.push(1)
        assertFalse(stack.isEmpty())

        stack.pop()
        assertTrue(stack.isEmpty())
    }

    @Test
    fun clear_shouldEmptyTheStack() {
        val stack = NodeScanner.IntStack()
        stack.push(1)
        stack.push(2)
        stack.clear()
        assertTrue(stack.isEmpty())
    }

    @Test
    fun resize_shouldHandleGrowing() {
        val initialCapacity = 2
        val stack = NodeScanner.IntStack(initialCapacity)

        stack.push(1)
        stack.push(2)
        stack.push(3) // Should trigger resize
        stack.push(4)

        assertEquals(4, stack.pop())
        assertEquals(3, stack.pop())
        assertEquals(2, stack.pop())
        assertEquals(1, stack.pop())
    }

    @Test
    fun resize_shouldHandleZeroInitialCapacity() {
        val stack = NodeScanner.IntStack(0)
        stack.push(1)
        assertEquals(1, stack.pop())
    }

    @Test(expected = NoSuchElementException::class)
    fun pop_shouldThrowWhenEmpty() {
        val stack = NodeScanner.IntStack()
        stack.pop()
    }
}
