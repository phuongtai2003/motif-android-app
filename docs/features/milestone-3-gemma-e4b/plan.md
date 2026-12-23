# Gemma 4 E4B plan

Status: Approved

Approved by the developer on 23 December 2026. The build waits for the start of Milestone 3.

## Approach

- One pull request, the first of Milestone 3, on the branch `milestone-3/gemma-e4b`. It starts after pull request 2c of Milestone 2 is merged, because 2c rebuilds the test screen and its pictures.
- The code change is one file name in the engine, plus the places that repeat it: one string, one test fixture, three test files, one Maestro flow and two pictures. About 20 changed lines without docs.
- The real work is measuring. The branch is merged only after E4B passes on the vivo V2352A. Until then `main` keeps E2B, so going back means closing the pull request.
- The prompt, the parser, the settings and the 10 requests stay as they are, so the new files compare directly with the saved E2B runs of 22 December 2026.

There are no diagrams, because no module, class or data flow changes. There is no new API: `ModelEngine` and `EngineSettings` keep their shape.

## Behavior

- **File lookup:** the engine looks only for the E4B name, first in the app's `models/` folder and then in `/data/local/tmp/motif/`. An E2B file on the phone is ignored, not used in its place.
- **Two files side by side:** both models can be on the phone during the comparison, 5.97 GB together. The E2B file is deleted at the end, and only when the developer says so.
- **GPU, then CPU:** the fallback does not change.
- **If the gate fails:** there is one round of changes, in this order, each followed by one new run. Then the result stands.
  1. Turn "Multi-token prediction" on, if step 4 showed that it is faster.
  2. Set `maxNumTokens` in `EngineConfig` to 2048. The app doesn't set it today. This is for a run that fails because of memory.

## Steps

In the paths, `K` stands for `src/main/kotlin/dev/taiphuong/motif` and `T` for `src/test/kotlin/dev/taiphuong/motif`.

- [ ] 1. Download the model file (AC-1). **Needs approval: 3.49 GB**
      Files: `models/gemma-4-E4B-it.litertlm` (git-ignored)
      Source: `litert-community/gemma-4-E4B-it-litert-lm` on Hugging Face, at revision `b36a48015f01c40eb6f973fc4dd3b7e67d1f734e`
      Check: `shasum -a 256` gives `5fe10535721076d52470ace26f54952b1648fbbaf5e56f707e5432a74dc5bd1d`

- [ ] 2. Change the model's name in the code and the tests (AC-1, AC-2)
      Files: `data/generation/K/data/generation/LiteRtModelEngine.kt` (`MODEL_FILE_NAME`), `feature/benchmark/impl/src/main/res/values/strings.xml` (`benchmark_model_push_command`), `core/testing/K/core/testing/FakeModelEngine.kt` (`FOUND_MODEL_FILE`: path, name, 3,486,040,064 bytes), `feature/benchmark/impl/T/feature/benchmark/impl/BenchmarkScreenTest.kt`, `BenchmarkViewModelTest.kt`, `data/generation/T/data/generation/BenchmarkJsonTest.kt`, `.maestro/model-benchmark.yaml`, 2 pictures in `feature/benchmark/impl/src/test/screenshots/`
      Check: `./gradlew recordRoborazziDebug`, then `./gradlew check` and `./gradlew verifyRoborazziDebug`. Only the two pictures of the test screen changed. `grep -rn "E2B"` finds nothing outside `docs/`

- [ ] 3. Install the debug build on the vivo, look at the test screen, push the E4B file and look again (AC-1, AC-2). **Needs the developer's word at that time, and a tap on the phone**
      Files: evidence folder only
      Check: the screen shows the missing file before the push and the found file after it. The file on the phone has 3,486,040,064 bytes

- [ ] 4. Measure on the vivo (AC-3, AC-4, AC-5, AC-7, AC-8)
      Files: evidence folder only
      Runs: three with the default settings, then one with "Multi-token prediction" on. For each run, note the battery temperature before it. For one run, also take `dumpsys meminfo` during it and 30 seconds after it, a screen recording of the load, and the size of the app's cache folder
      Check: the four saved JSON files, compared with the E2B files in `docs/features/milestone-0-gemma-test/evidence/`. If a run crashes or fails the gate, follow "If the gate fails"

- [ ] 5. Compare the recipes (AC-5, AC-6). **Needs the developer**
      Files: evidence folder only: one page with 10 pairs, made from `short-test-1-default-benchmark-20261222-233340.json` and the first E4B run. Each pair shows the request, the names, the texts and the colors as swatches, in random order and without the model names
      Check: the developer's 10 picks are in the test report

- [ ] 6. Decide, together with the developer (AC-4, AC-9)
      Passed: go on with step 7. If "Multi-token prediction" won by AC-4, change its default in `domain/generation/K/domain/generation/ModelEngine.kt` (`EngineSettings`) and the tests that rely on it.
      Failed: close the pull request, write the numbers and the reason into `docs/motif.md` ("Still open" and 7.3) in a pull request with docs only, and stop.

