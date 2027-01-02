# Motif

A personal app for Android and iOS. It generates interactive UI components for design inspiration and shows the prompt that would get each one from an AI tool. It runs offline with a model on the phone.

This is the brief. Build one milestone at a time, in order. Only 11 and 12 overlap (section 11). Rules: `.claude/rules/`. Modules, tests and known gaps: `docs/project-overview.md`. Finished milestones: `docs/history.md`.

## Progress

- [x] 0: Gemma speed and memory test
- [x] 1: tokens, templates, renderer, Detail
- [x] 2: Material 3 Expressive look, color themes, Appearance (F15)
- [x] 3: model list, download, engine lifetime
- [x] 4: encrypted database, grid, panes, Library, lock and shuffle (F5, F6)
- [x] 5: the app on iOS
- [x] 6: tastes, onboarding (F1), combo picker, paged Feed
- [x] 7: Gemma in the app's flow, Create (F4)
- [x] 8: Load more with Gemma, daily worker, notification (F2)
- [x] 9: components and screens that Gemma arranges (F17), reel (F23)
- [x] 10: F7, F8, F9, F10, F16
- [ ] 11: F11, F12, F13, F14
- [ ] 12: a new look for the app and for new designs, "Light Table"
- [ ] 13: backup with Google sign-in (F18)
- [ ] 14: F19, F20, F21, F22

## 1. Decisions

| Topic | Decision |
|---|---|
| Platform | Android and iOS from one shared code, Kotlin with Compose Multiplatform. iOS ran on the simulator only |
| Audience | Personal use, not in a store |
| Backend | None. From Milestone 13, an optional backup at Supabase (F18) |
| AI | A model on the phone through LiteRT-LM, picked from a list of five (7.3). "Gemma" here means the picked model. It fills in a template or arranges our blocks, and never writes code |
| Rendering | Handwritten Compose templates, and blocks from Milestone 9 on |
| Storage | Room encrypted with SQLCipher, and DataStore. OS backup is off |
| Dependency injection | Koin, without annotations |
| Navigation | Navigation 3 |
| App look | Calm, with a small cartoon touch, on Material 3. Light and dark, color themes (F15). From Milestone 12, "Light Table": `docs/features/redesign/design-system.md` |
| Tests | See "Testing strategy" in `docs/project-overview.md`. No end-to-end tests |
| Package | `dev.taiphuong.motif`, `minSdk` 31, iOS 18.0 |

**Do not build:** a WebView or HTML renderer, a server of our own, another sign-in than Google for the backup, a sharing feed, open-ended AI chat, or a cloud AI client.

**Still open**

- **Release key:** the release build is signed with the fake key in the repository. It needs a private key before anyone gets the app and before F18.
- **iPhone:** no real one was tried. The app has no signing team.
- **Small phones:** no real phone with 4 GB was tried.
- **Kotlin stays at 2.4.21,** not 2.5.0. Neither was tested by JetBrains with Xcode 27.3.
- **F13 and F22** each start with a measurement on the test phone.
- **Ask first** before encrypting DataStore or thumbnails, and before an export to a file.

Test phone: vivo V2352A (Snapdragon 8s Gen 3, 12 GB, Android 16).

## 2. How it works

1. The app ships handwritten **templates**, a composable and a JSON manifest each, and **blocks** from Milestone 9 on (6.9), described in Kotlin.
2. All templates share one set of **tokens**, such as `radius`, `primary` and `blur`.
3. Code picks theme, style, color tone and component from the user's tastes. In Create, the request comes first.
4. Gemma returns a **recipe**: template id or arranged blocks, token values, texts and tags.
5. The app validates the recipe, then draws it, writes its prompt and exports its code.

The recipe is the single source of truth. A slider changes a token, and design and prompt update without the AI.

## 3. Features

### Phase 1

**F1. Onboarding.** A short visual journey: themes, style, tone, feel, "this or that". Everything stays on the phone.
Done when: about a minute, can be skipped, continues where it was left, ends with 5 matching designs without a model.

