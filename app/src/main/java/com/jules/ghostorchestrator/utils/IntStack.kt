package com.jules.ghostorchestrator.utils

/**
 * A specialized primitive stack implementation for Ints to avoid auto-boxing overhead.
 * This is significantly faster and generates less garbage than ArrayDeque<Int> or Stack<Integer>.
 */
class IntStack(initialCapacity: Int = 16) {
    private var elements = IntArray(initialCapacity)
    private var size = 0

    /**
     * Pushes an element onto the stack.
     */
    fun push(value: Int) {
        if (size >= elements.size) {
            resize()
        }
        elements[size++] = value
    }

    /**
     * Pops an element from the stack.
     * @throws java.util.NoSuchElementException if the stack is empty.
     */
    fun pop(): Int {
        if (size == 0) throw java.util.NoSuchElementException("Stack is empty")
        return elements[--size]
    }

    /**
     * Peeks at the top element of the stack without removing it.
     * @throws java.util.NoSuchElementException if the stack is empty.
     */
    fun peek(): Int {
        if (size == 0) throw java.util.NoSuchElementException("Stack is empty")
        return elements[size - 1]
    }

    /**
     * Returns true if the stack is empty.
     */
    fun isEmpty(): Boolean {
        return size == 0
    }

    /**
     * Clears the stack.
     */
    fun clear() {
        size = 0
    }

    /**
     * Returns the number of elements in the stack.
     */
    fun size(): Int {
        return size
    }

    private fun resize() {
        val newCapacity = elements.size * 2
        val newElements = IntArray(newCapacity)
        System.arraycopy(elements, 0, newElements, 0, elements.size)
        elements = newElements
    }
}
