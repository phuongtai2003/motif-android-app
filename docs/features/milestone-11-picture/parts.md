# Milestone 11 parts 7 to 13: glossary, mix, picture to design

Status: Approved on 2 January 2027

The parent ticket is #459. The numbers go on from `../milestone-11-widgets/parts.md`. Each part has its own worktree and branch, is planned just before it is built, and is one pull request. After each part both apps build and `./gradlew check` passes.

| Part | Goal | Completes | Depends on | Size | Ticket |
|---|---|---|---|---|---|
| 7 | Measure how well and how fast Gemma reads a picture | Nothing, it decides about part 11 | Nothing | Small | #460 |
| 8 | A theme, style or color word opens its glossary page | F11, `../milestone-11-glossary/requirements.md` | Parts 6 and 11 of Milestone 12 | Medium | #461 |
| 9 | A design takes the look of another one | F12, `../milestone-11-mix/requirements.md` | Part 8 | Small | #462 |
| 10 | Create takes the colors from a chosen picture | AC-1, AC-2, AC-7 to AC-9, AC-13 | Part 5 of Milestone 12 | Medium | #463 |
| 11 | Gemma reads the picture | AC-10 to AC-12, AC-14 | Parts 7 and 10 | Medium | #464 |
| 12 | Android: a picture from the camera or from another app | AC-4, and its half of AC-3, AC-6, AC-16 | Part 10 | Medium | #465 |
| 13 | iPhone: a picture from the camera or from another app | AC-3, AC-5, AC-6, AC-16 | Part 12, and widget parts 5 and 6 | Medium | #466 |

```
7 ───────┐
10 ──┬── 11
     └── 12 ── 13
8 ── 9
```

7 can run at any time. 10 waits until Milestone 12 has drawn Create again, and 8 until it has drawn the prompt again and changed the presets (`../redesign/parts.md`). 9 comes after 8, which waits for the new Customize and the depth that 9 needs too. 11 changes Create like 12 and 13, so it never runs beside them. AC-15, privacy, counts for 10 to 13, each for what it adds.

**Same code as the widget parts 5 and 6:** part 8 changes the header of Library, like part 6. Part 12 changes `NetworkRulesTest`, like part 5. Part 13 changes the Xcode project.

## Part 7: the measurement

Throwaway code only. The pull request holds the results and the decision.

**First without a phone:** 20 pictures, 10 photos and 10 screenshots of apps, none private and none in the repository.

1. The Mac, with the model file of Motif: which prompt and picture size give answers that code can read, and how many are right (AC-11).
2. An own iOS simulator and an Android emulator, which other sessions share: if Motif's own engine loads with its part for pictures, and answers the same.

**Then on a real Android phone, at most 15 minutes,** asked for then. A separate test app, so that Motif and its data stay untouched:

| What | How | Good enough |
|---|---|---|
| Time from tap to answer, model not loaded | 5 times | At most 15 seconds in 4 of 5 |
| Time with the model loaded | 5 times | Recorded only |
| Longest frame while it loads | The same 5 starts | At most 100 ms. Today it is 81 ms |
| Memory, ordinary and GPU | Highest value, with and without a picture | The app is never ended in 10 requests |

| Result | F13 |
|---|---|
| Everything is good | Part 11 as planned |
| Only the GPU is bad for pictures | The picture is read on the CPU, within the same limits |
| Photos are good, screenshots are not | A screenshot is treated like a photo, without its parts. AC-11 and AC-12 change |
| Too slow, too much memory, or photos are wrong | Part 11 is not built. F13 is "colors from a picture", with parts 10, 12 and 13 |

The developer gets the result before part 11 is planned.

## Part 10: colors from a picture

The photo picker on both phones, the copy in the text box, the five colors, and the chip "Colors". Words are needed with every model until part 11, so the sentence for small models shows for all.

- **Try early:** the color rule with 30 pictures, also gray, very dark and nearly one-colored ones. The first try made some photos darker than they feel.
- **Decide in the plan:** the size of the small copy, and how both phones read turned photos.

## Part 11: Gemma reads the picture

The sorting call with a picture, the subject, the parts of a screenshot, and requests without words.

- **Keep:** the engine is loaded once for the whole request, not again for the design.
- **Decide in the plan:** how code keeps names and brands out of the subject (AC-12).
- **At the end:** 10 minutes on a real Android phone for AC-14.

## Part 12: camera and share sheet on Android

- **Try early:** sharing while Motif is closed, on another screen, and in the middle of a request. `MotifActivity` drops everything that comes with an intent today.
- **Security test:** yes, because other apps can now send something to Motif.

## Part 13: camera and share sheet on iPhone

- **Try early, on a simulator:** the third target with the App Group, and a shared picture of 48 megapixels with the memory it takes.
- **Decide in the plan:** how Motif notices a waiting picture when it comes back, and that the nightly job leaves it alone.
- **Security test:** yes. The known gaps in `requirements.md` go into `docs/project-overview.md`.
