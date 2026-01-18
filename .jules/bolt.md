## 2024-05-23 - Accessibility Tree Traversal Optimization
**Learning:** Traversing `AccessibilityNodeInfo` trees to find the "last" element (like a chat response) is O(N) in nodes and allocations if we scrape all text first. Reverse traversal (Children N-1 to 0) combined with a predicate allows finding the match in O(k) where k is distance from end, with O(1) allocation.
**Action:** When searching for UI elements based on position (first/last), always consider directional traversal with early exit instead of full collection.

## 2024-05-24 - AccessibilityNodeInfo Ownership
**Learning:** `NodeScanner` methods recycle intermediate nodes but assume the caller owns the `root` node passed in. `rootInActiveWindow` must be explicitly recycled by the caller (`GhostTestExecutor`) after use to prevent leaks, even if passed to `NodeScanner`.
**Action:** Always wrap `rootInActiveWindow` usage in a structure that guarantees `recycle()`, e.g., `try-finally` or explicit calls before every return.
