## 2024-10-24 - Floating Button State Accessibility
**Learning:** Floating UI elements (overlay buttons) lack the context of a surrounding layout, making state changes invisible to screen readers unless explicitly announced.
**Action:** When a floating button changes state (Idle -> Loading -> Success), explicitly update its `contentDescription` so TalkBack users are informed of the background process status.

## 2024-10-24 - Touch Feedback for Custom Overlays
**Learning:** Custom overlay views intercepting touch events (`onTouch` returns true) often break standard visual feedback (like Ripples) because they bypass the default `onTouchEvent`.
**Action:** Manually manage the `isPressed` state and add custom animations (like scaling) within the `onTouch` listener to restore tactile feedback for users.
