## 2024-10-24 - Floating Button State Accessibility
**Learning:** Floating UI elements (overlay buttons) lack the context of a surrounding layout, making state changes invisible to screen readers unless explicitly announced.
**Action:** When a floating button changes state (Idle -> Loading -> Success), explicitly update its `contentDescription` so TalkBack users are informed of the background process status.

## 2024-10-25 - Floating Button Tactile Feedback
**Learning:** Custom 'Squish' scale animations on floating buttons provide essential tactile feedback, but consuming 'onTouch' events (returning true) suppresses the native RippleDrawable 'pressed' state.
**Action:** When implementing custom touch handling for draggable views, manually toggle 'isPressed' in ACTION_DOWN/UP to ensure both the custom animation and the native ripple effect occur.
