package com.jules.ghostorchestrator.utils

import android.view.accessibility.AccessibilityNodeInfo
import timber.log.Timber

object NodeScanner {
    fun findNodeByHeuristics(
        root: AccessibilityNodeInfo,
        hints: List<String>,
        checkEditable: Boolean = false,
        checkClickable: Boolean = false,
        maxDepth: Int = 100
    ): AccessibilityNodeInfo? {
        return findNodeRecursive(root, hints, checkEditable, checkClickable, 0, maxDepth)
    }

    private fun findNodeRecursive(
        node: AccessibilityNodeInfo?,
        hints: List<String>,
        checkEditable: Boolean,
        checkClickable: Boolean,
        depth: Int,
        maxDepth: Int
    ): AccessibilityNodeInfo? {
        if (node == null || depth > maxDepth) return null

        // Check current node
        var isCandidate = true
        if (checkEditable && !node.isEditable) isCandidate = false
        if (checkClickable && !node.isClickable) isCandidate = false

        if (isCandidate) {
            val text = node.text
            val contentDesc = node.contentDescription

            // Optimization: Avoid toString() allocation and skip if empty
            val matchesHint = if (text.isNullOrEmpty() && contentDesc.isNullOrEmpty()) {
                false
            } else {
                hints.any { hint ->
                    (text != null && text.contains(hint, ignoreCase = true)) ||
                    (contentDesc != null && contentDesc.contains(hint, ignoreCase = true))
                }
            }

            if (matchesHint) return node
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i)
            if (child == null) continue
            val result = findNodeRecursive(child, hints, checkEditable, checkClickable, depth + 1, maxDepth)
            if (result != null) {
                // If we found a result deep in the tree, we must return it.
                // However, we must recycle the current 'child' (intermediate node)
                // UNLESS 'child' IS the result itself.
                if (result != child) {
                    child.recycle()
                }
                return result
            }
            // Child didn't lead to a match, so we recycle it to prevent memory leaks.
            child.recycle()
        }
        return null
    }

    fun printTree(root: AccessibilityNodeInfo?) {
        Timber.d("Printing tree for $root")
        // Basic implementation for logging
        if (root == null) {
            Timber.d("Root is null")
            return
        }
        // In a real app we'd recurse and log structure
    }

    fun scrapeAllText(root: AccessibilityNodeInfo?): List<String> {
        val results = mutableListOf<String>()
        collectText(root, results)
        return results
    }

    private fun collectText(node: AccessibilityNodeInfo?, list: MutableList<String>) {
        if (node == null) return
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
