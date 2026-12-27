# Milestone 4: saved designs, Library, panes, lock and shuffle

Status: Clarified

## Summary

Today the app shows 10 sample designs that live in memory. Nothing can be saved, the app has one screen at a time on every device, and a design can only be changed by hand in Detail.

After this milestone the designs live in an encrypted database on the phone. The user saves designs, puts them into collections and finds them again in a new Library screen. The app gets its main navigation: a bar at the bottom of a small window and a rail at the side of a larger one. On a wide window Feed or Library sits beside Detail. In Detail the user locks the values to keep and taps Shuffle to get new values for the rest.

It is for the developer, who is the app's only user. The brief is `docs/motif.md`: section 11 row 4, section 9 (data), 4.2 (grid), 4.3 (screen sizes), F5 and F6.

No screen of this milestone asks the model. Feed still shows the 10 sample designs, now read from the database. The paged Feed, the component type bar and the fill by shuffle are Milestone 5.

## Flow

Main path:

1. The user opens the app. Feed shows the designs in a grid of 4:5 cells, each with its title and a save button below. Below the content is a navigation bar with two destinations, Feed and Library.
2. The user taps the save button on a design. The button shows the saved state.
3. The user taps Library. "Saved" shows every saved design, the newest first, in the same grid as Feed. A row of chips above the grid filters them by tag.
4. The user long-presses a saved design, or opens it and taps "Add to collection". A sheet lists the collections. The user makes a new one, "Music app", and ticks it.
5. In Library, "Collections" shows "Music app" with the number of its designs. A tap opens the collection.
6. The user opens a design. In Detail each control has a lock, and the template has one that starts locked. The user locks the colors, leaves the rest open and taps Shuffle. The app picks one of the 7 styles at random, and corners, blur, spacing and font get values of that style. The colors stay. The design and the prompt update at once.
7. The user taps Save. The design on the screen is kept as a new saved design, and the design that was opened stays as it was.
8. The user closes the app and opens it again. The saved designs and the collections are still there.

Other paths:

- **Wide window (840 dp and wider):** the navigation is a rail. Feed or Library is the left pane and Detail the right pane. The first design is selected by itself, so Detail is never empty. A tap on another design shows it in the right pane.
- **Medium window (600 to 839 dp), or a window under 480 dp high:** a rail, one pane, and Detail opens full screen.
- **Rotating, folding, resizing:** the selected design, the edited values, the locks and the scroll position stay.
- **A foldable, half open on a table:** in Detail the design is on the top half and the controls are on the bottom half.
- **Nothing saved yet:** "Saved" and "Collections" each show an empty state that says how to fill it.
- **Unsave:** a second tap on the save button removes the mark. Given the design is in a collection, the app asks first, and then also takes it out of its collections.
- **A collection:** the user can rename it and delete it. Delete asks first. Its designs stay saved.
- **A name that can't be used:** an empty name, or the name of another collection, is refused with a message, and nothing is saved.
- **Shuffle with everything locked:** nothing changes, and the app says so.
- **Leaving Detail with changes that were not saved:** the changes are lost, as today.
- **The lock of the template is opened:** the next shuffle can pick another template of the same component type. The texts are then the defaults of that template.
- **A tag chip in "Saved":** only the saved designs with that tag show. "All" shows every saved design again.
- **The database can't be opened,** for example because the key in the Android Keystore is gone: the app's own code deletes nothing, and the database file and the passphrase file are kept. It shows an error with a "Try again" button and a "Start fresh" button. "Try again" opens the database once more. After a tap on "Start fresh" and a confirmation, the database, the passphrase file and the key are deleted, and the app starts with a new database.

## Acceptance criteria

The database:

