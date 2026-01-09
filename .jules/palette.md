# Palette's Journal

## 2024-05-21 - Visual Feedback in Programmatic UI
**Learning:** In purely programmatic UIs (like Accessibility Services), missing visual feedback for async actions creates user uncertainty ("Did I click it?").
**Action:** Always implement immediate visual state changes (loading spinners, disabled states) for any action that triggers a background process, even if the process runs in another app.
