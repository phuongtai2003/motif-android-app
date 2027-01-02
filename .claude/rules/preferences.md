# Preferences

What the developer wants. These win over `conventions.md`.

**Code**
- Simplicity before clever code. No deep abstraction and no extra classes. A newer person must be able to join.
- No comments and no KDoc. Clear names say what the code does.
- One code for two apps. Platform code only where the platform needs it.
- Every ViewModel uses MVI: State, Intent and Effect. Every screen has at least one preview of its happy case. Always `_state.update { }`, never `_state.value = `.
- Libraries: start from `docs/motif.md`. Add another only when it is needed.

**Architecture**
- Clean architecture with presentation, domain and data, close to Now in Android but with real domain modules.
- A presentation module is split into `api` (the `NavKey` and interfaces for composables) and `impl` (the UI). ABI validation checks `api`.
- Domain modules can depend on each other, never in a circle. Data modules can't.
- When domain A needs something from domain B:
  1. Only B's types: move them to `:core:model`.
  2. B's data or rules: A depends on B, never back.
  3. Both need each other: a new domain module on top uses both.
- A use case is a class in domain.
- Konsist checks the architecture. Build files use `implementation`, not `api`.

**App**
- Room, encrypted: Keystore on Android, Keychain on iOS.
- Calm, with a small cartoon touch, on Material 3, light and dark. The look is in `docs/features/redesign/`. One theme list for each mode. iOS looks the same.
- Feed has a type bar and loads the next page by itself. "Load more" is a button only after "Cancel" or a problem.
- `DesignTokens` may change when a template needs it.
- A feature or part that needs a design is proposed with pictures first, and built only after the developer agrees.

**Docs**
- Short and clean. Say each thing once, and only what the code can't say.
- A feature has one folder in `docs/features/` with short requirements and a plan, about 2,500 words at most for each file.
- Test, review and security reports go into the pull request, not into a file.
- A finished feature or pull request changes only the docs in its own feature folder, such as the ticks and the status of its plan.
- Change any other doc or rule file only when it would be wrong otherwise: a new or removed module, a changed command, rule or decision, a finished milestone. Then change only that line. No test numbers, measurements or summaries.

**Tests**
- Unit tests, and screenshot tests with Roborazzi, on Android and iOS. No end-to-end tests, they take too long.
- Kover: at least 80% of the lines in each domain and data module.
- Test only the plan's test cases and the acceptance criteria. Name other risks, don't test them. A review may write a small test for a risk, and keeps it only when it found a problem.
- One proof for each criterion, and each check runs once. A failed run gets one retry, then stop and report.
- Look at each new or changed picture once.
- Measure performance once, only when the change draws during a drag or scroll.
- While building, check only the changed modules. At the end of a part, the `testing` phase runs every unit, screenshot and architecture test once from scratch, on both platforms.
- At most 15 minutes on a device for each pull request.
