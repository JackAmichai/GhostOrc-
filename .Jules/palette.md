## 2024-10-24 - Floating Button State Accessibility
**Learning:** Floating UI elements (overlay buttons) lack the context of a surrounding layout, making state changes invisible to screen readers unless explicitly announced.
**Action:** When a floating button changes state (Idle -> Loading -> Success), explicitly update its `contentDescription` so TalkBack users are informed of the background process status.

## 2024-10-26 - Manual Touch Feedback for Overlays
**Learning:** Returning `true` in `onTouch` (consuming the event) prevents the standard `View` system from processing `ACTION_DOWN`, meaning `isPressed` state and Ripple effects never trigger automatically.
**Action:** When implementing drag-and-drop overlays, manually toggle `v.isPressed` and add a small scale animation in `ACTION_DOWN`/`ACTION_UP` to restore tactile feedback.
