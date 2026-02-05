## 2024-10-24 - Floating Button State Accessibility
**Learning:** Floating UI elements (overlay buttons) lack the context of a surrounding layout, making state changes invisible to screen readers unless explicitly announced.
**Action:** When a floating button changes state (Idle -> Loading -> Success), explicitly update its `contentDescription` so TalkBack users are informed of the background process status.

## 2025-01-17 - Micro-interactions for Floating Buttons
**Learning:** Adding a simple scale animation ("Squish") on touch events significantly improves the perceived responsiveness of floating action buttons, especially when they support drag interactions. It makes the digital object feel more physical and tactile.
**Action:** Always consider adding press/release scale animations to custom floating UI elements that support dragging, but ensure they don't conflict with elevation changes or other state list animators.

## 2026-01-18 - Haptics and Announcements for State Changes
**Learning:** For non-focusable floating UI elements (like overlay buttons), updating `contentDescription` is insufficient for accessibility because screen readers do not automatically announce changes in views that don't have focus.
**Action:** Explicitly use `announceForAccessibility(text)` when the state of a floating control changes (e.g., Loading, Success) to ensure users are informed. Combine this with `performHapticFeedback` to provide tactile confirmation for touch interactions.

## 2026-02-15 - Magnetic Edge Snapping
**Learning:** Floating buttons that remain in the center of the screen often obscure content and frustrate users. Adding "Magnetic Snapping" to the nearest edge clears the viewport and organizes the UI without user effort.
**Action:** Implement a drag-release physics animation that snaps floating overlays to the left or right screen edge. Ensure this only triggers on drag events (not clicks) and use a decelerate interpolator for a natural feel.

## 2026-02-18 - Visualizing Error States in Floating UI
**Learning:** Users often misinterpret the completion of an action as a success if the feedback is generic. For floating buttons that trigger background processes, explicitly differentiating between "Success" (Green/Check) and "Failure" (Red/X) is critical for trust.
**Action:** Use `backgroundTintList` (with `minSdk` checks) to color-code the state of floating action buttons, ensuring the color change is accompanied by an icon change and accessibility announcement for redundant coding.

## 2026-10-24 - Emoji Status Indicators
**Learning:** In the absence of drawable resources or complex state lists, appending emojis (like ✅) to standard button text provides an immediate, universally understood visual indicator of success/completion without custom views.
**Action:** When working in resource-constrained environments or preventing asset bloat, use Unicode emojis in text strings for status indicators, ensuring to pair them with descriptive `contentDescription` for accessibility.

## 2026-10-25 - Entry Animations for Overlays
**Learning:** Overlay elements that appear instantly can feel jarring and intrusive, breaking the user's flow.
**Action:** Use an `OvershootInterpolator` with a scale/alpha animation (pop-in) when adding overlays to `WindowManager` to make them feel like they are emerging naturally from the interface.

## 2026-10-26 - Pulsing Feedback for Long Operations
**Learning:** For floating indicators that represent ongoing background processes (like "Thinking" or "Loading"), a static icon change is often missed. A continuous "Pulse" animation (scaling 1.0 -> 1.1) provides reassuring, heartbeat-like feedback that the system is alive.
**Action:** Use `ObjectAnimator` with `REVERSE` repeat mode for these loops, as `ViewPropertyAnimator` is better suited for one-shot transitions and doesn't handle infinite repetition as cleanly.
