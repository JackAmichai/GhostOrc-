# Sentinel's Journal

## 2024-05-23 - Android Manifest Backup Vulnerability
**Vulnerability:** `android:allowBackup="true"` in AndroidManifest.xml.
**Learning:** This default (or explicit) setting allows application data (databases, shared prefs) to be extracted via `adb backup`, potentially exposing sensitive data.
**Prevention:** Explicitly set `android:allowBackup="false"` in manifest for apps handling sensitive data.

## 2024-05-24 - Sensitive Data Leaks in Logs
**Vulnerability:** Scraped text from AI applications was being logged directly to Logcat via `Timber.i` and `printTree`.
**Learning:** Debug logs often bypass security redaction policies if not carefully reviewed. AccessibilityNodeInfo `toString()` implicitly leaks UI text.
**Prevention:** Always sanitize or redact data in logs (e.g., use length/hash instead of content). Remove "print whole tree" debug methods from production paths.
