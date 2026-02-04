package com.jules.ghostorchestrator.utils

import java.util.EmptyStackException

/**
 * A primitive int stack implementation to avoid auto-boxing overhead of Stack<Integer> or ArrayDeque<Integer>.
 * Optimized for high-frequency UI traversal loops.
 */
class IntStack(initialCapacity: Int = 16) {
    private var elements = IntArray(initialCapacity)
    private var size = 0

    fun push(value: Int) {
        if (size == elements.size) {
            expand()
        }
        elements[size++] = value
    }

    fun pop(): Int {
        if (size == 0) throw EmptyStackException()
        return elements[--size]
    }

    fun peek(): Int {
        if (size == 0) throw EmptyStackException()
        return elements[size - 1]
    }

    fun isEmpty(): Boolean = size == 0

    fun isNotEmpty(): Boolean = size > 0

    fun clear() {
        size = 0
    }

    fun size(): Int = size

    private fun expand() {
        val newCapacity = elements.size * 2
        val newElements = IntArray(newCapacity)
        System.arraycopy(elements, 0, newElements, 0, size)
        elements = newElements
    }
}
