# Sentinel's Journal

## 2024-05-23 - Android Manifest Backup Vulnerability
**Vulnerability:** `android:allowBackup="true"` in AndroidManifest.xml.
**Learning:** This default (or explicit) setting allows application data (databases, shared prefs) to be extracted via `adb backup`, potentially exposing sensitive data.
**Prevention:** Explicitly set `android:allowBackup="false"` in manifest for apps handling sensitive data.

## 2024-06-18 - Sensitive Data Leakage in Logs
**Vulnerability:** Logging scraped text content (potentially containing PII or sensitive conversation history) directly to `Logcat` using `Timber`.
**Learning:** System logs are accessible to other applications or via ADB on some devices. Logging full text content of user interactions exposes this data unnecessarily.
**Prevention:** Always redact sensitive data in logs. Log metadata (e.g., length, hash, or success/failure status) instead of the raw content. Sanitize debug utilities (like tree printers) to avoid dumping text content.

## 2024-06-19 - Password Field Scraping
**Vulnerability:** `NodeScanner.scrapeAllText` blindly collected text from all nodes, including those marked as `isPassword`.
**Learning:** Accessibility Services have high privileges. Automated scraping logic must explicitly check for sensitive flags like `isPassword` to prevent accidental exfiltration of secrets.
**Prevention:** Always check `node.isPassword` before processing or storing text from an `AccessibilityNodeInfo`.

## 2024-06-21 - Inconsistent Password Checks in Text Search
**Vulnerability:** `NodeScanner.findLastText` lacked the `isPassword` check present in `scrapeAllText`, allowing targeted text search to potentially extract passwords.
**Learning:** When multiple utility methods perform similar sensitive operations (like text extraction), security checks must be applied consistently across all of them. "Optimized" or alternative traversal methods often miss checks present in the primary method.
**Prevention:** Audit all methods that access sensitive properties (like `.text`) to ensure they share the same security constraints (e.g. `!isPassword`).

## 2024-06-22 - Password Oracle Attack via Accessibility Search
**Vulnerability:** `NodeScanner.findNodeRecursive` and `findNodeByHeuristics` allowed searching for nodes by their text value, even for password fields. This enabled an "oracle attack" where a malicious actor could verify a password guess by searching for it (e.g., searching for "secret123" and getting a match).
**Learning:** Accessibility APIs like `findAccessibilityNodeInfosByText` may match on sensitive text within password fields. Simply using the API isn't enough; we must validate *why* it matched.
**Prevention:** When searching for nodes, if the result is a password field, verify that the match occurred on a public property (like `contentDescription`) and strictly ignore the sensitive `text` property.

## 2024-07-16 - Sensitive Data Leakage in UI Overlays
**Vulnerability:** Displaying full scraped content (e.g., AI responses) in system-wide overlays like `Toast`.
**Learning:** UI elements like Toasts or Floating Windows are visible to anyone looking at the screen (shoulder surfing) and often persist longer than intended. Displaying sensitive raw data here leaks it to the physical environment.
**Prevention:** Redact sensitive content in UI feedback. Show summary statistics (e.g., "Found 120 chars") instead of the actual content.

## 2024-10-24 - Confused Deputy via Unverified Root Node
**Vulnerability:** Automation logic in `GhostTestExecutor` interacted with `rootInActiveWindow` without verifying its package name.
**Learning:** `rootInActiveWindow` returns the active window's root, which can change at any moment (e.g., system dialogs, overlays, or user switching apps). Relying solely on UI structure (heuristics) allows the service to be tricked into interacting with a malicious app that mimics the target.
**Prevention:** Always verify that `rootInActiveWindow.packageName` matches the expected target package before performing any actions or scraping data.

## 2024-10-26 - Tapjacking Vulnerability in Overlays
**Vulnerability:** `FloatingButtonService` created a system overlay (`TYPE_APPLICATION_OVERLAY`) without `filterTouchesWhenObscured = true`.
**Learning:** System alert windows float above other apps. Without touch filtering, a malicious app can overlay a translucent or invisible view on top of the button to intercept touches or trick the user into clicking the button (Tapjacking).
**Prevention:** Always enable `filterTouchesWhenObscured = true` for any interactive view added via `WindowManager` as an overlay.

## 2024-10-27 - DoS via Unbounded Recursion in Accessibility Traversal
**Vulnerability:** `NodeScanner.scrapeAllText` used unbounded recursion (`collectText`) to traverse the accessibility tree. A malicious app with a deeply nested view hierarchy could trigger a `StackOverflowError`, crashing the accessibility service (DoS).
**Learning:** Recursive tree traversal on external input (arbitrary apps) is dangerous. Accessibility services must be robust against hostile UI structures.
**Prevention:** Use iterative traversal algorithms with explicit stacks (e.g., `ArrayDeque`) instead of recursion for processing accessibility trees.

## 2024-10-27 - Information Leakage in Error Messages
**Vulnerability:** `GhostTestExecutor` displayed raw exception messages (`e.message`) in user-facing Toasts upon failure.
**Learning:** Exception messages can contain sensitive internal details (paths, class names, partial data). Displaying them in the UI exposes internal state to the user and potential attackers.
**Prevention:** Catch exceptions and display generic, safe error messages to the user. Log the full details securely (redacted) for developers.