- **AC-1** Given a new install, when the app starts, then it creates the database with the tables `designs`, `collections` and `collection_designs`, and puts the 10 sample designs into it once. Feed shows them in the same order as today.
- **AC-2** Given the database file of a running install, then its first 16 bytes are not `SQLite format 3` followed by a zero byte, and `sqlite3` on the computer can't read a copy of the file.
- **AC-3** Given the code, then the passphrase is 32 random bytes from `SecureRandom`. It is stored only encrypted, with its IV, in a file in `noBackupFilesDir`. The key is an AES-256-GCM key in the Android Keystore under a fixed alias, asked for with StrongBox first and without StrongBox when the phone has none. It needs no user authentication and no unlocked device. The plain passphrase is never written to storage and never logged.
- **AC-4** Given saved designs and collections, when the app is closed and opened again, and when the device is restarted, then they are still there.
- **AC-5** Given the passphrase file can't be decrypted or the database can't be opened, then the app's own code deletes nothing, the database file and the passphrase file are not deleted before "Start fresh" is confirmed, and the app shows an error screen with "Try again" and "Start fresh" in place of Feed. Given a tap on "Try again", then the app tries to open the database again, and it goes on to its first screen when the database can be read (decision 13). SQLite may copy its write-ahead log into the database file and remove the log and its index file as it closes the file. Given a tap on "Start fresh" and a confirmation, then the database, the passphrase file and the key are deleted, a new database with the sample designs is made, and Feed opens. The model files and the settings stay.
- **AC-6** Given the code, then only `:core:database` names Room's database class, SQLCipher and the Android Keystore, and only data modules use `:core:database`. An architecture test holds both.
- **AC-7** Given the release APK, then the native library of SQLCipher is aligned for 16 KB pages, and the app opens its database on the emulator, whose system image has 16 KB pages.
- **AC-8** Given the release build with R8, then the app opens its database, shows the designs, and saves one. `smoke.yaml` and the new save flow pass on it.
- **AC-9** Given the schema of the database, then its JSON file of version 1 is in the repository, so a later change can be tested against it.
- **AC-10** Given the merged manifest of the release build, then this milestone adds no permission. Backup stays off, and neither the database nor the passphrase file is in a backup.

Saving (F5):

- **AC-11** Given a design in a grid, when the user taps its save button, then the design is saved and the button shows the saved state by more than color. Given a second tap, then it is not saved any more.
- **AC-12** Given Detail with a design that was not changed, when the user taps Save, then that design is saved. Given a second tap, then it is not saved any more.
- **AC-13** Given Detail with changed values, when the user taps Save, then a new saved design with the values on the screen is stored, with the opened design as its parent. The opened design keeps its old values. Detail then shows the new design as saved.
- **AC-14** Given Library, then "Saved" shows every saved design in the grid of Feed, the last saved first. A tap opens the design in Detail. With no saved design it shows an empty state.
- **AC-50** Given a save, a removed save mark or a saved copy that can't be written, for example because the storage is full, then nothing is stored and the app goes on. Detail says that it couldn't save, and a cell of a grid keeps its mark. (Decision 15)
- **AC-15** Given a saved design that is in at least one collection, when the user removes the save mark, then the app asks first. Given a yes, then the design is not saved and is in no collection. Given a no, then nothing changes.

Collections (F5):

- **AC-16** Given "Add to collection" in Detail or after a long press on a grid cell, then a sheet lists every collection with a mark that says whether the design is in it, and a way to make a new collection. A tap on a collection puts the design in or takes it out. A design can be in several collections.
- **AC-17** Given a design that is not saved, when the user puts it into a collection, then it is saved too.
- **AC-18** Given a new name, then it is trimmed and must have 1 to 30 characters. An empty name, or the name of another collection without regard to case, is refused with a message, and nothing is stored.
- **AC-19** Given Library, then "Collections" shows every collection with its name and the number of its designs, the newest first. With no collection it shows an empty state.
- **AC-20** Given a collection, when the user opens it, then its designs show in the grid, the last added first. The user can rename the collection, take a design out, and delete the collection. Delete asks first, and its designs stay saved.
- **AC-51** Given a new name or a rename, when the trimmed name holds a control character, a format character, a line or paragraph separator or half of a surrogate pair, then it is refused with the message "This name has an invisible character.", and nothing is stored. One format character is allowed in one place: the joiner U+200D, when the character before it has the Unicode kind "other symbol" or "modifier symbol" (the kind of the five skin tones, and also of signs such as ^) or is the emoji selector U+FE0F, and the character after it has the kind "other symbol" or is the arrow U+2194. So an emoji that is glued from several, such as 👩‍💻 or 🙂‍↔️, can be in a name. The rule reads the Unicode kind of a character and not whether it is an emoji, so the joiner also passes between two symbols that are no emoji, such as two stars. (Decisions 46, 50 and 52)

Navigation and screen sizes (4.3):

