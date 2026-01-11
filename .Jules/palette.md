## 2024-05-22 - Missing Service UI
**Learning:** Services intended to have UI (like Floating Buttons) are useless without `WindowManager` implementation.
**Action:** When creating overlay services, always implement `addView` in `onCreate` and `removeView` in `onDestroy` immediately to enable testing.

## 2024-05-24 - Floating Button Snap
**Learning:** Users expect floating buttons to snap to the edge of the screen to avoid obscuring content. Free-floating buttons can be annoying if they stay in the middle of text.
**Action:** Always implement snap-to-edge logic for overlay buttons (calculate nearest edge on ACTION_UP).
