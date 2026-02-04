package com.jules.ghostorchestrator.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.EmptyStackException

class IntStackTest {

    @Test
    fun pushAndPop_workCorrectly() {
        val stack = IntStack()
        stack.push(10)
        stack.push(20)

        assertEquals(20, stack.pop())
        assertEquals(10, stack.pop())
    }

    @Test
    fun peek_returnsTopElementWithoutRemoving() {
        val stack = IntStack()
        stack.push(5)

        assertEquals(5, stack.peek())
        assertEquals(5, stack.peek())
        assertEquals(1, stack.size())
    }

    @Test
    fun isEmpty_worksCorrectly() {
        val stack = IntStack()
        assertTrue(stack.isEmpty())

        stack.push(1)
        assertFalse(stack.isEmpty())

        stack.pop()
        assertTrue(stack.isEmpty())
    }

    @Test
    fun clear_resetsStack() {
        val stack = IntStack()
        stack.push(1)
        stack.push(2)
        stack.clear()

        assertTrue(stack.isEmpty())
        assertEquals(0, stack.size())
    }

    @Test
    fun resize_worksCorrectly() {
        val stack = IntStack(initialCapacity = 2)
        stack.push(1)
        stack.push(2)
        // Should trigger resize
        stack.push(3)

        assertEquals(3, stack.size())
        assertEquals(3, stack.pop())
        assertEquals(2, stack.pop())
        assertEquals(1, stack.pop())
    }

    @Test(expected = EmptyStackException::class)
    fun pop_onEmptyStack_throwsException() {
        val stack = IntStack()
        stack.pop()
    }

    @Test(expected = EmptyStackException::class)
    fun peek_onEmptyStack_throwsException() {
        val stack = IntStack()
        stack.peek()
    }
}
