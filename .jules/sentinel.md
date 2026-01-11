# Sentinel's Journal

## 2024-05-23 - Android Manifest Backup Vulnerability
**Vulnerability:** `android:allowBackup="true"` in AndroidManifest.xml.
**Learning:** This default (or explicit) setting allows application data (databases, shared prefs) to be extracted via `adb backup`, potentially exposing sensitive data.
**Prevention:** Explicitly set `android:allowBackup="false"` in manifest for apps handling sensitive data.

## 2024-06-18 - Sensitive Data Leakage in Logs
**Vulnerability:** Logging scraped text content (potentially containing PII or sensitive conversation history) directly to `Logcat` using `Timber`.
**Learning:** System logs are accessible to other applications or via ADB on some devices. Logging full text content of user interactions exposes this data unnecessarily.
**Prevention:** Always redact sensitive data in logs. Log metadata (e.g., length, hash, or success/failure status) instead of the raw content. Sanitize debug utilities (like tree printers) to avoid dumping text content.

## 2026-01-11 - Tapjacking Vulnerability in Overlays
**Vulnerability:** The `FloatingButtonService` created a system overlay window without enabling `filterTouchesWhenObscured`.
**Learning:** System alert windows (overlays) are vulnerable to "tapjacking" where a malicious app overlays the target view with a pass-through view, tricking the user into clicking the target.
**Prevention:** Always set `filterTouchesWhenObscured = true` on views used in system overlays (and critical activities) to discard touches when another window is obscuring the view.
