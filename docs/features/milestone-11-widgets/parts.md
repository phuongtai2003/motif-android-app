# Milestone 11 parts: home screen widgets (F14)

Status: Approved on 1 January 2027

Criteria and shared decisions are in `plan.md`, the screens in `design.md`. After each part both apps build and `./gradlew check` passes. Each part runs in its own worktree and branch, and is planned just before it is built. F11, F12 and F13 also belong to Milestone 11: parts 7 to 13 in `../milestone-11-picture/parts.md`.

| Part | Goal | Completes | Depends on | Size | Status |
|---|---|---|---|---|---|
| 1 | Widgets are designs in Feed, the reel and Library | AC-3 | Nothing | Big | Done |
| 2 | A typed request makes a widget | AC-1, AC-2 | Part 1 | Medium | Done |
| 3 | Widgets on the Android home screen | AC-4 | Part 1 | Big | Done, except the check on a real Android phone |
| 4 | Widgets on the iPhone home screen | AC-5 to AC-9 | Part 3 | Big | Done, except the check on a real iPhone |
| 5 | Live weather | AC-10, AC-11 | Parts 3 and 4 | Medium | Done, except the check on a real Android phone |
| 6 | Design of the day | AC-12 | Parts 3 and 4 | Small | Done, except the check on a real iPhone |

```
1 ─┬─ 2
   └─ 3 ── 4 ─┬─ 5
              └─ 6
```

Part 2 can run beside 3 or 4, and 5 beside 6. AC-6 to AC-9 are met on Android after part 3 and completed by part 4. After parts 1 to 3 the feature is of use on Android: a typed clock on the home screen.

## Part 1: widgets as designs

Two pull requests:

1. The seven kinds in `:domain:design` and `:core:render`: a drawing for each kind and size. Hidden.
2. The type `WIDGET`: ready-made widgets for each theme, Feed and its bar, the reel with the small home screen, Customize, the prompt, Library and Practice.

- **Hidden from users:** "Add to home screen" comes with part 3.
- **Plan:** `plan-part-1.md`.

## Part 2: a widget from a typed request

One pull request: the type and the kind in the sorting prompt and in the list of names that a request may use, the prompt for name, emoji and texts, and tile, chooser and example in Create.

- **Try early:** the 40 requests on the real model with the filter for names, which the trials didn't have.
- **Decide in the plan:** what happens with a request that fits no kind, such as "a battery widget".

## Part 3: the Android home screen

Two pull requests:

1. `:domain:widget` and `:data:widget`: the values for the next days with a set clock, and the files of a widget. Hidden.
2. `:feature:widget`: the widget, "Add to home screen", the sheet of the countdown, the three steps by hand, and the change at midnight.

- **Keep from the trials:** the size and place of each text comes from the drawing in Compose, which part 1 doesn't report yet. Remove the old texts before adding new ones, because the home screen reuses them. Draw rounded corners. Keep the picked design before asking, because the first update comes before the answer. Go to the home screen after each success: without that, the fourth widget in a row crashed the emulator's home screen, and all four were lost.
- **Decide in the plan:** the alarm for the change of the day. A window of 10 minutes needs no permission.
- **At the end:** a real Android phone, asked for then: 10 minutes for adding a widget, and one night for the change of the day on a phone that stops background work.

## Part 4: the iPhone home screen

Two pull requests:

1. The second target with its shared folder, pictures drawn while Motif is open, "Ready for your home screen" with its steps, and the clock and the date.
2. Month, countdown, progress and quote, and "Edit Widget" with all designs made ready.

- **Keep from the trials:** an entry for each minute, two hours ahead, asked for again after one. Digits as pictures, with the colon drawn between two digits, because the font moves it there. The page fills the whole widget, or a rim of glass shows in tinted icons. Colors stay with `widgetAccentedRenderingMode(.fullColor)`.
- **Keep out of the backup:** the shared folder gets `NSURLIsExcludedFromBackupKey`, like the database, because it holds the texts of widgets. `WidgetDataModule.ios.kt` doesn't set it yet.
- **Try early:** a whole day on the simulator, and the memory of the widget in its largest size.
- **Decide in the plan:** what the clock shows when iOS gives it no new entries in time. Never a wrong time.
- **Open:** a real iPhone needs a signing team. Until then the simulator has to do.

## Part 5: live weather

Two pull requests:

1. Cities and forecasts from Open-Meteo in `:data:widget`, the values for each hour, and the architecture test for the new connection. Hidden.
2. The sheet with the city, the credit, and new forecasts in the background on both platforms.

- **Decide in the plan:** whether the iPhone's widget gets the forecast itself, which WidgetKit allows, or only Motif does, and how a long city name such as "Copenhagen" fits into 2 x 2. `NetworkRulesTest` and two rules in `conventions.md` change with it: today nothing but model downloads goes online, and nothing opens an address.

## Part 6: design of the day

One pull request: the button in Library, its sheet, and the pictures of the newest 7 saved designs. At the end the brief and the history are updated.
