# Milestone 10: export, remix and practice (F7, F8, F9, F10, F16)

Status: Clarified

A design can become Compose or SwiftUI code (F7), or a calmer or warmer version of itself (F8). The user sees what a vague prompt leaves open (F10), and practices by writing the prompt of a design (F9). The app icon can take the colors of each theme (F16).

## Flow

**Prompt sheet,** in the reel, and the same panel in Customize
1. Four buttons choose what the panel shows: "Full", "Vague", "Compose" or "SwiftUI". It always opens with "Full".
2. "Vague" shows a short prompt, three other designs that fit it just as well, and the details it leaves open.
3. "Compose" and "SwiftUI" show the design as code.
4. "Copy" copies what is shown.

**Remix,** the first panel in Customize
1. The user taps a wish such as "Calmer", or writes one.
2. Gemma picks new colors, corners, space, border or font. Code checks them, stores the new version and shows it.
3. All versions of the design stand in a row. A tap shows one. The bookmark keeps the one that is shown.

**Practice,** a fourth place in the bar
1. The user sees a design, writes the prompt that would make it, and taps "Check".
2. The result says which details were named, which were left out, and how the last guesses went.
3. "Full prompt" opens the Prompt sheet, "Next design" goes on.

**App icon,** in Appearance
1. The user picks one of four icons.
2. Android changes it when the user leaves Motif. iPhone changes it at once, and the system says so.

## Acceptance criteria

Code:

- **AC-1** "Compose" shows the design as it is now, also with unsaved changes. "Copy" copies a whole Kotlin file with its imports.
- **AC-2** The code compiles without a change for every look of every block and for the three templates, also when a text holds quotes, `$`, `\` or an emoji.
- **AC-3** The compiled code looks like the design at 360 x 740 dp: same order, texts, colors, corners, borders and font.
- **AC-4** The code needs only Foundation and Material 3, and `ui-tooling-preview` for its preview. When a design has blur, the first line names the library for it.

SwiftUI code:

- **AC-23** "SwiftUI" shows the design as it is now, also with unsaved changes. "Copy" copies the whole Swift file.
- **AC-24** The file compiles without a change for iOS 17 and later, in Swift 5 and Swift 6 mode, for every look of every block and for the three templates, also when a text holds quotes, `\`, `\(x)`, `%@`, `*` or an emoji.
- **AC-25** On an iPhone it looks like the design in Motif at 360 x 740: same order, texts, colors, corners, borders and font. A line may break at another word.
- **AC-26** The file needs nothing but SwiftUI, also for blur. Its texts grow with the text size of the phone.

Vague and full:

- **AC-5** The vague prompt names only the type, the style and the name of the design.
- **AC-6** The three other designs have the same parts and texts, and differ from the design and from each other in colors and in at least one of font, corners and looks.
- **AC-7** Every detail of the full prompt that the vague one leaves out is listed once, by group.

Remix:

- **AC-8** A remix changes only tokens. Order, texts, looks and everything locked stay.
- **AC-9** Each remix is a new design that knows its first version. The row of versions is still there after the app was closed.
- **AC-10** A remix is in Library once it is saved, and never in Feed or History.
- **AC-11** Texts keep a contrast of 4.5:1, and buttons stand out from what is behind them.
- **AC-12** With Gemma 4 E2B, 20 of 24 remixes (the six wishes on four new designs) go where the wish says, as far as code can measure it.
- **AC-13** A remix takes under 5 seconds on a real Android phone once the model is loaded.
- **AC-14** Without a Gemma model the panel says so and opens AI models. Cancel, an error and a reply that changes nothing leave no new version.

Practice:

- **AC-15** "Check" works without a model and without network.
- **AC-16** With a Gemma model, 80% of the details in 20 new guesses are found, and at most 5 are wrong. Without a model, 65%.
- **AC-17** A design that was guessed comes back only when no other is left.
- **AC-18** The result shows the average of the last 10 guesses and the details that are left out most often.
- **AC-19** The typed text survives rotation, and on Android an app kill. Motif doesn't store it after "Check".

App icon:

- **AC-20** Each of the four icons can be picked on Android and iPhone, and still shows after a restart of the phone and an update of the app.
- **AC-21** The app list shows Motif exactly once, before and after each change.
- **AC-22** The update that brings this keeps the icon that people already have on their home screen.

## Constraints

- Nothing is written to a file or shared, only copied. An export to a file needs its own question first.
- Nothing goes online.
- Small models don't remix and don't read guesses. Only the two Gemmas do, as with arranging.

## Feasibility

**Feasible.** One point of F16 is open, see below.

Tried on 1 January 2027 with the real Gemma 4 E2B on a computer. Times are tokens x 45 ms, the speed measured on a real Android phone. One run each.

| What | Tried | Result | Time, average and longest |
|---|---|---|---|
| Remix, 18 wishes on 4 designs | 72 | All can be used. Of 52 that code can measure, 45 go where the wish says | 2.3 s, 3.3 s |
| Remix, only the six wishes on buttons | 24 | 21 go where the wish says. Weak: calmer, 2 of 4 | as above |
| Reading guesses, word list in code | 12 new | 35 of 48 details found, 2 wrong | at once |
| Reading guesses, word list and Gemma | 12 new | 43 of 48 found, 3 wrong | 1.6 s |
| Compose export | 2 designs | About 170 lines each. Compiles as it is and looks like the app's drawing | at once |

- **Remix, weak spots:** "more serious" and "make the buttons green" often change too much, so they are not on a button. A wish such as "like an old computer" can change little on a gray design.
- **Gemma alone reads guesses worse than the word list,** because it invents what isn't said. So code reads first, and Gemma only adds.
- **The word list knows only English.** Guesses in Vietnamese need Gemma.
- **Copying the app's own drawing code doesn't work for blocks:** they stand at calculated places and use types of the app. So each look gets its own short piece of code to export.
- **Android has no call for changing an icon.** It switches between entries in the manifest (`activity-alias`). Launchers can take the icon off the home screen then, so that the user has to put it back. Not tried yet. Part 1 starts with this.
- **iPhone** has `setAlternateIconName`, and shows a system message at each change that can't be turned off.
- **Not checked:** E4B, speed on a phone, any of the four icons on a real home screen.

## Out of scope

- Saving the code as a file, other languages than Compose and SwiftUI, colored code.
- Mixing two designs (F12), and remixing order, texts or looks.
- Points, streaks and reminders in Practice.
- An icon that follows light and dark by itself.

## Decisions

Confirmed by the developer on 2027-01-01, with this plan:

1. **The icon is picked apart from the themes.** There is one theme for light and one for dark, so an icon that follows the theme would change each evening.
2. **Practice works for everyone.** The brief only has Gemma read the guess. Here code reads it, and Gemma adds what the word list doesn't know.
3. **Each remix is stored at once,** not only after Save, so that going back is one tap. Unsaved ones disappear after 30 days like other designs.
4. **The brief's `guess` column is dropped,** because nothing reads it again and it holds what the user typed.
5. **The vague prompt never shows the user's own request** from Create. It can already name details, and then the list of what is left open would be wrong.