- [ ] 7. Update the docs (AC-10)
      Files: `docs/motif.md`:
      - section 1: the "AI" row, and the "Still open" points with speed, load time and memory
      - section 4.1: the download offer says 2.6 GB, change it to 3.5 GB
      - section 4.2: check the times under "Timing"
      - section 7.3: repository, file name, size, revision and SHA-256. Drop the line that suggests trying E4B
      - section 7.5: the time for each token
      - section 11: name E4B in the row of Milestone 3
      - section 14: the model link

      `docs/project-overview.md`: the first paragraph and "Model benchmark". The documents of Milestone 0 stay as they are, because they describe what was measured then.
      Check: read both files once from top to bottom. Run `./gradlew spotlessApply` and read what it changed. Then `./gradlew check` passes on the final commit

- [ ] 8. After the merge, delete the E2B file from the phone and from `models/`. **Needs the developer's word**
      Check: the test screen still finds E4B

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-1 | UI | Given a found E4B file, then the screen shows its name and "3.49 GB" | `BenchmarkScreenTest` (change) |
| T-2 | AC-2 | UI | Given a missing file, then the screen shows the E4B path and the push command, and Run is disabled | `BenchmarkScreenTest` (change) |
| T-3 | AC-2 | Unit | Given a missing file that is found later, then Run is first not allowed and then allowed | `BenchmarkViewModelTest` (change) |
| T-4 | AC-3 | Unit | Given a finished run, then the saved file holds the E4B name and its size in bytes | `BenchmarkJsonTest` (change) |
| T-5 | AC-1 | Screenshot | Given a finished run, then the test screen shows the E4B file, in light and in dark | `BenchmarkScreenScreenshotTest` (new pictures) |
| T-6 | AC-1, AC-2 | Manual, phone | Given no E4B file on the phone, then the file is missing. After the push, E4B is found | |
| T-7 | AC-3 | Manual, phone | Given three default runs, then each passes the gate on the GPU | |
| T-8 | AC-4 | Manual, phone | Given a run with "Multi-token prediction" on, then its median is compared with T-7 | |
| T-9 | AC-5 | Manual, saved files | Given the replies of T-7, then a script finds no color outside `#RRGGBB`, the repairs are at most 2 for each run, and a person reads the texts once | |
| T-10 | AC-6 | Manual, developer | Given the 10 pairs, then E4B is picked in at least 6 | |
| T-11 | AC-7 | Manual, phone | Given a run, then the app survives it, and its memory is under 400 MB within 30 seconds after it | |
| T-12 | AC-8 | Manual, phone | Given a load, then its time, the longest standstill in the recording and the size of the cache folder are noted | |
| T-13 | AC-9, AC-10 | Manual | Given the decision, then the docs match the model on `main` | |

`.maestro/model-benchmark.yaml` is changed too, but it can't prove a criterion here. The emulator has too little memory for E4B, and no Maestro flow has worked on the vivo so far.

## Decisions to check

1. **It goes into Milestone 3, as the first pull request.** The change is small, and nothing in Milestones 3 and 4 uses the model. If E4B fails, there is still time to think before Milestone 5.
2. **Slower replies are accepted for better recipes.** The estimate is about 9 seconds for a design in place of 4, and about 3 minutes for Load more in place of 75 seconds.
3. **The gate stays at 15 seconds with a retry included.** By the estimate, a recipe that needs a retry takes about 19 seconds and fails the run. E2B never needed one with this prompt.
4. **E4B must also be better, not only fast enough.** The developer picks blind, and 6 of 10 is the limit. With only 10 pairs this shows a clear difference, not a small one.
5. **E4B replaces E2B.** There is no picker, and no smaller model for phones with less than 12 GB.

## Needs approval

- The download of the model file: `gemma-4-E4B-it.litertlm`, 3.49 GB, from Hugging Face, into the git-ignored `models/` folder.
- Each use of the phone: the install, the push and the runs.
- Deleting the E2B file at the end.

No new library, no build change and no change to stored data.

## Risks

- **Too slow.** The estimate comes from another phone. If the vivo is below about 6 tokens a second, a recipe misses 15 seconds even without a retry. Multi-token prediction is the first thing to try. A cheap check before any work: install Google's AI Edge Gallery from the Play Store, load Gemma 4 E4B there and look at its speed on the GPU.
- **Not enough memory.** The vivo has exactly the 12 GB that Google's Gallery app asks for. Android may close other apps, or this one. AC-7 shows it, and `maxNumTokens` is the change to try.
- **Wrong digits on the GPU.** Known for E4B on Adreno GPUs with long prompts, and not reported for short ones. A wrong color is repaired silently to the template's default, so T-9 reads the raw replies and not only the valid count. Milestone 5 makes the prompt longer, with up to 3 templates, so T-9 has to be repeated there.
- **The screen freezes while the model loads.** Reported for E4B on a Galaxy S25, about 2 seconds. It would not stop this change, but Create in Milestone 5 needs to know the number.
- **The model file changes on Hugging Face.** It already did: the size on the model card is from an older file. The revision and the SHA-256 are written down, and the download of Milestone 5 should use both.
- **The three default runs give the same replies,** because the seeds are fixed. They show how stable the time is, not how much the recipes vary.