- **AC-21** Given a window under 600 dp wide and at least 480 dp high, then the two destinations, Feed and Library, are in a bar at the bottom. Given any other window, then they are in a rail at the side. Create and Practice are not in it. The selected destination is marked by more than color.
- **AC-22** Given two destinations, when the user changes between them, then each one keeps its screens and its scroll position. Given Back on the first screen of Library, then Feed shows. Given Back on Feed, then the app closes.
- **AC-23** Given "Choose a model", the Settings screens, the test screen, the database error and a Detail that fills the window, then no bar and no rail shows.
- **AC-24** Given a window from 840 dp wide and at least 480 dp high, then Feed or Library is a left pane and Detail a right pane. The left pane is 400 dp wide with 2 columns from 840 dp, 600 dp with 3 columns from 1200 dp, and 800 dp with 4 columns from 1600 dp.
- **AC-25** Given two panes, then the first design of the grid is selected by itself and shows in Detail. Given a tap on another design, then Detail shows that one, and its cell is marked as selected by more than color. Given a grid with no design, then the right pane shows a short text in place of Detail.
- **AC-26** Given a window under 840 dp wide, or under 480 dp high, then there is one pane, the grid has at least 2 columns, and Detail opens full screen with a Back button.
- **AC-27** Given Detail, then it picks its layout from its own size, as today: side by side from 600 dp wide or under 480 dp high, else the design on top.
- **AC-28** Given a foldable that is half open with the fold level, then Detail shows the design above the fold and the controls below it, and no control sits on the fold.
- **AC-29** Given a turn of the device, a fold or a new window size, then the selected design, the changed values, the locks, the selected destination and the scroll position of the grid stay.
- **AC-30** Given the release build and an open Library or collection, when Android ends the process in the background and the app is opened again, then the same screen shows.
- **AC-31** Given Feed, Library, a collection and Detail at 360, 412, 600, 840, 1280 and 1600 dp wide, at 915 x 412 landscape and at 200% font size, in light and in dark mode, then no text or control is cut, and a screenshot test holds each picture.
- **AC-32** Given every new control, then it has at least 48 x 48 dp to the touch, and a test reads its name, role and state as a screen reader gets them.

Lock and shuffle (F6):

- **AC-33** Given Detail with a design, then every control has a lock, the template has a lock, and there is a Shuffle button that stays in view while the panels scroll and while the design is expanded. It does not show while the keyboard is open (decision 41). Every lock says its state by more than color. A lock only keeps a value from Shuffle: the control of a locked row still works.
- **AC-34** Given any set of locks, when the user taps Shuffle, then every locked token keeps its value, the template stays when it is locked, and every other token of the template gets a value that its range allows. A unit test runs 100 shuffles for each template with random locks.
- **AC-35** Given a shuffle, then its result passes the validation of recipes with no repair, and the text has a contrast of at least 4.5 to 1 on what is behind it. This also holds when `text`, `bg` or `surface` is locked, when a token that is not locked can reach it. When none can, the locked values stay and the contrast may be lower (decision 35). A text that is not locked and can't be read otherwise becomes black or white (decision 43).
- **AC-36** Given a shuffle, then the app picks one style and one color tone of `presets.json` at random, among the pairs of a style and a tone that keep the text readable (decision 38). Every token that is not locked and that the style names gets a value inside the range of that style. Every color that is not locked comes from one palette of the tone. A token that the style does not name keeps the range of the shared tokens.
- **AC-37** Given a shuffle, then the design and the prompt change at once, with no call to the model. It works in airplane mode with no model on the phone.
- **AC-38** Given a design that was just opened, then the lock of the template is on and every other lock is off. Given the lock of the template is off, then a shuffle can pick another template of the same component type, and the texts are then the defaults of that template. The pick is any template of the type, the current one too (decision 36).
- **AC-39** Given nothing can change, when the user taps Shuffle, then nothing changes and a message says that everything is locked. Nothing can change when every row that shows is locked, and the template is locked or is the only one of its type (decision 39).
- **AC-49** Given a panel of controls, then its heading has a lock. It is on when every row of the panel that shows is locked. A tap locks every row of the panel, or opens them all when it was on. (Decision 10)

Presets, the tag filter and the cell (added by the decisions):

- **AC-45** Given the app, then `presets.json` holds the 7 styles and the 7 color tones of section 6.8 of the brief, with their values. A unit test shows that every range of a style is inside the range of its shared token, that every option of a style is an option of its shared token, and that every palette has a text contrast of at least 4.5 to 1 with every style.
- **AC-46** Given "Saved" with at least one saved design, then a row of chips shows "All" and every tag that a saved design has, the tag with the most designs first. One chip is selected at a time, and "All" is the default. Given a selected tag, then only the saved designs with that tag show. Given the last design with the selected tag is no longer saved, then "All" is selected.
- **AC-47** Given a grid of Feed or Library, then every cell is 4:5, the design in it is laid out at 360 dp wide and scaled to the cell, and the title and the save button are below it. The grid has at least 2 columns in every window and more when cells of 180 dp fit. The type sticker of the card of Milestone 2 is gone (decision 11). A tap on a cell opens the design. A long press offers Save, or "Remove from saved", and "Add to collection". The design in a cell takes no touch.
- **AC-48** Given a shuffle that gave at least one value of a style, then the style tags of the design are replaced by the picked style. Given a shuffle that gave at least one color, then its tone tags are replaced by the picked tone. Every other tag stays. A design keeps at most 4 tags, the picked style and tone first (decision 40). So a saved copy is found under the tag of what it looks like.

