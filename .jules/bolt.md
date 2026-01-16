## 2024-05-23 - Missing Gradle Files
**Learning:** The environment appears to be an Android project but is missing the standard Gradle build files (`build.gradle`, `settings.gradle`) in the expected locations. This prevents running tests or linting tools using standard commands.
**Action:** When working in this environment, I must rely on code analysis and manual verification logic where possible, or assume that the build system is managed externally/implicitly. I should verify file existence before attempting to run build commands.

## 2024-05-24 - Accessibility Scraper Allocation
**Learning:** `GhostTestExecutor` was scraping the entire accessibility tree into a `List<String>` just to find the *last* matching text node. This allocated significant temporary objects (Strings and List nodes) which increases GC pressure during the critical "scraping" phase.
**Action:** Implemented `NodeScanner.findLastText` which traverses the tree and updates a reference, avoiding list allocation and only converting `CharSequence` to `String` for matching candidates. Used `CharSequence` in predicates to avoid `toString()` for non-matching nodes.
