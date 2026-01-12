# Palette's Journal

## 2024-05-21 - Visual Feedback in Programmatic UI
**Learning:** In purely programmatic UIs (like Accessibility Services), missing visual feedback for async actions creates user uncertainty ("Did I click it?").
**Action:** Always implement immediate visual state changes (loading spinners, disabled states) for any action that triggers a background process, even if the process runs in another app.

## 2024-05-22 - Tactile Feedback in Overlays
**Learning:** Floating overlay views (drawn via WindowManager) lack the inherent system touch feedback (like ripples or state lists) that Activity-bound views often get for free or via theme attributes. Users dragging an overlay expect it to feel "held".
**Action:** Implement manual "squeeze" (scale) animations in `onTouch` listeners for floating views. Ensure `ACTION_CANCEL` is handled to prevent the view from getting stuck in a "squeezed" state if the system consumes the event.
