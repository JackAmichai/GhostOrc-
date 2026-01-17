## 2024-05-23 - Accessibility Tree Traversal Optimization
**Learning:** Traversing `AccessibilityNodeInfo` trees to find the "last" element (like a chat response) is O(N) in nodes and allocations if we scrape all text first. Reverse traversal (Children N-1 to 0) combined with a predicate allows finding the match in O(k) where k is distance from end, with O(1) allocation.
**Action:** When searching for UI elements based on position (first/last), always consider directional traversal with early exit instead of full collection.
