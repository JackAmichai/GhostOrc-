package com.jules.ghostorchestrator.utils

import android.view.accessibility.AccessibilityNodeInfo
import timber.log.Timber
import java.util.ArrayDeque

object NodeScanner {
    fun findNodeByHeuristics(
        root: AccessibilityNodeInfo,
        hints: List<String>,
        checkEditable: Boolean = false,
        checkClickable: Boolean = false,
        maxDepth: Int = 100,
        nodeStack: ArrayDeque<AccessibilityNodeInfo> = ArrayDeque(),
        depthStack: ArrayDeque<Int> = ArrayDeque()
    ): AccessibilityNodeInfo? {
        // Optimization: Use findAccessibilityNodeInfosByText to avoid heavy recursion/IPC
        // This is significantly faster as it offloads the search to the system/remote process.
        for (hint in hints) {
            val matches = root.findAccessibilityNodeInfosByText(hint)
            if (!matches.isNullOrEmpty()) {
                for (node in matches) {
                    var isMatch = true
                    if (checkEditable && !node.isEditable) isMatch = false
                    if (checkClickable && !node.isClickable) isMatch = false

                    // Security: If it's a password field, ensure we matched on non-sensitive contentDescription,
                    // not the sensitive text value. This prevents "oracle attacks" where a caller can
                    // verify a password guess by searching for it.
                    if (node.isPassword) {
                        val contentDesc = node.contentDescription
                        // If content description doesn't match the hint, then the system must have matched on the text.
                        // Since this is a password field, matching on text (the secret) is a vulnerability.
                        if (contentDesc == null || !contentDesc.contains(hint, ignoreCase = true)) {
                            isMatch = false
                        }
                    }

                    if (isMatch) {
                        // Recycle all other nodes in the list that we are NOT returning
                        matches.forEach { if (it !== node) it.recycle() }
                        return node
                    }
                }
                // If no node in the list matched our criteria, recycle all of them
                matches.forEach { it.recycle() }
            }
        }

        // Fallback: If API search didn't find it (e.g. text is in contentDescription but API only checks text),
        // try manual iterative traversal.
        // ⚡ Bolt Optimization: Replaced recursion with iterative stack to prevent stack overflow and reduce overhead
        return findNodeIterative(root, hints, checkEditable, checkClickable, maxDepth, nodeStack, depthStack)
    }

    private fun findNodeIterative(
        root: AccessibilityNodeInfo,
        hints: List<String>,
        checkEditable: Boolean,
        checkClickable: Boolean,
        maxDepth: Int,
        nodeStack: ArrayDeque<AccessibilityNodeInfo>,
        depthStack: ArrayDeque<Int>
    ): AccessibilityNodeInfo? {
        nodeStack.clear()
        depthStack.clear()

        nodeStack.push(root)
        depthStack.push(0)

        try {
            while (!nodeStack.isEmpty()) {
                val node = nodeStack.pop()
                val depth = depthStack.pop()

                if (depth <= maxDepth) {
                    // Check current node
                    // Optimization: Check structural constraints first to avoid expensive text operations
                    var meetsConstraints = true
                    if (checkEditable && !node.isEditable) meetsConstraints = false
                    if (checkClickable && !node.isClickable) meetsConstraints = false

                    if (meetsConstraints) {
                        val text = node.text
                        val contentDesc = node.contentDescription
                        // Optimization: Avoid toString() allocation by using CharSequence directly
                        val matchesHint = hints.any { hint ->
                            // Security: Do not match against text if it's a password field
                            (text != null && !node.isPassword && text.contains(hint, ignoreCase = true)) ||
                            (contentDesc != null && contentDesc.contains(hint, ignoreCase = true))
                        }
                        if (matchesHint) {
                            // Match found!
                            // Clean up remaining stack nodes (EXCEPT the result if it was in stack? No, we popped it)
                            while (!nodeStack.isEmpty()) {
                                val leftover = nodeStack.pop()
                                if (leftover !== root) leftover.recycle()
                            }
                            // Do NOT recycle the matched node.
                            return node
                        }
                    }

                    // Push children (Reverse order so 0 is processed first)
                    if (depth < maxDepth) {
                        val childCount = node.childCount
                        for (i in childCount - 1 downTo 0) {
                            val child = node.getChild(i)
                            if (child != null) {
                                nodeStack.push(child)
                                depthStack.push(depth + 1)
                            }
                        }
                    }
                }

                // Done with this node. Recycle it if it's not the root.
                if (node !== root) {
                    node.recycle()
                }
            }
        } finally {
            // Cleanup: Recycle any remaining nodes in the stack
            while (!nodeStack.isEmpty()) {
                val leftover = nodeStack.pop()
                if (leftover !== root) leftover.recycle()
            }
            depthStack.clear()
        }
        return null
    }

