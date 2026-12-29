# Preferences

What the developer wants. These win when they disagree with `conventions.md`.

- Simplicity comes before clever code. No deeply nested abstraction and no extra classes that add little value. A newer person must be able to join the project.
- Don't add comments to code, KDoc included. Clear names say what the code does.
- Clean architecture with three layers: presentation, domain and data. It is close to Now in Android, but with real domain modules.
- One code for two apps: screens, ViewModels, domain and data are shared. Code for one platform only where the platform needs it.
- A ViewModel uses MVVM or MVI, depending on its scale. Always change state with `_state.update { }`, never with `_state.value = `.
- Each presentation module is split into `api` and `impl`. `api` exposes the `NavKey` and any interface for composables. `impl` holds the UI.
- Domain modules can depend on each other, but never in a circle. Data modules can't depend on each other.
- When domain A needs something from domain B:
  1. Only B's types: move them down to the kernel model (`:core:model`). Only small, shared types belong there.
  2. B's data or rules: A's domain depends on B's domain. B never depends back on A.
  3. Both need each other: add a new domain module on top that uses both. A and B never depend on each other.
- A use case is a class in domain, not an interface with an implementation in data.
- Konsist tests check the architecture of the whole app.
- Feature `api` modules are checked with binary compatibility validation, so a changed contract is noticed before it breaks another module.
- In `build.gradle.kts` use `implementation`, not `api`, for faster compiles and builds.
- Libraries: start from the ones named in `docs/motif.md`. Add another only when it is needed.
- Local database: Room, encrypted. On Android its key is protected by the Android Keystore, on iOS its passphrase is in the Keychain of this device only.
- App UI: Material 3 Expressive, colorful and energetic, a little cartoon-like, following the Material 3 guidance for Compose so it feels native to Android, with dark and light mode. The iOS app has the same look. The user picks a color theme from one list for dark mode and a separate list for light mode.
- Feed: a bar of component types to choose from, and a Load more button instead of automatic loading, to save computing power.
- `DesignTokens` may change when a template needs it.
- Tests: unit tests, Maestro for end-to-end tests and Roborazzi for screenshot tests, on Android and iOS.
- Testing budget. Test what is necessary, show that it works within the performance limit, keep the proof, and stop:
  - Cases: only the plan's test table and the acceptance criteria. Report other risks under "Not verified"; do not test them. Exception: the `review` phase may write a small test for each risk it suspects, and keeps only the tests that found a problem.
  - Proof: one artifact per criterion. Logic: unit test. Look: Roborazzi picture. Device behavior: one run on an emulator or a simulator.
  - Screenshots: the pictures match their baselines, and each new or changed picture is looked at once.
  - Runs: each check once. A failed run: one retry, then stop and report.
  - Fail-first: only for a bug fix.
  - Performance: one measurement, only when the change draws during a drag or scroll.
  - Flows: while building, a changed flow runs once, on Android only. A flow that is for iOS only runs once on iOS. At the end of a part, all flows run once on both platforms.
  - End of a part: run all tests of the project once from scratch, not only the new ones: every unit, screenshot and architecture test, and every flow, on both platforms. The `testing` phase does this run. The builder of the last pull request does not, and checks only the modules it changed.
  - Device time: at most 15 minutes per pull request.