Speed:

- **AC-40** Given the release build on the test phone, then a scroll of Feed and a drag of a slider in Detail each draw 90% of their frames within 32 ms, as before this milestone.
- **AC-41** Given the release build on the test phone, then the time from the start of the app to the first frame of Feed is measured before and after the database, and the test report holds both numbers.

The project:

- **AC-42** Given the code, then the new modules follow the layer rules, `./gradlew check` passes, and the rules of this milestone that code can check are architecture tests.
- **AC-43** Given the end of the milestone, then every unit, screenshot and architecture test and every flow ran again from scratch, a new flow saves a design and finds it in Library after a restart, and the existing flows pass with the navigation bar.
- **AC-44** Given the end of the milestone, then `docs/motif.md` (progress, "Still open"), `docs/project-overview.md` (modules, libraries, tests, known gaps) and `.claude/rules/conventions.md` (commands, shared components) say what was built.

## Constraints

- Everything stays on this phone. No account, no sync, no network use. `NetworkRulesTest` must still pass.
- Only the database is encrypted. DataStore is not (brief, "Still open").
- The plain passphrase is never stored and never logged. The key never needs the user or an unlocked device, because a later nightly job opens the database while the phone is locked (brief, section 9).
- A database that can't be opened is never deleted without the user's tap.
- Domain modules stay pure Kotlin. Room, SQLCipher and the Keystore are in `:core:database` only. Data modules can't depend on each other.
- Layouts are picked from the size of the window or the pane, never from the kind of device. The orientation is not locked.
- No glass panels on app screens. Colors and text styles come from the theme, and texts from string resources.
- `emulator-5554` holds the model file. No clear and no uninstall there. Tests that delete data run on `emulator-5556`.
- Every use of the vivo needs the developer's OK.

## Feasibility

**Verdict: feasible if** the two points marked "risk" below hold in the first build step of their part. Each has a fallback that stays inside the brief.

Checked on the official pages on 26 December 2026.

| Need | What we found | OK, risk or blocked |
|---|---|---|
| Room 3 | `androidx.room3` 3.0.3 is the stable version (9 September 2026). `Room.databaseBuilder<T>(context, name).setDriver(driver).build()`. A driver is required. It is KSP only, and the project has KSP 2.3.16. DAO functions must be `suspend` or return a `Flow` | OK |
| Schema file | The Gradle plugin `androidx.room3` writes it with `room3 { schemaDirectory(...) }` | OK |
| Encryption | SQLCipher for Android 4.22.0 (15 December 2026). Its README shows Room 3: `SQLCipherDriver(password, null, null)` passed to `setDriver`, after `System.loadLibrary("sqlcipher")`. It asks for `androidx.sqlite:sqlite:2.7.0`, API 23 and compileSdk 37. The project has minSdk 31 and compileSdk 37.1 | OK |
| The `androidx.sqlite` version of Room 3.0.3 next to the 2.7.0 of SQLCipher | Not on the pages | Not checked. The first build shows it |
| 16 KB pages | The SQLCipher pages don't name them. Release 4.19.1 added a "common-page-size linker flag". The emulator image here is `google_apis_playstore_ps16k`, so a library that is not aligned does not load there | Risk, checked by AC-7 in the first step |
| R8 | Room asks for `-keep class * extends androidx.room3.RoomDatabase { <init>(); }`. SQLCipher names no rule. Its native code may find Java classes by name, as LiteRT-LM does | Risk, checked by AC-8 early |
| DAO tests on the computer | The brief asks for an in-memory database with `BundledSQLiteDriver`. The pages don't say that `androidx.sqlite:sqlite-bundled` runs in the unit test of an Android module | Not checked. Fallback: the same tests with Robolectric and `AndroidSQLiteDriver` |
| Keystore | AES-GCM keys exist since API 23 and StrongBox since API 28. minSdk is 31. `InMemoryDesignRepository` is the only user of designs today, so there is no old data to move | OK |
| Backup | `allowBackup` is false, and the extraction rules leave out every folder (`app/src/main/AndroidManifest.xml`, `data_extraction_rules.xml`) | OK |
| Bar and rail | `NavigationSuiteScaffold` of `androidx.compose.material3:material3-adaptive-navigation-suite`. By default it shows a bar when the height is compact. The brief wants a rail there, so the app sets `layoutType` itself | OK |
| Window sizes | `currentWindowAdaptiveInfo(supportLargeAndXLargeWidth = true)`. Its breakpoints are those of the brief: 600, 840, 1200 and 1600 dp wide, 480 dp high. The release notes of 1.3.0 name a newer version of this function | OK, the name is checked at the build |
| Two panes | `androidx.compose.material3.adaptive:adaptive-navigation3` 1.3.0 (12 August 2026): `rememberListDetailSceneStrategy<NavKey>()`, passed to `NavDisplay`, with `ListDetailSceneStrategy.listPane(detailPlaceholder)` and `detailPane()` as metadata of an entry. It needs the opt-in `ExperimentalMaterial3AdaptiveApi` | OK. The opt-in needs a place that `ExperimentalRulesTest` allows |
| Pane widths of 400, 600 and 800 dp | The release notes say that the scene strategies take "metadata for setting the preferred width". The pages show no example | Risk. Fallback: an own small scene strategy, as the Navigation 3 guide shows one |
| A destination keeps its screens | Navigation 3 has no part for it. `Navigator` gets one back stack for each destination | OK, own code |
| Folded half open | The adaptive library reads the posture. The pages that were read show no example | Not checked. Detail gets the posture as a value, so screenshot tests don't need a device |
| A foldable to test on | The two emulators are not foldable. The system image for a third one is on the computer | OK. A new AVD is needed, see "Open questions" |
| Sample prompts | `SamplePromptsTest` reads the sample recipes of `:data:design`. They stay there, as the first content of the database | OK |

