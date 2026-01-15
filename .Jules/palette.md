## 2024-10-24 - Floating Button State Accessibility
**Learning:** Floating UI elements (overlay buttons) lack the context of a surrounding layout, making state changes invisible to screen readers unless explicitly announced.
**Action:** When a floating button changes state (Idle -> Loading -> Success), explicitly update its `contentDescription` so TalkBack users are informed of the background process status.

## 2024-10-24 - Tactile Feedback for Floating Elements
**Learning:** Draggable floating elements feel disconnected without immediate visual feedback on touch, leaving users unsure if they have successfully grabbed the object.
**Action:** Implement a "Squish" animation (scale 0.92) on press to mimic physical button behavior and confirm the drag action immediately.
