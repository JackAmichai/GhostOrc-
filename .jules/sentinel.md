# Sentinel's Journal

## 2024-05-23 - Android Manifest Backup Vulnerability
**Vulnerability:** `android:allowBackup="true"` in AndroidManifest.xml.
**Learning:** This default (or explicit) setting allows application data (databases, shared prefs) to be extracted via `adb backup`, potentially exposing sensitive data.
**Prevention:** Explicitly set `android:allowBackup="false"` in manifest for apps handling sensitive data.

## 2024-06-18 - Sensitive Data Leakage in Logs
**Vulnerability:** Logging scraped text content (potentially containing PII or sensitive conversation history) directly to `Logcat` using `Timber`.
**Learning:** System logs are accessible to other applications or via ADB on some devices. Logging full text content of user interactions exposes this data unnecessarily.
**Prevention:** Always redact sensitive data in logs. Log metadata (e.g., length, hash, or success/failure status) instead of the raw content. Sanitize debug utilities (like tree printers) to avoid dumping text content.

## 2024-07-25 - Overlay Tapjacking Protection
**Vulnerability:** Floating overlay views (`TYPE_APPLICATION_OVERLAY`) can be susceptible to tapjacking if other malicious windows obscure them while remaining pass-through for touches.
**Learning:** Even top-most overlays should protect themselves against being clicked when obscured by untrusted content.
**Prevention:** Use `view.filterTouchesWhenObscured = true` on interactive elements within overlays to discard touches when the view's window is obscured by another visible window.