**New libraries, all named in the brief. They need the developer's approval:**

| Library | Version | For |
|---|---|---|
| `androidx.room3:room3-runtime`, `room3-compiler`, plugin `androidx.room3` | 3.0.3 | The database |
| `net.zetetic:sqlcipher-android` | 4.22.0 | Encryption |
| `androidx.sqlite:sqlite`, and `sqlite-bundled` for tests | 2.7.0, or what Room 3.0.3 brings | The driver interface and the tests |
| `androidx.compose.material3.adaptive:adaptive`, `adaptive-layout`, `adaptive-navigation3` | 1.3.0 | Window sizes and panes |
| `androidx.compose.material3:material3-adaptive-navigation-suite` | From the Compose BOM | Bar and rail |

Paging is not needed yet. It comes with the paged Feed in Milestone 5.

**New modules:** `:core:database`, `:core:ui` (`DesignGrid`), `:feature:library:api` and `:feature:library:impl`.

## Tech choices

| Decision | Options | Recommended | Why |
|---|---|---|---|
| Tables of version 1 | Only the three that are used; all five of section 9 | Only `designs`, `collections`, `collection_designs` | A table comes with the milestone that fills it. `tag_weights` is Milestone 5, `guess_attempts` Milestone 9. Each is a tested schema change |
| Columns of `designs` | Only what is used; all of section 9 | All of section 9 | The later milestones fill them. No change of this table before `sectionsJson` |
| Lists in Library | A `Flow` of a list; Paging | A `Flow` of a list | Library has few designs now. Paging comes with the paged Feed |
| Tokens, slots and tags in a row | JSON text with kotlinx-serialization; tables of their own | JSON text | The brief names `tokensJson`, `slotsJson`, `tagsJson`. The library is in the project |
| Panes | `ListDetailSceneStrategy`; an own scene strategy | `ListDetailSceneStrategy` | The brief names it. The own one is the fallback for the pane widths |
| Bar or rail | `NavigationSuiteScaffold` with an own `layoutType`; an own `Row` and `Column` | `NavigationSuiteScaffold` | The brief names it, and it is the Material way |
| Where the navigation lives | `:app`; `:core:navigation` | The bar and the scenes in `:app`, the back stacks in `Navigator` | The brief puts adaptive navigation into `:app`. `Navigator` already owns the back stack |
| Grid cell | The card of Milestone 2 with a save button; the 4:5 cell of the brief | The 4:5 cell of the brief (decision 6) | The developer chose it. `DesignPreview` goes into `:core:render`, as the brief says |
| Thumbnails | Now; with the paged Feed | With the paged Feed (decision 5) | The grids are small now. The column `thumbnailPath` exists and stays empty |
| Where shuffle gets its values | Presets now; the full ranges; move F6 | Presets now (decision 2) | `presets.json` and its reader are in `:data:design`, the types and the shuffle in `:domain:design` |

## Out of scope

