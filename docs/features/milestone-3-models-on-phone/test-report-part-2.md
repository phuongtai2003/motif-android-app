# Milestone 3, part 2: Gemma 4 E4B measured test report

- Tested: 25 December 2026, 00:11 to 00:25, commit `0420481` on `milestone-3/2c-e4b-result`, with pull requests 2a (#68), 2b (#69), 2b2 (#70) and 2c
- Phone measurement: vivo V2352A, Android 16, debug build, 24 December 23:54 to 25 December 00:04. A builder's agent ran it. The tester did not touch the phone and checked every number against the saved files
- Emulator: `Pixel_10_Pro_XL`, Android 17, debug build of `0420481`. The tester ran the flows
- Gradle ran in a clean copy of the commit, a git worktree. In the developer's checkout `./gradlew check` fails because of a git-ignored evidence file of Milestone 2 (see the report of part 1)
- Tester: Claude (Opus 5.6), did not build the feature
- Evidence: `evidence/part-2/` is git-ignored, so the links only open in a local checkout. The tester's own files are in `evidence/part-2/test/`

## Verdict

**Ready, because of decision 14.** AC-38, AC-39 and AC-46 pass as they read at this commit. All 19 test cases pass. All 538 tests, 32 script tests, 123 screenshot comparisons and six flows pass, each on its first run.

**AC-39 passes only with the clause that this commit adds to it.** By its earlier text and by the plan's table, E4B would leave the list, because it failed the text rules (M2). The developer decided to keep it. See "AC-39" below.

E4B itself failed two of its measurements, M2 (text) and M6 (better recipes), and multi-token prediction did not help (M5). Those are results of the model and not failures of this part.

## Criteria

| AC | Result | How it was checked | Evidence |
|---|---|---|---|
| AC-38 | PASS | All six measurements were made on the vivo, and their numbers are below. Each was found again in a raw file | [recomputed](evidence/part-2/test/recomputed.txt), [check_runs](evidence/part-2/test/check-runs.txt) |
| AC-39 | PASS as it reads now, FAIL by its earlier text | `models.json` and `ModelCatalogTest` compared with decision 14 and with the row "Only M6 fails" | [counts](evidence/part-2/test/check-counts.txt) |
| AC-46 | PASS at `0420481` | `./gradlew check` passes. `settings.gradle.kts` and every ABI dump are the same as on `main`. The runs at the commits of 2a, 2b and 2b2 are the builder's claims and were not repeated | [log](evidence/part-2/test/check.log) |

### AC-39

- **Before this commit:** "E4B writes wrong text or Android kills the app for memory: E4B leaves the list." The plan's table said the same for a failed M2. The brief counts a color that is not `#RRGGBB`, and more than 2 repairs, as a failure of "Correct text".
- **Measured:** M2 failed on both rules, and M6 failed too.
- **Decided on 25 December 2026:** "Keep E4B, no mark". It is recorded as decision 14, and AC-39 got a clause: a color in another notation, which the app replaces with the default color of the template, is not "wrong text". The tester knows this decision from the requirements and from the session that led the build.
- **In the list:** E2B first and recommended. E4B second, no `recommended`, no `slow`, with the line "Larger model, slower". This is the row "Only M6 fails".
- **The clause speaks of colors, not of repairs.** Two of the four repairs are the `rgba(...)` colors. The other two fit the app's contrast repair (see M2). Without the two color repairs, 2 are left, which is within the limit, so the decision covers both failures.

## Measurements

| # | Result | Numbers |
|---|---|---|
| M1 Speed | PASS | Medians 7,953.5, 8,615.5 and 9,076 ms. Slowest recipe 10,195 ms |
| M2 Text | FAIL | `surface` is `rgba(...)` in requests 1 and 6. 4 repairs in each run, 2 are allowed |
| M3 Memory | PASS | 1,084,298 KB during request 4, 337,955 KB about 30 s after the run. Not killed |
| M4 Loading | No limit | First load 19,325 ms. Highest frame bucket 4,450 ms. Cache of E4B 17,016 KB |
| M5 Multi-token prediction | FAIL | 8.4% slower, 20% faster is needed. Its text fails too |
| M6 Better recipes | FAIL | E4B picked in 5 of 10, 6 are needed |

### The five runs

From the result files, with `check_runs.py` run again. Its output is identical to the saved `check-runs.txt`, and its exit code is 1. The temperatures are from `run-log.txt`.

| Run | Battery before | Load | Valid | Retries | Slowest | Median | Tokens/s | Repairs | Speed | Text |
|---|---|---|---|---|---|---|---|---|---|---|
| `e2b-run-1` | 32.7 °C | 11,920 ms | 10/10 | 0 | 4,693 ms | 4,004 ms | 20.9 | 2 | PASS | PASS |
| `e4b-run-1` | 33.3 °C | 19,325 ms | 10/10 | 0 | 9,881 ms | 7,953.5 ms | 11.3 | 4 | PASS | FAIL |
| `e4b-run-2` | 34.7 °C | 11,412 ms | 10/10 | 0 | 9,919 ms | 8,615.5 ms | 11.3 | 4 | PASS | FAIL |
| `e4b-run-3` | 35.5 °C | 11,306 ms | 10/10 | 0 | 10,195 ms | 9,076 ms | 10.1 | 4 | PASS | FAIL |
| `e4b-mtp` | 36.3 °C | 13,719 ms | 10/10 | 0 | 11,426 ms | 9,265.5 ms | 9.9 | 3 | PASS | FAIL |

- All five ran on the GPU with no GPU error. The files name the V2352A and the exact size of the model file.
- The scripts and the app cut the half millisecond of a median, so they print 7953, 8615 and 9265.
- The files fit the log: for each run, the time of the tap plus the load and the ten recipes gives the time in the file, with the same difference of about 1 second in all five.

### M2: the text, read by the tester

- **The three E4B runs have the same ten replies.** So the time was measured three times and the text once. The run with multi-token prediction has ten other replies. The five files hold 30 different recipes.
- **No word is garbled, cut or repeated by mistake** in any name, title, subtitle or tag. Some names are two words in one, such as AbyssalWave, NebulaStream and LeafNotes. Some tags are too, such as `darkmode` and `northernlights`, which E2B writes as well.
- **Wrong colors:** requests 1 and 6 only. Runs 1 to 3 have `rgba(30,41,59,0.3)` and `rgba(255,255,255,0.2)`. The run with multi-token prediction has `rgba(255,255,255,0.15)` and `rgba(255, 255, 255, 0.2)`. Every other color is `#RRGGBB`.
- **Repairs:** one each in requests 1, 3, 6 and 10 of E4B, in 1, 6 and 10 with multi-token prediction, and in 3 and 8 of E2B. The files hold only their number. The tester worked out the contrast by the app's rule: every repaired recipe with good colors is under the limit of 4.5, and no other recipe is. In E4B it is 1.8 in request 3 and 1.2 in request 10, which is close to unreadable before the repair.

### M3: memory, second E4B run

| When | Total PSS |
|---|---|
| During request 4, 42.6 s after the tap | 1,084,298 KB |
| 30.3 s after the result file was seen | 337,955 KB |

- By the times in the result file, request 4 ran at 42.6 s. The screen said "Request 4 of 10" just before.
- The result file was looked for every 5 seconds, so the second reading is up to about 36 s after the real end.
- The process id is 32125 before, during and after all five runs, and in both `meminfo` files. The two exit-info files hold no entry for the app, and both crash logs are empty.

### M4: loading, the first load of each model

| | E2B | E4B |
|---|---|---|
| Load time | 11,920 ms | 19,325 ms |
| Highest filled frame bucket | 1,300 ms, 3 frames | 4,450 ms, 2 frames |
| `cache` before | 4 KB | 11,916 KB |
| `cache` after the run | 11,916 KB | 28,932 KB |
| Added by the model | 11,912 KB | 17,016 KB |

- The buckets are in `gfxinfo-e2b-run-1/012035ms.txt` and `gfxinfo-e4b-run-1/019221ms.txt`, and do not rise in a later dump. The cache sizes are in `run-log.txt`.
- **The screen stood still for about 4.5 seconds** while E4B loaded for the first time. The brief expected about 2 seconds, from another phone.
- After the run with multi-token prediction the cache is 29,400 KB. The cache of E4B is far under 400 MB, so the margin of 500 MB in part 3 can stay.

### M5: multi-token prediction

The mean of the three medians is 8,548.3 ms. The median with multi-token prediction is 9,265.5 ms, which is 8.4% slower. It ran last, on the warmest phone. Compared with run 3 alone it is 2.1% slower. It stays off.

### M6: the blind comparison

Picks: `1B 2B 3A 4B 5B 6B 7B 8A 9B 10A`

| Request | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 |
|---|---|---|---|---|---|---|---|---|---|---|
| Picked | E2B | E4B | E2B | E4B | E2B | E4B | E4B | E4B | E2B | E2B |

- `count` gives E4B 5 of 10 and E2B 5 of 10, the same as the saved `count.txt` and as the count by hand with the key.
- The names on the page fit the key in all 20 places. The page holds no model name, no file name and no time.
- The page was still open in the browser of the Claude app. The ten pressed buttons on it and its line of picks are the saved picks.
- The page shows the raw replies, as planned. So the pairs with a repaired recipe (1, 3, 6, 8 and 10) looked different from what the app would show.

## Test cases

| ID | Result | Proved by |
|---|---|---|
| T-1 | PASS | `ReadRunTest`, 3 tests |
| T-2 | PASS | `ReadTemplateTest`, 1 test, on the real template |
| T-3 | PASS | `IsColorTest`, 2 tests |
| T-4 | PASS | `SpeedTest`, 4 tests |
| T-5 | PASS | `TextTest`, 4 tests |
| T-6 | PASS | `ExitCodeTest`, 4 tests |
| T-7 | PASS | `PageTest`, 3 of its 7 tests, and the real page |
| T-8 | PASS | `KeyTest`, 2 tests, and the real key against the real page |
| T-9 | PASS | `PageTest`, the other 4 tests |
| T-10 | PASS | `CountCommandTest`, 3 tests |
| T-11 | PASS | The tester looked at the top of the real page at 1100 px and at 375 px. At 1100 px both cards of a pair are side by side. A check of all elements found no cut text at either width, only the circle behind the card, which is cut on purpose. The tester clicked nothing, to keep the developer's picks: the pressed buttons and the line on the open page show that a click works |
| T-12 | PASS | The speed of all three runs has a verdict: PASS |
| T-13 | PASS | The text of all three runs has a verdict: FAIL. Every name and text was read |
| T-14 | PASS | Both `meminfo` files, the process id and the exit info |
| T-15 | PASS | Load times, frames and cache sizes of both models |
| T-16 | PASS | Compared: 8.4% slower |
| T-17 | PASS | `count` gives 5 and 5 |
| T-18 | PASS | `ModelCatalogTest`, 5 tests, against the row "Only M6 fails", which decision 14 chose. The row that fits the raw result is "M2 fails", and the list does not follow it |
| T-19 | PASS | `check` at `0420481`, and only there. No module was added |

For T-12 to T-17 a PASS means that the measurement was made and has its number or verdict. It does not mean that E4B passed.

`PageCommandTest` has 2 more tests, for the files that `page` writes and for a run with too few rows.

## Test runs

| Run | Result |
|---|---|
| `python3 -m unittest discover -s scripts -p "test_*.py"` | **32 tests, OK** |
| `./gradlew check --rerun-tasks` | BUILD SUCCESSFUL in 51 s, 626 of 626 tasks executed. **538 tests, 0 failures, 0 errors, 0 skipped** |
| `./gradlew verifyRoborazziDebug --rerun-tasks` | BUILD SUCCESSFUL in 43 s, 259 of 259 tasks executed. **123 pictures compared, 123 unchanged** |
| `./gradlew assembleDebug` | BUILD SUCCESSFUL in 2 s, after the runs above |

The number of tests and pictures in each module is the same as in part 1.

## Flows

Each flow ran once on the emulator. The times are of the whole command. Device time: about 5 minutes, install included.

| Flow | Result | Time |
|---|---|---|
| `smoke.yaml` | PASSED | 14 s |
| `slider.yaml` | PASSED | 35 s |
| `slider-ends.yaml` | PASSED | 126 s |
| `blur.yaml` | PASSED. Both pictures were looked at: the edge of the circle behind the glass is soft at 24 dp and sharp at 0 dp | 27 s |
| `appearance.yaml` | PASSED | 27 s |
| `model-benchmark.yaml` | PASSED | 48 s |

The result file of `model-benchmark.yaml`: Gemma 4 E2B on the CPU, 10 of 10 valid, slowest 5,006 ms, median 3,215 ms, `passed: true`. The emulator's GPU failed with "Engine is not initialized.", as in part 1. `check_runs.py` gives this file FAIL for speed, only because of the CPU. That gate is meant for the vivo.

## Left open by part 1

| Point | Now |
|---|---|
| The picker with two real models on a device | **Seen on the vivo.** Both names are shown, E2B is picked, and after a tap E4B is picked with "Model: Gemma 4 E4B (3.49 GB)" ([before](evidence/part-2/screen-1-e2b-and-picker.png), [after](evidence/part-2/screen-3-e4b-picked.png)) |
| E4B on a device | **Seen.** Four runs on the GPU, 40 of 40 recipes valid |
| The engine loads another model after a new pick | **Seen from E2B to E4B,** in the same process: the next result file names the E4B file and has its own load time. The way back to E2B was not tried |

## Problems found

None that stops this part. Seen on the way:

- **After a new pick, the results of the other model stay on the test screen** until the next run. "Loaded in 11.9 s on GPU", from E2B, stands below "Model: Gemma 4 E4B" ([screenshot](evidence/part-2/screen-3-e4b-picked.png)). It is the test screen only, and no criterion covers it.
- **The button "Copy the picks" did not work in the browser of the Claude app.** The page says so and selects the line, as it was built to do.

## Not verified

- **Security was not tested,** as decision 14 of the plan says. There is no security report for this part.
- The 4.5 seconds in which the screen stands still while E4B loads: whether a tap in that time makes Android say that the app does not respond. This matters for the screens of parts 4 and 5.
- What the developer was told before the picks. The files can't show it.
- That the build on the vivo was made from `f3b92d4`, as the notes say.
- The SHA-256 of the E4B file on the vivo. The result files show its size only.
- That the test screen showed "Model file not found" before it was opened again. No screenshot was kept.
- Whether reading the frames every second slowed the E2B run and the first E4B run.
- E4B with other requests, with the full reply, or on another phone. The text was measured on ten replies.
- `./gradlew check` at the commits of 2a, 2b and 2b2.

## Questions for the developer

1. Decision 14 gives no limit of repairs for a later model. Does the limit of 2 stay as it is, with a color in another notation counted or not counted?
2. Should the 4.5 seconds in which the screen stands still while E4B loads go into the plan of part 5, the engine's lifetime?
