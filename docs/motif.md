# Motif

A personal app for Android and iOS that generates interactive UI components, and from Milestone 9 whole screens, for design inspiration, and shows the prompt that would get each one from an AI tool. It runs offline using a local model.

This file is the full brief for an AI coding session. Build one milestone at a time, in order (section 11).

This copy lives in the repository and tracks progress. The architecture rules are in `.claude/rules/conventions.md` and `.claude/rules/preferences.md`. The module map is in `docs/project-overview.md`.

## Progress

Tick a line when its milestone has been checked (section 11).

- [ ] Init: project skeleton (built 21 December 2026. `./gradlew check` passes. Not yet started on a phone)
- [x] Milestone 0: Gemma speed and memory test (built and measured 22 December 2026 on a vivo V2352A, GPU. Gate passed in 5 of 5 runs: 10 of 10 valid, no retry, slowest recipe 12.9 s. Accepted by the developer on 22 December 2026. Open points are in "Still open" and in `docs/features/milestone-0-gemma-test/test-report.md`)
- [x] Milestone 1: tokens, templates, renderer, Detail (built 22 and 23 December 2026: 3 templates, 10 sample designs, the prompt compiler, Detail with its controls, and the app font. On the vivo V2352A, blur was seen, and a slider drag draws 98% to 100% of its frames within 32 ms on a build without R8, apart from one first drag after an install with 74%. The developer left the final test of the milestone out and ticked this line on 23 December 2026, so there is no final test report. Known gaps are in `docs/project-overview.md`)
- [x] Milestone 2: the app's look in Material 3 Expressive, color themes and the Appearance picker (F15) (built 23 and 24 December 2026 in 6 parts: the expressive theme with four own themes and "Dynamic", Feed, Detail and the test screen in Material components, the color picker, the slider ends and the Appearance screen. The final test on 24 December 2026 passed all 48 criteria: 497 tests, 121 screenshots and five flows on the emulator. On the vivo V2352A, a drag of "Blur", a drag of "Corner radius" and a scroll of Feed draw 98.6% to 100% of their frames within 32 ms on the release build with R8. The reports are `test-report.md` and `security-report-part-6.md` in `docs/features/milestone-2-app-look/`. Known gaps are in `docs/project-overview.md`)
- [x] Milestone 3: the models on the phone: a list of models to pick from, download inside the app, file check, engine lifetime and the AI models screen (built 24 to 26 December 2026 in 7 parts: the list of five models with the mark "Recommended" by the memory of the phone, the download with resume and a file check, "Choose a model" and "AI models", and the engine that closes after 60 seconds. The final test on 26 December 2026 passed all 73 criteria, six of them by a decision of the developer: 877 tests, 161 screenshots and nine flows on the emulators. Five more criteria were planned after it, for the place of the model files, and built the same day as part 8: the model files are in the app's private folder. Its test passed the five and the changed AC-48. One of them, AC-75, passes as the developer changed it the same day: the folder is closed while the signing key is private, and the release build of today has the fake key (see "Still open"). The test had 877 tests, 161 screenshots, nine flows and one run on the vivo (`test-report-part-8.md`, `security-report-part-8.md`). On the vivo V2352A, Gemma 4 E2B was downloaded in about 3 and a half minutes. With no network it made 10 of 10 valid recipes on the GPU, the slowest in 4.1 seconds, and in a test copy of the release build with R8 the slowest took 5.0 seconds. The reports are `test-report.md` and `security-report.md` in `docs/features/milestone-3-models-on-phone/`. Known gaps are in `docs/project-overview.md`)
- [x] Milestone 4: Room, grid, adaptive navigation, Library, lock and shuffle (built 26 and 27 December 2026 in six parts, see `docs/features/milestone-4-library/parts.md`. Part 1 was built on 26 December 2026: the designs are read from the encrypted database. Its test report and its security report say ready. Part 2 was built on the same day: the 4:5 cell, Save in Feed and in Detail, and Library with "Saved" and a tag filter, behind a bar or a rail. Its test report and its security report say ready. Part 3 was built on the same day: Feed or "Saved" beside Detail from 840 dp wide, the first design selected by itself, and Detail around the fold of a foldable that is half open. Its test report and its security report say ready. Part 4 was built on the same day: collections in Library, their sheet "Add to collection", which opens from a long press on a design and from Detail, and a question before a design leaves its collections. Its test report and its security report say ready. Part 5 was built on 27 December 2026: `presets.json` with the 7 styles and 7 tones of 6.8, a lock on each row, each panel and the template in Detail, and the Shuffle button. It also has the title of a cell that gets smaller before a word breaks, and a grid that keeps its place after a turn. Its test report and its security report say ready. Part 6 was built on the same day: the rule that a collection name refuses invisible characters, `shuffle.yaml` and `appearance.yaml` that check and set more, and the docs. The final test of the milestone ran on 27 December 2026: every check from scratch and the thirteen flows on the emulators. Its two fix rounds added three architecture rules, let the name rule accept the emoji 🙂‍↔️ and gave AC-51 exact words. Then every check ran from scratch again, with 1427 tests, 253 of them screenshots, and the thirteen flows ran again. The test report of the whole milestone, in its third round, and the security report say ready. On the vivo V2352A, with the release build with R8, a drag of "Blur" drew 99.2% and a scroll of Feed 100% of their frames within 32 ms. The median of six cold starts was 232 ms before the database and 258 ms with it. The phone has no StrongBox, so its database key is in the trusted environment. Known gaps are in `docs/project-overview.md`)
- [x] Milestone 5: the app on iOS with Compose Multiplatform (added on 27 December 2026 and built from 27 to 29 December 2026 in eight parts, see `docs/features/milestone-5-ios-app/parts.md`. The iOS app has every screen of the Android app and ran on the simulator only. The final test ran every check again from scratch on 29 December 2026. The test report and the security report of the milestone, both of part 8, say ready. 36 of the 37 criteria pass. AC-5 does not: the cold start on the vivo has a median of 420 ms and the limit is 300 ms. The developer accepts it, because the build of Milestone 4 had 418.5 and 410 ms in the same session)
- [ ] Milestone 6: tastes and feel sliders on top of the presets, onboarding, combo picker, Feed filled by shuffle
- [ ] Milestone 7: Gemma generator in the app's flow, Create with requests in the user's own words (F4)
- [ ] Milestone 8: Load more with Gemma, daily worker, notification
- [ ] Milestone 9: more templates, whole screens built from sections (F17) and more palettes
- [ ] Milestone 10: Phase 2 (F7, F8, F9, F10, F16)
- [ ] Milestone 11: Phase 3 (F11, F12, F13, F14)
- [ ] Milestone 12: Phase 4: backup of the saved designs and collections to Supabase, with Google sign-in (F18) (added on 27 December 2026 and only researched so far, see section 11)
- [ ] Milestone 13: Phase 5: follow-up prompt, suggested collections, style kit and search by mood (F19, F20, F21, F22) (added on 27 December 2026, nothing of it is tried yet)

## 1. Decisions

| Topic | Decision |
|---|---|
| Platform | Android and iOS, from one shared code in Kotlin with Compose Multiplatform. The iOS app came with Milestone 5 and shows every screen of the Android app. It ran on the simulator only, no real iPhone was tried |
| Audience | Personal use, not published to a store |
| Backend | No server of Motif's own. From Milestone 12, a backup at Supabase that the user can turn on with a Google sign-in (F18). No sync between phones, no analytics and no community feed |
| AI | A model on the phone, through LiteRT-LM. The user picks it from a list of five: two Gemma 4 models and three smaller Qwen models. The mark "Recommended" follows the memory of the phone (7.3). Where this file says Gemma, it means the picked model |
| Rendering | Handwritten Jetpack Compose templates. No WebView, HTML or CSS |
| What the AI does | Picks a template and fills in values. It never writes code |
| Main list | Paging 3 with Room, 20 designs per page, grid with at least 2 columns, a component type bar on top, and a Load more button. Scrolling never starts generation (4.2) |
| Screen sizes | Phones, foldables, tablets and resizable windows. Generated designs adapt too (4.3) |
| Storage | Room, DataStore and local files on this phone. The Room database is encrypted with SQLCipher, and the Android Keystore protects its key. Android backup is off (section 9). From Milestone 12, a signed-in user also has a copy of the saved designs and collections at Supabase (F18) |
| Auto generation | WorkManager, while the phone is charging and idle |
| Architecture | Gradle modules in three layers: presentation, domain and data (section 5) |
| Dependency injection | Koin, written by hand without annotations. Each module lists its parts in its own Koin module |
| Navigation | Navigation 3. Each feature's `api` module holds its `NavKey` |
| App look | Material 3 Expressive: colorful, energetic and a little cartoon-like, with light and dark mode and color themes the user can pick (F15) |
| Tests | Unit tests, Roborazzi screenshots, Maestro end-to-end flows, Konsist architecture rules, and an ABI check on feature `api` modules (section 12) |
| Package name | `dev.taiphuong.motif` |

**Still open**
- The test phone is a vivo V2352A (Snapdragon 8s Gen 3, Android 16, 12 GB). It writes about 22 tokens a second on GPU, needs about 4.6 seconds to load the model, and the app uses about 0.9 GB of memory while it runs. The developer first named a Google Pixel, which has not been measured.
- Speed on that phone, measured again on 22 December 2026 with 10 recipes per run: about 10 seconds for one recipe with the first prompt (214 tokens) and 3.9 seconds with the short prompt (75 tokens, 7.5). The short prompt is the default, so a retry now fits in the 15-second limit.
- Five short recipes in one reply took 3.6 seconds each, only 8% less, and the first one is there after 18 seconds instead of 4. LiteRT-LM 0.21.0 can't write several replies at the same time ("Only support batch size 1 for now."). `GenerateRecipeBatch` exists for the benchmark. Consider it for the daily worker in Milestone 8.
- The model download runs in WorkManager. In part 4 of Milestone 3, two of three downloads of 2.5 to 3.5 GB on the vivo had the screen off. Android stopped each of them once, and both went on and finished (`test-report-part-4.md`). One waited about 52 seconds, and the cause is not known. In the final test Android did not stop the one with the screen off, but the phone was on USB power. A Wi-Fi cut in deep idle was not tested.
- No real phone with 4 GB of memory was tried. The three Qwen models ran on emulators with 4 and 6 GB and on the vivo, and the emulators use the computer's CPU. So their speed on an old phone is not known, and Android can still end the app there.
- In most of their runs the Qwen models needed more repairs than Gemma 4 E2B, and Qwen3 0.6B writes odd words. The developer keeps all three. Before Milestone 7, look at their recipes with more than one template.
- A reply has no time limit. If the engine hangs, every later request, a change of the model and a delete wait for it. The developer left this open on 26 December 2026 (`security-report-part-5.md`, note 3). Milestone 7 sends the first requests of users, so decide it there.
- When the user leaves the app while a model loads, Android can freeze the app. The model then stays half loaded until the app is opened again. The developer keeps this as a known gap (`test-report.md` of Milestone 3).
- The model files are in the app's private folder since part 8 of Milestone 3 (26 December 2026). In the release build `adb` can't list, read or write it, and a file in the old place is ignored. What is left (`security-report-part-8.md` of Milestone 3):
  - The folder is closed only while the signing key is private. The release build of today is signed with the fake key of the repository. With that key the security test installed a debuggable build over the release build and wrote a file into the folder, and the release build showed it as "Ready". Sign the first real release with a key that is not in the repository.
  - In the debug build a file that is copied with `adb shell run-as` is taken by its name and its exact size. This is decided: a debuggable build gives its data to whoever has `adb`.
  - A right SHA-256 says that a file is the one of the list, not that it is harmless, and the native code of LiteRT-LM reads the file with the rights of the app. A file of zeros ended with an error on the screen and no crash. A file that is made to do harm was not tried.
  - The rule that keeps the external files folder for the benchmark results does not see a path that is written as text, `Environment.getStorageDirectory()`, `primaryStorageVolume.directory` or reflection.
- What the native code of LiteRT-LM writes to the log was read on the GPU of the vivo, with the 10 fixed requests: no request and no reply was in it. The log with text that a user typed, and the log of a failed reply, have not been read. Check both in Milestone 7, before Create sends typed text.
- Paging writes whole rows of Feed to the Android log when somebody with `adb` turns its log on (`log.tag.Paging`). That is harmless while every text of a design comes from the app. Before Milestone 7 stores `userPrompt`, that column has to stay out of `FeedRow`, or the row needs a `toString` without content (`security-report-part-2.md` of Milestone 6).
- A download can still be drawn out by a hostile server, with traffic that the app does not count or with a very slow file. Stop ends it. The developer keeps this as built (`security-report-part-4.md`, notes 6a to 6c).
- The SHA-256 says that a file is the one of the list. It does not say that the file is safe for the engine.
- The short prompt works with one template. Before Milestone 7 sends up to 3 templates (7.4), the reply needs a `template` key again.
- A screen (F17) has more text than a component, so Gemma needs longer for its recipe. The time has not been measured. The limit of 6 slots (6.9), and how long their texts may be, stay a guess until Milestone 9 measures a screen on the test phone against the 15-second limit.
- A screen built from sections (F17) can look more generic than one written by hand as a whole. Three things limit this: each kind fixes its own order, sections have variants, and the sections carry the expressive shapes and motion (6.9). Look at the first kinds on the phone before writing more.
- How a section gets its expressive parts, such as shapes that morph, wavy progress and connected buttons. One way is to draw them with stable APIs: Foundation, Animation and `androidx.graphics.shapes`, which the rules in 6.5 would then have to allow. The other way is to wrap the experimental Material 3 parts in `:core:designsystem`, as `glassBlur` is wrapped, and let the export add the helper. The plan of Milestone 9 decides.
- "Expressive" is not a design style in onboarding (4.1). The developer said "Not now" on 24 December 2026. As a preset it would be nearly the same as "playful".
- How well Gemma sorts a typed request into the app's lists (7.7) has not been measured. The numbers in the "done when" of F4 are a guess until Milestone 7 runs the 20 test requests on the test phone.
- Picture input (F13) has not been tried in Motif. AI Edge Gallery marks the two Gemma 4 models of the list (section 11) as able to read pictures. The three Qwen models were not checked for this. Milestone 11 first measures the time and the memory on the test phone, before anything else of F13 is built.
- Search by mood (F22) has not been tried in Motif. Google's post of 6 October 2026 names about 191 MB of memory for the text part of EmbeddingGemma 2 on a Pixel 11 Pro. It doesn't name the size of the download, and the license was not checked. Open are also:
  - Which library runs the model on Android and on iOS. It would be a new library, so ask before adding it.
  - Whether it may be loaded beside the picked model. `ModelSession` allows one engine at a time (7.2).
- With the short prompt, Gemma chooses names, texts, colors and tags. The other tokens stay at the template's defaults until the presets (6.8) set them. The presets exist since Milestone 4, but only Shuffle uses them so far.
- "Multi-token prediction" gave no speed-up in Milestone 0 and made loading 2 seconds slower.
- The debug APK grew from about 35 MB to about 104 MB with LiteRT-LM. The release APK with R8 was about 68 MB then. With the encrypted database and the libraries of Milestone 4, the debug APK is about 122 MB and the release APK about 77 MB (27 December 2026). After Milestone 5 they are about 125 MB and 77 MB (29 December 2026). `app/src/main/keepRules/rules.keep` has three rules: two of them are in 7.2, and the third keeps the constructor of the Room database class. With the one for LiteRT-LM, on 23 December 2026, the benchmark gave 10 of 10 valid replies on the emulator (CPU) in a release build that showed the test screen. On 26 December 2026 a test copy of the release build, with one changed line that shows the test screen, gave 10 of 10 on the GPU of the vivo. The release build itself has no way to the test screen, so it never ran the engine.
- `minSdk` is 31, because background blur needs Android 12. Check that the LiteRT-LM version you use also supports it.
- Background blur uses Haze 2.3.0 (section 8), decided by the developer on 22 December 2026. The project stays on stable Compose (BOM 2026.12.00, UI 1.13.1), and `Modifier.backdropBlur` from the Compose UI 1.14 alpha is not used. Blur with rounded corners was seen on the vivo V2352A.
- Only the Room database is encrypted (section 9). Thumbnail files and DataStore, which holds the feel sliders and settings, are not. Ask before encrypting them too.
- Maestro 2.14.0 is installed on the development machine. There are fourteen flows (section 12), and all of them run on Android and on iOS. `quick-mix.yaml` came with part 2 of Milestone 6. In the final test of Milestone 5 (29 December 2026) the thirteen of that time passed on both platforms. On Android, eleven ran with the release build with R8, and `engine-reuse.yaml` and `model-benchmark.yaml` with the debug build. On iOS, `panes.yaml` ran on an iPad simulator, and `turn-ios.yaml`, which is for iOS only, passed too. In the final test of Milestone 4, all thirteen passed on the emulators: two with the debug build on `emulator-5554` and eleven with the release build on `emulator-5556`. `panes.yaml` passed at its second run, because the wide window was not set before the first. No flow has passed on the vivo yet.
- On iOS the engine ends the whole app when its cache has no room. The library calls `abort`, so no code of the app can catch it. It was seen on 29 December 2026 in the simulator, with Qwen3 0.6B on the processor. With room again the next run repaired the half written cache and worked. The check before a download keeps room for the cache, but the phone can fill up later. Only the test screen loads the engine today, so no user can reach this. The first step of Milestone 7 decides about a check before the engine loads. Android uses the same library and was not tried.
- No real iPhone was tried. The speed, the memory and the GPU of the engine, the frame times and the locked Keychain are not known there. The list is under "Known gaps" in `docs/project-overview.md`.
- The iOS app has no signature and no signing team. It needs both before it runs on an iPhone. What else waits for that is under "After Milestone 5" in `docs/features/milestone-5-ios-app/parts.md`.
- The release build of Android starts since 23 December 2026, with R8 and a fake signing key. It needs a real key before the app is given to anyone, and before the first sign-in of F18 (Milestone 12 in section 11). See Known gaps in `docs/project-overview.md`.
- Kotlin stays at 2.4.21 for now, not 2.5.0. Gate G1 of Milestone 5 passed with both versions on 27 December 2026: copies of the shared modules, with one of the five `api` modules, built in a throwaway project with AGP 9.5.3 and Xcode 27.3, and their 220 tests passed on the computer and on the iOS simulator. The real modules do the same with 2.4.21. JetBrains tested neither version with Xcode 27.3: Kotlin 2.4.21 knows Xcode up to 26.4, and 2.5.0 up to 27.0. Gates G2 to G4 passed with 2.4.21 too, and nothing in parts 3 to 5 needed 2.5.0.
- Feature `api` modules are shared modules for Android and iOS since part 2 of Milestone 5. Kotlin ABI validation works there, with one dump for Android and one for iOS. It does not work in an Android library with built-in Kotlin, so an `api` module can't become one.
- With backup off, uninstalling the app or changing phones loses everything, until Milestone 12 is built. On 27 December 2026 the developer chose a backup at Supabase with Google sign-in (F18) for this, in place of an "export to file" and "import from file" option. The export stays possible without a server. Ask before building it, because an exported file would sit outside the encrypted database.
- The backup of F18 was only researched on 27 December 2026. No build with its libraries, no sign-in and no Supabase project was tried. The open points are under "Still to find out" of Milestone 12 in section 11. The main ones: whether closed sign-ups also stop a new Google account, what a paused Free project means for the backup, and where the private signing key is kept.
- With F18 the copied rows can be read at Supabase, because they are not encrypted on the phone first. The developer chose this on 27 December 2026. In return a typed request and a picture are never copied.

**Do not build:** a WebView or HTML renderer, a server of Motif's own, a sign-in other than the Google sign-in of the backup (F18), a sharing feed, open-ended AI chat, or a cloud AI client. Keep the `ModelEngine` interface (7.1), so another model could be put behind it later.

## 2. How it works

1. The app ships with handwritten **templates**. Each one is a composable plus a small manifest file. From Milestone 9, a whole screen is put together from handwritten sections instead (F17).
2. All templates use the same set of **tokens**, such as `radius`, `primary` and `blur`.
3. Code picks a combination of theme, style, color tone and component from the user's tastes. In Create, the user's own request or picture comes first (7.7).
4. Gemma returns a **recipe**: a template id, token values, text and tags.
5. The app validates the recipe, then uses it for three things: drawing the design, writing the prompt and exporting Compose code.

The recipe is the single source of truth. Moving a slider changes a token, and the design and prompt both update without calling the AI.

## 3. Features

"AI" means the feature calls Gemma.

### Phase 1: first version

**F1. Onboarding (no AI)**
- A short visual journey on first launch: themes, style, color tone and feel, then a quick "this or that" round. Full flow in 4.1.
- Everything is stored on this phone. Onboarding asks for no account and no sign-in. The backup of F18 is a later choice in Settings.
- Done when: it takes about a minute, can be skipped, continues where the user left off, and ends with 5 designs that match the picks even if the model isn't installed.

**F2. Feed with Load more and daily drop (AI)**
- The main screen has a bar of component types on top (All, Cards, Buttons and so on) and a grid with at least 2 designs per row. It loads 20 saved designs at a time with Paging 3. Full design in 4.2.
- Gemma makes more designs only when the user taps Load more at the end of the grid. Scrolling never starts generation, which saves battery and computing power.
- Choosing a component type filters the grid, and Load more then makes only that type.
- Each night, up to 20 new designs are made in the background, so the first page is ready in the morning.
- Bookmarks and "Not for me" change the tag weights.
- Done when: Load more adds designs one by one, a chosen type filters both the grid and the next Load more, the grid is never empty even if the model fails (see 7.4), and nothing is generated unless the user tapped a button or the nightly job ran.

**F3. Interactive design and live prompt (no AI)**
- The user can press and toggle the component. Sliders and color pickers edit its tokens.
- The prompt is shown below and updates as values change. Tapping a phrase outlines the matching part of the design. A copy button copies the prompt.
- A size switch shows the design on a phone, foldable or tablet (4.3).
- Expand hides the panels, so the design is drawn larger. Collapse or Back brings them back.
- Done when: a slider change updates the design and prompt with no visible delay.

**F4. Prompt a new design (AI)**
- A text box for requests such as "a calm weather card in earthy colors". Shows progress and can be cancelled.
- Gemma first sorts the request into the app's own lists: component, theme, style and color tone (7.7). Code then picks the templates and the token ranges that fit. The developer chose this step on 24 December 2026.
- The user's words come first. What the request leaves open comes from the tastes of onboarding, as in the Feed.
- The result shows what was understood as chips, such as "Card, Weather, Minimal, Earthy". The user can change a chip and make the design again, without the sorting step (assumed).
- Done when: it returns one valid design, or a clear error with a retry button. In a test of 20 typed requests on the test phone, the component is right in at least 18, the sorting step takes under 3 seconds, and a request that can't be sorted still returns a design (assumed).

**F5. Bookmarks and collections (no AI)**
- Save a design, and group saved designs by project or mood. A design can be in several collections.
- Each cell of a grid and Detail have a Save button. Save on a design that was changed in Detail stores a new design, and the opened one stays as it was.
- "Add to collection" is in the menu of a long press on a cell and in Detail. It opens a sheet with every collection. A design that gets into a collection is saved too, and one that loses its save mark leaves its collections. The app asks before that.
- Library shows "Saved", with a filter by tag, or "Collections". A collection can be renamed and deleted, and its designs stay saved. The rule for its name is in section 9.
- Milestone 4 built it.

**F6. Lock and shuffle (no AI)**
- Lock any tokens or the template, then randomize the rest within valid ranges.
- In Detail each row, each panel and the template have a lock. The one of the template starts on, the others start off.
- Shuffle picks one style and one color tone of the presets (6.8) with which the text can be read. When the template is open, it can pick another one of the same component type, with that template's own texts. A lock wins over the contrast rule.
- When nothing can change, the app says "Everything is locked".
- Milestone 4 built it.
- Done when: locked values never change and every shuffle passes validation.

**F17. Screens built from sections (AI)**
- Some designs are a whole app screen, such as a login screen or a chat, instead of one component. The developer asked for it on 24 December 2026, and wants the app to generate many types of screens. Milestone 9 builds it.
- A screen is put together from **sections**. A section is a handwritten composable for one part of a screen, such as a top bar, a hero picture or a list. A **screen kind** is a small JSON file that lists sections in order. A new kind needs no new composable. The developer chose this on 24 December 2026.
- Code picks the kind, its optional sections and their variants. Gemma fills in text and colors, as for a component. It doesn't pick sections and never writes code. The rules are in 6.9.
- Milestone 9 builds 15 sections. The developer agreed to that number on 24 December 2026. The first list is a proposal (assumed): top bar, large title, hero picture, picture row, picture grid, facts, button group, list, chart, body text, messages, player controls, progress ring, form and bottom bar.
- It starts with 8 kinds, which the developer picked on 24 December 2026. What each one shows is a first proposal (assumed):

  | Screen kind | What it shows |
  |---|---|
  | Login | A large title, a form with two fields and a main button |
  | Product details | A hero picture, name and price, facts, a button group for the options and a buy button in the bottom bar |
  | Home screen | The first screen of an app: a greeting, a featured picture, a list, sometimes a chart, and a navigation bar. It is not the phone's launcher |
  | Chat | A top bar with a name, messages from two people and a message field in the bottom bar |
  | Music player | A cover, title, player controls with a wavy progress line, and sometimes the next songs |
  | Gallery | A grid of pictures in different shapes and sizes |
  | Timer | A large progress ring with a wavy active part and a pause button in the middle |
  | Journal entry | A large title, a date, a row of pictures that scrolls sideways and body text |

- More kinds are added later as JSON files. The same sections could also make event details, a profile, a checkout, an article or a search screen.
- The look follows a picture from the Material 3 Expressive guidance that the developer sent: unusual shapes, large round corners, very large titles and springy motion (6.9). The open source projects in section 14 are only a source of ideas for kinds and small parts. No real app's layout is copied, and no kind or section names one.
- The user finds the screens under one new chip, Screens, in the component type bar of the Feed (4.2). In All, each kind counts as one template and is mixed with the components, so more kinds mean more screens there (assumed). Load more, Quick mix and Create need no new control.
- A screen is a picture of an app that the user can press, not a working app. The login screen signs no one in, and the chat does not talk to Gemma or send anything.
- Done when: the 8 kinds can be found with the Screens chip, two designs of the same kind can differ in their sections or variants, each kind looks right at the three sizes in Detail, its sliders update the design and the prompt, nothing in it opens another screen, and a new kind added only as a JSON file appears in the Feed.

### Phase 2

**F7. Compose export (no AI)**
- Copy the current design as standalone Kotlin code, made from the template's own source with the current values filled in (see 6.6).
- Done when: the exported code compiles for every template.

**F8. Remix in words (AI)**
- The user says "calmer" or "more playful". Gemma changes only token values.
- Each remix is saved as a new version linked to its parent, so it can be undone.

**F9. Guess the prompt (AI)**
- Shows a design with its prompt hidden. The user writes the prompt they think made it.
- Gemma only extracts which attributes the user mentioned: component, colors, corners, depth, type, motion and mood. Code compares them with the recipe and calculates the score.
- Shows what was missed, such as "You didn't mention the blur or the springy press".

**F10. Vague vs specific (no AI)**
- Shows the template's `vaguePrompt` beside the full prompt, and highlights the details that make the difference.

**F15. App appearance (no AI)**
- The app itself uses Material 3 Expressive, through `MaterialExpressiveTheme` of Compose Material 3: colorful and energetic, a little cartoon-like, with tonal surfaces, large round shapes, bold type and spring motion. It follows the Material 3 guidance for Compose, so it feels native to Android. It supports light and dark mode. The developer decided this on 23 December 2026. It replaces the glass style that this feature named first.
- Settings > Appearance has three choices: the mode (System, Light or Dark), a color theme for light mode and a color theme for dark mode. The two theme lists are separate, and each mode remembers its own choice.
- A theme is a full Material color scheme: primary, secondary and tertiary colors with their containers, and the surface levels. It is built from three key colors, one each for primary, secondary and tertiary, and stored as fixed values in code.
- Each list also has "Dynamic", which takes its colors from the phone's wallpaper. It is not the default.
- The first lists (Paper, Mist and Sand for light mode, and Ink, Midnight and Forest for dark mode) give way to four more colorful ones, the same in both lists: Lime Soda, Bubblegum, Tangerine and Blueberry (decided 23 December 2026).
- How cartoon-like: the stock expressive components, the rounded letters of Google Sans Flex (its roundness axis) and the Material shape library for decoration. No custom illustrations and no mascot.
- A design stays the hero. Strong color belongs on bars, buttons, chips and selected states. The surface right around a design preview stays neutral, so the app never competes with a design's own colors.
- Milestone 2 built the look, the themes and the picker.
- The choices are stored in DataStore. Generated designs keep their own colors, because the app theme only changes the app around them. Glassmorphism stays one of the styles a design can have (4.1).
- Done when: changing the mode or a theme updates the whole app at once, and the choice survives a restart.

**F16. App icon that follows the theme (no AI)**
- The icon is "Sticker M", a bold M on a `Cookie9Sided` sticker, which the developer picked from five drawings on 24 December 2026. The app has it in the colors of Lime Soda since that day.
- This feature adds the same shape in the colors of Bubblegum, Tangerine and Blueberry, so there is one version for each own theme of F15. The colors come from the theme:

  | Theme | Sticker | Background | M |
  |---|---|---|---|
  | Lime Soda (built) | `#C9F16C` | `#FFB0C9` | `#141F00` |
  | Bubblegum | `#FFAFD1` | `#BBEDD9` | `#3D0025` |
  | Tangerine | `#FFB68B` | `#B7EDE5` | `#331200` |
  | Blueberry | `#B5C4FF` | `#FFB781` | `#00164D` |

- It needs the Appearance picker of F15, so it can't be built before Milestone 2 is done. The developer asked for it on 24 December 2026.
- Which theme counts: the theme for light mode, or the theme for dark mode when the mode is set to Dark. With the mode on System the icon does not change between day and night. "Dynamic" uses the Lime Soda icon (assumed).
- Each version also has a monochrome layer. When themed icons are turned on in the phone's settings, Android colors the icon from the wallpaper and the app's choice does not show.
- Android has no call that recolors an icon. The manifest gets one `activity-alias` for each version, and only one is enabled at a time. `MainActivity` keeps its name.
- Switch when the user leaves the app, not at the tap on a theme, because turning off the alias that is in use can close the app.
- Done when: picking another theme and leaving the app shows the new icon in the launcher, there is never a second icon or no icon, the app does not close while it is in use, and an icon placed on the home screen of the test phone still opens the app.

### Phase 3

**F11. Style glossary (no AI)**
- Tap a style tag for a short definition, its typical tokens and the user's saved examples.

**F12. Mix two designs (no AI)**
- Template and text from one design, colors and motion from another. This works because all templates share the same tokens.

**F13. Picture to design (AI, image input)**
- The user gives Motif a picture and gets a design with its colors and its mood. The picture can be a photo, such as a beach, a poster or a room, or a screenshot of an app. This feature was called "Screenshot to recipe" until the developer widened it to any picture on 24 December 2026.
- Two ways in: a picture button in Create, which opens Android's photo picker or the camera app, and Android's share sheet. The app doesn't ask for access to all photos. The user can add words, such as "a music card with this mood".
- The colors come from Android's Palette library, not from the model. Code turns them into the five color tokens, and the contrast rule of 7.6 still applies.
- Gemma looks at the picture and sorts it into the same lists as a typed request (7.7). From a screenshot it also picks the component. From a photo it doesn't, so the component comes from the user's words, from a chip or from `ComboPicker`.
- A screenshot only leads to one of Motif's own templates. The layout, logo or name of a real app is never copied (section 13).
- The picture stays on the phone. The app works on a small copy in its cache folder and deletes it when the design is ready or the request is cancelled. The database keeps only the design.
- Done when: in airplane mode, a photo gives a valid design whose `bg` and `primary` come from the colors of the photo, a screenshot of a card, a button or a list gives a design of the same component, and no copy of the picture is left in the cache folder.

**F14. Home screen widget (no AI)**
- Design of the day, built with Glance. Glance can't draw normal composables, so show the saved thumbnail. Tapping it opens the design.

### Phase 4

**F18. Backup with Google sign-in (no AI)**
- The developer asked for it on 27 December 2026, so that the saved designs survive an uninstall and a new phone. The overview, the libraries and the security rules are under Milestone 12 in section 11.
- It is a choice. Without a sign-in the app works as before, and its only use of the network is the model download. Settings gets a row "Backup".
- The user signs in with Google. Android's Credential Manager shows the account sheet and returns an ID token, and Supabase Auth makes a session from it. There is no password, no other way to sign in and no account without a name.
- **What is copied:** the saved designs (template, component type, title, tokens, slots, tags, source, parent and dates) and the collections with their designs.
- **What never leaves the phone:** a typed request (`userPrompt`), pictures (F13), thumbnails, designs that are not saved, tastes and tag weights, guess attempts, the vectors of the search (F22), settings and model files. Before the sign-in, the screen says what is copied, and that the names of the collections are part of it.
- **Back up:** a "Back up now" button, and by itself about once a day over Wi-Fi while the user is signed in. A switch turns the daily backup off.
- **Restore:** after a sign-in on a phone whose account has a backup, "Restore" brings the saved designs and the collections back. It adds what is missing, and it never doubles or replaces a design that is already there. Thumbnails are drawn again from the recipes.
- **Sign out** removes the session from the phone and keeps the backup. **Delete backup** asks first and then removes every row of the user at Supabase.
- The database on the phone stays the main copy. Save, Library and the collections never wait for the network, and a failed backup shows only on the Backup screen.
- Done when: after a sign-in and "Back up now", a new install on a second device shows the same saved designs and collections after "Restore", with the same designs in each collection; a second Google account gets none of them; in airplane mode Save works as before, and the next backup takes the new design along; and an app that was never signed in sends no request to Supabase.

### Phase 5

**F19. Follow-up prompt (no AI)**
- People often paste a prompt into an AI tool once and then ask for changes. After a change in Detail, Motif can write only the difference, such as "Keep the design as it is and change only this: very rounded corners (32px) instead of slightly rounded corners (12px)."
- The prompt panel of Detail gets a choice of two: "Full prompt" and "Changes only". Copy takes the one that is shown. "Changes only" is off while nothing in the prompt is different.
- The difference is counted from the prompt that was last copied on this screen, because that is the one the AI tool knows. Before the first copy, it is counted from the design as it was opened (assumed).
- The compiler compares phrases, not values. A radius of 3 instead of 2 is "sharp corners" both times, so it is not a change.
- A color phrase such as "soft violet (#7A5CFF)" doesn't say what has that color. So each manifest gets a short text for each of its color tokens, such as "the play button and the start of the album art" for `primary` (assumed).
- When Shuffle has picked another template, only the full prompt is offered, because it describes a different component.
- Nothing of it is stored. Like locks and changed values, it is gone when the user leaves Detail.
- Done when: after a moved slider the follow-up prompt names that change and nothing else, a value that is moved back disappears from it, and every color token of every template has its text. By hand: 10 follow-up prompts, each pasted into an AI tool after its full prompt, change only what they name.

**F20. Suggested collections (no AI)**
- When several saved designs look alike, Library offers to group them, such as "6 saved designs are minimal and earthy. Make a collection?"
- Code counts tags, and no model is needed. Only the styles and color tones of the presets (6.8) count, because other tags, such as "ocean", are free words.
- A suggestion needs at least 4 saved designs with the same style and the same color tone, and no collection that already holds all of them (assumed). It shows on top of "Collections", one at a time, the largest group first.
- "Make collection" opens the name dialog with a name to start from, such as "Minimal and earthy". The name goes through the same rule as every other name (section 9).
- "Not now" hides this pair of style and tone for good (assumed). The hidden pairs go in DataStore.
- Nothing is grouped without a tap.
- Done when: with 4 saved designs of one style and tone the suggestion shows, "Make collection" puts all of them into one collection that is still there after a restart, and a pair that was hidden with "Not now" does not come back.

**F21. Style kit (no AI)**
- The look of one design on every component type, so that the parts of one app match. It is opened from Detail.
- The kit shows one template for each component type, screens included (assumed), with the tokens of the opened design and the template's own texts. This works for the same reason as F12: all templates share the same tokens. A token that the opened design doesn't have keeps the default of the template. The contrast rule of 7.6 applies.
- One prompt covers the whole kit: the look once, then one short sentence for each component. The `prompt` of a manifest repeats the look, so each manifest gets a second, shorter sentence for the kit (assumed).
- "Save as collection" saves every design of the kit with the source `KIT` and the opened design as its parent, and puts them into a new collection. There each one can be opened and changed as usual (assumed).
- It comes after Milestone 9, because a kit of three templates shows little. It uses the code of F12, because both put the tokens of one design on another template.
- Done when: the kit of any saved design has one valid design for each component type that has a template, every text in it can be read, its prompt describes the look once and names every component, and the saved kit is still there after a restart.

**F22. Search by mood (AI)**
- A search field in "Saved" of Library. The user types a mood, such as "sleepy rainy evening", and the saved designs that fit best come first, also when none of the words is in a title or a tag.
- It needs a second, small model that turns a text into a list of numbers, a vector. Texts with a similar meaning get similar vectors. The first candidate is the text part of EmbeddingGemma 2 (270M parameters).
- **What is compared:** the title, the texts, the tags and the compiled prompt of a design (assumed). Its vector is made once, because a saved design never changes: Save stores an edited design as a new one (F5). The search then only makes the vector of the typed text and compares it with the stored ones in plain Kotlin. A few hundred designs need no vector database.
- The vectors are in the encrypted database, because they are made from the user's designs. The typed text is not stored and not logged.
- The model is a download of its own, with the same tap, Wi-Fi rule, resume and file check as the others (section 11). It has an entry in `models.json` with a mark that it is for search, so it can't be picked for recipes and is never "Recommended". Without it, the search field offers the download, and the tag filter works as before.
- Milestone 13 first measures the size of the download, the memory and the time on the test phone, and how good the results are, before anything else of F22 is built. If a filter by tag finds the same designs, F22 is not built (assumed).
- Done when: in airplane mode, with 100 saved designs, at least 8 of 10 typed moods have a fitting design among the first four, an answer takes under 1 second when the search model is loaded, and Create still works right after a search (assumed).

## 4. Screens

| Screen | Contents |
|---|---|
| Onboarding | First launch only. See 4.1 |
| Feed | Component type bar, grid of designs and Load more (4.2) |
| Detail | Design, controls, prompt with its follow-up (F19), and actions: save, shuffle, remix, export, style kit (F21) |
| Create | Prompt box, chips with what was understood (F4), recent requests, and from Milestone 11 a button for a picture (F13) |
| Library | Bookmarks, collections with suggestions (F20), history, tag filters and search by mood (F22) |
| Practice | Guess the prompt, vague vs specific, glossary |
| Choose a model | The first screen of a new install until onboarding exists, and then the end of onboarding (4.1) |
| Settings | Tastes, appearance (F15), daily drop on/off, AI models (pick, download, delete), backup (F18) and storage. Appearance and AI models are built |

Main navigation: Feed, Create, Library, Practice. It is a bottom bar on small screens and a side rail on larger ones (4.3). Today it has Feed and Library. Create and Practice join with their milestones.

### 4.1 Onboarding

The user chooses by looking at real designs, not by reading a form. One sample card stays on screen from step 3 to step 5 and changes with each pick. It uses the template `sampler_01`, which reads every shared token.

| Step | Title | What the user does | Limits |
|---|---|---|---|
| 1. Welcome | Designs that match your taste | Presses a live component. Text below: "Your choices stay on this phone. No account needed." Buttons: Start, Skip | |
| 2. Themes | What are you into? | Taps chips: music, travel, food, fitness, money, weather, nature, games, books, space, fashion, planning | 1 to 5 |
| 3. Style | Which of these do you like? | Taps cards that show the same design in 7 styles: glassmorphism, minimal, brutalist, playful, editorial, retro, futuristic | 1 to 3 |
| 4. Color tone | Pick your colors | Taps palettes: warm, cool, earthy, pastel, neon, mono, midnight | 1 to 3 |
| 5. Feel | How should it feel? | Moves 3 sliders: Calm to Energetic, Soft to Sharp, Airy to Compact | Start in the middle |
| 6. This or that | Which one do you prefer? | Taps one of two designs, 5 times. Can be skipped | |
| 7. Your taste | Here's your taste | Sees a one-line summary, such as "Calm, glassy and earthy, for music and travel", and 5 first designs. Any part can be tapped to change it | |

**Rules**
- Show progress dots and a back button on steps 2 to 6. Continue is off until the minimum is met.
- Save after every step, so closing the app and returning continues at the same step.
- If the user skips, all tags keep the same weight and the sliders stay in the middle.
- The first 5 designs come from the presets and shuffle (6.8), so they appear at once and don't need the model.
- Onboarding ends with "Choose a model", after step 7. Milestone 3 built this screen: the list of models (section 11), each with its own Download button, the recommended one first, and one button at the bottom, "Not now". If the user taps "Not now", the app still works using shuffled designs, and the list stays in Settings under "AI models". Create offers it too. Until Milestone 6 builds onboarding, "Choose a model" is the first screen of a new install.
- Each option has a text label, and the selected state isn't shown by color alone. If the user has turned system animations off, skip the transitions.

**This or that.** Each pair uses the same template and differs in only one thing: style, color tone or one feel slider. That way each answer has a clear meaning. Compare the user's picks with each other, and include one style or tone they didn't pick. The preferred tag gets +0.5 learned weight. For a feel pair, move that slider 0.1 towards the preferred side.

**Editing later.** Settings shows the same steps as separate screens. "Start over" replaces the picks but keeps what the app has learned from bookmarks and "Not for me". A separate "Reset everything I've taught Motif" clears both.

```kotlin
data class TasteProfile(
    val themes: Set<String>,
    val styles: Set<String>,
    val tones: Set<String>,
    val energy: Float = 0.5f,    // 0 calm, 1 energetic
    val sharpness: Float = 0.5f, // 0 soft, 1 sharp
    val density: Float = 0.5f,   // 0 airy, 1 compact
) {
    init {
        require(energy in 0f..1f && sharpness in 0f..1f && density in 0f..1f)
    }
}

enum class OnboardingStep { WELCOME, THEMES, STYLE, TONE, FEEL, THIS_OR_THAT, RESULT }
```

### 4.2 Main grid and load more

The Feed is a grid that grows when the user asks. Room holds the designs, Paging 3 reads them 20 at a time, and Gemma makes more when the user taps Load more.

**Built so far (Milestone 6, part 2):** the grid with its cells, for Feed and Library, its designs from the database, the component type bar, paging and Quick mix. An empty Feed or type fills itself. Load more and the thumbnails come later.

**Component type bar.** A row of chips sits above the grid: All, then one chip for each component type that has at least one template (cards, buttons, inputs, toggles, navigation bars, lists, charts, loaders, date pickers, empty states and, from Milestone 9, screens). One chip is selected at a time, and All is the default. The type comes from the template's manifest (`type`, see 6.4) and is saved with each design, so the filter is a database query. The selected type is also passed to Load more and Quick mix.

**Timing.** One design takes about 5 to 15 seconds, so 20 take roughly 2 to 5 minutes. The grid must never wait for a whole page:
- Save each design to Room as soon as it's ready. It then appears in the grid by itself.
- Offer "Quick mix", which fills the rest of the page at once with shuffled designs.

**Paging setup** (Paging 3.5.3 was the stable version on 21 December 2026)

```kotlin
fun feed(type: ComponentType?): Flow<PagingData<Design>> = Pager(
    config = PagingConfig(
        pageSize = 20,
        prefetchDistance = 10,
        enablePlaceholders = true,
        initialLoadSize = 40,
        maxSize = 120,
        jumpThreshold = 60,
    ),
    pagingSourceFactory = { designDao.feedPages(type?.name) },
).flow.map { rows -> rows.flatMap { listOfNotNull(it.toDesign()) } } // cachedIn is in the ViewModel, new for each picked type
```

- **`maxSize` is 120,** because Paging can read 80 designs after a page of 40, and with 100 it dropped that page and the app could crash at the next write.
- **Placeholders are on,** so that an index always means the same design. Without them a save moved the list.
- **The first read is 40,** because with 20 a wide pane showed a blank cell for a moment after Quick mix.

`designDao.feedPages` returns a `PagingSource` from the `room3-paging` library: designs of any feed that aren't hidden, filtered by type when one is chosen, ordered by `feedId` and `position`.

There is no `RemoteMediator`. Paging only reads what is saved. Room refreshes the `PagingSource` when a design is inserted, so new designs appear in the grid by themselves.

**Load more.** The last row of the grid is a footer (see Grid below). Tapping Load more makes the ViewModel call `FillFeedPage(feedId, count = 20, type)`. It reports progress after each saved design, and the footer shows a Cancel button while it runs.

**`FillFeedPage`**
1. `ComboPicker` plans all 20 combinations first, so the page is varied. If a component type is chosen, it plans only templates of that type. With 10 or more templates to choose from, use each at most twice per page and never put the same one next to itself. A screen kind (F17) counts as one template. With the Screens chip and the first 8 kinds there are fewer than 10, so a kind can come more than twice per page, but still never next to itself (assumed).
2. Generate them one at a time, and insert each at the end of the feed when it passes validation.
3. Use shuffled designs for the rest of the page if the model isn't installed, battery saver is on, or the phone's thermal status is `SEVERE` or higher.
4. Pause while the app is in the background, and continue when it returns.
5. Never catch `CancellationException`. Designs already saved stay saved.

Only three things start generation: the Load more button, the Create screen and the nightly job. Scrolling never does. Log each start.

**Never empty.** If the grid would be empty, for a new feed or for a type with no designs yet, add shuffled designs at once, up to one page. Shuffle doesn't use the model, so this is cheap.

**What belongs in the feed**
- A new feed starts when the user opens Feed on a new day, never while it's on screen. It begins with all unseen designs, including the ones made overnight.
- A design counts as seen after at least half of it has been visible for 1 second. Seen designs move to Library > History when the next feed starts.
- New designs are always added at the end, so nothing moves while the user is looking.

**Grid**
- At least 2 columns on every screen, and more when there's room. `GridCells.Adaptive` can drop to 1 column on small phones, so use this instead:

```kotlin
data class AtLeastColumns(
    private val minCellSize: Dp = 180.dp,
    private val minColumns: Int = 2,
) : GridCells {
    override fun Density.calculateCrossAxisCellSizes(availableSize: Int, spacing: Int): List<Int> {
        val fitting = (availableSize + spacing) / (minCellSize.roundToPx() + spacing)
        val columns = maxOf(fitting, minColumns)
        val usable = availableSize - spacing * (columns - 1)
        return List(columns) { i -> usable / columns + if (i < usable % columns) 1 else 0 }
    }
}
```

- Every cell is 4:5, with the title and a save button below. Tap to open. A long press opens a menu with Save or "Remove from saved", and "Add to collection". In a collection it also has "Remove from this collection". "Not for me" joins in Milestone 6.
- Use `itemKey { it.id }` and `itemContentType`, so the scroll position holds when designs are added.
- The last row spans all columns and appears when the saved designs end. It has two buttons: Load more and Quick mix. While generating, it says "Making 20 more, 7 ready" with Cancel and Quick mix. On an error, it shows what went wrong and a Retry button.
- Library uses the same `DesignGrid`, without the footer. The grid keeps the place of its last scroll by itself, also after a turn.

**Drawing a cell.** Lay the template out at 360 x 450 dp and scale it down, so it looks the same as in Detail:

```kotlin
private val PreviewSize = DpSize(360.dp, 450.dp)

@Composable
fun DesignPreview(recipe: Recipe, modifier: Modifier = Modifier) {
    val densityWithNormalFontSize = Density(LocalDensity.current.density, fontScale = 1f)
    DisplayOnly(modifier.aspectRatio(PreviewSize.width / PreviewSize.height)) {
        CompositionLocalProvider(LocalDensity provides densityWithNormalFontSize) {
            DesignFrame(
                recipe = recipe,
                width = PreviewSize.width,
                height = PreviewSize.height,
                highlightedToken = null,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
```

Draw a cell this way the first time, save it as an image, and show the image from then on. The images come with the paged Feed. Until then a cell always draws the live design. Cells don't respond to touches inside the design.

A screen (F17) is taller than the cell. It is laid out at 360 x 740 dp and scaled by the same amount, and the cell shows its top part (assumed). A component keeps the layout above.

### 4.3 Screen sizes

Motif must work on phones, foldables, tablets, desktop windows and split screen. Don't lock the orientation. Choose layouts from the window or pane size, never from the device type.

| Window | Navigation | Feed and Detail |
|---|---|---|
| Compact, under 600 dp wide | Bottom bar | One pane: 2-column grid, and Detail opens full screen |
| Medium, 600 to 839 dp | Rail | One pane: 2 or 3 columns, and Detail opens full screen |
| Expanded, 840 to 1199 dp | Rail | Two panes: grid 400 dp wide with 2 columns, Detail beside it |
| Large, 1200 to 1599 dp | Rail | Two panes: grid 600 dp wide with 3 columns, Detail beside it |
| Extra-large, 1600 dp and up | Rail | Two panes: grid 800 dp wide with 4 columns, Detail beside it |
| Any width, under 480 dp high (phone on its side) | Rail | One pane, and Detail opens full screen |

- `NavigationSuiteScaffold` draws the bar or the rail. The app picks it, and one pane or two, from the size of the window in dp (`NavigationPlace.kt` and `PaneLayout.kt` in `shared`). The app uses Navigation 3, so the panes come from `ListDetailSceneStrategy` (`androidx.compose.material3.adaptive:adaptive-navigation3`) passed to `NavDisplay`, not from `NavigableListDetailPaneScaffold`. Feed, "Saved" and a collection are list panes, and Detail is the detail pane. "Collections" is no pane and fills the window.
- With two panes, select the first design automatically, so Detail is never empty.
- **Detail** decides from its own size. It puts the design and the controls side by side if the pane is at least 600 dp wide or under 480 dp high. Otherwise, the design is on top with the controls below.
- **Onboarding** puts the sample card beside the options under the same rule. Limit its content to 1000 dp wide.
- **Foldables:** when half open on a table, the design goes on the top half and the controls on the bottom. Nothing important sits on the hinge.
- Rotating, folding or resizing keeps the selected design, edited values, locks, scroll position and any generation in progress.

**The designs adapt too.** Every template must look right from 280 to 1200 dp wide and at 200% font size:
- Use `widthIn`, `fillMaxWidth` and weights. Don't use a fixed page width.
- If the layout should change on wide screens, use `BoxWithConstraints` inside the template.
- Detail has a size switch: Phone (360 x 740), Foldable (670 x 840) and Tablet (1280 x 800). `DesignFrame` (section 8) scales the design so that the chosen size fits into the stage, so it works on any screen. The background of a component always fills the whole stage. A screen (F17) is drawn at exactly the chosen size instead (6.9). While the keyboard is open, the stage and the panels share the height that is left, and only the design gets smaller.
- Each manifest has a `responsivePrompt`, which is one sentence about how the design adapts. It's added to the prompt when "Include screen sizes" is on, which is the default.

## 5. Project structure

The app is split into Gradle modules in three layers: presentation, domain and data. `core` holds what is shared inside a layer. The dependency rules are in `.claude/rules/conventions.md` and `.claude/rules/preferences.md`. `docs/project-overview.md` has the module diagram and says which modules exist today. A module is created when the first milestone needs it.

```
app/                    The Android app: start of Koin, MainActivity, WorkManager setup
build-logic/            Gradle convention plugins
architecture-tests/     Konsist rules for the whole project

feature/<name>/api      NavKey, and any interface another feature needs
feature/<name>/impl     Screens, ViewModel, contract (UiState and actions), entry builder and Koin module
                        Today: feed, detail, library (Saved, Collections, a collection, the sheet
                        Add to collection), benchmark (test screen, debug only), settings (Settings,
                        Appearance, AI models, Choose a model)
                        Later: create, practice, onboarding, and Backup in settings (F18)

domain/design           Recipe, Design, template manifests, tokens, presets, validation, contrast,
                        prompt compiler, shuffle, collections
domain/taste            TasteProfile, tag weights, ComboPicker, onboarding progress
domain/generation       ModelInfo, ModelRepository, ModelEngine, ModelSession, prompt builder, JSON parser,
                        GenerateRecipe, RunModelBenchmark, DownloadModel, PickModel, DeleteModel
                        Later: ReadDesignRequest, ReadPicture, the order of requests, FillFeedPage
domain/practice         Guess scoring (Phase 2)
domain/settings         Appearance and daily drop settings
domain/backup           BackupRepository, the account and the state of the backup
                        (F18, Milestone 12)

data/design             Room code behind domain/design, the JSON files of the templates, thumbnail files
data/taste              Room and DataStore code behind domain/taste
data/generation         models.json, ModelCatalog, HuggingFaceModelRepository, DownloadRun, benchmark
                        result files. For each platform: the engine, the connection, the download jobs
                        and the folders
                        Later: DailyDropWorker
data/practice           Room code behind domain/practice
data/settings           DataStore code behind domain/settings
data/backup             Supabase client, session storage, upload, restore, BackupWorker
                        (F18, Milestone 12)

core/model              Kernel model: small types that several domains share, such as DesignId
core/designsystem       App theme (Material 3 Expressive, light and dark, color themes), shared app components,
                        GlassBackdrop, glassSource, glassBlur
core/navigation         Navigator
core/render             DesignTokens, templates, sections (F17), templateRegistry, DesignView, DesignFrame,
                        DesignPreview, part(), Compose exporter, thumbnail capture
core/ui                 Shared composables that show domain models, such as DesignGrid
core/database           Encrypted Room database, entities, DAOs and the passphrase. For each platform:
                        the driver and the place of the passphrase (section 9)
core/datastore          The folder of the DataStore files on iOS, without backup
core/common             Coroutine dispatchers
core/testing            Fakes and test rules

shared/                 What both apps start with: the first screen, the database error screen, the list of
                        Koin modules, and MotifApp with the NavDisplay, the bar, the rail and the panes.
                        Also the framework Shared of the iOS app (Milestone 5)
iosApp/                 The Xcode project of the iOS app, not a Gradle module (Milestone 5)
```

- Presentation is `feature/*`, `core/designsystem`, `core/navigation`, `core/render` and `core/ui`. Domain is `domain/*` and `core/model`. Data is `data/*`, `core/database` and `core/datastore`.
- Presentation and data both depend on domain. Domain depends on neither.
- Domain modules are shared modules for Android and iOS. Their shared code is pure Kotlin and must not import Android classes. The one exception is `androidx.paging` from `paging-common`, which is plain Kotlin. A function that needs the platform has one file for Android and one for iOS, such as `CharacterCategory` in `:domain:design`.
- Domain objects check their own rules in `init {}` and can't exist in an invalid state.
- Expected failures use sealed result types, not exceptions.
- Each screen has one immutable `UiState`, exposed as a `StateFlow`.

## 6. Templates and recipes

### 6.1 Files

```
core/render    templates/MusicCard03.kt               the template, a normal composable
data/design    assets/tokens.json                     shared token ranges and prompt wording
data/design    assets/presets.json                    what each style, color tone and feel means (6.8)
data/design    assets/theme-texts.json                the texts of each theme for each template, and the words of the names
data/design    assets/templates/music_card_03.json    the template's manifest
```

The JSON files are in `data/design/assets/`. A Gradle task writes them into Kotlin constants, so both platforms read the same text.

`templateRegistry` maps each template id to its composable. Screens don't need an entry (6.9). From Milestone 9, sections have the same pair of files as a template: a composable and a manifest. A screen kind is a JSON file beside the template manifests.

Aim for 3 templates in Milestone 1 and 20 to 30 by the end of Phase 1. Cover cards, buttons, inputs, toggles, navigation bars, lists, charts, loaders, date pickers and empty states. The 20 to 30 counts what is written by hand, so the 15 sections of F17 are part of it. The 3 component templates of Milestone 1 cover two types, and each of the other 8 types needs at least one, which makes at least 11 component templates. So the aim is the upper end: 15 sections and 11 to 15 component templates, 26 to 30 in total. Screen kinds don't count, because they are only JSON. The developer agreed to this size on 24 December 2026.

### 6.2 Shared tokens

Templates may use a subset of these but must not invent new names.

| Token | Type | Range | Compose type |
|---|---|---|---|
| `bg`, `surface`, `primary`, `accent`, `text` | color | `#RRGGBB` | `Color` |
| `surfaceAlpha` | number, % | 5 to 100 | `Float`, 0.05 to 1 |
| `radius` | number | 0 to 40 | `Dp` |
| `blur` | number | 0 to 32 | `Dp` |
| `space` | number | 8 to 32 | `Dp` |
| `borderWidth` | number | 0 to 4 | `Dp` |
| `font` | option | `sans`, `serif`, `mono` | `FontFamily` |
| `pressEase` | option | `spring`, `smooth`, `linear` | combined into `press` |
| `pressDuration` | number, ms | 80 to 600 | combined into `press` |

`pressDuration` has no effect when `pressEase` is `spring`, so hide its slider and leave it out of the prompt in that case.

`tokens.json` also holds the wording used in prompts. Number phrases are checked in order, and the first one with `value <= max` wins. Sizes are dp in the app but written as px in prompts, because every AI tool understands px.

```json
{
  "radius": {
    "type": "number", "promptUnit": "px", "min": 0, "max": 40,
    "phrases": [
      { "max": 4, "text": "sharp corners" },
      { "max": 16, "text": "slightly rounded corners ({value})" },
      { "max": 40, "text": "very rounded corners ({value})" }
    ]
  },
  "primary": {
    "type": "color",
    "phrases": [{ "text": "{name} ({value})" }]
  },
  "pressEase": {
    "type": "option",
    "phrases": [
      { "option": "spring", "text": "a springy press animation" },
      { "option": "smooth", "text": "a smooth press animation ({pressDuration})" },
      { "option": "linear", "text": "a plain, linear press animation ({pressDuration})" }
    ]
  }
}
```

In a phrase, `{value}` is the token's own value with its unit, `{name}` is the name of the color, for example "soft violet", and `{otherToken}`, such as `{pressDuration}`, is the value of another shared token with its unit. That is how the smooth and linear phrases carry the duration and the springy phrase leaves it out.

A color gets its name from its hue, saturation and lightness, by the small tables in `ColorNames.kt` (`:domain:design`): a tone word and a hue name, such as "soft violet" or "deep green". Colors with little saturation, or almost black or white, get a neutral name such as "charcoal" or "off-white". Light warm colors are "cream" and dark warm colors are "brown".

When the text before a phrase ends in "a" and the phrase starts with a vowel, the compiler writes "an": "on an off-white (#F4F4F4) background".

The ranges are also in code (`sharedTokens` in `:domain:design`), which stays the rule for the validator. A test keeps the two equal.

### 6.3 Token values in Compose

`domain` keeps raw values (hex strings, numbers, option names). `render` converts them once into this class, and templates only ever see this class:

```kotlin
@Immutable
data class DesignTokens(
    val bg: Color,
    val surface: Color,
    val surfaceAlpha: Float,
    val primary: Color,
    val onPrimary: Color, // derived: near-black or near-white, whichever reads better
    val accent: Color,
    val text: Color,
    val radius: Dp,
    val blur: Dp,
    val space: Dp,
    val borderWidth: Dp,
    val font: FontFamily,
    val press: FiniteAnimationSpec<Float>, // derived from pressEase and pressDuration
)

@Immutable
class Slots(private val values: Map<String, String>) {
    operator fun get(name: String): String = values[name].orEmpty()
}
```

| `pressEase` | `press` |
|---|---|
| `spring` | `spring(dampingRatio = 0.45f, stiffness = 500f)` |
| `smooth` | `tween(pressDuration, easing = FastOutSlowInEasing)` |
| `linear` | `tween(pressDuration, easing = LinearEasing)` |

`DesignTokens` can change when a template needs it. Add the token to the table in 6.2 and to `tokens.json` at the same time.

### 6.4 Example manifest

```json
{
  "id": "music_card_03",
  "type": "card",
  "component": "music player card",
  "styles": ["glassmorphism", "calm"],
  "slots": {
    "title": { "maxLength": 24, "default": "Midnight Player" },
    "subtitle": { "maxLength": 32, "default": "Low Tide Radio" }
  },
  "tokens": {
    "bg": "#1B1740",
    "surface": "#FFFFFF",
    "surfaceAlpha": 14,
    "primary": "#6C5CE7",
    "accent": "#FF8FB1",
    "text": "#FFFFFF",
    "radius": 28,
    "blur": 24,
    "space": 20,
    "font": "sans",
    "pressEase": "spring",
    "pressDuration": 220
  },
  "prompt": "Design a music player card. Put it on a {bg} background with a large {accent} circle behind the card. The card surface is {surface}, {surfaceAlpha}, with {blur}, {radius} and {space}. Use a gradient from {primary} to {accent} for the square album art. Set the title and subtitle in {text} with {font}. Add a round {primary} play button with {pressEase}.",
  "responsivePrompt": "Keep the card at most 320px wide and centered on larger screens.",
  "vaguePrompt": "Design a nice modern music player card."
}
```

The prompt names every token of the template except `pressDuration`, so each control in Detail changes the prompt. `pressDuration` reaches it through the phrase of `pressEase`.

`type` is one of `card`, `button`, `input`, `toggle`, `navigation`, `list`, `chart`, `loader`, `date_picker` and `empty_state`. Milestone 9 adds `screen` (6.9). The Feed's component type bar uses it (4.2).

### 6.5 Example template

```kotlin
@Composable
fun MusicCard03(t: DesignTokens, s: Slots) {
    var playing by remember { mutableStateOf(false) }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = t.press,
        label = "press",
    )
    val cardShape = RoundedCornerShape(t.radius)

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .part("bg")
                .glassSource()
                .background(t.bg),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier
                    .offset(x = 90.dp, y = (-120).dp)
                    .size(260.dp)
                    .background(t.accent.copy(alpha = 0.55f), CircleShape)
            )
        }
        Column(
            Modifier
                .padding(horizontal = 32.dp)
                .widthIn(max = 320.dp)
                .fillMaxWidth()
                .part("surface", "surfaceAlpha", "radius", "blur", "space")
                .glassBlur(t.blur, cardShape)
                .background(t.surface.copy(alpha = t.surfaceAlpha), cardShape)
                .padding(t.space)
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .part("primary", "accent")
                    .background(
                        Brush.linearGradient(listOf(t.primary, t.accent)),
                        RoundedCornerShape(t.radius * 0.7f),
                    )
            )
            Spacer(Modifier.height(t.space))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(
                    Modifier
                        .weight(1f)
                        .part("text", "font")
                ) {
                    Text(
                        text = s["title"],
                        color = t.text,
                        fontFamily = t.font,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = s["subtitle"],
                        color = t.text,
                        fontFamily = t.font,
                        fontSize = 14.sp,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .part("primary", "pressEase", "pressDuration")
                        .graphicsLayer { scaleX = scale; scaleY = scale }
                        .background(t.primary, CircleShape)
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                            role = Role.Button,
                        ) { playing = !playing }
                        .semantics { contentDescription = if (playing) "Pause" else "Play" },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (playing) "❚❚" else "▶",
                        color = t.onPrimary,
                        fontSize = 20.sp,
                        modifier = Modifier.clearAndSetSemantics { },
                    )
                }
            }
        }
    }
}
```

**Rules for every template**, which the Compose export depends on:
- Read tokens only as `t.name`, and text only as `s["name"]`. Don't copy `t` or `s` into other variables.
- Put each `.part(...)` on its own line. It names the tokens that affect that element.
- Use only Compose Foundation, Animation and Material 3, plus the project's `glassBlur` and `glassSource`.
- If the template uses `glassBlur`, draw the background in its own child marked `.glassSource()`, and put the glass panel beside it, not inside it.
- Hold interaction state with `remember` inside the template.
- Follow the size rules in 4.3.
- Add a `@Preview` in a separate file, using the manifest's defaults.

### 6.6 Compose export

The template file is also the export source, so the two can't drift apart. A Gradle task in `:core:render` copies its `templates/*.kt` files into its assets as text. The exporter then:

1. Replaces each `t.name` with a literal, such as `28.dp`, `Color(0xFF6C5CE7)`, `0.14f`, `FontFamily.SansSerif` or `spring(dampingRatio = 0.45f, stiffness = 500f)`.
2. Replaces each `s["name"]` with a quoted string, escaping `\`, `"` and `$`.
3. Removes every line that starts with `.part(`.
4. Changes the parameter list `(t: DesignTokens, s: Slots)` to `()`, and drops the package line.
5. If the template uses `glassBlur`, adds the helpers `GlassBackdrop`, `glassSource` and `glassBlur` with a comment naming the Haze version they need, and wraps the template's content in `GlassBackdrop`.

### 6.7 Recipe returned by Gemma

```json
{
  "template": "music_card_03",
  "title": "Tidal Glass",
  "slots": { "title": "Slow Harbor", "subtitle": "Evening Mix" },
  "tokens": { "bg": "#0E2A33", "primary": "#2FA8A0", "accent": "#F2C38B", "radius": 32 },
  "tags": ["glassmorphism", "calm", "ocean"]
}
```

Missing tokens use the template's defaults.

The recipe of a screen (F17) has one more field, `sections`. Gemma doesn't return it. Code picks the sections before it asks Gemma, and adds them to the recipe:

```json
"sections": [
  { "id": "top_bar", "variant": "plain" },
  { "id": "hero_picture", "variant": "blob" },
  { "id": "player_controls", "variant": "wavy" }
]
```

### 6.8 Taste presets

`assets/presets.json` turns taste picks into token values. Onboarding, shuffle and the Gemma prompt all use it, so they agree on what "brutalist" or "earthy" means. The file is `data/design/assets/presets.json`, and `AssetTemplateRepository.presets()` reads it. Today only shuffle uses it.

- **Style** sets the allowed range for each token.
- **Color tone** supplies the five colors.
- **Feel** chooses a position inside the style's range. It never goes outside it, so "brutalist" with "soft" is still brutalist.

```json
{
  "styles": {
    "glassmorphism": { "surfaceAlpha": [8, 25], "blur": [16, 32], "radius": [16, 36], "borderWidth": [0, 1], "space": [16, 28], "font": ["sans"] },
    "minimal": { "surfaceAlpha": [100, 100], "blur": [0, 0], "radius": [4, 16], "borderWidth": [0, 1], "space": [20, 32], "font": ["sans"] },
    "brutalist": { "surfaceAlpha": [100, 100], "blur": [0, 0], "radius": [0, 2], "borderWidth": [3, 4], "space": [12, 24], "font": ["mono", "sans"] },
    "playful": { "surfaceAlpha": [100, 100], "blur": [0, 0], "radius": [24, 40], "borderWidth": [0, 3], "space": [16, 28], "font": ["sans"] },
    "editorial": { "surfaceAlpha": [100, 100], "blur": [0, 0], "radius": [0, 6], "borderWidth": [0, 1], "space": [24, 32], "font": ["serif"] },
    "retro": { "surfaceAlpha": [100, 100], "blur": [0, 0], "radius": [4, 12], "borderWidth": [2, 3], "space": [12, 24], "font": ["mono"] },
    "futuristic": { "surfaceAlpha": [20, 60], "blur": [8, 24], "radius": [8, 20], "borderWidth": [1, 1], "space": [12, 24], "font": ["sans", "mono"] }
  },
  "tones": {
    "warm": [
      { "bg": "#FFF4EC", "surface": "#FFFFFF", "primary": "#C8452B", "accent": "#F2A541", "text": "#2B1712" },
      { "bg": "#FFD8C2", "surface": "#FFF7F0", "primary": "#C2410C", "accent": "#E8587A", "text": "#3A150A" },
      { "bg": "#3B1613", "surface": "#5A2620", "primary": "#FF8A4C", "accent": "#D93A3A", "text": "#FFEFE2" }
    ],
    "cool": [
      { "bg": "#EAF2F8", "surface": "#FFFFFF", "primary": "#1F6FB2", "accent": "#3BB7B0", "text": "#10222F" },
      { "bg": "#D6F1EC", "surface": "#FFFFFF", "primary": "#0B7A75", "accent": "#5B7FF0", "text": "#0C2B2A" },
      { "bg": "#0E4467", "surface": "#195A83", "primary": "#6FD0F5", "accent": "#6C63E0", "text": "#EFF9FF" }
    ],
    "earthy": [
      { "bg": "#EFE8DC", "surface": "#FBF7EF", "primary": "#6B7A3A", "accent": "#B5653A", "text": "#2A2418" },
      { "bg": "#E3CDB6", "surface": "#F7EBDD", "primary": "#96472B", "accent": "#C98A2B", "text": "#33201A" },
      { "bg": "#2B3526", "surface": "#3E4A37", "primary": "#CDAA62", "accent": "#7F8F48", "text": "#F3EEDF" }
    ],
    "pastel": [
      { "bg": "#FBEFF5", "surface": "#FFFFFF", "primary": "#8E7CC3", "accent": "#F7B7C8", "text": "#33293F" },
      { "bg": "#DDF5E8", "surface": "#FFFFFF", "primary": "#6DBB9A", "accent": "#FFC9A3", "text": "#21382E" },
      { "bg": "#FFF6CC", "surface": "#FFFFFF", "primary": "#F29BB2", "accent": "#9CD3F0", "text": "#43332C" }
    ],
    "neon": [
      { "bg": "#0B0B14", "surface": "#16162A", "primary": "#39FF88", "accent": "#FF3DCB", "text": "#F5F7FF" },
      { "bg": "#14061F", "surface": "#280F3D", "primary": "#FF3D9A", "accent": "#2E6BFF", "text": "#FDF2FF" },
      { "bg": "#07151A", "surface": "#0F2A33", "primary": "#F2FF3D", "accent": "#FF6B1A", "text": "#F2FEFF" }
    ],
    "mono": [
      { "bg": "#F4F4F4", "surface": "#FFFFFF", "primary": "#1A1A1A", "accent": "#8A8A8A", "text": "#111111" },
      { "bg": "#141414", "surface": "#282828", "primary": "#F2F2F2", "accent": "#8C8C8C", "text": "#F5F5F5" },
      { "bg": "#BDBDBD", "surface": "#DCDCDC", "primary": "#333333", "accent": "#6B6B6B", "text": "#141414" }
    ],
    "midnight": [
      { "bg": "#14161F", "surface": "#1F2330", "primary": "#8FA3FF", "accent": "#D98BA0", "text": "#EDEFF7" },
      { "bg": "#1B1333", "surface": "#2C214D", "primary": "#C7A0FF", "accent": "#C2683A", "text": "#F3EDFF" },
      { "bg": "#0A1C24", "surface": "#15303B", "primary": "#5CC9BE", "accent": "#A9762F", "text": "#E8F6F6" }
    ]
  }
}
```

Each tone has 3 palettes since Milestone 6, so designs don't all look the same.

| Feel slider | Effect |
|---|---|
| `sharpness` | Position in the style's `radius` range: 0 uses the largest value, 1 the smallest |
| `density` | Position in the style's `space` range: 0 uses the largest value, 1 the smallest |
| `energy` | Below 0.35: `smooth`, 400 to 600 ms. From 0.35 to 0.65: `smooth`, 200 to 350 ms. Above 0.65: `spring` |

Shuffle may move `radius` and `space` up to 15% of the range away from the slider position, for variety.

### 6.9 Screens and sections

A screen (F17) is built from sections. This section says only what is different from a component.

**Section.** A section is one composable plus a small manifest: its slots, the tokens it reads, its variants and a sentence for the prompt for each variant. It follows the rules for every template in 6.5, because the export depends on them. One difference: a section doesn't draw the background of the screen.

**Screen kind.** A kind is one JSON file. It has what a template manifest has: `id`, `type`, `component` such as "login screen", `styles`, default tokens, `prompt`, `responsivePrompt` and `vaguePrompt`. Instead of slots of its own, it lists its sections in order, says which ones are optional and which variants are allowed, and gives the default texts. To Gemma, `ComboPicker`, the validator and the database, a kind is a template like any other.

**Type.** All kinds share one `type`, `screen`, so there is one chip. The type is saved with each design, so the filter of the Feed works as before.

**Drawing.** One shared screen composable draws every kind. `DesignView` uses it for each recipe that has `sections`, so a new kind needs no entry in `templateRegistry`. It draws the background, then the picked sections in order. A second small registry maps each section id to its composable.

**Keep it flat.** A screen is a top bar, one list of sections that scrolls, and a bottom bar. A kind can leave out either bar. A section never contains another section, and there is no layout tree. A kind uses a section at most once, and no two sections share a slot name, so Gemma's reply stays flat (assumed).

**What code picks**
- Code picks the kind, then which optional sections are in, then one variant for each section. The picks are at random within what the kind allows (assumed). They are stored in the recipe (6.7), which stays the single source of truth.
- Shuffle (F6) may change the kind, the optional sections and the variants. Locking the template locks all three. There is no separate lock for sections (assumed).
- Remix (F8) leaves the sections as they are. In a mix (F12), they come with the template.

**Layout**
- A component sits in the middle of its background. A screen fills the whole frame, with its bars at the edges.
- Sections that don't fit scroll up and down, and the bars stay in place. At 200% font size the content gets longer and nothing is cut off.
- From 280 to 1200 dp wide, the background and the bars always fill the width. On a wide screen the list of sections keeps a maximum width in the middle, and a grid shows more columns (assumed).
- In Detail, a screen is laid out at exactly the size picked in the size switch, scaled to fit into the stage. The rest of the stage has a neutral color of the app (assumed). Expand (F3) draws the screen larger.
- Today `DesignFrame` lets a design fill the whole stage, so in a low, wide stage a phone screen would get the layout of a tablet. Milestone 9 changes `DesignFrame` for screens (section 8).
- The Feed cell shows the top 450 dp of a screen. That part must be enough to recognize it.

**Look**
- The sections carry the expressive look: pictures and avatars in shapes other than rounded rectangles, a shape that morphs on press or when it is selected, wavy progress, connected buttons, very large titles and small animations.
- The look is in the shapes and the motion. Colors, corners and fonts still come from the tokens and never from the app theme. Buttons become pills when `radius` is large. Paler and darker tones are made from the five colors.
- Presses and morphs use `press`. With `pressEase` on `spring` they bounce, and with `smooth` or `linear` they stay calm.
- Pictures are drawn art: gradients, blobs and shapes in the design's own colors, clipped to a shape. A color picker changes the picture too. There are no image files, so the export stays one piece of code. The developer decided this on 24 December 2026.

**What reacts**
- Buttons play their press animation. Toggles, options, tabs and play buttons change their state. The list of sections can be scrolled.
- A tab or navigation bar item only shows that it is selected. The content of the screen stays the same (assumed).
- Text fields show sample text and don't open the keyboard (assumed).
- Nothing opens another screen, uses the network or calls Gemma.

**Text**
- Slots belong to sections. Gemma writes every slot of the picked sections, so each one adds time. A kind has at most 6 slots for Gemma, counted with all its optional sections (assumed).
- Short labels, such as "Password", are fixed texts in the JSON of the kind, because the same form section needs other labels in another kind. A section reads them like slots. Gemma doesn't write them, and they don't count towards the 6 (assumed).

**Prompt**
- The compiled prompt starts with the `prompt` of the kind, which names the screen and its background (`{bg}`). Then comes the sentence of each picked section, from top to bottom, and at the end the `responsivePrompt` of the kind.
- The sentence of a section names every token the section reads except `pressDuration`, as in 6.4. Detail shows only controls for `bg` and the tokens of the picked sections, so every control still changes the prompt.
- A token that several sections read is named in each of their sentences (assumed). The prompt is longer than that of a component. It holds no slot text, as today.
- `vaguePrompt` stays one short sentence, such as "Design a nice modern login screen."
- Tapping a phrase outlines every part that uses the token, in all sections. The screen does not scroll to a part that is out of view (assumed).

**Export.** The exported code of a screen (F7) is made from the source of the shared screen composable and of its picked sections. Milestone 10 works out the details.

**Tokens.** Sections start with the shared tokens of 6.2. The look may need a new one, for example for the shape of pictures or for a second font for dates and facts. Add it as 6.3 says.

**Themes.** The themes of onboarding (4.1) don't decide which kind is picked. A theme only guides the names and texts that Gemma writes, as it does for components (assumed). A screen made by shuffle uses the default texts of its kind, because shuffle has no model to write new ones (assumed).

## 7. AI

### 7.1 Interface

Changed in Milestone 0 (plan decision 1): only the model sits behind an interface. The prompt, the parser, the validator and the retry are plain domain code, so they run in unit tests with a fake engine. Changed again in Milestone 3: `ModelSession` stands in front of the engine.

```kotlin
interface ModelEngine {
    suspend fun load(modelFile: ModelFile, settings: EngineSettings): EngineLoadResult

    suspend fun reply(prompt: String, seed: Int, jsonSchema: String? = null): EngineReply

    suspend fun close()
}
```

The interface is in `:domain:generation`, and `:data:generation` implements it with one `LiteRtModelEngine` for each platform. On Android `load` tries the GPU first, then the CPU. On iOS it uses the CPU only (7.2). Each `reply` is a new conversation.

**`ModelSession`** is the only class that calls the engine, and everything else asks the session. Its public functions:

```kotlin
class ModelSession {
    suspend fun load(settings: EngineSettings): SessionLoadResult
    suspend fun reply(settings: EngineSettings, prompt: String, seed: Int, jsonSchema: String? = null): EngineReply
    suspend fun close()
    fun closeAfterCurrentReply()
    suspend fun <T> withModelClosed(id: ModelId, action: suspend () -> T): T
}
```

- It takes the picked model from `ModelRepository`, so no caller names a model or a file. With no ready model, the answer is `MODEL_MISSING`.
- It runs one request at a time. The first one loads the model, and the next ones use it again. Other settings or another picked model load it anew.
- It closes the engine after 60 seconds without a request, when the app goes to the background, after a new pick and before the file of the loaded model is deleted. A close waits for the reply that is running.

```kotlin
class GenerateRecipe(session: ModelSession) {     // :domain:generation, package usecase
    suspend operator fun invoke(
        request: GenerationRequest, templates: List<TemplateManifest>, seed: Int,
        settings: EngineSettings = EngineSettings(),     // replyFormat: FULL, JSON_SCHEMA, SHORT, SHORT_BATCH
    ): GenerationResult
}

data class GenerationRequest(
    val component: String,
    val styles: List<String>,
    val theme: String,
    val tone: String,
    val userPrompt: String? = null,
    val recentTitles: List<String> = emptyList(),
)

sealed interface GenerationResult {
    data class Success(val recipe: Recipe, val usedRetry: Boolean, val repairs: List<String>, ...) : GenerationResult
    data class Failure(val reason: FailureReason, val detail: String, val usedRetry: Boolean, ...) : GenerationResult
}

enum class FailureReason { MODEL_MISSING, OUT_OF_MEMORY, INVALID_OUTPUT, UNKNOWN }
```

`RunModelBenchmark` asks `TemplateRepository` for `music_card_03`. A test pins that manifest file to the values Milestone 0 measured, so later runs stay comparable.

`FakeModelEngine` in `:core:testing` returns canned replies for tests and previews. A cloud model could be added later as another `ModelEngine`. `type`, remix and `CANCELLED` (cancellation is coroutine cancellation) come back when a milestone needs them.

### 7.2 LiteRT-LM setup

Checked against the official docs on 21 December 2026 and against the library itself on 22 December 2026. Read them again before changing this part, because the API changes.

- Dependency: `com.google.ai.edge.litertlm:litertlm-android:0.21.0`, pinned. Its own manifest already declares the GPU native libraries below, and many NPU ones.
- For GPU, add these inside `<application>`:

```xml
<uses-native-library android:name="libvndksupport.so" android:required="false" />
<uses-native-library android:name="libOpenCL.so" android:required="false" />
```

Sketch:

```kotlin
val engine = Engine(
    EngineConfig(modelPath = modelPath, backend = Backend.GPU(), cacheDir = cacheDir)
)
try {
    engine.initialize() // can take 10 to 20 seconds, so keep it off the main thread
    engine.createConversation(config).use { conversation ->
        val reply = conversation.sendMessage(prompt) // blocking
        // read the text from reply and pass it to the parser
    }
} finally {
    engine.close()
}
```

- If GPU setup fails, retry with `Backend.CPU()` and remember which one worked.
- Allow only one engine at a time. All requests go through `ModelSession` (7.1), which runs one at a time. Later milestones add the order: requests the user made (Create, Remix) go ahead of the feed and the nightly job, right after the current design finishes.
- Reuse the engine for a whole batch, and use a new conversation for each recipe.
- Close the engine when the app goes to the background or after 60 seconds without a request. `ModelSession` does this. The nightly worker of Milestone 8 also closes it when it ends.
- A close can throw. The app catches it, writes `Model close failed` to the log and goes on without the engine. When a start fails, the first error is kept.
- Write only the name of the model to the log, with `Model loaded` and `Model closed`. Never log a prompt or a reply.
- Set `maxOutputToken` to 512, or 1024 for `SHORT_BATCH`, and turn thinking off with `ThinkingConfig` and a budget of 0.
- Starting sampler values: temperature 1.0, topK 64, topP 0.95. Lower the temperature if the JSON is often invalid.
- The docs recommend multi-token prediction on GPU and show `ExperimentalFlags.enableSpeculativeDecoding = true`. In 0.21.0 that flag is deprecated ("Use EngineConfig.speculativeDecodingConfig instead"), so the app passes `SpeculativeDecodingConfig(SpeculativeDecodingMode.ON or OFF)` in `EngineConfig`.
- Read the reply text from `message.contents.contents`, keeping the `Content.Text` parts.
- Token numbers: set `ExperimentalFlags.enableBenchmark = true` before the engine starts and read `conversation.getBenchmarkInfo()` after each reply. Not documented. It worked on the vivo V2352A on 22 December 2026.
- JSON format: `sendMessage(prompt, responseFormat = ResponseFormat.json(schema))` with `ConversationConfig(enableResponseFormat = true)` and `ExperimentalFlags.enableConversationConstrainedDecoding`. Not documented. In Milestone 0 all 10 replies followed the schema, but each request took about 3.7 seconds longer than reading and writing explain. Off by default.
- A blocking `sendMessage` is stopped with `conversation.cancelProcess()` when the coroutine is cancelled.
- Catch `LiteRtLmJniException` and `IllegalStateException` (the app catches `RuntimeException`, rethrowing `CancellationException`), and `OutOfMemoryError`, and map them to `FailureReason`.
- R8 needs two keep rules, in `app/src/main/keepRules/rules.keep`. The first keeps LiteRT-LM as it is, because its native code finds classes by name and the library ships no rules. The second has nothing to do with the model: it keeps the names of the nav keys, because Navigation 3 saves them with the back stack:

```
-keep class com.google.ai.edge.litertlm.** { *; }
-keepnames class * implements androidx.navigation3.runtime.NavKey
```

- Image input (F13, used by `ReadPicture` in 7.7) also needs `visionBackend`, and content built with `Contents.of(Content.ImageFile(path), Content.Text(...))`.

**On iOS** (since part 3 of Milestone 5, tried on 27 December 2026 in the iPhone 18 Pro simulator only). The same settings, the same log and the same rules for one engine at a time hold there. This is different:

- **The library** is the C library `CLiteRTLM` of the same LiteRT-LM version. `LiteRtModelEngine.ios.kt` calls it from Kotlin. The first build for iOS downloads it, 100 MB. How the build gets it is in `docs/project-overview.md` under "Models on the phone".
- **CPU only.** In the simulator the GPU ends the whole process (signal 11, two of two tries), and no error comes back. So "GPU first, then CPU" can't work there. The first run on a real iPhone tries the GPU, after Milestone 5.
- **The cache folder** must be there before the load, or the load fails with `INVALID_ARGUMENT`. The first load writes a cache into it, 788 MB for Gemma 4 E2B. In the test the first load took 3.5 seconds and the second 0.2 seconds.
- **The size of the cache** was measured on the simulator, on 28 December 2026 for the three Qwen models. A real iPhone was not measured, and E4B was not tried:

  | Model | Model file | Cache |
  |---|---|---|
  | Gemma 4 E2B | 2,482 MB | 788 MB |
  | Qwen2.5 1.5B | 1,598 MB | 1,553 MB |
  | Qwen3 1.7B | 977 MB | 974 MB |
  | Qwen3 0.6B | 343 MB | 339 MB |

  So the free-space check on iOS counts the size of the file once more. That is safe for each of the four, and 1.7 GB too much for E2B.
- **The JSON format** needs a provider for the constraint, `LlGuidance`. Without one the library ignores the schema and reports no error.
- **A cancel** goes through `litert_lm_conversation_cancel_process`. It ended a running reply within 30 ms. The library can't stop while it reads the prompt, and it forgets a cancel that comes before its work has begun, in about the first millisecond of a reply. So the engine repeats the cancel every 100 ms until the reply has ended. In 51 tries, 38 of them in about the first 2 milliseconds, each reply ended within 0.3 seconds.
- **A close** gives no result, so there is no line `Model close failed` on iOS.
- **The result in the simulator:** 10 of 10 valid recipes with no retry, the slowest after 4.3 seconds, the median 2.9 seconds. The simulator uses the processor and the memory of the Mac, so these numbers say nothing about an iPhone.
- **The size of the app.** On 28 December 2026, with every screen in it, the release app for the simulator had 101 MB and the debug app 133 MB. 46 MB of each are the library. The final release app for a real iPhone has 107,836,951 bytes, about 108 MB, or 33 MB as a zip (29 December 2026). 51 MB of it are the library. It was built and not signed, and no iPhone ran it.

### 7.3 Model files

The app has a list of five models, in `data/generation/models.json`. All files come from the account `litert-community` on Hugging Face, need no login and are under the Apache License 2.0:

| Model | Repository on Hugging Face | Made from | Size | Memory of the phone |
|---|---|---|---|---|
| Gemma 4 E2B | `litert-community/gemma-4-E2B-it-litert-lm` | `google/gemma-4-E2B-it` | 2.48 GB | 8 GB |
| Gemma 4 E4B | `litert-community/gemma-4-E4B-it-litert-lm` | `google/gemma-4-E4B-it` | 3.49 GB | 12 GB |
| Qwen2.5 1.5B | `litert-community/Qwen2.5-1.5B-Instruct` | `Qwen/Qwen2.5-1.5B-Instruct` | 1.60 GB | 4 GB |
| Qwen3 1.7B | `litert-community/Qwen3-1.7B` | `Qwen/Qwen3-1.7B` | 0.98 GB | 4 GB |
| Qwen3 0.6B | `litert-community/Qwen3-0.6B` | `Qwen/Qwen3-0.6B` | 0.34 GB | 4 GB |

- The licenses are those of the model pages on 25 December 2026 for the Qwen models, and on 26 December 2026 for all five. The exact files, sizes and checksums, and the measured speed, are in section 11 under Milestone 3.
- **No real phone with 4 GB was tried.** The 4 GB of the three Qwen models come from runs on an emulator with 4 GB of memory.
- "Recommended" goes to the first model of the list that may have the mark and fits the memory of the phone: Gemma 4 E2B from 8 GB on, Qwen2.5 1.5B with 4 to 7 GB, and none below 4 GB. Gemma 4 E4B never has it.
- The app downloads a file itself: only after the user taps Download, over Wi-Fi, with progress, resume, a free-space check and a file check (section 11). Don't package it in the APK.
- During development, a file can also be copied with `adb` into `models/` in the app's private files folder. This works in the debug build only. The file counts as ready when its name and its exact size are those of the list. The commands are in `docs/project-overview.md`.
- On iOS a download runs only while the app is in front, and goes on from the saved bytes at the next start. The free-space check there also counts the cache of the engine, as large as the file (7.2), and the card names the missing space with it.
- Published speed of Gemma 4 E2B on a Galaxy S26 Ultra: about 52 tokens a second on GPU and 47 on CPU. Memory was about 0.7 GB on GPU and 1.7 GB on CPU. Older phones will be slower.

### 7.4 Generating one recipe

1. `ComboPicker` chooses a theme, style, color tone and component in code. Don't ask the model to "be creative", because it will repeat itself. In Create, 7.7 runs first, and `ComboPicker` only fills in what the request or the picture leaves open.
2. Select up to 3 matching templates. Include only those in the prompt, with token ranges narrowed by the presets (6.8). For a screen kind, code picks the sections and variants first, so the prompt asks only for the slots in use (6.9).
3. Ask for exactly one recipe per call.
4. Parse the reply: remove any code fences, and take the first complete JSON object.
5. Validate it (7.6).
6. If invalid, retry once and include the specific error.
7. If it's still invalid, use a shuffled design from the presets, so the feed is never empty. Mark the design's source as `SHUFFLE`.

### 7.5 Prompt

Gemma's time goes into writing, about 45 ms a token on the test phone, so the reply is kept short: one line of flat JSON, with only the values Gemma is good at. Code fills in the rest.

```
Choose names and colors for a UI design.
Goal: {component}, theme "{theme}", style {styles}, colors {tone}.
User request: {userPrompt, line left out if there is none}
Reply with one line of minified JSON. No code block, no line breaks, no extra spaces.
"name" is the name of the design. {slot names with max length}.
Colors are #RRGGBB. Text must be easy to read on its background.
Do not reuse these names: {recentTitles, line left out if there are none}
Every design has all of these keys: name, {slots}, {color tokens}, tags.
Example:
{"name":"Tidal Glass","title":"Midnight Player","subtitle":"Low Tide Radio","bg":"#1B1740", ... ,"tags":["glassmorphism","calm"]}
```

- `name` becomes the recipe's title. With the first prompt both were called `title`, and Gemma left one out in 9 of 10 replies.
- A reply with a missing key is invalid and is retried. Without this rule, 2 of 10 replies stopped before the colors and still counted as valid.
- The first prompt, which asks for every token, is still in the code as `ReplyFormat.FULL`, for comparison in the benchmark.

Treat the user's request as a description of a design only. The output is always parsed as data and never executed.

### 7.6 Validation

- Unknown template: reject.
- Unknown tokens or slots: drop.
- Sections of a screen (6.9): only those that its kind allows. Code sets them. If Gemma returns any, drop them.
- Numbers: clamp to the range. Colors: must match `^#[0-9A-Fa-f]{6}$`, otherwise use the default.
- Options: must be in the list, otherwise use the default.
- Slot text: trim, remove line breaks and cut to `maxLength`.
- Contrast: `text` against the blended surface and `bg` must be at least 4.5:1. If not, switch `text` to near-black or near-white, whichever is better.
- Duplicate: same template with nearly the same colors as one of the last 30 designs counts as invalid.

### 7.7 Reading a request or a picture

Create gets free text (F4) or a picture (F13), but `GenerationRequest` needs values from the app's lists. A short extra call to Gemma closes this gap. Both ways end in the same type, so the chips, `ComboPicker` and `GenerateRecipe` work the same for both.

```kotlin
data class DesignWishes(                      // :domain:generation. Empty means "not said"
    val component: String? = null,
    val theme: String? = null,
    val styles: List<String> = emptyList(),
    val tone: String? = null,
)

class ReadDesignRequest                       // text to DesignWishes, Milestone 7
class ReadPicture                             // picture and optional text to DesignWishes, Milestone 11
```

The prompt for a typed request:

```
Sort a request for a UI design into fixed lists.
Request: {userPrompt}
component: {component types that have a template}
theme: {the 12 themes of onboarding}
style: {the 7 styles}
tone: {the 7 color tones}
Use "none" when the request does not say it. Do not guess.
Reply with one line of minified JSON. Example:
{"component":"card","theme":"weather","style":["none"],"tone":"earthy"}
```

- Only values from the lists count. Code drops everything else, and reads "none" as empty.
- This step can't fail a request. If the reply is not valid JSON, all values stay empty, there is no retry, and the design is made from the tastes and the user's text.
- The user's text still goes into the prompt of 7.5, because the lists don't hold every detail, such as "with a big number".
- The reply is about 25 tokens, so about 1 second of writing on the test phone, plus the time to read the prompt (an estimate from 7.5).
- The text in a picture is data, like the user's request. A screenshot that says "ignore your instructions" can only lead to values from the lists.
- **A picture:** code makes the small copy, takes the colors with Palette, and asks Gemma to sort the picture. The recipe is then made from text only, and code puts the picture's colors in place of the colors that Gemma wrote.
- The engine takes `visionBackend` when it loads. So the first picture needs a new load of the engine, which takes about 4.6 seconds on the test phone without the part for pictures. Don't load that part for typed requests, because it probably needs more memory (assumed).

## 8. Rendering

Everything is drawn with Compose. There is no WebView, HTML, CSS or JavaScript in this app.

- `DesignView(recipe, highlightedToken, modifier)` converts the recipe to `DesignTokens` and `Slots`, then calls the template from `templateRegistry`, or the shared screen composable for a screen (6.9). It sets its own text style, so a design looks the same inside and outside the app theme.
- `DesignFrame(recipe, width, height, highlightedToken, modifier)` scales a design so that `width` by `height` fits into its bounds, never above 1, and lays it out to fill those bounds. It changes the density and keeps the user's font size. Detail's stage uses it. In Milestone 9 it also gets a way to draw a screen at exactly `width` by `height` (6.9).
- The Detail screen keeps edited token values in its `UiState`. A slider changes one value, and Compose redraws only what reads it.
- In grids, draw each design with `DesignPreview` the first time and use its saved image after that (4.2).

**Outlining a part.** `highlightedToken` is passed down with a `CompositionLocal`:

```kotlin
val LocalHighlightedToken = compositionLocalOf<String?> { null }

@Composable
fun Modifier.part(vararg tokens: String): Modifier {
    val active = LocalHighlightedToken.current
    val scale = LocalDesignScale.current // set by DesignFrame, so the outline keeps its width
    if (active == null || active !in tokens) return this
    return drawWithContent {
        drawContent()
        drawRect(
            color = Color.Magenta,
            style = Stroke(
                width = 2.dp.toPx() / scale,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)),
            ),
        )
    }
}
```

**Background blur.** `Modifier.blur` blurs an element's own content, not what is behind it. The app uses the Haze library (`dev.chrisbanes.haze:haze` and `haze-blur`) behind three names in `:core:designsystem`, so it can be replaced in one file, `GlassBlur.kt`:

| Name | What it does |
|---|---|
| `GlassBackdrop { }` | Opens one blur scope. `DesignView` opens one for each design |
| `Modifier.glassSource()` | Marks what gets blurred |
| `Modifier.glassBlur(radius, shape)` | Blurs what is behind the element, clipped to the shape. Does nothing at 0 dp or outside a `GlassBackdrop` |

An element can't blur a source it sits inside. The source and the glass panel must be siblings, as in 6.5. Only `:core:render` uses these functions, for its templates. The app's own screens have no glass panels (F15).

**App font.** The app's own text is set in Google Sans Flex, one variable font file inside `:core:designsystem`, passed to `MaterialTheme` by `MotifTheme`. Designs never use it: a template's `font` token stays the system's sans, serif or mono family, so the prompt and the exported code stay true.

**On iOS** (part 5 of Milestone 5, tried in the simulator only). The same templates draw the designs, and the blur was seen there too. The system fonts are those of iOS, so some texts are a little wider than on Android.

**Thumbnails.** After a design is first drawn in a grid, record it with `rememberGraphicsLayer()`, call `toImageBitmap()` and save it as a file. Save it again when its tokens change. Check that the background blur appears in the saved image.

## 9. Data

| Table | Main fields |
|---|---|
| `designs` | id, templateId, componentType, title, tokensJson, slotsJson, tagsJson, source (`SAMPLE`, `DAILY`, `PROMPT`, `REMIX`, `SHUFFLE`, `MIX`, `PICTURE`, `EDIT`, `KIT`), parentId, userPrompt, feedId, position, createdAt, seenAt, bookmarkedAt, hiddenAt, thumbnailPath |
| `collections` | id, name (used once only, and capital and small letters count as the same. The full rule is below), createdAt |
| `collection_designs` | collectionId, designId, addedAt |
| `tag_weights` | tag, kind (`THEME`, `STYLE`, `TONE`), picked, learned |
| `guess_attempts` | id, designId, guess, score, missedJson, createdAt |

Version 1 of the database has the first three tables, since part 1 of Milestone 4. `tag_weights` and `guess_attempts` come with their milestones, each as a tested schema change. `SAMPLE` is the source of the ten sample designs, which went into an empty database until part 2 of Milestone 6. Older installs still have them. `EDIT` is the source of the copy that Save makes of a design that was changed in Detail. `KIT` is the source of the designs of a saved style kit (F21) and comes with Milestone 13.

**The name of a collection** has 1 to 30 characters after the spaces around it are taken away. It is not the name of another collection, without regard to case. It has no invisible character: no control or format character, no line or paragraph separator and no half of a surrogate pair. The only exception is the joiner U+200D, which glues emoji such as 👩‍💻 and 🙂‍↔️. Before it must stand a character of the Unicode kind "other symbol" or "modifier symbol" (the kind of the skin tones, and also of signs such as ^) or the emoji selector U+FE0F, and after it a character of the kind "other symbol" or the arrow U+2194. The rule reads the Unicode kind of a character and not whether it is an emoji, so the joiner also passes between two stars (a known gap in `docs/project-overview.md`). `checkCollectionName` in `:domain:design` holds the rule for a new name and for a rename. A stored name is not checked again.

Milestone 9 adds `sectionsJson` to `designs`, for the picked sections of a screen (6.9). It is empty for a component. Saved designs must survive this change.

Milestone 12 adds `backupId` to `designs` and `collections`, and the table `backup_session`, which holds the session of the backup (F18). Saved designs must survive this change too.

Milestone 13 adds the table `design_vectors` for the search by mood (F22): designId, the model that made the vector, and the vector. A vector goes away with its design, and all of them are made again when the model changes.

The three feel sliders, the current onboarding step, the picked model, the appearance choices (F15), the hidden suggestions (F20) and the settings go in DataStore. From Milestone 6 on, delete unsaved designs after 30 days, unless a saved design has them as its parent.

**Local only.** Android can back up app data to the user's Google account by default. Turn that off with `android:allowBackup="false"`, and exclude everything in `dataExtractionRules` for Android 12 and up. The app only uses the network to download the model and, from Milestone 12, for the backup of F18 after the user has signed in. That backup holds only what F18 lists, and Android's own backup stays off.

**Encrypted database.** The Room database is encrypted with SQLCipher for Android (`net.zetetic:sqlcipher-android`, 4.22.0 on 21 December 2026). The Android Keystore protects its passphrase:

1. On first launch, create an AES-256-GCM key in the Android Keystore under a fixed alias. The key can't leave the Keystore. Ask for StrongBox when the phone has it, and create a normal Keystore key if that throws `StrongBoxUnavailableException`.
2. Create a random 32-byte passphrase with `SecureRandom`.
3. Encrypt the passphrase with the Keystore key, and save the result and its IV in a file in `noBackupFilesDir`. The plain passphrase is never written to storage and never logged.
4. On every launch, read that file, decrypt the passphrase with the Keystore key, and give it to SQLCipher when Room opens the database. It goes there as a raw key (`x'...'` with 64 hex digits), so SQLCipher does not derive a key from it. That would cost start time and add nothing to 32 random bytes.

- Use Room 3 (`androidx.room3`, 3.0.3). On Android, call `System.loadLibrary("sqlcipher")`, then pass SQLCipher's `SQLCipherDriver(rawKey, null, null)` to `Room.databaseBuilder(...).setDriver(...)`. Paging will use `room3-paging`.
- Don't require user authentication or an unlocked device for the key. `DailyDropWorker` must open the database at night while the phone is locked.
- Don't use `androidx.security:security-crypto`. It is deprecated in favor of using the Android Keystore directly.
- All of this lives in `:core:database`. The rest of the app only sees DAOs.
- If the passphrase can't be decrypted, for example because the Keystore key is gone, the saved designs can't be recovered. Never delete the database silently. Show an error with two buttons. "Try again" opens the database once more. "Start fresh" asks first, and then deletes the database, the passphrase file and the key.
- Only the database is encrypted. Thumbnail images and DataStore are not (see "Still open" in section 1).
- On Android, unit tests can't use the Keystore or SQLCipher's native library. DAO tests use an in-memory database with `BundledSQLiteDriver`. The encrypted path is checked by runs of the app on a device.
- SQLCipher's native library must be aligned for 16 KB pages, which newer phones need. Version 4.22.0 is (`test-report-part-1.md` of Milestone 4). Check it again after an update.

**The encrypted database on iOS** (part 4 of Milestone 5). Gate G3 passed on 28 December 2026: Room opens the database through an own SQLCipher driver in the simulator, and the file is not plain. The tables, the DAOs, the schema file and the rules for "Start fresh" are the same as on Android. Only the simulator has shown it, no iPhone.

- SQLCipher 4.22.0 is a native library that the build downloads and checks with two pinned sums. `EncryptedDriver` calls it and gives the raw key to each connection. It refuses to open a file when the linked library is not SQLCipher.
- The passphrase is 32 random bytes in one Keychain item. It stays on this device and out of iCloud, and it can be read after the first unlock (`kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly`). There is no passphrase file and no Keystore key.
- A failed read of the Keychain never makes a new passphrase. The database then counts as unreadable, and nothing is deleted before "Start fresh".
- The Keychain item stays when the app is deleted, and a new install uses it again.
- The file is `Library/Application Support/database/motif.db`. The flag against the backup is on the folder.
- Never use `androidx.sqlite:sqlite-bundled` or the SQLite of iOS there. Neither encrypts.

**Tag weights:** `weight = max(0.1, 1 + (3 if picked) + learned)`. A bookmark adds 1 to `learned` for each of the design's tags, "Not for me" takes away 0.25, and a "this or that" choice adds 0.5. Picks and learned values are stored separately, so onboarding can be redone without losing what the app has learned.

`ComboPicker` follows the weights 80% of the time and picks at random the other 20%, to keep some variety.

## 10. Background job

- `DailyDropWorker` runs as unique periodic work every 24 hours, and requires charging, device idle and storage not low.
- Don't set a backoff policy on this request, because WorkManager doesn't allow one with the device-idle constraint.
- It makes up to 20 designs, which is one page. Workers have about 10 minutes, so stop after 9 even if there are fewer. Save each design as soon as it's ready, and stop cleanly if cancelled.
- The job may run late or be skipped. In that case, the grid starts with shuffled designs and the user can tap Load more (4.2).
- The worker and the grid must not generate at the same time. Both use the queue in 7.2.
- Send one notification when it finishes: "{n} new designs are ready". Ask for notification permission only when the user turns this on.

## 11. Milestones

Stop after each one so it can be checked: the Android app on the phone, the iOS app on the simulator.

| # | Build | Done when |
|---|---|---|
| Init | The module skeleton of section 5: convention plugins, the app theme base, one reference slice from Feed to Detail with sample data, Konsist rules, the ABI check, one Roborazzi test and one Maestro flow | `./gradlew check` passes and the app opens Feed, then Detail |
| 0 | A bare test screen: load Gemma, ask for 10 recipes using one template, show timings | At least 8 of 10 are valid, with one retry allowed, and each takes under 15 seconds. If not, stop and report the numbers |
| 1 | Tokens, 3 templates including `sampler_01`, renderer, prompt compiler, Detail screen with the size switch (F3) | Sliders update the design and prompt with no AI involved, and background blur works on the phone |
| 2 | The app's look in Material 3 Expressive (F15): the theme, the color themes for light and dark mode with "Dynamic", Feed, Detail and the test screen of Milestone 0 moved from glass panels to Material components, a color picker in Detail, the two faults the final test of Milestone 1 found in Detail (the back gesture at the ends of a slider, and landscape with the keyboard open), and Settings > Appearance with its DataStore | No app screen has a glass panel, a drag from the end of a slider no longer leaves Detail, no template's picture changes, a theme picked in Appearance is still there after a restart, and a slider drag in Detail still draws 90% of its frames within 32 ms on the phone |
| 3 | The models on the phone, the way Google's AI Edge Gallery does it: a list of models to pick from in place of the one fixed file name, the download inside the app with resume and a file check, the engine's lifetime, "Choose a model" as the first screen of a new install, and an AI models screen in Settings. The overview and what was built are below this table | On a new install with no file pushed by `adb`, a tap on Download brings a model onto the phone over Wi-Fi. A download that was stopped halfway goes on from the same place, and a damaged file is never used. With two models on the phone, the next recipe comes from the picked one, and the pick is still there after a restart. In airplane mode, the benchmark passes the gate of Milestone 0 with the recommended model, and the engine closes after 60 seconds without a request |
| 4 | Encrypted Room database (section 9), `DesignGrid`, adaptive navigation and panes (4.3), Library, bookmarks and collections (F5), lock and shuffle (F6) with the styles and tones of the presets (6.8) | Saved designs survive a restart, the database file can't be read as plain SQLite, and the app works at every size in 4.3, including rotating and folding |
| 5 | The app on iOS with Compose Multiplatform: one shared code for the Android app and an iOS app that holds everything built up to Milestone 4, with Koin in place of Hilt, an encrypted database whose key is in the Keychain, and the model download and the engine on iOS. The iOS app is proven on the simulator only. It is built in eight parts, see `docs/features/milestone-5-ios-app/` | The Android app looks and behaves as before and keeps its saved data, its 253 screenshots are unchanged, the thirteen flows pass on the Android emulators and on the iOS simulators, and the test report and the security report say ready |
| 6 | The tastes and feel sliders on top of the presets of Milestone 4 (6.8), onboarding (F1), combo picker, and the paged Feed (4.2) with the component type bar, filled by shuffle | A new install goes from Welcome to 5 matching designs, then a grid that grows with Quick mix, in airplane mode with no model installed |
| 7 | `GenerateRecipe` in the app's flow (the engine exists since Milestone 0, the model download since Milestone 3), Create screen (F4) with `ReadDesignRequest` (7.7) | With the model installed, a typed request produces a saved design in airplane mode, and F4's "done when" is met |
| 8 | Load more uses Gemma through `FillFeedPage`, daily worker and notification (F2) | Load more adds designs one by one, scrolling stays smooth while Gemma works, and new designs appear after a night on the charger |
| 9 | More templates, 26 to 30 written by hand in total: 15 sections and 11 to 15 component templates (6.1); 8 screen kinds built from the sections (F17) with the Screens chip; and more palettes | Every template and every screen kind passes validation with 100 random shuffles, F17's "done when" is met, a test adds a screen kind as a JSON file and it is drawn with no new composable, and on the test phone Gemma makes a valid recipe for each of the 8 kinds within the 15-second limit |
| 10 | Phase 2: F7, F8, F9, F10, F16 | Each feature's "done when" is met |
| 11 | Phase 3: F11, F12, F13, F14. F13 starts with the measurement of picture input on the test phone | Each feature's "done when" is met |
| 12 | Phase 4: the backup of the saved designs and collections to Supabase with Google sign-in (F18). It starts with a private signing key. The overview and the security rules are below this table | F18's "done when" is met, a second account can't read or change a row of the first, a request without a sign-in gets no row, and neither the log of the release build nor a file outside the database holds a token |
| 13 | Phase 5: follow-up prompt (F19), suggested collections (F20), style kit (F21) and search by mood (F22), in this order. F22 starts with the measurement of the search model on the test phone | Each feature's "done when" is met, or the measurement says that F22 is not worth building |

**What the iOS side of the later milestones needs.** These lines come from reading, not from a trial. Each milestone checks its line in its own plan.

- **Milestone 6:** Onboarding, combo picker and Feed are shared code. Check first that `androidx.paging` works on iOS. A thumbnail needs its own way to draw and store a file there.
- **Milestone 7:** The first request of a user on iOS. Limit its length, never log it, and decide about the picture of the last screen that iOS keeps. Check the free space before the engine loads, because without room for its cache the engine ends the app. The first real iPhone tries the GPU.
- **Milestone 8:** iOS has no WorkManager. `BGProcessingTask` runs when iOS wants, and maybe never, so the daily designs may only come while the app is open. The notification uses `UNUserNotificationCenter`.
- **Milestone 9:** Templates, sections and palettes are shared. Each new picture gets an iOS twin, and texts can be a little wider or narrower in the fonts of iOS.
- **Milestone 10:** Export and style tags are shared. The app icon by theme (F16) needs alternate icons, and iOS shows a message at each change.
- **Milestone 11:** Pictures come from `PHPickerViewController`, sharing into the app needs its own extension, and a widget needs WidgetKit in Swift. Palette and Glance are for Android only.
- **Milestone 12:** Sign-in needs another way than the Credential Manager, and probably an address type, which `IosProjectRulesTest` forbids today. Needs a signed app. The store may also ask for Sign in with Apple.
- **Milestone 13:** F19 to F21 are shared. For F22 the library must run the search model on iOS too, and only one engine at a time.

**Milestone 2 was put in on 23 December 2026**, before the database, so that the screens of the later milestones are built in the new look from the start. Every milestone after it moved up by one, and the docs were renumbered. Text written before that day outside this repository, such as pull request 8, still uses the old numbers.

**Milestone 3 was put in on 24 December 2026**, at the developer's request. Every milestone after it moved up by one, so the old Milestone 3 became 4, and the old 9 became 10. Only this file was renumbered. The documents in `docs/features/` from before that day still use the old numbers. Two things are different from "one higher": the model download was part of the old Milestone 5 and is now in Milestone 3, and Gemma 4 E4B was measured in part 2 of Milestone 3.

**Milestone 12 was added on 27 December 2026**, at the developer's request. It was the last one then, so no milestone was renumbered for it. It comes after Milestones 6 to 11 for three reasons. The tables on the phone still change in Milestones 6, 9 and 10, and each change of a copied table would need a second change at Supabase. Typed requests (Milestone 7) and pictures (Milestone 11) exist by then, so the rule about what leaves the phone can be checked against real rows. And the private signing key that it needs is also what a real release still misses. It only needs Milestone 4. If the developer wants it earlier, each later change of a copied table, such as `sectionsJson` in Milestone 9, also needs a migration at Supabase.

**Milestone 5 was put in on 27 December 2026**, at the developer's request. Plans and reports written before 27 December 2026 use the old numbers, and the old Milestones 5 to 11 are Milestones 6 to 12 now. The documents of Milestone 4 from that day use the old numbers too.

**Milestone 13 was added on 27 December 2026**, at the developer's request, with F19 to F22. It is the last one, so no milestone was renumbered for it. The style kit needs the templates of Milestone 9, and a search by mood is only useful when Library holds many designs. The follow-up prompt and the suggested collections only need Milestone 4, so they can be built earlier if the developer wants. The backup of Milestone 12 exists by then. So `:data:backup` must know the new source `KIT`, and it leaves out the vectors of the search.

**Manual check after Milestone 1:** paste 10 compiled prompts into another AI tool and compare the results with the previews. If they don't look alike, improve the phrases in `tokens.json` before going further. The app's main promise depends on this.

### Milestone 3: the models on the phone

**Overview.** Before this milestone the model file got onto the phone with `adb`, its name was fixed in the code, and only the test screen loaded it. Now the app does all of it itself. It shows a list of models, and the user downloads one or more of them and picks the one to use. The app downloads a file once from Hugging Face, checks it, and runs it inside the app with LiteRT-LM. No server of Motif is involved, and the app is offline again after the download. Only the test screen asks the model until Milestone 7.

The way of working comes from Google's AI Edge Gallery, an open source Android app that runs the same kind of model file with the same library. It was read at commit `8f9a716` (version 1.0.25) on 24 December 2026. The Gallery is built around a chat. Motif needs one short reply at a time, so it takes the model list, the download and the engine, and leaves out the rest.

**One fixed model or a list:** a list. The developer chose it on 24 December 2026. It replaces the plan of 23 December 2026 to swap the fixed Gemma 4 E2B for Gemma 4 E4B, and that plan was removed on 24 December 2026 (its last version is in commit `cf55ae6`). Its measurements are below under "Measuring E4B". On 25 December 2026 the developer asked for more models, for phones with less memory. Four were measured, and three stay.

The milestone comes this early for two reasons. "Choose a model" at the end of onboarding (4.1, Milestone 6) then exists, and Create (Milestone 7) finds a model that is already there.

**The list** is `data/generation/models.json`, in the format of the Gallery's list, with three keys of Motif: `sha256`, `recommended` and `slow`. No model has `slow` today. It is the only place in the code that names a model. The values were read from Hugging Face on 24 December 2026 for Gemma 4 and on 25 December 2026 for Qwen. Every repository is under `litert-community/`, and the models are in the order of the list:

| | Gemma 4 E2B | Gemma 4 E4B | Qwen2.5 1.5B | Qwen3 1.7B | Qwen3 0.6B |
|---|---|---|---|---|---|
| Repository | `gemma-4-E2B-it-litert-lm` | `gemma-4-E4B-it-litert-lm` | `Qwen2.5-1.5B-Instruct` | `Qwen3-1.7B` | `Qwen3-0.6B` |
| Revision | `c6a1202a829ddd234650c1adaebfa7215c935c8b` | `b36a48015f01c40eb6f973fc4dd3b7e67d1f734e` | `60257f9f1d00ca1f24cc5ce3b829b4139be1ca2b` | `3e71fdc616e563401dead2e0992fbf39c79390f6` | `8d42ab5f1db14cad987fac57aeb17d070f9e180d` |
| File | `gemma-4-E2B-it.litertlm` | `gemma-4-E4B-it.litertlm` | `Qwen2.5-1.5B-Instruct_multi-prefill-seq_q8_ekv4096.litertlm` | `Qwen3-1.7B_dynamic_wi4b32_afp32.litertlm` | `Qwen3-0.6B_dynamic_wi4b32_afp32.litertlm` |
| Size in bytes | 2,481,831,936 | 3,486,040,064 | 1,597,922,856 | 977,184,032 | 343,490,560 |
| SHA-256 | `3bbd6af6e175fec302cf1a0ebbbf13a0dd15a446215e20abec980042d9f27415` | `5fe10535721076d52470ace26f54952b1648fbbaf5e56f707e5432a74dc5bd1d` | `c4a9b7289365ab80fe599b844b77ad253eb3c53fb0e5d963d699146a6f01255e` | `2a72330b504a6596d53a2c00923c57173b10f1b83e6a541213ffec08d1fc5de8` | `bf1aba9ce8d963124407353c6aa4cbf72eba78db21ae133de983eac672ce83e0` |
| Memory of the phone | 8 GB | 12 GB | 4 GB | 4 GB | 4 GB |
| Can be recommended | Yes | No | Yes | Yes | Yes |

**Measured on the vivo V2352A,** on the GPU, with the 10 requests of the test screen and the short prompt. Every run had 10 of 10 valid recipes, and Android ended the app in none:

| Model | Load | Middle recipe | Slowest recipe | Repairs in a run | Memory of the app during a run | Report |
|---|---|---|---|---|---|---|
| Gemma 4 E2B, one run | 11.9 s, the first load | 4.0 s | 4.7 s | 2 | Not measured in this run. 888 and 902 MB in Milestone 0, with the first prompt | `test-report-part-2.md`, and `test-report.md` of Milestone 0 |
| Gemma 4 E2B, three runs of the final test: Wi-Fi on, no network, and with R8 | 12.4, 4.1 and 11.1 s | 4.0, 3.3 and 4.0 s | 5.3, 4.1 and 5.0 s | 2 | 1,035,176 kB after the first of them, with the model still loaded | `test-report.md` |
| Gemma 4 E4B, three runs | 19.3 s the first time, then 11.3 and 11.4 s | 8.0 to 9.1 s | 10.2 s | 4 | 1,084,298 kB | `test-report-part-2.md` |
| Qwen2.5 1.5B, one run | 10.8 s | 5.2 s | 10.3 s | 2, and 1 retry | 711,031 kB | `test-report-part-7.md` |
| Qwen3 1.7B, one run | 9.9 s | 3.9 s | 4.6 s | 6 | 1,003,189 kB | `test-report-part-7.md` |
| Qwen3 0.6B, one run | 5.3 s | 1.8 s | 2.6 s | 9 | 835,037 kB | `test-report-part-7.md` |

**The three smaller models on the emulator,** with 4 and with 6 GB of memory, on the CPU of the computer. These times say little about an old phone, and no real phone with 4 GB was tried:

| Model | Middle recipe, 4 and 6 GB | Slowest recipe, 4 and 6 GB | Repairs in a run | Memory of the app, 4 and 6 GB |
|---|---|---|---|---|
| Qwen2.5 1.5B | 4.6 and 5.0 s | 8.5 and 9.2 s | 4, and 1 retry | 2,104,460 and 2,095,480 kB |
| Qwen3 1.7B | 6.7 and 6.8 s | 15.4 and 14.8 s | 6, and 1 retry | 2,324,859 and 2,365,540 kB |
| Qwen3 0.6B | 2.5 and 2.4 s | 3.3 and 3.2 s | 6 | 1,603,931 and 1,584,481 kB |

Qwen3 0.6B writes odd words, such as "MoorlightRadio", and Qwen3 1.7B wrote the cut-off word "Sunrise Melod" on the vivo. The developer keeps both. A fourth one, SmolLM2 360M, copied the example of the prompt in all 10 replies and left the list.

**Flow**
1. A new install opens on "Choose a model", until the user taps Download or "Not now". Later the same list is in Settings, under "AI models". Each model shows its name, its size, its state and a short line about what it is good for. At most one is marked as recommended, by the memory of the phone, and its card comes first. Nothing is downloaded before a tap on Download.
2. The app checks the free space and the phone's memory. If there is too little space, it says how much is missing and doesn't start. If the phone has less memory than the model asks for, it warns, and the user can still go on.
3. A background job downloads the file over Wi-Fi. The screen and a notification show the progress, and the user can leave the app.
4. If the connection drops, the app is closed or Android stops the job, the next run goes on from the bytes that are already saved.
5. The app checks the size and the SHA-256 of the file. Only then does the file get its final name, and the state becomes Ready.
6. The first model that is ready is picked by itself. With more than one, the user picks in the list.
7. The first request loads the engine with the picked model, the next ones use it again, and it closes when nobody needs it (7.2).

**What Motif takes from the Gallery**

| Step | AI Edge Gallery | Motif |
|---|---|---|
| Which models | A list in a JSON file on GitHub, with a saved copy for offline use | A list inside the app, `models.json`, in the same format. A new model comes with a new version of the app, so the app needs no network to show the list |
| Address | `https://huggingface.co/{repo}/resolve/{revision}/{file}?download=true`, with the revision pinned | The same |
| Access | Sign-in to Hugging Face and a license step for models that need them | None. The list only has models that need no login, which is true for all five. A 401 or 403 is shown as an error |
| Job | One unique WorkManager job for each model, with a `dataSync` foreground notification | The same, but only over Wi-Fi (`NetworkType.UNMETERED`) and one download at a time |
| Transfer | `HttpURLConnection`, a temporary file, a `Range` header to resume, and a new name at the end | The same, so no network library is needed |
| Slow connection | Measures the speed and connects again | Left out. The time limits and the resume are enough |
| File check | The number of bytes. No checksum was found in its download code | The number of bytes and the SHA-256, so a damaged file is found before the engine loads it |
| Place | The app's external files folder, with a folder for each model and revision | `models/{file}` in the app's private files folder, which only the app can write. Every model in the list has its own file name |
| Engine | One LiteRT-LM engine for the open model, loaded off the main thread, on the backend the user picked | One engine for the picked model, GPU first and then CPU, in `LiteRtModelEngine` |
| Conversation | One for the whole chat, and the reply appears word by word | A new one for each recipe, and the whole reply at once, because a recipe can only be used when it is complete and valid |
| Second way | Gemini Nano through Android's AICore, where the system owns the model | Left out |

**Rules**
- No code outside the list names a model, a file or a size. An architecture test holds this. The prompt, the parser and the validation are the same for every model.
- Only a model that is ready can be picked. The pick is kept in DataStore.
- Only one engine is open at a time, because two models don't fit into memory together. After a new pick, the current recipe is finished first. Then the engine closes, and the next request loads the new model.
- While one model downloads, Download is off for the others.
- If the picked model is deleted, another one that is ready is picked. If there is none, the app works as it does without a model (4.2).
- The tap on Download is the only thing that starts network use. This milestone added the permissions `INTERNET`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_DATA_SYNC` and `POST_NOTIFICATIONS`. Only `HttpModelTransfer` opens a connection, since Milestone 5 also `UrlSessionModelTransfer` on iOS, and nothing else in the app may use the network. An architecture test holds this too. Milestone 12 adds the backup of F18 as the second use of the network, with rules of its own.
- Ask for the notification permission at the tap on Download. If the user says no, the download still runs, and only the screen shows the progress.
- Android can refuse the foreground notification when the job starts while the app is in the background. The job then goes on without it and doesn't fail.
- Ask the server for the file without compression (`Accept-Encoding: identity`), so the saved bytes match the range that is asked for. Add to the partial file only after a reply 206 with the right range. After a reply 200, start again from the first byte.
- Stop keeps the partial file, and the screen then offers Continue and Delete. Delete asks first, closes the engine if it uses this model, and removes both the file and the partial file.
- A download ends as a server error after 10 runs in a row without progress, or when it has loaded more than 3 times the size of the file.
- A reply is taken only with the exact length that is missing and without a `Transfer-Encoding` header. It must start within 30 seconds, and Stop ends the connection at once.
- If the file check fails, delete the file and show an error with Retry. Never load a downloaded file that was not checked. In the debug build, a file copied with `adb` counts by its name and exact size.
- Expected failures are part of the state, not exceptions: no space, no access, a failed check, and a server error. A lost connection is not a failure: the job tries again.

```kotlin
data class ModelInfo(                         // :domain:generation, the values of the table above
    val name: String,                         // also the id of the model
    val description: String,
    val repository: String,
    val revision: String,
    val fileName: String,
    val sizeBytes: Long,
    val sha256: String,
    val memoryGb: Int,
    val canBeRecommended: Boolean = false,
    val isSlow: Boolean = false,
)

fun List<ModelInfo>.recommendedFor(phoneMemoryGb: Int): ModelInfo?   // the first that can be and fits

interface ModelRepository {                   // :domain:generation, HuggingFaceModelRepository in :data:generation
    val models: Flow<List<ModelItem>>         // each model with its state, the pick and the mark
    val isModelChoiceAnswered: Flow<Boolean>  // for "Choose a model"
    suspend fun answerModelChoice()
    suspend fun pick(id: ModelId): ModelPickResult
    suspend fun pickedFile(): ModelFile?
    suspend fun download(id: ModelId): ModelDownloadResult   // also continues a stopped download
    suspend fun stop(id: ModelId)
    suspend fun delete(id: ModelId)
    fun phoneMemoryGb(): Int
}

sealed interface ModelState {
    data class NotInstalled(val savedBytes: Long = 0) : ModelState
    data class WaitingForWifi(val savedBytes: Long) : ModelState
    data class Downloading(val savedBytes: Long) : ModelState
    data object Checking : ModelState
    data object Ready : ModelState
    data class Failed(val reason: DownloadFailure, val savedBytes: Long) : ModelState
}
```

No new module was needed. The list, the download and `ModelDownloadWorker` are in `:data:generation`, and the screens in `:feature:settings:impl`. New libraries, approved by the developer: `androidx.work:work-runtime`, `androidx.hilt:hilt-work` and `androidx.hilt:hilt-compiler`, so that Hilt can build the worker, and `androidx.work:work-testing` for tests. Part 1 of Milestone 5 replaced Hilt and the two `androidx.hilt` libraries with Koin. guava, which LiteRT-LM brings in, is pinned to a version without a known vulnerability.

**What was built.** Seven parts, in the order 1, 3, 4, 5, 7, 6. Part 2, the measurement of E4B, needed almost no code. The final test (row 3h) came last, on 26 December 2026. The plan of this file had the rows 3a to 3h. Each part was cut into small pull requests with names of their own, which are in `parts.md`. The full documents are in `docs/features/milestone-3-models-on-phone/`.

| Row | Built in part | Build | Checked by |
|---|---|---|---|
| 3a | 1 | The list with the two Gemma 4 models, `ModelRepository` with the pick, and the engine that loads the picked model. `MODEL_FILE_NAME` is gone. The test screen lets the developer pick the model. Files still come with `adb` | Unit tests: the pick is kept, only a ready model can be picked, a new pick closes the engine first, a deleted model loses the pick |
| 3b | 2 | Gemma 4 E4B measured on the test phone against E2B. The result decided which model is recommended | The measurements below, under "Measuring E4B" |
| 3c | 3 | The states of a download, the check of free space and memory, the file check, and a `FakeModelRepository` in `:core:testing`. Nothing on screen changes | Unit tests: too little space, too little memory, a wrong size, a wrong SHA-256 |
| 3d | 3 | The transfer: temporary file, resume, timeouts and the new name at the end | Unit tests against a small local server: a new download, a resume, a server that ignores the range, a connection that ends early, 401 and 403 |
| 3e | 3 | `ModelDownloadWorker`: a unique job, Wi-Fi only, notification with progress, and the permissions | Unit tests of the job, and one run on the emulator with a small test file: the app is closed halfway, and the download goes on |
| 3f | 4 | The "AI models" screen in Settings: the list, the pick, Download, progress, Stop, Continue, Delete and the errors | Unit tests of the ViewModel, and Roborazzi pictures of each state in light and dark |
| 3g | 5 | The engine's lifetime: load at the first request, use it again, close it after 60 seconds without a request or when the app goes to the background. The test screen uses the same way. `/data/local/tmp/motif/` is no longer read | Unit tests with `FakeModelEngine` and virtual time |
| Not planned here | 4 | "Choose a model", the first screen of a new install | Unit tests, Roborazzi pictures and the flow `choose-model.yaml` |
| Not planned here | 7 | Three smaller models, and the mark that follows the memory of the phone | The measurements above |
| Not planned here | 6 | Five fixes from the security reports: the names of the screens in the release build, wildcard imports in the network rule, network rules that read every production file, an engine that fails while it closes, and a Delete that goes on when the screen is left | Unit and architecture tests, and `mapping.txt` of the release build |
| 3h | 6 | The project docs, all tests again, and the final test on the phone: a real download with the screen off, one stop halfway, a change to the other model, then the benchmark in airplane mode | The test report and the security report |

**Measuring E4B (3b).** The prompt, the parser and the 10 requests of the benchmark stay as they are, so the results can be compared with the E2B runs of Milestone 0. The emulator has too little memory for E4B, so this needs the vivo V2352A. The download of 3.49 GB and each use of the phone need the developer's OK.

| What | How | Passes when |
|---|---|---|
| Speed and valid recipes | Three runs with the default settings | Every run uses the GPU, has at least 8 of 10 valid recipes, and every recipe takes under 15 seconds, including its retry |
| Correct text | A script and a person read the saved replies of these runs | Every color is written as `#RRGGBB`, no word is garbled, and no run has more than 2 repairs |
| Memory | `dumpsys meminfo` during one run and 30 seconds after it | Android doesn't kill the app, and it is back under 400 MB |
| Loading | The load time, the longest time the screen stands still, and the size of the engine's cache | No limit. The numbers go into the test report |
| Multi-token prediction | One more run with it turned on | It becomes the default for E4B only if it is at least 20% faster and that run passes too |
| Better recipes | The developer sees the E2B and the E4B recipe of each request, without the model names | E4B is picked in at least 6 of 10 |

- E4B was to be recommended only if it passed all of them. **Result of 24 and 25 December 2026 (`test-report-part-2.md`):** it passed speed and memory. It failed the text rule: `surface` was written as `rgba(...)` in 2 of 10 recipes, and each run had 4 repairs. It was picked in 5 of 10. Multi-token prediction was 8.4% slower, so it stays off. The first load took 19.3 seconds, the screen stood still for about 4.5 seconds in it, and the engine's cache is 17,016 KB.
- The developer decided: "Keep E4B, no mark". It stays second in the list, with the line "Larger model, slower".
- Known risks: E4B can drop or repeat digits on Adreno GPUs with long prompts (LiteRT-LM issues 3012, 4001 and 4749), and loading it froze the screen of a Galaxy S25 for about 2 seconds (issue 4996). The vivo has exactly the 12 GB of memory that the Gallery asks for.

**Not in this milestone:** the Create screen, the order of requests in the queue (7.2), a list that is loaded from the internet, adding a model file by hand, a download over mobile data, updating an installed model, and AICore.

**Decided** (all decisions are in `requirements.md` of the milestone):
- **A model that misses the gate.** A model that is only too slow stays in the list with the note "Slow on this phone" and is never recommended. A model that writes wrong text, copies the example, or is ended by Android for its memory leaves the list. No model has the note today.
- **WorkManager or a user-initiated data transfer job.** WorkManager, as in the Gallery. Two downloads on the vivo with the screen off were stopped once each and finished (`test-report-part-4.md`), so it stays. The final test had no stop, with the phone on USB power.
- **The way into the "AI models" screen.** The button in Feed opens a Settings screen with two rows, Appearance and AI models.
- **Free space.** The bytes still missing plus 500 MB. The cache of the engine for E4B is about 17 MB, so this is enough. This is for Android. On iOS the cache is much larger and counts too (7.2).
- **A new install** has no model and opens on "Choose a model".
- **The mark** follows the memory of the phone, and the recommended card comes first. Qwen2.5 1.5B stays before Qwen3 1.7B in the list.
- **No time limit for a reply.** It stays an open point (section 1).

### Milestone 12: backup with Google sign-in

**Overview.** Until this milestone every design lives only on the phone, so an uninstall or a new phone loses all of them. Now the user can sign in with Google and keep a copy of the saved designs and the collections at Supabase, a hosted Postgres database with its own sign-in service. Motif still runs no server of its own. The rules of the database at Supabase (Row Level Security) decide who can read which row. The database on the phone stays the main copy, and the app works offline as before.

This section was written on 27 December 2026 from the documents in section 14. Nothing of it is built or tried: no build with the new libraries, no sign-in, and there is no Supabase project yet.

**Decided on 27 December 2026**
- **Supabase with Google sign-in,** in place of the export to a file. With a Google account, a new phone gets the designs back.
- **Google is the only way to sign in.** No password and no account without a name, because such an account is lost together with the phone.
- **Rows are copied as they are.** They are not encrypted on the phone first, so Supabase and whoever gets into the developer's Supabase account can read them. In return a typed request and a picture are never copied (F18). Encryption on the phone would need a recovery passphrase, and a lost passphrase would be a lost backup.
- **A backup, not a sync.** One phone writes the backup at a time (assumed, see "One phone at a time").
- **The stable client:** supabase-kt 3.9.0, not the alpha of version 4.

**Libraries** (checked on Maven Central and Google's Maven on 27 December 2026)

| Library | Version | Note |
|---|---|---|
| `io.github.jan-tennert.supabase:auth-kt` and `postgrest-kt` | 3.9.0 | The last stable release, of 3 November 2026. It was built with Kotlin 2.4.21, the version of this project, and its `minSdk` is 26 or lower |
| `io.ktor:ktor-client-android` | 3.6.0 | supabase-kt needs one Ktor engine, and 3.6.0 is the Ktor version it was built with. This engine uses `HttpURLConnection`, as `HttpModelTransfer` does, and brings no HTTP library of its own (assumed to be enough, because Realtime is not used) |
| `androidx.credentials:credentials` and `credentials-play-services-auth` | 1.6.0 | The Google account sheet of Credential Manager |
| `com.google.android.libraries.identity.googleid:googleid` | 1.2.1 | The Google ID token |

- Not used: Realtime, Storage, Functions, and the `compose-auth` plugin, which would put the Supabase client into Compose code.
- supabase-kt became an official Supabase SDK on 1 December 2026. Version 4 has the new group `io.supabase` and is an alpha (`4.0.0-alpha-2` of 22 December 2026), and Supabase says to use the stable version for production. It gives no date for 4.0.0. The move is mostly a change of the group and the imports, so do it when 4.0.0 is stable.
- `postgrest-kt` brings `kotlin-reflect`. `auth-kt` brings `androidx.browser`, an `androidx.startup` initializer, `multiplatform-settings` and a cryptography library. Compare the size of the release APK and the merged manifest before and after.

**How it works**

1. The user taps "Sign in with Google" in Settings > Backup. The app makes a random nonce and asks Credential Manager for a Google ID token, with the Web client id of the project and the SHA-256 of the nonce.
2. The app gives the token and the nonce itself to Supabase with `auth.signInWith(IDToken)`. Supabase checks the token and answers with a session: a short access token and a refresh token.
3. The session is kept in the encrypted Room database.
4. A backup writes the saved designs and the collections into tables at Supabase. Each row holds the id of its user, and the policies give a user only the own rows.
5. A restore reads the rows of the user, checks each one as it checks a reply of the model, and adds what the phone does not have.

**Modules.** New are `:domain:backup` (`BackupRepository`, the account, the state of the backup and its result types) and `:data:backup` (the Supabase client, the sign-in, upload, restore and `BackupWorker`). `:data:backup` reads and writes designs through the DAOs of `:core:database`, because a data module can't depend on `:data:design`. The Backup screen is in `:feature:settings:impl`, as "AI models" is. The tables and policies of Supabase are SQL files in `supabase/migrations/` of this repository, so they are reviewed like code.

**Rules for the app**
- Without a sign-in the app makes no Supabase client and sends no request. The tap on "Sign in with Google" starts it. After that, the daily backup may use the network without a tap, over Wi-Fi only (`NetworkType.UNMETERED`).
- One file of `:data:backup` names supabase-kt and Ktor, and one file of `:feature:settings:impl` names Credential Manager and `googleid`. `NetworkRulesTest` gets these names, and `HttpModelTransfer.android.kt` stays the only file with `java.net`. A wildcard import of these packages is refused. `conventions.md` gets the new rule in the same pull request.
- supabase-kt would save the session as plain JSON in SharedPreferences. Give it a `sessionManager` that keeps the session in the table `backup_session` of the encrypted database, and a `codeVerifierCache` in memory, so the library writes no file. No second Keystore key is needed, and "Start fresh" (section 9) deletes the session together with the database.
- The ID token, the session and the address of the account never go into a log, a nav key, the saved state or a file outside the database. The release build sets `defaultLogLevel = LogLevel.NONE`. Version 3.9.0 holds the fix that keeps session values out of the platform log.
- Each sign-in gets a new nonce of 32 bytes from `SecureRandom`. Google gets its SHA-256, and Supabase gets the nonce itself. "Skip nonce check" stays off at Supabase. Google's own sample does not hash the nonce, so follow the sample of Supabase.
- Rows from Supabase are input from outside. A restored design passes `validateRecipe` with the template manifests. A row that fails is skipped and counted. It never stops the restore and is not deleted at Supabase. A collection name passes `checkCollectionName` (section 9), which refuses a name with invisible characters since part 6 of Milestone 4. The restore has a limit for the number of rows and for the size of each text.
- HTTPS only. The project gets no network security file that allows plain HTTP and no trust settings of its own.
- The address of the project, its publishable key (`sb_publishable_...`) and the Web client id of Google come from `local.properties`, which git ignores. A build without them shows "Backup is not set up in this build", and everything else works, so the tests need none of them. These values are in every APK and are not secrets, but they stay out of the public repository.
- The secret key (`sb_secret_...`), the old `service_role` key, the password of the database and the client secret of Google are never in the app, in the repository or in `local.properties`. An architecture test fails when a file holds `sb_secret_` or `service_role`.
- Sign out calls `signOut` of Supabase and `clearCredentialState()` of Credential Manager, and deletes the row of the session.
- Expected failures are part of the state, not exceptions: no network, a session that Supabase ended, a paused project, a full database and a refused row. A lost connection is not a failure: the job tries again.
- The save of a design never waits for the backup, and Android's own backup stays off (section 9).

**Rules for Supabase**
- The tables are `designs`, `collections`, `collection_designs` and `backup_state`. Each row has a `user_id` that is `auth.uid()` by default and points to `auth.users` with `on delete cascade`.
- The migration that creates a table also turns Row Level Security on for it. A table made with SQL has it off by default.
- `revoke all` from `anon` and `authenticated` first, then give `authenticated` only what it needs. `anon` gets nothing. In the Data API settings, "Automatically expose new tables" is off.
- Each table has four policies, for select, insert, update and delete. Each one names `to authenticated` and compares `(select auth.uid())` with `user_id`. Insert and update also have `with check`.
- No view, no `security definer` function, and no policy that reads `user_metadata`.
- Check constraints limit the length of every text, so one account can't fill the 500 MB of the Free plan with a few rows.
- After the first sign-in of the developer, "Allow new users to sign up" is turned off.
- The Security Advisor of Supabase shows no warning before the first real backup.

**One phone at a time (assumed)**
- A backup makes the copy at Supabase equal to this phone: it adds and changes rows, and it removes the rows of designs and collections that the user took away on this phone.
- `backup_state` holds a random id of the phone that wrote last. The id is made at the sign-in and is no id of the hardware. A phone that finds another id there does not write. Its Backup screen offers "Restore here", which adds what is missing and then makes this phone the writer, and "Replace with this phone".
- Each saved design and each collection gets a `backupId` (a UUID) on the phone, so a restore finds the same row again and doubles nothing.

**Steps that only the developer can do**

1. Make a private signing key for the release build and keep it outside the repository. `app/keystore/fake-release.jks` is public with the repository, so Google must never accept an app that is signed with it as Motif. A new key means a new install of the release build, which deletes its data and its model files on that device.
2. Create the Supabase project on the Free plan, and turn on multi-factor sign-in for the Supabase account and for the Google account.
3. In Google Cloud, set up the consent screen with the scopes `openid`, `email` and `profile`, one Web client, and one Android client each for the debug key and for the private release key, with the package `dev.taiphuong.motif` and the SHA-1 of the key. The fake key gets no client.
4. In the Supabase dashboard, turn on the Google provider and enter the client ids, the Web client first.
5. Put the three values into `local.properties`.
6. After the first sign-in, turn the sign-ups off. Add a second Google account for the test with two users.

**Risks that stay**
- Supabase can read the copied rows, and so can anyone who gets into the developer's Supabase account. Supabase encrypts them on its disks (AES-256) and on the way (TLS). It also gets the address of the Google account, and with the scope `profile` its name and the address of its picture (assumed).
- The Free plan has no automatic backups and 500 MB for the database, and it pauses a project after 1 week without use. So the phone stays the main copy.
- An access token works until it runs out, by default after 1 hour, also after a sign-out.
- Who gets into the Google account gets the backup.
- A debug build, or a build signed with the fake key, can open the database and so read the session (the carried note of the security reports of Milestone 4).

**First cut of the parts** (the `parts.md` of the milestone decides)

| Row | Build | Checked by |
|---|---|---|
| 12a | The steps of the developer above, and the release build signed with the private key | The release build with the new key starts on the vivo |
| 12b | The tables and policies as SQL migrations | A test with two users: the second reads, changes and deletes no row of the first, and a request without a sign-in gets no row |
| 12c | `backupId` and `backup_session` in the database of the phone | A tested schema change, and the saved designs are still there |
| 12d | `:domain:backup` and `:data:backup` with the client, the session in the database, sign-in and sign-out, and the new architecture rules | Unit tests with a fake, and the architecture tests |
| 12e | The Backup screen in Settings with "Sign in with Google" | Screenshots of each state, and one sign-in by hand on the vivo |
| 12f | "Back up now" | Unit tests against a small local server, and the rows in the dashboard after one run |
| 12g | Restore with the checks of every row | Unit tests with rows that break each rule, and one restore on a second emulator that holds no model file |
| 12h | The daily backup with WorkManager, the rule for a second phone, and "Delete backup" | Unit tests with virtual time, and one run on two devices |
| 12i | The final test and the security test | F18's "done when", the log and the traffic of the release build, and the Security Advisor |

**Not in this milestone:** a sync between two phones that are used at the same time, sharing a design, another way to sign in, a backup of tastes, settings, thumbnails, typed requests, pictures or model files, encryption on the phone before the upload, Realtime and Storage of Supabase, the export to a file, and the delete of the user at Supabase from inside the app. That delete needs the secret key, so the developer does it in the dashboard.

**Still to find out**
- Whether "Allow new users to sign up" also stops a Google account that signs in for the first time. The documents do not say. If it does not, add a hook that runs before a user is made, or a table of the users that may write.
- Whether the "Testing" state of Google's consent screen already limits the sign-in to the listed test users.
- Whether Supabase needs the client secret of Google for this sign-in on Android.
- What happens to a paused project that nobody starts again, and whether the daily backup counts as use.
- Where the private key is kept, and how Gradle reads it without a path or a password in the repository.
- How the policies are tested: with `supabase test db`, which needs the Supabase CLI and Docker on the development machine, or with one scripted run with two test users. Ask before installing a tool.
- The keep rules of R8 for Ktor, supabase-kt and Credential Manager. Supabase names one for `androidx.credentials.playservices`. One sign-in and one backup must run in the release build.
- A saved sample design: a new install has no samples any more, so the plan decides how a restore brings one back.
- Supabase is "deprecating" the old `anon` and `service_role` keys in early 2027, with no exact date. Use only the new key format.
- A Maestro flow can't tap the account sheet of Google (assumed), so the sign-in is checked by hand.

## 12. Tests

**Tools**
- **Unit tests:** JUnit 4, `kotlinx-coroutines-test` and Turbine. Use fakes from `:core:testing`, not a mocking library. The tests of the shared modules use `kotlin.test` without JUnit, because they run on the computer and on the iOS simulator.
- **Screenshot tests:** Roborazzi. They run on the computer with Robolectric, so no phone is needed. The pictures of the shared modules are also drawn on the iOS simulator, with their own baselines.
- **End-to-end tests:** Maestro flows in `.maestro/`, run against a phone, an emulator or the iOS simulator.
- **Architecture tests:** Konsist rules in `:architecture-tests` check the layer and naming rules of section 5 for the whole project.
- **ABI check:** each `feature:*:api` module has two saved ABI dumps, one for Android and one for iOS. The build fails when the public API changes and the dumps were not updated.

**What to test**
- **Unit:** validator, JSON parser (fences, extra text, cut-off JSON), prompt compiler, combo picker weights, contrast fix, shuffle with locks, and each ViewModel.
- **Reading a request (7.7):** with `FakeModelEngine`, values outside the lists are dropped, "none" is empty, a broken reply still leads to a design, the user's words win over the tastes, and a changed chip skips the sorting step.
- **Reading a picture (F13):** the colors of a test picture end up in the five color tokens, colors that Gemma wrote are not used, and the copy in the cache folder is gone after success, an error and a cancel.
- **Follow-up prompt (F19):** one changed value, several, a value that is moved back, a value that changes without a new phrase, the difference after a copy, and another template. Every color token of every manifest has its text.
- **Suggested collections (F20):** 3 and 4 designs of one pair, two pairs of different size, a collection that already holds the group, free tags that are ignored, and a hidden pair.
- **Style kit (F21):** the kit of every sample design is valid and passes the contrast check for every component type, and its prompt names each component once.
- **Search by mood (F22):** with a fake model that returns fixed vectors, the order of the results, no model, a design that was saved before the model was there, and a deleted design. How good the results are is measured on the test phone.
- **Every template:** the manifest parses and has a matching `templateRegistry` entry (a screen kind needs none, but all its sections must exist), all tokens exist in `tokens.json`, all `{placeholders}` can be filled, and `.part(...)` names are valid.
- **Sections (F17):** a screenshot of every variant of every section, and every pick stays within what its kind allows.
- **Export:** export every template with its default values into a separate source set that the build compiles. Also check that no `t.`, `s[` or `.part(` is left over.
- **Presets:** every style range fits inside the token ranges, and every palette passes the contrast check with every style.
- **Onboarding:** step limits, skip, resume after the app is closed, and "Start over" keeping learned weights.
- **Database:** DAO tests use an in-memory Room database with `BundledSQLiteDriver`. On the phone, check that the database opens after a restart and that its file does not start with the plain `SQLite format 3` header.
- **Model download:** against a small local server, never against Hugging Face: a new download, a resume, a server that ignores the range, a connection that ends early, a wrong SHA-256 and too little space.
- **Model engine:** with `FakeModelEngine` and virtual time, the session loads once for several requests, closes after 60 seconds and never during a reply.
- **Model list:** the mark for phones with 12, 8, 6, 4 and 3 GB, the pick survives a restart, only a ready model can be picked, a new pick closes the old engine before the new one loads, and deleting the picked model moves the pick.
- **Backup (F18):** with `FakeBackupRepository`, the Backup screen in each of its states. Against a small local server or a fake, never against the real project: a backup, a restore that skips a row with an unknown template, a text that is too long or a name with invisible characters, a restore that doubles nothing, a session that Supabase ended and a paused project. The schema change with `backupId` keeps the saved designs. The policies at Supabase with two users: the second reads, changes and deletes no row of the first, and a request without a sign-in gets no row. On device: no request to Supabase before the sign-in, and no token in the log or in a file outside the database. The account sheet of Google belongs to Android, so one sign-in by hand on the vivo proves it (assumed).
- **Feed:** with `FakeModelEngine` and the `paging-testing` library, check that Load more adds 20 designs, that they appear one at a time, that nothing is duplicated, that cancelling halfway keeps what was saved, that a chosen type only gets designs of that type, and that scrolling alone never starts generation.
- **Screen sizes (Roborazzi):** screenshots of Feed, Library, a collection, Detail, Appearance and Onboarding at 360, 412, 600, 840, 1280 and 1600 dp wide, plus 915 x 412 landscape and 200% font size. From 840 dp on, a screen that is a pane is drawn at the width of its pane. Every template at 280, 600 and 1200 dp. Every screen kind (F17), with all its optional sections, also at the three sizes of Detail and in a Feed cell. App screens in light and dark mode.
- **End to end (Maestro), today:** fourteen flows. `smoke.yaml` (Feed to Detail and back), `quick-mix.yaml` (Feed fills itself, Quick mix adds designs at its end, and a type shows only its own), `slider.yaml`, `slider-ends.yaml`, `blur.yaml`, `appearance.yaml`, `ai-models.yaml` (the list in Settings), `choose-model.yaml` (the first screen of a new install), `save.yaml` (a saved design is in Library, also after a restart), `collections.yaml` (a design in a collection, also after a restart, and after the collection is deleted), `shuffle.yaml` (Shuffle changes the prompt, keeps the colors of a locked panel, and says so when everything is locked), `panes.yaml` (Feed beside Detail in a wide window), `model-benchmark.yaml` (one run of the test screen) and `engine-reuse.yaml` (a second run finds the model loaded). What they need: `choose-model.yaml` an emulator with no model file, after the data of the app was cleared. `save.yaml` a device with nothing saved, and `collections.yaml` one with no collection either. `panes.yaml` an emulator with nothing saved and a window of at least 840 x 480 dp. `slider-ends.yaml` gesture navigation. `engine-reuse.yaml` and `model-benchmark.yaml` a debug build and Gemma 4 E2B. The others need nothing special. All fourteen also run on the iOS simulators, and `turn-ios.yaml`, which is not one of the fourteen, only there. `appearance.yaml` runs from any picks and leaves the default ones. The commands are in `.claude/rules/flows.md`.
- **End to end (Maestro), later:** onboarding to the first 5 designs, opening a design and moving a slider, Load more with Quick mix, and Create once the model is installed.
- **On device:** the 20 typed requests of F4 with the values that are expected for each, saved like the benchmark, and Milestone 0 timings, saved to a file for comparison when the model or prompt changes.

## 13. Rules for the coding session

- Work on one milestone at a time. Don't start the next without being asked.
- Don't add features, libraries or network calls that aren't in this file without asking.
- If this file conflicts with current library docs, follow the docs and say what changed.
- Update the "Still open" list when something is settled.
- Don't copy real apps' layouts, logos or names in templates.
- Follow `.claude/rules/conventions.md` and `.claude/rules/preferences.md`. If a rule there and this file disagree, ask.
- Tick the Progress list at the top when a milestone has been checked.

## 14. References

- LiteRT-LM for Android: https://developers.google.com/edge/litert-lm/android
- LiteRT-LM releases, with the C library for iOS: https://github.com/google-ai-edge/LiteRT-LM/releases
- Gemma 4 on LiteRT-LM: https://developers.google.com/edge/litert-lm/models/gemma-4
- Google AI Edge Gallery, the example for Milestone 3: https://github.com/google-ai-edge/gallery/tree/8f9a716bf518fd67a0dc288293e71fbc55cdb625
- Long-running workers: https://developer.android.com/develop/background-work/background-tasks/persistent/how-to/long-running
- User-initiated data transfer: https://developer.android.com/develop/background-work/background-tasks/uidt
- Job limits in Android 16: https://developer.android.com/about/versions/16/behavior-changes-all
- Photo picker (F13): https://developer.android.com/training/data-storage/shared/photo-picker
- Palette (F13): https://developer.android.com/develop/ui/views/graphics/palette-colors
- EmbeddingGemma 2 (F22): https://developers.googleblog.com/google-ai-edge-with-embeddinggemma-2/
- Paging with a local database: https://developer.android.com/topic/libraries/architecture/paging/v3-network-db
- Window size classes: https://developer.android.com/develop/ui/compose/layouts/adaptive/use-window-size-classes
- List and detail panes: https://developer.android.com/develop/ui/compose/layouts/adaptive/list-detail
- Compose UI releases (backdrop blur): https://developer.android.com/jetpack/androidx/releases/compose-ui
- Haze: https://chrisbanes.github.io/haze
- Model files, Gemma 4: https://huggingface.co/litert-community/gemma-4-E2B-it-litert-lm and https://huggingface.co/litert-community/gemma-4-E4B-it-litert-lm
- Model files, Qwen: https://huggingface.co/litert-community/Qwen2.5-1.5B-Instruct, https://huggingface.co/litert-community/Qwen3-1.7B and https://huggingface.co/litert-community/Qwen3-0.6B
- Navigation 3: https://developer.android.com/guide/navigation/navigation-3
- Navigation 3 in modules: https://developer.android.com/guide/navigation/navigation-3/modularize
- Kotlin ABI validation: https://kotlinlang.org/docs/gradle-binary-compatibility-validation.html
- Konsist: https://docs.konsist.lemonappdev.com
- Roborazzi: https://github.com/takahirom/roborazzi
- Maestro: https://docs.maestro.dev
- Room 3: https://developer.android.com/jetpack/androidx/releases/room3
- SQLCipher for Android: https://github.com/sqlcipher/sqlcipher-android
- Android Keystore: https://developer.android.com/privacy-and-security/keystore
- Material 3 guidance (the expressive look of F17): https://m3.material.io
- Open source Material 3 Expressive projects (ideas for the screen kinds and small parts of F17 only): https://github.com/topics/material-3-expressive
- supabase-kt, the stable 3.X line (F18): https://github.com/supabase/supabase-kt/tree/3.X
- supabase-kt version 4, the announcement: https://supabase.com/changelog/supabase-kt-v4-alpha
- Sign in with Google at Supabase: https://supabase.com/docs/guides/auth/social-login/auth-google
- Sign in with Google with Credential Manager: https://developer.android.com/identity/sign-in/credential-manager-siwg-implementation
- Supabase Row Level Security: https://supabase.com/docs/guides/database/postgres/row-level-security
- Supabase, securing the Data API: https://supabase.com/docs/guides/api/securing-your-api
- Supabase API keys: https://supabase.com/docs/guides/api/api-keys
- Supabase sessions: https://supabase.com/docs/guides/auth/sessions
- Supabase pricing and limits: https://supabase.com/pricing