- The paged Feed, the component type bar, Load more and Quick mix (Milestones 5 and 7).
- Onboarding, the taste profile, `ComboPicker` and tag weights (Milestone 5). So a save does not change a weight yet.
- "Not for me" (Milestone 5, with the tag weights).
- History, and a new feed for each day. They need "seen" designs, which come with the paged Feed.
- The delete of unsaved designs after 30 days. Without the fill by shuffle of Milestone 5 it would empty Feed.
- Create and Practice. No screen for them exists.
- Remix, mix and export.
- An undo of a shuffle. The developer said no on 26 December 2026: a lock is the way to keep a value.
- Thumbnail files (decision 5).
- The feel sliders and the taste profile in a shuffle. In this milestone a value is picked at random inside the range of the style. Milestone 5 adds the position by feel and the 15% of section 6.8.
- More than one palette for a tone. The brief asks for 3 to 5 before the end of Phase 1 (Milestone 8).
- Paging.
- Encryption of DataStore, and export to a file.
- A model call from any screen of this milestone.

## Assumptions

- The 10 sample designs are put into the database once, at its first start, in today's order. They get a source of their own, `SAMPLE`, which the brief's list does not have.
- Detail keeps changed values and locks while it is open and across a turn of the device, as today. They are not stored until Save. After Android ended the process, Detail shows the opened design without the changes.
- A copy that Save made is not part of Feed. It shows in Library.
- A copy that is no longer saved stays in the database and shows nowhere. The delete after 30 days of Milestone 5 removes it.
- A saved copy keeps the title of the design it came from.
- Locks are not stored. A design that is opened again starts with the default locks.
- A shuffle with an unlocked template stays inside the component type of the design.
- A collection name has at most 30 characters.
- Library has two views, "Saved" and "Collections", in one destination.
- A tap on the destination that is already selected goes to its first screen.
- The Settings button of Feed stays where it is.
- The tag filter works on "Saved" only, not inside a collection.
- Which tags count as style tags and tone tags (AC-48): the names of the styles and tones of `presets.json`.
- "Start fresh" deletes the designs and collections only. Model files and settings stay.
- The key path with StrongBox can only be seen on a real phone. The emulator shows the path without it.

## Open questions

None that would change what is built. Two are asked when their test comes:

- **A foldable emulator.** Answered on 26 December 2026: a third emulator is made (decision 18).
- **The vivo.** AC-40 and AC-41 need it once at the end, and the key with StrongBox can only be seen there. Answered on 27 December 2026: the phone is used once in part 6 (decisions 47 and 48).

## Decisions

All by the developer on 26 December 2026, in two rounds of questions.

1. **Save keeps a changed design as a new saved design,** with the opened design as its parent. The opened design is never changed, and nothing saved is ever overwritten. Changes that were not saved are lost when Detail is left. (AC-13)
2. **The presets come now.** This milestone adds the styles and color tones of `presets.json` (brief 6.8), and shuffle uses them. Milestone 5 adds the taste profile on top. (AC-36, AC-45)
3. **The bar and the rail have two destinations: Feed and Library.** Settings stays behind its button in Feed. Create and Practice join in their milestones. (AC-21)
4. **Library holds Saved and Collections, and Saved has a filter by tag.** History comes with the feed days of Milestone 5. (AC-14, AC-19, AC-46)
5. **Thumbnails come later, with the paged Feed.** Cells draw the live design.
6. **The grid cell is the 4:5 cell of the brief,** not the card of Milestone 2. It replaces the preview of 528 x 440 dp that `design.md` of Milestone 2 names. (AC-47)
7. **The lock of the template starts locked.** Every other lock starts open. (AC-38)
8. **No undo of a shuffle.**

From the design round on the same day (`design.md`):

9. **Shuffle is a floating button in Detail.** (AC-33)
10. **Each panel heading has a lock for all its rows,** next to the lock of each row. (AC-49)
11. **A collection is a row card with a sticker,** its name and the number of its designs. The type sticker of a grid cell is gone, and the save button takes its place. The second half is a proposal of `design.md` and is listed in its open points.

From the test of part 1, by the developer on 26 December 2026:

12. **AC-5 says what the app really keeps when the database can't be opened:** its own code deletes nothing, and the database file and the passphrase file are not deleted before "Start fresh" is confirmed. SQLite may copy its write-ahead log into the database file and remove the log and its index file. Before this decision AC-5 said "the app deletes nothing", and the test of part 1 saw the two log files go. The read-write try of the file stays. A read-only try was looked at and not built, because it can't roll back a journal that a killed app left, and it can't repair a file from a good log. A "Try again" button on the error screen was offered together with this change and is not built now. (AC-5, `plan-part-1.md`, "Changes to the plan")

From the plan of part 2, by the developer on 26 December 2026:

