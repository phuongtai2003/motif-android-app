# Milestone 7, part 6: measurements and the final test, plan

Status: Approved by the developer on 30 December 2026

Issue #346. No new behavior. The app changes only if a check fails.

## Criteria

AC-16 and AC-17 of `plan.md`. The rest of `plan.md` was proven in parts 1 to 5 and is covered by the full run.

## Approach

- **A copy of Motif on the vivo,** with the app id `dev.taiphuong.motif.measure`, as in part 6 of Milestone 6. The real app, its designs and its models are never touched.
- **One copy, installed twice.** The debug build comes first, because only it has the test screen and can be given the model over the cable. The release build goes over it and keeps the model. Both need the same signing key, so the debug build of the copy takes the fake release key.
- **The model comes from the Mac** and is checked by its SHA-256 in `models.json`. Nothing is downloaded on the phone.

These changes stay in a worktree on the Mac and are never committed.

## Steps

- [ ] 1. T-1, T-2: every check from scratch, on the Mac
- [ ] 2. T-3: a request on the iOS simulator
- [ ] 3. T-4 to T-6: on the vivo, at most 15 minutes
- [ ] 4. A fix with a test for each problem, then only its own checks again
- [ ] 5. The results here, the ticks in `plan.md` and `parts.md`, Milestone 7 in `docs/motif.md` and `docs/history.md`

One pull request on `milestone-7/6-final-test`, "Closes #346, closes #326".

## Test cases

| ID | Covers | Given / when / then |
|---|---|---|
| T-1 | AC-17 | A clean checkout / `./gradlew check --no-build-cache` / every test, the architecture rules, the coverage and the format pass on both platforms |
| T-2 | AC-17 | `verifyRoborazziDebug`, then `verifyRoborazziIosSimulatorArm64` / no picture differs |
| T-3 | AC-17 | The simulator with Gemma 4 E2B / one typed request / the saved design opens, made on the CPU, without a connection. Section 7.2 of the brief says the same about cache and GPU |
| T-4 | AC-16 | Debug copy on the vivo / "Sort 20 requests" once / the slowest takes under 3.0 s after the load. Also noted: right types (at least 18), median, load time, GPU or CPU |
| T-5 | AC-16, F4 | Release copy, airplane mode / one typed request, one changed tile, "Make it again", the banner dismissed / both designs are saved, and each part looks as in `design.md` |
| T-6 | Pause from part 5 | Release copy / each of the four choosers opened and closed / no frame over 100 ms |

## Decisions

1. **AC-16 counts the slowest of the 20,** not the median. The first request after a start also waits for the load, which is named in the report but not counted.
2. **A real iPhone stays open,** so its GPU does too.

## Needs approval

- The vivo: two installs of the copy, 2.5 GB for the model, airplane mode on for a few minutes and then back as it was. The copy is removed at the end.

## Checks

- [ ] Testing
- Review and security testing: only if step 4 changes the app
