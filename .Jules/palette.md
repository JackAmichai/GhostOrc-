## 2024-05-22 - Missing Service UI
**Learning:** Services intended to have UI (like Floating Buttons) are useless without `WindowManager` implementation.
**Action:** When creating overlay services, always implement `addView` in `onCreate` and `removeView` in `onDestroy` immediately to enable testing.