13. **The database error screen gets a "Try again" button and a softer text.** The screen can show for a database that the next start can read, and from part 2 on "Start fresh" deletes designs that the user saved. "Try again" opens the database once more. The text no longer says that the designs can't be brought back. (AC-5)
14. **A database that is damaged further inside stays a known gap.** The check at the start reads only the start of the file. A later read that fails is not caught. It was found by reading and never seen.
15. **A save that can't be written gives a message, not a crash.** Detail shows "Couldn't save" in a snackbar. A cell of Feed or Library keeps its mark. (AC-50)
16. **The long-press menu of a cell comes with part 4,** as `parts.md` says. AC-47 passes in part 2 without its sentence about the long press, and part 4 shows that sentence.

After the reports of part 2, by the developer on 26 December 2026:

17. **Two small flaws of part 2 are fixed in part 5,** not before. At 200% font size a long title in a cell breaks inside a word, at 360 and 412 dp wide (`test-report-part-2.md`, question 1). And `saveCopy` reads the stored component type with `ComponentType.valueOf`, which would crash on a name it does not know instead of answering `Failed` (`security-report-part-2.md`, note 3). Part 5 completes AC-31 and adds the template of a shuffle, so both are fixed there.

From the plan of part 3, by the developer on 26 December 2026:

18. **A third emulator, `Motif_Foldable`, shows the fold.** It has the profile `pixel_fold` and the system image that is on the computer. (AC-28)
19. **A design that the app selected stays open when the window gets small.** After a turn from two panes to one, Detail of the selected design fills the window, and Back shows the grid. It makes no difference who selected the design. (AC-25, AC-29)
20. **With two panes the selection only changes by a tap.** A selected design that is no longer saved, or that the tag filter hides, stays in the right pane, and no cell has the outline. "Pick a design" shows only when the grid is empty and nothing is selected. (AC-25)
21. **With two panes a tap on another design takes the place of the open one.** Back never walks through the designs that were looked at. Changes that were not saved are lost with the replaced design, as in decision 1. (AC-25)
22. **Back with two panes:** on Feed with its Detail the app closes, and on Library with its Detail Feed shows. The rail stays while Detail is the right pane. (AC-22, AC-23)

From the plan of part 4, by the developer on 26 December 2026:

23. **"Add to collection" in Detail keeps what the user sees.** Given changed values, the design on the screen is saved as a new design first, with the snackbar "Saved as a new design", and the sheet then opens for the new design. The copy exists also when the user ticks nothing. (AC-16, AC-17)
24. **"Saved" and "Collections" are two screens that replace each other.** A switch starts the other view fresh: the scroll position, the selected tag and an open Detail of "Saved" are gone. Back on either view shows Feed. "Collections" is never a pane and fills the window. (AC-19, AC-22)
25. **"Pick a design" waits.** The sticker and the text show only when the right pane is still empty after 500 ms. It answers question 2 of `test-report-part-3.md`. (AC-25)
26. **Back from a collection with two panes shows "Collections".** The collection and its Detail leave together, as Feed and its Detail do. The Back button of the collection does the same. (AC-22)
27. **The sheet "Add to collection" is a screen of Library,** with its own nav key that holds the id of the design. A collection that is made in the sheet is not ticked by itself. (AC-16)
28. **A design without a save mark is in no collection.** The data layer takes a design out of its collections whenever its save mark goes, and the UI asks first. A design that leaves its last collection stays saved. (AC-15, AC-17)
29. **Names are compared without regard to case for every letter,** not only for A to Z. A collection may be renamed to its own name in other letters. (AC-18)
30. **A collection that can't be written gives a message, not a crash.** The name dialog shows "Couldn't save." in its error line, and a row of the sheet keeps its mark. (AC-50)
31. **The sheet has no half stop.** It opens as high as its content, at most as high as the window, and one Back always closes it. The look on the emulator found that the first Back did nothing after a collection was made in the sheet, because Material moved the sheet to its half stop. (AC-16)
32. **The sheet may lie over "Saved as a new design".** In one pane the sheet of decision 23 covers the snackbar. The user sees the save mark turn on, and that is enough. (AC-17)
33. **A failed delete of a collection and a failed "Remove from this collection" say so.** The collection shows the snackbar "Couldn't delete" or "Couldn't remove", and nothing changes. (AC-50)

From the plan of part 5, by the developer on 27 December 2026:

