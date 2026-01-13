# Sentinel's Journal

## 2024-05-23 - Android Manifest Backup Vulnerability
**Vulnerability:** `android:allowBackup="true"` in AndroidManifest.xml.
**Learning:** This default (or explicit) setting allows application data (databases, shared prefs) to be extracted via `adb backup`, potentially exposing sensitive data.
**Prevention:** Explicitly set `android:allowBackup="false"` in manifest for apps handling sensitive data.

## 2024-06-18 - Sensitive Data Leakage in Logs
**Vulnerability:** Logging scraped text content (potentially containing PII or sensitive conversation history) directly to `Logcat` using `Timber`.
**Learning:** System logs are accessible to other applications or via ADB on some devices. Logging full text content of user interactions exposes this data unnecessarily.
**Prevention:** Always redact sensitive data in logs. Log metadata (e.g., length, hash, or success/failure status) instead of the raw content. Sanitize debug utilities (like tree printers) to avoid dumping text content.

## 2024-10-24 - Tapjacking Vulnerability in Overlay
**Vulnerability:** The floating overlay button in `FloatingButtonService` lacked `filterTouchesWhenObscured = true`.
**Learning:** Even if documentation or memory suggests a security feature is implemented, always verify the code. Missing this flag allows malicious apps to draw overlays on top of our button and trick users into clicking it (Tapjacking).
**Prevention:** Always enable `filterTouchesWhenObscured` for any `TYPE_APPLICATION_OVERLAY` or `TYPE_PHONE` windows that accept user input.
