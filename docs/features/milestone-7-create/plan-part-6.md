# Milestone 7, part 6: measurements and the final test

Status: Tested on 30 December 2026. AC-16 and AC-17 pass

Issue #346. No code changed.

## Results

On `78ea8a9`, with Gemma 4 E2B.

| What | Result |
|---|---|
| AC-16, 20 requests sorted on the vivo (GPU) | Slowest 2.4 s, median 1.6 s, after a load of 12.0 s. Right type in 19, as on the computer |
| AC-17, every check from scratch | None failed on Android and iOS, no picture changed |
| AC-11, a request in airplane mode | Android emulator: 12.6 s to the open design, 8.1 s after a changed tile |
| A request on the iOS simulator (CPU) | About 8 s, and the app opened no connection |
| A request on the vivo, release build | About 13 s with the load of the model |
| Each chooser opened and closed three times on the vivo | 436 frames, the longest 73 ms, 89% within 32 ms. The pause of half a second from part 5 did not come back |

## Known and left as it is

- **"In earthy colors" was read as Warm on the vivo,** and as Earthy on both simulators, for the same sentence. Sorting has no randomness, so the GPU is the likely reason, but that was not tested. The user can correct the tile.
- **The banner of a finished design shows for a moment before Detail opens:** 0.03 s on the vivo, up to 0.07 s on the emulator, 0.14 s on the iOS simulator.
- **A real iPhone was not tried,** so its speed and GPU are unknown.

## How to measure on the vivo again

Ask first. It takes about 11 minutes, and the phone asks to allow each install.

1. In a worktree of its own, never committed: `applicationId = "dev.taiphuong.motif.measure"` in `app/build.gradle.kts`, and `debug { signingConfig = signingConfigs.getByName("fakeRelease") }` in `buildTypes`. Build `:app:assembleDebug` and `:app:assembleRelease`. The real Motif stays untouched.
2. Install the debug build and copy the model into it, as in `docs/project-overview.md` but with the id of the copy. Feed > Model benchmark > "Sort 20 requests".
3. Install the release build over it with `adb install -r`. Both have the same key, so the model stays. Make one request, `adb shell dumpsys gfxinfo <id> reset`, open and close the choosers, `adb shell dumpsys gfxinfo <id>`.
4. `adb uninstall dev.taiphuong.motif.measure`.

A Vietnamese keyboard changes text from `adb shell input text`, so read the text box before you tap "Make it".

## Decisions

1. **AC-16 counts the slowest of the 20,** not the median, and not the load before the first one.
2. **The request in airplane mode ran on the emulator,** because the vivo keeps Wi-Fi on in airplane mode.

## Checks

- [x] Testing, 30 December 2026: AC-16 and AC-17 pass (`78ea8a9`)
- Review and security testing: skipped, no code changed
