# Sentinel's Journal

## 2024-05-23 - Android Manifest Backup Vulnerability
**Vulnerability:** `android:allowBackup="true"` in AndroidManifest.xml.
**Learning:** This default (or explicit) setting allows application data (databases, shared prefs) to be extracted via `adb backup`, potentially exposing sensitive data.
**Prevention:** Explicitly set `android:allowBackup="false"` in manifest for apps handling sensitive data.

## 2024-06-18 - Sensitive Data Leakage in Logs
**Vulnerability:** Logging scraped text content (potentially containing PII or sensitive conversation history) directly to `Logcat` using `Timber`.
**Learning:** System logs are accessible to other applications or via ADB on some devices. Logging full text content of user interactions exposes this data unnecessarily.
**Prevention:** Always redact sensitive data in logs. Log metadata (e.g., length, hash, or success/failure status) instead of the raw content. Sanitize debug utilities (like tree printers) to avoid dumping text content.

## 2024-10-24 - Accessibility Scraping of Sensitive Fields
**Vulnerability:** Indiscriminate scraping of `AccessibilityNodeInfo` text content using `scrapeAllText` includes password fields (`isPassword=true`), potentially exposing credentials in memory or logs.
**Learning:** Accessibility services have privileged access to screen content. Utilities that traverse the UI tree must explicitly filter out sensitive fields to prevent accidental data collection.
**Prevention:** Implement `node.isPassword` checks in all tree traversal utilities. Adopt a "secure by default" approach where sensitive nodes are skipped unless explicitly requested.