**F2. Feed (AI).** A type bar, a grid with at least 2 columns, 20 designs a page (4.2). A page mixes screens and components. With a Gemma model, Load more arranges every design for its subject, and up to 20 designs are made each night the same way. A small model only fills the cards and buttons, and the other designs are ready-made. Saves and "Not for me" change the tag weights.
Done when: Load more adds the designs of Gemma one by one, a type filters grid and Load more, the grid is never empty, and only the end of Feed or of its reel coming near, a tap or the nightly job generates.

**F3. Interactive design and live prompt.** Built. Controls edit tokens, the prompt follows, a tap on a phrase outlines its part, a size switch shows phone, foldable and tablet.

**F4. Create (AI).** A text box, progress and cancel. The model first sorts the request into the app's lists (7.7), and four tiles show the type, theme, style and colors and can be changed. The user's words win over the tastes. A Gemma model makes a screen or any component, and a request without a type becomes a screen. A small model makes cards and buttons.
Done when: one valid design or a clear error with retry. Of 20 test requests, Gemma 4 E2B finds the right component in 18, and sorting takes under 3 seconds.

**F5. Bookmarks and collections.** Built. A design in a collection is saved, and one that loses its save mark leaves its collections after a question. Saving a changed design stores a copy.

**F6. Lock and shuffle.** Built. Each row, panel and the template has a lock. A lock wins over the contrast rule.

**F17. Designs that Gemma arranges (AI).** Any component or whole screen, such as a loader for a bakery or the buttons inside an elevator (6.9). Gemma picks the blocks, their order and grouping, and writes texts and colors. Code repairs the result and draws it with our own composables. Requirements: `docs/features/milestone-9-arranged-designs/`.
- About 30 blocks to show, touch and group. Code offers only those that fit the type.
- Feed mixes components and screens at random. Code draws type, subject, style and tone, and the tastes make some more likely.
- Ready-made arrangements for Feed without a model and for small models. Until Gemma arranges, also beside the cards and buttons that a model writes.
- The type bar has "Screens" and each type of component. A design can be pressed but opens and sends nothing.

Done when: 20 of 20 different screen requests give a screen and 16 show what the request is about, 18 of 20 components do, each looks right at the three sizes, and writing takes under 15 seconds.

**F23. Reel.** A tap on a design opens it in full screen, with name, Save and Prompt below. A swipe up or down shows the next or previous design of the same list. The controls of F3 stay hidden until a tap on "Customize".
Done when: one swipe moves by one design, a design always fits the page, and Back returns to the design shown last.

### Phase 2

- **F7. Code export.** Copy the design as standalone Kotlin or Swift (6.6). Done when every look and every template compiles.
- **F8. Remix (AI).** "Calmer" changes only tokens. Each remix is a new version with its parent.
- **F9. Guess the prompt (AI).** Built. The user writes the prompt of a design from Feed, and Practice shows which of its details the words name and which they leave out. A list of about 500 English phrases reads the guess offline. Gemma only adds details, each with the user's own words as proof, and code scores them.
- **F10. Vague vs specific.** A vague prompt beside the full one, with the details it leaves open.
- **F15. Appearance.** Built. Mode, and one theme each for light and dark: Lime Soda, Bubblegum, Tangerine, Blueberry or Dynamic. The app never competes with a design's colors. Milestone 12 moves it to the first page of Settings, and a theme then colors the page and small accents, no longer the buttons.
- **F16. App icon.** The "Sticker M" in the colors of one of the four themes, picked in Appearance apart from the themes. Android needs one `activity-alias` for each, switched when the user leaves the app.

  | Icon | Sticker | Background | M |
  |---|---|---|---|
  | Lime Soda | `#C9F16C` | `#FFB0C9` | `#141F00` |
  | Bubblegum | `#FFAFD1` | `#BBEDD9` | `#3D0025` |
  | Tangerine | `#FFB68B` | `#B7EDE5` | `#331200` |
  | Blueberry | `#B5C4FF` | `#FFB781` | `#00164D` |

### Phase 3

