package com.jules.ghostorchestrator.utils

import java.util.Arrays
import java.util.EmptyStackException

/**
 * A primitive int stack to avoid auto-boxing overhead when using Deque<Int> or Stack<Integer>.
 * Not thread-safe. Optimized for high-frequency usage in NodeScanner.
 */
class IntStack(initialCapacity: Int = 16) {
    private var data = IntArray(initialCapacity)
    private var head = -1

    fun push(value: Int) {
        if (head + 1 >= data.size) {
            grow()
        }
        data[++head] = value
    }

    fun pop(): Int {
        if (isEmpty()) throw EmptyStackException()
        return data[head--]
    }

    fun peek(): Int {
        if (isEmpty()) throw EmptyStackException()
        return data[head]
    }

    fun isEmpty(): Boolean = head == -1

    fun clear() {
        head = -1
    }

    fun size(): Int = head + 1

    private fun grow() {
        val newCapacity = if (data.isEmpty()) 10 else data.size * 2
        data = Arrays.copyOf(data, newCapacity)
    }
}
