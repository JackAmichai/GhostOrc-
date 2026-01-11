## 2024-05-23 - Missing Gradle Files
**Learning:** The environment appears to be an Android project but is missing the standard Gradle build files (`build.gradle`, `settings.gradle`) in the expected locations. This prevents running tests or linting tools using standard commands.
**Action:** When working in this environment, I must rely on code analysis and manual verification logic where possible, or assume that the build system is managed externally/implicitly. I should verify file existence before attempting to run build commands.

## 2024-05-23 - Optimizing Accessibility Service Event Types
**Learning:** The `typeAllMask` configuration in `accessibility_service_config.xml` causes the system to send every possible accessibility event (scrolling, touch, gestures, etc.) via IPC to the application. For an app that relies on polling `rootInActiveWindow` (like Ghost Orchestrator) and ignores `onAccessibilityEvent`, this creates massive unnecessary system overhead and battery drain.
**Action:** Always restrict `android:accessibilityEventTypes` to the absolute minimum set required to maintain the window cache state (`typeWindowStateChanged|typeWindowContentChanged|typeWindowsChanged`) when the app uses a polling/crawler architecture rather than an event-driven one.
