# Milestone 2, part 6: proof and docs plan

Status: Approved

Approved by the developer on 23 December 2026.

Part 6 of `parts.md`, in two pull requests: 6a and 6b. It completes AC-24, AC-25, AC-27 and AC-33.

Written before parts 1 to 5 were built. The list of docs to change is checked again at that time.

## Approach

- No production code changes in this part. When the final test finds a fault, it is fixed in a pull request of its own, and the test runs again.
- The docs come first, because the final test also checks them (AC-27).
- The final test is run by the testing phase, which starts fresh and does not rely on the pictures and numbers of the earlier parts.

There is no architecture diagram and no new API, because nothing is built.

## Main flow

```mermaid
sequenceDiagram
    actor Developer
    participant Tester
    participant Emulator
    participant Phone as vivo V2352A

    Tester->>Tester: ./gradlew check with --rerun
    Tester->>Emulator: the five flows
    Emulator-->>Tester: results
    Tester->>Developer: may the phone be used now?
    alt yes
        Tester->>Phone: release build, signed again with the debug key
        Tester->>Phone: slider "Blur", slider "Corner radius", Feed scroll, three runs each
        Phone-->>Tester: frame times
    else no
        Tester->>Tester: AC-24 and AC-33 stay INCONCLUSIVE
    end
    Tester-->>Developer: test report with 39 results
```

## Behavior

- **Frame times:** `./gradlew assembleRelease`, then `apksigner` signs a copy with the debug key, outside the repository. The copy installs over the debug app, so the model file on the phone stays. Three runs for each measurement, with `scripts/frame_times.py`. The worst run counts.
- **After the test** the debug build goes back on the phone.

## Steps

### PR 6a: `milestone-2/6a-docs`

- [ ] 1. Describe the new look in the project rules: the Theme rule, the shared components of `:core:designsystem`, the commands (AC-27)
      Files: `.claude/rules/conventions.md`
      Check: every name in the file exists in the code
- [ ] 2. Update the module map, the table "where to change what", the libraries (DataStore 1.3.0) and the known problems (AC-27)
      Files: `docs/project-overview.md`
      Check: no mention of `GlassSurface`, `MotifBackground` or `MotifColorThemes` is left
- [ ] 3. Update the brief: tick Milestone 2, remove the note that the app still has the glass style, and correct the paragraph on blur in section 8 (AC-27)
      Files: `docs/motif.md`
      Check: `grep -n -i glass docs/motif.md` finds only templates, styles and Haze
- [ ] 4. Remove from `preferences.md` the sentence "The code keeps its glass style until Milestone 2 replaces it". **It is the developer's own file, so this needs their yes**
      Files: `.claude/rules/preferences.md`
      Check: the rest of the file is unchanged
- [ ] 5. Search `:core:designsystem` for code that nothing uses (AC-27)
      Files: `core/designsystem/`, only if something is found
      Check: `./gradlew check`

### PR 6b: `milestone-2/6b-final-test`

- [ ] 6. Run every check again from scratch and the five flows: smoke, slider, blur, slider-ends and appearance (AC-25)
      Files: evidence folder
      Check: `./gradlew check --rerun-tasks`, `maestro test` for each flow
- [ ] 7. Measure the two sliders and the scroll of Feed on the vivo. **Needs the developer's word at that time** (AC-24, AC-33)
      Files: evidence folder
      Check: at least 90% of the frames within 32 ms in every run
- [ ] 8. Write the test report with a result for each of the 39 criteria, and copy the numbers that matter into it
      Files: `docs/features/milestone-2-app-look/test-report.md` (new), `parts.md` (status)
      Check: 39 rows, each with its proof

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-24 | Manual, phone | Given "Tidal Glass" on the release build, when "Blur" and then "Corner radius" is dragged for 2 seconds, then at least 90% of the frames are drawn within 32 ms | `scripts/frame_times.py slider` |
| T-2 | AC-33 | Manual, phone | Given Feed on the release build, when it is scrolled for 2 seconds, then at least 90% of the frames are drawn within 32 ms | `scripts/frame_times.py feed` |
| T-3 | AC-25 | Unit, architecture, screenshot | Given the whole project, then `./gradlew check --rerun-tasks` passes | All tests |
| T-4 | AC-25 | End to end | Given the emulator, then the five flows pass | `.maestro/` |
| T-5 | AC-27 | Review | Given the three docs, then each describes the new look, and every name in them exists in the code | `test-report.md` |

## Decisions to check

- **The worst of three runs counts** for the frame times, not the average.

## Needs approval

- **The phone** for step 7.
- **The change to `preferences.md`** in step 4.

## Risks

- **The frame times may miss 90%** after parts 3 to 5, even when the early check in 2b passed. The first things to give up are the rounded phrase backgrounds (part 3) and the live previews in Feed (part 2), in this order. Both have a named fallback.