- **F11. Style glossary.** A tag opens a definition, its tokens and saved examples.
- **F12. Mix two designs.** Texts, layout and spacing of one. Colors, motion, corners, border, font, blur and see-through panels of the other.
- **F13. Picture to design (AI).** From the photo picker, the camera or the share sheet. Code picks the colors, Gemma sorts the picture (7.7). A screenshot only leads to our own templates and blocks. The small copy is deleted afterwards, and nothing leaves the phone.
- **F14. Home screen widgets (AI).** A typed request becomes a clock, date, month, weather, countdown, progress or quote widget on the home screen. The design of the day is one more. Weather comes from Open-Meteo for a typed city. Plan: `docs/features/milestone-11-widgets/`.
Done when: a typed clock widget shows the right minute on the home screen while Motif is closed, and only weather goes online.

### Phase 4

**F18. Backup with Google sign-in.** Optional, in Settings. Details in section 11.
- Copied: saved designs and collections. Never copied: typed requests, pictures, thumbnails, unsaved designs, tastes, guesses, settings, models.
- "Back up now", and once a day over Wi-Fi. "Restore" adds what is missing and doubles nothing. "Sign out" keeps the backup, "Delete backup" asks first.
- The database on the phone stays the main copy. Nothing waits for the network.

Done when: a second device gets the same designs and collections, a second account gets none, and an app that never signed in sends nothing.

### Phase 5

- **F19. Follow-up prompt.** After a change in Detail, "Changes only" writes the difference since the last copy. It compares phrases, not values. Each color token of a manifest gets a text that says what has the color.
- **F20. Suggested collections.** At least 4 saved designs with the same style and tone lead to one suggestion. "Not now" hides the pair for good.
- **F21. Style kit.** The tokens of one design on every component type, with one prompt for all. Saved as a collection with the source `KIT`. After Milestone 9.
- **F22. Search by mood (AI).** A second small model (candidate: EmbeddingGemma 2) compares a typed mood with saved designs. Vectors stay in the encrypted database. Not built when a tag filter finds the same.

## 4. Screens

Onboarding, Feed, Detail, Create, Library, Practice, Choose a model, Settings. The bar or rail has Feed, Create, Library and Practice.

### 4.1 Onboarding

| Step | Title | Pick |
|---|---|---|
| 1. Welcome | Designs that match your taste | Start or Skip |
| 2. Themes | What are you into? | 1 to 5 of music, travel, food, fitness, money, weather, nature, games, books, space, fashion, planning |
| 3. Style | Which of these do you like? | 1 to 3 of glassmorphism, minimal, brutalist, playful, editorial, retro, futuristic |
| 4. Color tone | Pick your colors | 1 to 3 of warm, cool, earthy, pastel, neon, mono, midnight |
| 5. Feel | How should it feel? | 3 sliders: Calm to Energetic, Soft to Sharp, Airy to Compact |
| 6. This or that | Which one do you prefer? | One of two designs, 5 times |
| 7. Your taste | Here's your taste | A summary and 5 designs |

"Choose a model" follows. The full spec is in `docs/features/milestone-6-onboarding-feed/`.

### 4.2 Main grid

Room holds the designs, Paging reads them, and only the end coming near, a tap or the nightly job makes more. There is no `RemoteMediator`.

- **Paging** (`RoomDesignRepository`): pages of 20, first read 40, `maxSize` 120, placeholders on. With 100 the app could crash at a write, and without placeholders a save moved the list.
- **Columns:** `AtLeastColumns`, never `GridCells.Adaptive`, which can drop to 1.
- **Cells:** 4:5, drawn at 360 x 450 dp and scaled. They don't react to touch inside the design.
- **Footer:** Quick mix adds 20 shuffled designs. With a model, 20 more come, those of Gemma one by one, as soon as fewer than 10 are left below the screen, with progress and Cancel. Load more is a button only after Cancel or a problem.
- **Never empty:** an empty Feed or type gets a shuffled page at once.
- **New designs come at the end,** so nothing moves while the user looks.
- **New day** (`StartNewDay`): the first opening on another date starts Feed again from the top. Seen designs (half visible for 1 second) move to Library > History, and shuffle fills up to 20 unseen ones. This never happens while the app is in use.

**Milestone 8, `FillFeedPage`:** plans the whole page first, generates one at a time and stores each at once. It uses shuffle on battery saver, and pauses in the background. Heat ends nothing, because the vivo reports it long before it feels hot.

### 4.3 Screen sizes

Layouts follow the window or pane, never the device type.

