# Part 1: how much light a phone can draw

Status: Measured and decided on 2 January 2027. Ticket: #470

A test app scrolls 20 designs in different forms and counts how long each frame takes. Its code stays out of Motif, as a patch in `evidence/part-1/`.

## Result

**Over whole runs the full look is fast enough: `dropShadow`, a bar with blur, and designs kept as a picture.** While new designs come in for the first time it is over the limit, see below. Without the pictures it is not, so part 3 needs them too, not only part 9.

The slowest tenth of the frames in ms, and how it compares to today. At most 10% slower passes. At least 99.8% of the frames of every form were within 32 ms.

| Light mode, 3 runs each | ms | To today | |
|---|---|---|---|
| T1 Today | 10.87 | | |
| T2 `dropShadow` | 11.97 | +10.1% | Fails |
| T3 Flat gradient | 12.89 | +18.6% | Fails |
| T4 Hairline | 11.38 | +4.7% | Passes |
| T5 Hairline, blur | 13.97 | +28.5% | Fails |
| T6 Hairline, new designs live | 12.39 | +14.0% | Fails |
| T7 Hairline, new designs as pictures | 9.30 | −14.4% | Passes |

| Together | Light, ms | To today | Dark, ms | To today |
|---|---|---|---|---|
| Hairline, solid bar, pictures: the planned C | 9.51 | −16.6% | 8.80 | −19.6% |
| `dropShadow`, solid bar, pictures: added | 10.01 | −9.0% | 9.69 | −16.5% |
| **`dropShadow`, blur, pictures: added** | **11.57** | **+5.2%** | **11.55** | **−0.5%** |

**The chosen look does not come from the plan's own rules.** These gave a hairline, a solid bar and pictures. The last two rows were added after that result, and they are few: two runs of each form in light, one in dark.

Why: the plan tried light and blur only with designs drawn live, and there both failed. But pictures save more than the light costs, so the rules would have thrown away light that a phone can draw. The limits stayed the same. The ten added runs had their own runs of today, 11.00 ms in light and 11.61 ms in dark.

**The weak point: designs that come in for the first time.** Each of them is drawn live once, before it is a picture. In a real Feed every new design is like that, and every picture that was let go. So the first way down, about 110 frames in each run, was also counted alone:

| First way down alone | Light, ms | To today | Dark, ms | To today |
|---|---|---|---|---|
| Hairline, solid bar, pictures | 10.29 | −15.2% | 9.88 | −15.7% |
| `dropShadow`, solid bar, pictures | 11.22 | −5.1% | 11.15 | −12.2% |
| **`dropShadow`, blur, pictures** | **13.36** | **+13.0%** | **14.78** | **+16.4%** |

There blur misses the limit of 10%. At least 99.1% of these frames were within 32 ms, and no more of them came after their deadline than today: 6 of 329, today 10 of 433. The designs at the top were drawn before the counting began, so they are in no number.

- The flat gradient was slower than `dropShadow`, so it is no cheaper form.
- Today's own runs lay at most 6% apart in each block, so by the rule below the phone was steady enough.
- 48 runs in under 12 minutes. The battery went from 33.6 to 36.4 °C, and the heat level stayed 0.
- "Motif Test" is removed. Motif and its widgets were the same before and after.

**For part 3:** measure the real Feed once more with the same limits. The test kept all 20 pictures until the app ended, so a limit for a long Feed is not measured. Count designs that come in for the first time alone, with the same limits. If blur fails there, the bar becomes solid. `GlassRulesTest` allows blur only in `:core:render` and changes together with the bar.

## What gets onto the phone

One app, **"Motif Test"**, id `dev.taiphuong.motif.speedtest`, 5 MB. It stands beside Motif and never opens, stops, changes or reads it. It has no permissions, so no network, needs no model, and brings its own 20 designs, always the same ones.

**What the developer does:** unlock the phone, tap "Install" if it asks, lay it down, and don't touch it until the end. A call or a locked screen stops the script, and it can go on later.

**What the screen shows:** a Feed that scrolls down and up by itself. No other app is opened, and no setting is changed.

**Afterwards** the script uninstalls "Motif Test" and checks that it is gone.

## What is compared

Today's Feed is measured in the same app: the real screen and a copy of the real bar, with designs from today's presets. The new forms have the arrangement of `01-feed-reel` and the same 20 titles. While they scroll, up to 8 designs are in view.

| | Light | Bar | Designs |
|---|---|---|---|
| T1 | Today | Today | Today |
| T2 | `dropShadow` | Solid | Today |
| T3 | Flat gradient | Solid | Today |
| T4 | Hairline | Solid | Today |
| T5 | Hairline | Blur | Today |
| T6 | Hairline | Solid | New, drawn live |
| T7 | Hairline | Solid | New, kept as a picture |

## The order

One run starts the test app again, scrolls twice through all designs, and reads the numbers. It takes 11 to 14 seconds.

| Step | What | Minutes |
|---|---|---|
| 1 | Install, and compile the app fully, so that Android doesn't do it in between | 1 |
| 2 | Each form once, not counted | 1 |
| 3 | T1 to T7, three rounds, each in another order, because a warm phone is slower | 4 to 5 |
| 4 | The best light, bar and designs **together** (C), against today: light T C C T C T, dark T C C T | 2 to 3 |
| 5 | Only if C fails: one step down, and step 4 again | 2 to 3 |
| 6 | Uninstall | Under 1 |

After 12 minutes the script starts no new run. Each run notes the temperature of the battery and Android's heat level. At level 3 it stops.

## The limits

A form is good enough when both are true:

- At least 90% of its frames are within 32 ms.
- Its slowest tenth is at most 10% slower than today's. This is the 90th percentile, as in `frame_times.py`. The middle one of its runs counts.

The app measures each frame itself, because Android rounds to whole milliseconds.

If today's own runs lie more than 10% apart, the result is not certain, and the developer hears that.

## Which result leads to which decision

| Result | Decision |
|---|---|
| T2 passes | Part 3 uses `dropShadow` |
| Only T3 passes | Flat gradient |
| Neither | Hairline and the small gray shadow. The table is not lit |
| T5 passes | The bar is glass, and the rule about blur changes (AC-6) |
| T5 fails | Solid bar. Only round buttons over a still design keep their blur |
| T6 passes | Part 9 draws shadow and light in every frame |
| Only T7 passes | Cells keep a picture of the design |
| Neither | Cells draw designs without depth |
| C fails | One step down at a time: designs as a picture, solid bar, flat gradient, hairline, designs without depth |

What counts at the end is C.

## Steps

- [x] 1. Build the app and the script
- [x] 2. Dry run of the whole session on an emulator. Its numbers decide nothing
- [x] 3. The developer gives the phone
- [x] 4. Measure, and remove the app
- [x] 5. Numbers and decision into this file
- [x] 6. The rule about blur in `conventions.md` and section 8 of `docs/motif.md`
- [x] 7. Pull request with documents only

## What this does not show

- **A screen with 90 or 120 Hz.** This one ran at 60 Hz. A faster one has less time for each frame.
- **An iPhone.** It gets the same form as Android.
- **Reading from the database,** or scrolling while the model works. All forms have their designs in memory.
- **Daily use.** The app is fully compiled, so all numbers may be a little better. The comparison stays fair.
