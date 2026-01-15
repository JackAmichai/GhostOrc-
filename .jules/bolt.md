## 2024-05-23 - Missing Gradle Files
**Learning:** The environment appears to be an Android project but is missing the standard Gradle build files (`build.gradle`, `settings.gradle`) in the expected locations. This prevents running tests or linting tools using standard commands.
**Action:** When working in this environment, I must rely on code analysis and manual verification logic where possible, or assume that the build system is managed externally/implicitly. I should verify file existence before attempting to run build commands.

## 2024-05-23 - AccessibilityNodeInfo Leaks in Polling Loops
**Learning:** When implementing polling loops that check `accessibilityService.rootInActiveWindow`, explicit recycling of the root node is critical. If the root node is not recycled on each failed iteration, the loop rapidly consumes memory, leading to leaks or `OutOfMemoryError` in long-running tests.
**Action:** Always ensure that `root.recycle()` is called in the `else` branch or at the end of the loop body if the node is not being returned or stored.