| Window | Navigation | Feed and Detail |
|---|---|---|
| Under 600 dp wide | Bar | One pane |
| 600 to 839 dp | Rail | One pane |
| 840, 1200, 1600 dp and up | Rail | Two panes, the grid 400, 600 or 800 dp wide |
| Under 480 dp high | Rail | One pane |

- Two panes select the first design by themselves.
- Detail puts design and controls side by side from 600 dp wide or under 480 dp high, from F23 on only after a tap on "Customize". On a half-open foldable the design is above the fold.
- A turn, fold or resize keeps selection, edits, locks and scroll position.
- Every template works from 280 to 1200 dp wide and at 200% font size.

## 5. Project structure

Modules in three layers: see `docs/project-overview.md` and `.claude/rules/conventions.md`. A module is created when a milestone first needs it. Planned: `domain/backup`, `data/backup`, `feature/widget`, `domain/widget`, `data/widget`.

## 6. Templates and recipes

### 6.1 Files

Templates are in `core/render/.../templates/`. Their JSON is in `data/design/assets/`: `templates/*.json`, `tokens.json` (ranges and wording), `presets.json` and `theme-texts.json`. A Gradle task turns the JSON into Kotlin constants.

Goal for the end of Phase 1: the three templates of today, and ready-made arrangements (6.9) for each type: card, button, input, toggle, navigation, list, chart, loader, date picker, empty state, screen.

### 6.2 Shared tokens

| Token | Range |
|---|---|
| `bg`, `surface`, `primary`, `accent`, `text` | `#RRGGBB` |
| `surfaceAlpha` | 5 to 100% |
| `radius`, `blur`, `space`, `borderWidth` | 0 to 40, 0 to 32, 8 to 32, 0 to 4 |
| `font` | `sans`, `serif`, `mono` |
| `pressEase` | `spring`, `smooth`, `linear` |
| `pressDuration` | 80 to 600 ms, without effect on `spring` |

A new token goes into this table, `tokens.json`, `sharedTokens` and `DesignTokens` together. Sizes are dp in the app and px in prompts.

### 6.3 Token values

`domain` holds raw values. `render` turns them into `DesignTokens`, the only thing a template sees.

### 6.4 Manifest

Example: `data/design/assets/templates/music_card_03.json`. The `prompt` names every token of the template except `pressDuration`, so each control changes the prompt. `responsivePrompt` is one sentence about how the design adapts.

### 6.5 Rules for every template

Example: `MusicCard03.kt`.

- Read tokens only as `t.name` and texts only as `s["name"]`.
- Each `.part(...)` is on its own line and names the tokens of that element.
- Only Foundation, Animation, Material 3, `glassBlur` and `glassSource`. The glass panel is a sibling of its source.
- State lives in `remember` inside the template.
- A `@Preview` with the defaults is in a separate file.

### 6.6 Code export

Each look of a block and each template has its own short piece of code in `:core:render`, once in Compose and once in SwiftUI. The exporter joins the pieces of a design and puts in its values and texts. Compose also gets its imports and the blur library when they are used. The tests compile every look, the SwiftUI ones only on a Mac.

### 6.7 Recipe

```json
{
  "template": "music_card_03",
  "title": "Tidal Glass",
  "slots": { "title": "Slow Harbor", "subtitle": "Evening Mix" },
  "tokens": { "bg": "#0E2A33", "primary": "#2FA8A0", "radius": 32 },
  "tags": ["glassmorphism", "calm", "ocean"]
}
```

Missing tokens use the template's defaults. An arranged design has `blocks` in place of a template and slots.

### 6.8 Taste presets

`presets.json` holds the token ranges of the 7 styles and 3 palettes for each of the 7 tones.

| Feel slider | Effect |
|---|---|
| `sharpness`, `density` | Position in the range of `radius` and `space`: 0 is the largest value, 1 the smallest |
| `energy` | Below 0.35: `smooth`, 400 to 600 ms. To 0.65: `smooth`, 200 to 350 ms. Above: `spring` |

New designs may move `radius` and `space` by up to 15% of the range. Shuffle in Detail ignores the sliders.

### 6.9 Blocks and arrangements (Milestone 9)

