# History

One entry for each finished piece of work. The full plans and reports are in git at commit `c338b2a5`, under `docs/features/`:

```
git show c338b2a5:docs/features/milestone-4-library/requirements.md
```

## Milestone 0: Gemma test (22 December 2026)

A test screen that asks Gemma 4 E2B for 10 recipes. The gate passed in 5 of 5 runs on the vivo: 10 of 10 valid, the slowest in 12.9 s. The short prompt came out of it and brought a recipe down to about 4 s.

## Milestone 1: renderer and Detail (23 December 2026)

Tokens, three templates, the prompt compiler and Detail with its controls. Blur works on the vivo, and a slider drag stays within 32 ms.

## Milestone 2: the app's look (24 December 2026)

Material 3 Expressive in place of glass panels, four color themes and Dynamic, the color picker, and Appearance.

## Milestone 3: models on the phone (26 December 2026)

A list of five models, download with resume and file check, "Choose a model", "AI models", and an engine that closes after 60 seconds. Gemma 4 E4B stays in the list without a recommendation, because it was slower and wrote wrong colors. SmolLM2 360M left the list, because it copied the example. Model files moved into the app's private folder.

## Milestone 4: Library (27 December 2026)

The encrypted database, the grid, two panes, the fold, Saved and Collections, locks and Shuffle.

## Milestone 5: iOS (29 December 2026)

Every screen on iOS from shared code, with Koin in place of Hilt, the passphrase in the Keychain and the engine as a C library. Accepted with one open point: the cold start of 420 ms on the vivo.

## Folders (29 December 2026)

Features and layers got fixed folders, which `FeatureFolderRulesTest` and `FolderRulesTest` check.

## Milestone 6, part 1 (29 December 2026)

14 new palettes, the texts of the 12 themes and the words for names.

## Milestone 6, part 2 (29 December 2026)

Feed reads pages, has a type bar, fills itself and grows with Quick mix. New installs get no samples. The final plan is at commit `14e71066`, and the reports are in pull request #317.

## Milestone 6, parts 3 to 6 (30 December 2026)

The app learns from saves and "Not for me", and old designs leave after 30 days. New users start with Welcome and pick their taste in five steps, which Settings can change later, and Feed starts again with it. The vivo passed the final test. Open: the first start in airplane mode on a real iPhone (AC-34). The reports are in pull requests #333 to #339 and #349 to #362.

## Milestone 7 (30 December 2026)

Create: a typed request becomes a saved design with the model on the phone, also in airplane mode. Four tiles show what Motif understood, and a changed tile wins over the words. On the vivo Gemma 4 E2B finds the right type in 19 of 20 requests, each in under 3 seconds. To know for later changes:

- The typed text is kept only with a saved design. It isn't in saved state, so it is gone when the system ends the app.
- Only English requests were tested.
- "In earthy colors" is read as Warm on the vivo and as Earthy on both simulators.
- A real iPhone was not tried.

The plans, the design and how to measure on the vivo are at commit `964fc85f` in `docs/features/milestone-7-create/`. The reports are in pull requests #363 to #374.

## Milestone 8 (31 December 2026)

A tap on "Load more" makes 20 designs with the model, one after the other. While the phone charges at night it can make up to 20 more, on Android and iOS. The next day starts with them, and History in Library keeps the ones that were seen. To know for later changes:

- On the vivo the nightly job doesn't start when Motif is closed. It worked with "Autostart" and "Allow background power usage" on and Motif open in the background, and Settings has a hint for that.
- With that, the vivo started the job by itself at 22:01 and made all 20 designs (AC-19). When the phone gets warm, it stops the job early.
- A real iPhone was not tried (AC-21).

The plans are in `docs/features/milestone-8-load-more/`, and the reports in pull requests #381 to #391 and in the one that closes #378.

## Milestone 9 (31 December 2026)

Whole screens and ten components from 29 blocks. Feed mixes ready-made ones in without a model. Gemma 4 E2B arranges new ones in Create, in Load more and at night, and small models stay with templates. The reel shows designs in full screen, one swipe apart. On a real Android phone a screen took 4 to 6 seconds, a component 3 to 4 seconds, and over 99% of the frames in the reel and Feed were within 32 ms. To know for later changes:

- The type that the model finds is often another one than expected when the request names none. Of 20 component requests 13 got the right one, so AC-3 holds only for a named or chosen type. The Type tile changes it.
- A screen can have small flaws, such as a login without a button or the same button twice. In a test 16 of 20 showed what was asked.
- Gemma on a real iPhone was not tried.

The plans and the design are in `docs/features/milestone-9-arranged-designs/`, and the reports in pull requests #398, #400, #402, #403, #405, #406, #413, #414, #416 and in the one that closes #396.
