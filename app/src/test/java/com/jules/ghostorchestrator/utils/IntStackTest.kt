package com.jules.ghostorchestrator.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test
import java.util.NoSuchElementException

class IntStackTest {

    @Test
    fun pushAndPop_shouldWorkCorrectly() {
        val stack = IntStack()
        stack.push(10)
        stack.push(20)

        assertEquals(20, stack.pop())
        assertEquals(10, stack.pop())
    }

    @Test
    fun isEmpty_shouldReturnTrueInitially() {
        val stack = IntStack()
        assertTrue(stack.isEmpty())
    }

    @Test
    fun isEmpty_shouldReturnFalseAfterPush() {
        val stack = IntStack()
        stack.push(1)
        assertFalse(stack.isEmpty())
    }

    @Test
    fun resize_shouldWorkCorrectly() {
        val stack = IntStack(2)
        stack.push(1)
        stack.push(2)
        stack.push(3) // Should trigger resize

        assertEquals(3, stack.size())
        assertEquals(3, stack.pop())
        assertEquals(2, stack.pop())
        assertEquals(1, stack.pop())
    }

    @Test(expected = NoSuchElementException::class)
    fun pop_shouldThrowOnEmpty() {
        val stack = IntStack()
        stack.pop()
    }

    @Test
    fun clear_shouldResetSize() {
        val stack = IntStack()
        stack.push(1)
        stack.clear()
        assertTrue(stack.isEmpty())
        assertEquals(0, stack.size())
    }

    @Test
    fun peek_shouldReturnTopElement() {
        val stack = IntStack()
        stack.push(5)
        assertEquals(5, stack.peek())
        assertEquals(1, stack.size()) // Peek shouldn't remove
    }
}