- A **block** is a composable and its description in Kotlin: its values, a few looks with a prompt sentence each, and a height. An **arrangement** is the ordered list of blocks of one design. Blocks can stand side by side or on a panel, but a panel holds no other panel.
- Gemma writes one short line for each block, such as `big: 2.4 m | High tide`, at most 14. JSON with nesting broke too often.
- `ArrangeDesign` asks Gemma, for Create, Load more and the night. For a screen it first names 2 to 5 parts, a component skips that. Then it writes the lines with only these blocks, after two ready-made examples of the same type. The reply begins with a name, otherwise Gemma repeats the design.
- Code picks the subject (Feed), the offered blocks and the looks. Gemma repeats itself when it invents subjects. Create without a wished tone takes Gemma's five colors, everything else a palette.
- At most 220 tokens for a screen, 110 for a component, 40 for the parts. `canArrange` in `models.json` says which models do this.
- Broken lines are dropped, and numbers and colors repaired. What doesn't fit on a page of 360 x 740 dp is left out from the end, once, before the design is stored. Other sizes scale it.
- Shuffle and the controls change tokens and looks, never the arrangement. So these designs have no template lock (F6).
- Screens have the type `screen`. Feed shows the top 450 dp, drawn at 360 x 740 dp.
- Look: shapes, morphs, wavy progress and large titles. Colors, corners and fonts come from the tokens. Pictures are an emoji on a shape.
- The prompt is one sentence for the type and subject, then one for each block in its order, then `responsivePrompt`.

## 7. AI

### 7.1 Interface

`ModelEngine` (`load`, `reply`, `close`) is the only interface. `ModelSession` is the only class that calls it: one request at a time, the picked model, and a close after 60 seconds, in the background, after a new pick and before a delete. A reply gets 60 seconds. If the engine has not stopped 10 seconds after that or after a cancel, requests fail until the reply ends or the app restarts. Prompt, parser, validator and retry are plain domain code.

### 7.2 LiteRT-LM

- Android tries the GPU, then the CPU. The GPU library is our own build (`litert-gpu/`), because Google's freezes the screen for about 1.6 seconds while a model loads. iOS uses the CPU only, because the GPU ends the process in the simulator, and the GPU of a real iPhone was not tried.
- A new conversation for each recipe. `maxOutputToken` 512, less for an arranged design (6.9), thinking off, temperature 1.0, topK 64, topP 0.95. Multi-token prediction and JSON schema are off, because both were slower.
- Log only `Model loaded`, `Model closed` and `Model close failed` with the model's name. Never a prompt or a reply. A release build drops the log of Paging, which would write typed text.
- Requests of the user go before Load more and before the nightly job. Load more waits while the app is in the background, the nightly job does not.
- On the CPU the engine writes a cache, at most about as large as the model. `models.json` has its size. A start on the CPU without room for it fails. On iOS it is in `Library/Caches/engine`, which the system may empty, and the free-space check of a download counts it. iOS repeats a cancel until the reply ends, because the library can miss an early one.
- Picture input (F13) needs `visionBackend` and so a new load.

### 7.3 Models

`data/generation/models.json` is the only place that names a model. All files are from `litert-community` on Hugging Face, Apache 2.0, without a login.

| Model | Size | Phone memory | Slowest recipe on the vivo |
|---|---|---|---|
| Gemma 4 E2B | 2.48 GB | 8 GB | 5.3 s |
| Gemma 4 E4B | 3.49 GB | 12 GB, never recommended | 10.2 s |
| Qwen2.5 1.5B | 1.60 GB | 4 GB | 10.3 s |
| Qwen3 1.7B | 0.98 GB | 4 GB | 4.6 s |
| Qwen3 0.6B | 0.34 GB | 4 GB | 2.6 s |

- "Recommended" goes to the first one that may have it and fits the phone.
- A download needs a tap and Wi-Fi, resumes, and is checked by size and SHA-256 before it gets its name.
- Gate for a new model: 8 of 10 valid recipes, each under 15 seconds.

### 7.4 Generating one recipe

For a template, so only with a small model, and for the few templates in Feed. An arranged design is in 6.9.