    fun printTree(root: AccessibilityNodeInfo?) {
        // SENTINEL: Redacted logging of node content to prevent PII leakage
        if (root == null) {
            Timber.d("Root is null")
            return
        }
        Timber.d("Printing tree for Node Info: class=${root.className}")
        // In a real app we'd recurse and log structure (without PII)
    }

    /**
     * Finds the last text node in the tree (visual order) that matches the predicate.
     * Optimized to avoid allocating a list of all text nodes.
     * Uses Iterative Reverse Post-Order Traversal (Children N-1..0, then Root)
     * via an explicit Stack to prevent StackOverflow on deep trees and reduce overhead.
     */
    fun findLastText(
        root: AccessibilityNodeInfo?,
        predicate: (CharSequence) -> Boolean,
        nodeStack: ArrayDeque<AccessibilityNodeInfo> = ArrayDeque(),
        indexStack: ArrayDeque<Int> = ArrayDeque()
    ): String? {
        if (root == null) return null

        // Security: Do not scrape password fields
        if (root.isPassword) return null

        // Ensure stacks are clean before starting (safety net for reuse)
        nodeStack.clear()
        indexStack.clear()

        nodeStack.push(root)
        indexStack.push(root.childCount - 1)

        try {
            while (!nodeStack.isEmpty()) {
                // Peek current node and child index
                val currentNode = nodeStack.peek()!!
                val childIndex = indexStack.pop()

                if (childIndex >= 0) {
                    // We still have children to visit for this node.
                    // Push the next index (childIndex - 1) back for the NEXT time we visit this node.
                    indexStack.push(childIndex - 1)

                    // Process the child at childIndex (Reverse order: N-1 first)
                    val child = currentNode.getChild(childIndex)
                    if (child != null) {
                        // Check security for child
                        if (child.isPassword) {
                            child.recycle()
                        } else {
                            // Push child to stack to visit its subtree
                            nodeStack.push(child)
                            indexStack.push(child.childCount - 1)
                        }
                    }
                } else {
                    // All children visited (or no children). Now process currentNode (Post-Order).
                    // We already popped the index (-1), so just pop the node.
                    nodeStack.pop()

                    val text = currentNode.text
                    // Optimization: Avoid toString() allocation by using CharSequence directly in predicate
                    if (!text.isNullOrEmpty() && predicate(text)) {
                        val result = text.toString()
                        if (currentNode !== root) currentNode.recycle()
                        return result
                    }

                    // Done with this node
                    if (currentNode !== root) {
                        currentNode.recycle()
                    }
                }
            }
        } finally {
            // Cleanup: Recycle any remaining nodes in the stack
            while (!nodeStack.isEmpty()) {
                val node = nodeStack.pop()
                if (node !== root) node.recycle()
            }
            // Ensure index stack is also cleared for reuse
            indexStack.clear()
        }

        return null
    }

    fun scrapeAllText(root: AccessibilityNodeInfo?): List<String> {
        val results = mutableListOf<String>()
        collectText(root, results)
        return results
    }

    private fun collectText(node: AccessibilityNodeInfo?, list: MutableList<String>) {
        if (node == null) return

        // Security: Do not scrape password fields
        if (node.isPassword) return

        if (!node.text.isNullOrEmpty()) {
            list.add(node.text.toString())
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i)
            if (child != null) {
                collectText(child, list)
                child.recycle()
            }
        }
    }
}
