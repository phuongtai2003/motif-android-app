# Milestone 11: home screen widgets, design

Status: Approved on 1 January 2027

How a widget looks in Motif and on the home screen, and how one gets there. Criteria are in `plan.md`.

## Feel

A widget is a small, bold design: one large value, one picture, one short text. In Motif it always stands on a little home screen, so that nobody takes it for a card.

## Flow

```
Create ── "a clock widget in pastel pink" ──┐
Feed ── Widgets ────────────────────────────┼─ REEL ── Add to home screen ─┐
Library ────────────────────────────────────┘                              │
Library, Saved ── Design of the day ───────────────────────────────────────┤
                                                                           ▼
             countdown: text and day   weather: city   all others: nothing
                                                                           │
   Android ── the phone asks ── Add ── on the home screen                  │
           └─ it can't ── "Add it by hand", three steps      ◄─────────────┤
   iPhone ─── "Ready for your home screen", three steps      ◄─────────────┘
```

## Widgets

| Widget | 2 x 2 | 4 x 2 | 4 x 4 |
|---|---|---|---|
| Clock, countdown | Text, small picture, value | Value on the left, picture on the right | Large picture, text, value |
| Date | Weekday, month, day, small picture | Day on a colored panel, weekday and month beside it | Large day |
| Month | The calendar | Weekday and day beside the calendar | Text and calendar |
| Weather | City, sky, temperature, high and low, "14:00 · Open-Meteo.com" | The same, larger | With the next four times of day |
| Progress | Ring | Percent and bar | Ring and bar |
| Quote | Line, small picture | Line beside the picture | Large picture and line |
| Design of the day | The design | The design and its name | The design |

- The layout belongs to the kind. Shuffle changes colors, corners, space, border, font and the looks of picture, text and value.
- A widget fills the area the phone gives it. Cells differ a lot: 4 x 2 was 406 x 225 dp on one launcher, and is about 338 x 160 on others.
- Its corners are those of the phone.

## Screens

**Reel:** the three sizes on a home screen in the design's own colors, with "Add to home screen" above the bar. In a low window the button moves into the bar. A cell in Feed shows 4 x 2 and 2 x 2.

**Create:** the type tile names the widget, such as "Clock widget". The chooser lists the seven kinds under "Widget".

**Countdown sheet:** the widget, a field for the text and a row for the day, which opens the calendar of Material 3. The widget changes while typing.

**Weather sheet:** a field for the city with the places found below it, then the widget with the real weather. The credit "Weather data by Open-Meteo.com" is always there and opens the browser.

**Three steps:** one sheet for the iPhone and for home screens that can't add widgets.

**Design of the day:** a button at the top right of Library, then a sheet with the widget and "Add to home screen".

## Other states

| State | What it shows |
|---|---|
| Added, Android | Motif goes to the home screen, which shows the new widget. Back in Motif, the reel is as before |
| "Cancel" in the phone's question | The reel, as before |
| No city found, no connection | The field in the error color with one sentence. "Try again" without a connection |
| Weather without a connection | The last forecast, hour by hour, for up to 7 days |
| No forecast for now | "–" and "No forecast" |
| The day of a countdown and after it | 0 |
| The widget was added before any design was ready | "Make a widget in Motif" |
| No saved design | "Save a design first" in place of the button |
| The design was deleted | The widget stays. Only the design of the day goes on without it, and says "Save a design first" when none is left |
| Dark, tinted or clear icons on iPhone | The widget keeps its colors |
| Motif wasn't opened for 40 days | Month and progress say "Open Motif once" |

## Text

| Where | Text |
|---|---|
| Feed, Create, reel | "Widgets". "Clock widget", "Date widget", "Month widget", "Weather widget", "Countdown widget", "Progress widget", "Quote widget". "Widget" |
| Create | "Describe a screen, a component or a widget". Example: "A clock widget in pastel pink" |
| Sheets | "Add to home screen". "Text", "Day", "City". "Add" |
| Weather | "Motif sends the city to Open-Meteo, never where you are." "No city found. Check the spelling." "No connection. Motif looks up cities online." |
| By hand, Android | "Add it by hand". "Your home screen doesn't let apps add widgets. It takes three steps, and the widget then shows this design." "Touch and hold an empty place on the home screen", "Tap “Widgets” or “Kit”, and look for Motif", "Drag the Motif widget to its place, or tap “Add”" |
| By hand, iPhone | "Ready for your home screen". "Apps can't add widgets on an iPhone. It takes three steps, and the widget then shows this design." "Touch and hold an empty place on the home screen", "Tap “Edit”, then “Add Widget”, and look for Motif", "Pick a size, tap “Add Widget” and choose “Red Gate”" |
| Design of the day | "Your home screen shows another of your saved designs each day." Above the three steps "this design" becomes "your saved designs" |

## Accessibility

- A widget on the home screen reads as one sentence, such as "Countdown, 12 days until Japan". A clock reads its time.
- Text on a widget has the contrast of every design (4.5 to 1). It doesn't grow with the phone's font size, because the area is fixed. At 200% the sheets scroll.

## Open points

None beyond the decisions in `plan.md`.