1. `ComboPicker` picks theme, style, tone and component. Create fills in only what the request leaves open.
2. Code picks one matching template. It goes into the prompt, with ranges narrowed by the presets.
3. One recipe for each call. Parse the first complete JSON object and validate it.
4. If invalid, retry once with the error. If still invalid, use a shuffled design. Create shows an error instead.

### 7.5 Prompt

Writing costs about 45 ms a token, so the reply for a template is one line of flat JSON with names, texts, colors and tags. Every key is required. The user's request is data and never executed.

### 7.6 Validation

- Unknown template: reject. Unknown tokens, slots or blocks: drop.
- Numbers are clamped, wrong colors and options get the default, texts are trimmed and cut.
- `text` needs 4.5:1 against the blended surface and `bg`, otherwise near-black or near-white. In colors that Gemma picks it needs 9:1, and code moves `bg` and `surface` for that.
- From Milestone 8, same template and nearly the same colors as one of the last 30 designs of Feed: invalid for Load more.

### 7.7 Reading a request or a picture

A short call sorts it into `DesignWishes(component, theme, styles, tone)`, with "none" for what is not said. Values outside the lists are dropped. It can't fail a request: a broken reply means empty wishes. With a Gemma model, code keeps a component only when the request names it in English, such as "card" or "graph". Otherwise it becomes a screen. The user's text still goes into the prompt of 7.5. For a picture, code puts the picture's colors in place of Gemma's.

## 8. Rendering

- `DesignView` draws a recipe. `DesignFrame` scales it into its bounds by changing the density. `DesignPreview` is the 4:5 cell.
- Blur uses Haze behind `GlassBackdrop`, `glassSource` and `glassBlur` in `:core:designsystem`. Only templates, the navigation bar and round buttons over a design use it.
- The app's text is in Google Sans Flex. Designs use the system fonts, so prompt and export stay true.
- No thumbnails on the disk. From Milestone 12, part 3, a cell keeps its drawn design as a picture in memory, because light and blur are too slow without it.

## 9. Data

| Table | Main fields |
|---|---|
| `designs` | id, templateId, componentType, title, tokensJson, slotsJson, tagsJson, source, parentId, userPrompt, feedId, position, createdAt, seenAt, bookmarkedAt, hiddenAt, thumbnailPath, blocksJson |
| `collections`, `collection_designs` | id, name, createdAt; collectionId, designId, addedAt |
| `tag_weights` | kind, tag, pickedAt, learned, answered |
| `design_lessons` | designId, amount |
| `guess_attempts` | id, designId, found, total, missedKinds, createdAt. Never the guess itself |

Later: `backupId` and `backup_session` (13), `design_vectors` (14). Saved designs survive every change.

- **Weights:** `max(0.1, 1 + (10 if picked) + learned + answered)`. A save adds 1, "Not for me" takes 0.25, "this or that" adds 0.5 to `answered`, so a new round replaces the last one. `ComboPicker` follows them 80% of the time.
- **Clean-up:** from Milestone 6, unsaved designs go after 30 days, unless a saved design has them as its parent.
- **Collection name:** 1 to 30 characters, unique without case, no invisible characters. `checkCollectionName` holds the rule.
- **Network:** only for model downloads, from Milestone 11 for the weather of a widget, and from Milestone 13 for the backup.
- **Encryption:** SQLCipher with 32 random bytes as a raw key. On Android a Keystore key seals them in a file, on iOS they are in the Keychain of this device. The key needs no unlocked phone, because the nightly job runs while it is locked.
- **Unreadable database:** never delete it silently. "Try again" opens it once more, "Start fresh" asks first.

## 10. Background job (Milestone 8)

A switch in Settings turns it on, off at first. On Android WorkManager alone knows whether it is on, on iOS a saved switch does.

- **When:** `DailyDropWorker` runs once a night from 22:00, while the phone charges, is idle and has enough storage. A run that is stopped goes on when the phone charges and rests again, at most five tries a night. A missed night can run by day.
- **What:** `MakeNightlyDesigns` fills Feed up to 20 unseen designs of the night, stops after 9 minutes, stores each at once and closes the model. It starts Feed again first when the tastes were changed. Battery saver or a failing model end the night.
- **After it:** one silent notification says how many wait, and the next opening is a new day with them at the top. The permission is asked when the user turns it on, and the designs are made without it too.
- **iOS** starts the same `MakeNightlyDesigns` with a `BGProcessingTask`, from 22:00 while the iPhone charges and rests, and perhaps never. Each run first asks iOS for the next night. A run that iOS ends early asks to go on the same night. Without Background App Refresh, and on a simulator, iOS refuses and the switch stays off.

