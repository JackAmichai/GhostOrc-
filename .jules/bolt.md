## 2024-05-23 - Accessibility Tree Traversal Optimization
**Learning:** Traversing `AccessibilityNodeInfo` trees to find the "last" element (like a chat response) is O(N) in nodes and allocations if we scrape all text first. Reverse traversal (Children N-1 to 0) combined with a predicate allows finding the match in O(k) where k is distance from end, with O(1) allocation.
**Action:** When searching for UI elements based on position (first/last), always consider directional traversal with early exit instead of full collection.

## 2024-05-24 - AccessibilityNodeInfo Ownership
**Learning:** `NodeScanner` methods recycle intermediate nodes but assume the caller owns the `root` node passed in. `rootInActiveWindow` must be explicitly recycled by the caller (`GhostTestExecutor`) after use to prevent leaks, even if passed to `NodeScanner`.
**Action:** Always wrap `rootInActiveWindow` usage in a structure that guarantees `recycle()`, e.g., `try-finally` or explicit calls before every return.

## 2024-05-25 - Polling vs Fixed Delay in Automation
**Learning:** Replacing fixed `delay()` with polling (`waitForResult`) significantly improves automation speed. However, polling `rootInActiveWindow` requires strict `recycle()` calls inside the loop to avoid rapid memory exhaustion (O(N) allocations per second).
**Action:** Prefer polling for UI state changes, but always ensure resource cleanup (recycle) happens in every iteration of the loop.

## 2024-05-26 - Zero-Allocation Polling
**Learning:** High-frequency polling loops (200-500ms) that involve tree traversals can generate significant garbage if auxiliary structures (Stacks/Queues) are allocated on every iteration. Pre-allocating and reusing these structures avoids thousands of short-lived objects over the course of a test.
**Action:** Lift allocation of temporary traversal structures (like `ArrayDeque`) out of the polling loop and pass them as reusable buffers.
