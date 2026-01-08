# Sentinel's Journal

## 2024-05-23 - Android Manifest Backup Vulnerability
**Vulnerability:** `android:allowBackup="true"` in AndroidManifest.xml.
**Learning:** This default (or explicit) setting allows application data (databases, shared prefs) to be extracted via `adb backup`, potentially exposing sensitive data.
**Prevention:** Explicitly set `android:allowBackup="false"` in manifest for apps handling sensitive data.

## 2024-05-24 - Sensitive Data Leak in Logs
**Vulnerability:** The application was logging the full content of AI responses to system logs via `Timber.i`. This could expose PII or sensitive conversations to other apps with log access or via ADB.
**Learning:** Even in "test" or "orchestrator" apps, data scraped from the screen must be treated as sensitive.
**Prevention:** Avoid logging raw user content or scraped text. Log metadata (length, hash, presence) instead for debugging.
