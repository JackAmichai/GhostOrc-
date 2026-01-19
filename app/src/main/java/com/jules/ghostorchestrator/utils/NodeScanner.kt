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
        // try manual recursive traversal.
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
     * Traverses children in reverse order (N-1 downTo 0) then checks self.
     */
    fun findLastText(
        root: AccessibilityNodeInfo?,
        predicate: (CharSequence) -> Boolean
    ): String? {
        if (root == null) return null

        // Security: Do not scrape password fields
        if (root.isPassword) return null

        // Reverse traversal: Children last to first
        for (i in root.childCount - 1 downTo 0) {
            val child = root.getChild(i)
            if (child != null) {
                val result = findLastText(child, predicate)
                // We're just extracting text, so we can always recycle the child node
                child.recycle()
                if (result != null) return result
            }
        }

        // Check self last
        val text = root.text
        if (!text.isNullOrEmpty() && predicate(text)) {
            return text.toString()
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
