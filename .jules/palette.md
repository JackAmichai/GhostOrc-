## 2024-05-23 - Micro-interactions for Async Tasks
**Learning:** Users lack confidence in "silent" async operations initiated from floating overlays. Even a simple emoji change ("👻" -> "⏳") significantly improves perceived responsiveness.
**Action:** Always provide immediate visual feedback (icon change/spinner) and disable the trigger for any async operation > 500ms, ensuring state reset even on failure.

## 2024-05-23 - Floating Window Accessibility
**Learning:** `WindowManager` overlays must dynamically update `contentDescription` when their state changes (e.g., "Trigger Test" -> "Test Running").
**Action:** Update `contentDescription` in tandem with visual state changes for all interactive overlay elements.