34. **A grid keeps its place after a turn.** The test of part 3 saw Feed come back one row higher after a turn to landscape and back. Part 5 fixes it in `DesignGrid`, so also for "Saved" and a collection. It answers question 1 of `test-report-part-3.md`. (AC-29)
35. **A lock wins over the contrast rule.** A locked value never changes. Given locks with which no style and tone reach a text contrast of 4.5 to 1, for example a gray text on a gray background that the user set by hand and locked, then Shuffle takes the style and tone with the best contrast. (AC-34, AC-35)
36. **An open template lock picks any template of the same type,** the current one too. With two card templates the template stays in about half of the shuffles. (AC-38)
37. **The tick that is a moment late in the sheet "Add to collection" is accepted.** It ends by itself and the stored data is right. It answers question 1 of `test-report-part-4.md`. A known gap.
38. **The pick of a style and a tone is random among the pairs that keep the text readable.** Without a locked color every pair does, so the pick is then random among all 49. With a locked text on a dark design, most shuffles end in the dark tones. (AC-36)
39. **Shuffle changes only rows that show.** "Press duration" has no row while the press is a spring, so Shuffle leaves it alone then. "Everything is locked" shows when no row can change and the template is locked or is the only one of its type. (AC-34, AC-39)
40. **A design keeps at most 4 tags after a shuffle,** the limit of the validator. The picked style and tone come first, so a design with 4 other tags loses two of them. (AC-48)
41. **No Shuffle button while the keyboard is open.** It would lie over the hex field. (AC-33)
42. **A copy that is saved after a shuffle has the source `EDIT`,** as every copy that Detail makes. No screen reads the source yet.
43. **A text that can't be read after every try becomes pure black or white.** The near-black and near-white of the validator reach only about 4.2 to 1 on a middle gray. (AC-35)

From the build of part 5, by the developer on 27 December 2026:

44. **The title of a cell gets smaller down to 9 sp,** not only down to `labelSmall` (11 sp). With 11 sp two of the ten sample titles, "Quiet Orchard" and "Concrete Hour", still broke inside a word at 360 dp wide and 200% font size. At 200% a title of 9 sp shows as 18 sp. A word that is too long at 9 sp breaks as before. (Decision 17, AC-31)
45. **A title keeps two lines.** A title with more words than fit in two lines ends with an ellipsis, as before. No sample design has one.

From the plan of part 6, by the developer on 27 December 2026:

46. **A collection name refuses invisible characters.** These are control and format characters, line and paragraph separators, and half of a surrogate pair. So a zero width space, a mark or an override for the writing direction, a soft hyphen and a tab are refused. The joiner U+200D stays allowed between two symbols, which glues emoji (reworded by decision 50). It closes note 2 of `security-report-part-4.md` and answers question 2 of `test-report-part-4.md`. A letter that draws nothing, such as the Hangul filler U+3164, is still accepted: a known gap. A name that is stored already is not checked again. (AC-51)
47. **The vivo gets the release build signed with the debug key of the development machine.** It goes over the debug build that is on the phone, so nothing is uninstalled and the model files stay. The APK is the one of `assembleRelease` with another signature. (AC-40, AC-41)
48. **A test copy of the debug build shows the key of the database on the vivo.** It has three more lines, which write the security level of the key to the log. It is built in a scratch worktree and never committed, as the test copy of Milestone 3 was. (AC-3)
49. **Part 6 has three extras,** although `parts.md` planned no new code for it: the name rule of decision 46, a check in `shuffle.yaml` that Shuffle changed the prompt, and an `appearance.yaml` that sets its default picks itself. The check answers the weak spot that `test-report-part-5.md` names.
50. **AC-51 says "between two symbols", not "between two emoji".** The test report of the milestone failed AC-51 on that clause on 27 December 2026: the code accepts the joiner U+200D where the character before it is a symbol, a skin tone or the emoji selector U+FE0F and the one after it is a symbol, as `plan-part-6.md` describes it, so it also passes between two stars. The developer chose new words for the criterion over a table of emoji in the code, and over a rule that refuses every joiner. The code does not change. Two names that look the same because of it stay a known gap in `docs/project-overview.md`. (AC-51)
51. **The three rules that the test report missed are architecture tests.** Only `SheetScenes.kt` names `ModalBottomSheet`, in `:app` only `PaneScenes.kt` names a pane library, and only `CreateCollection` and `RenameCollection` call `checkCollectionName`. `conventions.md` asks for a test when code can check a rule, so this needed no decision of the developer. The flows do not run again for it, because no code of the app changes. (AC-42)
52. **The name rule also accepts the arrow U+2194 after the joiner, and AC-51 names both sides of the joiner.** The second test report failed AC-51 on 27 December 2026: the rule refused the emoji 🙂‍↔️, because Unicode counts its arrow as a mathematical symbol, and the words "between two symbols" of decision 50 did not say which kinds are meant. Of the 56 characters that the tester tried after a joiner, only this arrow was refused. The developer chose the fix in the code over new words only. So the code changes, and every check and all thirteen flows run again. The words of AC-51 name the Unicode kinds as the code reads them. So "modifier symbol" stands where the first words said "a skin tone": the security report found in its second round that the code accepts the whole kind there. (AC-51)