## 11. Milestones

| # | Build | Done when |
|---|---|---|
| 6 | Tastes, onboarding, combo picker, paged Feed | A new install goes from Welcome to 5 matching designs and a grid that grows with Quick mix, in airplane mode without a model |
| 7 | `GenerateRecipe` in the app, Create with `ReadDesignRequest` | A typed request gives a saved design in airplane mode, and F4 is done |
| 8 | Load more with Gemma, daily worker, notification | Load more adds one by one, scrolling stays smooth, new designs after a night on the charger |
| 9 | About 30 blocks, ready-made arrangements for each type, random types and subjects in Feed, the reel | F17 and F23 are done, and 100 random shuffles of each ready-made arrangement pass validation |
| 10, 11, 14 | Their features | Each feature is done |
| 12 | A new look for the app, and light and depth for new designs | The 11 parts in `docs/features/redesign/parts.md` are done, and every older design looks as before |
| 13 | Backup | F18 is done, a second account reads and changes nothing, and no token is in a log or outside the database |

Each milestone also checks its iOS side: engine cache and GPU (7), `BGProcessingTask` (8), alternate icons (10), photo picker and WidgetKit (11), blur and the opening movement (12), sign-in without Credential Manager (13), a second engine (14).

**11 and 12 overlap.** F14 is finished first. F11, F12 and F13 add to screens that Milestone 12 draws again, so each waits until its screen is new. Only the measurement for F13 runs at any time. The order is in `docs/features/redesign/parts.md`.

### Milestone 13: rules for the backup

Researched on 27 December 2026, nothing tried yet.

**App**
- supabase-kt 3.9.0 (`auth-kt`, `postgrest-kt`), `ktor-client-android` 3.6.0, Credential Manager 1.6.0, `googleid` 1.2.1. New modules `:domain:backup` and `:data:backup`.
- Without a sign-in there is no client and no request.
- The session is stored only in the encrypted database. Tokens never go into a log, a nav key or the saved state.
- Each sign-in has a new nonce: Google gets its SHA-256, Supabase the nonce itself.
- A restored row is input from outside: it passes `validateRecipe` and `checkCollectionName`, and a bad one is skipped.
- Project address, publishable key and client id come from `local.properties`. Secret keys are nowhere in the repository.
- One phone writes at a time. Another one must restore or replace first.

**Supabase**
- Row Level Security on every table, four policies each, `(select auth.uid()) = user_id`. `anon` gets nothing.
- Check constraints limit every text. No views and no `security definer`.
- Sign-ups are turned off after the developer's first sign-in.

**Only the developer can do:** the private signing key, the Supabase project, the Google clients, the values in `local.properties`.

**To find out:** whether closed sign-ups stop a new Google account, what a paused Free project means for the backup, and how the policies are tested.

## 12. Tests

See "Testing strategy" in `docs/project-overview.md`. The plan of each feature lists its test cases.

## 13. Rules for the coding session

- One milestone at a time. Don't start the next without being asked.
- No feature, library or network call that isn't in this file without asking.
- Library docs win over this file. Say what changed.
- Don't copy real apps' layouts, logos or names in templates.
- Change this file only when a milestone is finished, a decision changes or an open point is settled.

## 14. References

- LiteRT-LM: https://developers.google.com/edge/litert-lm/android and https://github.com/google-ai-edge/LiteRT-LM/releases
- AI Edge Gallery, the example for the download: https://github.com/google-ai-edge/gallery
- Navigation 3: https://developer.android.com/guide/navigation/navigation-3
- Haze: https://chrisbanes.github.io/haze
- supabase-kt: https://github.com/supabase/supabase-kt/tree/3.X
- Row Level Security: https://supabase.com/docs/guides/database/postgres/row-level-security
- Google sign-in at Supabase: https://supabase.com/docs/guides/auth/social-login/auth-google
