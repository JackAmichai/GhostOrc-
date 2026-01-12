## 2024-05-22 - Replacing Fixed Delays with Polling
**Learning:** In accessibility automation, relying on `delay(ms)` for app launch or UI updates is extremely inefficient because it forces a worst-case wait.
**Action:** Replace fixed delays with a `waitForNode` polling loop that checks `rootInActiveWindow` every 200ms. This significantly reduces test execution time when the app loads quickly. Crucially, ensure the `AccessibilityNodeInfo` root is recycled in each failed polling iteration to avoid depleting the node pool.
