# Picture to design (F13)

Status: Approved on 2 January 2027

A photo or a screenshot becomes a design. Motif picks the colors from it, and Gemma says what it is about and which style fits. Everything happens on the phone. The parts are in `parts.md`, the screens in `design.md`.

## Flow

1. Create has a picture button in the text box. It offers "Choose a picture" and "Take a picture".
2. The picture shows as a small copy above the text. Words are optional.
3. "Make it": Gemma sorts the picture into the four chips, and the chip "Colors" says "From the picture".
4. Motif makes the design from its own blocks, saves it and opens it in the reel, as for a typed request.
5. Back in Create, the chips can be changed for another try with the same picture.

- **From another app on Android:** Share, then Motif, opens Create with the picture, as in step 2.
- **From another app on iPhone:** Share, then Motif, shows a small sheet: "Your picture is ready in Motif". iOS lets no share sheet open its app, so the user opens Motif, and Create shows the picture.
- **A screenshot:** the design gets the parts that the screenshot shows, built from Motif's own blocks. It never becomes a copy.
- **With a small model:** it can't see. Motif still takes the colors, and the user says in words what to make.

## Acceptance criteria

Adding a picture:

- **AC-1** The photo picker opens on both phones without asking for a permission. After "Cancel" in it, Create is as before.
- **AC-2** The picture can be replaced and removed, and is still there after rotation and after another app was open.
- **AC-3** "Take a picture" brings the photo into Create. Android asks for no permission, an iPhone asks once. After "Don't Allow", Motif says where to change it. A device without a camera doesn't offer it.
- **AC-4** On Android, Share from another app opens Create with the picture, also when Motif was closed.
- **AC-5** On iPhone, Share shows the small sheet, and the next time Motif opens or comes back, Create shows the picture. One that is older than a day is only deleted.
- **AC-6** Share takes one picture, and nothing else that is shared.
- **AC-7** A file that is no picture, or is broken or far too large, shows one short message, and Create stays as it was.

The design:

- **AC-8** Code picks the five colors, and the same picture always gives the same ones. Texts have a contrast of 4.5:1, and buttons stand out.
- **AC-9** "From the picture" is the first choice of the chip "Colors". Words win over the picture: "in pastel pink" gives pastel.
- **AC-10** With a Gemma model a picture without words gives a design, and the chips show what was found. Every chip can be changed.
- **AC-11** With Gemma 4 E2B, the theme fits in 8 of 10 photos. 9 of 10 screenshots are seen as an app, and in 7 of 10 at least half of the named parts are really there.
- **AC-12** No name, brand or text from a screenshot is in the design or its prompt.
- **AC-13** With a small model only the colors come from the picture, the text box says so, and "Make it" needs words.

Time and privacy:

- **AC-14** On a real Android phone the chips are filled at most 15 seconds after "Make it", with the model not loaded before, and the design opens after at most 30 seconds.
- **AC-15** Motif keeps neither the picture nor what Gemma says about it: not in the database and not in a log. Nothing leaves the phone, and the place where the photo was taken is never read.
- **AC-16** Two ways need a file for a while, which no backup holds and only Motif can read:
  - *Camera on Android:* the camera app writes the full photo into it, until Motif has read it. After a crash, the next start deletes it.
  - *Share on iPhone:* one small copy without place and date, until Motif opens the next time. That can be minutes or weeks. The next shared picture replaces it, and it can't be read while the phone is locked.

## Constraints

- No new library: AndroidX Palette exists only for Android. About 80 lines of common Kotlin did the same for six photos (`evidence/2-colors.png`).
- The picture is made smaller before anything else, and lives only in memory. When the phone ends Motif in the background it is gone, the text is not.
- Gemma gets the picture only in the sorting call of 7.7 in the brief. It answers with words from Motif's lists and one short subject. The design is then made as from typed words, so the prompts of Create stay as they are.
- The engine loads with its part for pictures only for such a request. All other requests load as today.
- A picture from another app is foreign data: one type, a size limit, read once, and nothing else of the intent is used.
- `NetworkRulesTest` forbids sharing out of Motif. That stays. Taking a picture in gets its own narrow exception.
- **The iPhone needs a third target,** `MotifShare`, beside the app and the widget. It is small Swift without the shared Kotlin code, because iOS ends a share extension at about 120 MB. So it makes the picture small while reading it, and puts it into its own folder of the App Group that the widget already uses.

**Rules that change with the parts:**

| Rule | Change | Part |
|---|---|---|
| `SharedCodeRulesTest`, "Platform imports" in `ios.md` | The file that opens photo picker and camera may name their iOS libraries | 10, 13 |
| `NetworkRulesTest` | The Android manifest and one file may take a shared picture | 12 |
| `IosProjectRulesTest`, "Xcode project" in `ios.md` | The camera sentence in `Info.plist`, the third target, and the App Group for three targets | 13 |
| "Platform code" in `conventions.md` | Swift stays small: the start of the app, the widget extension, and the share extension | 13 |
| `iosApp/` in `project-overview.md` | Names `MotifShare/` | 13 |

## Feasibility

Possible, with one big unknown: **how well and how fast Gemma reads a picture on a phone.** Part 7 measures that before anything is built on it.

- **Known:** the Gemma 4 E2B file that users already have contains the part for pictures, so nothing new is downloaded. The engine takes pictures on Android and iOS. The Qwen models read only text.
- **Not known:** if our own GPU library can run that part, if it freezes the screen while loading (Google's did, for 1.6 seconds), how much memory and time a picture costs, and if E2B is good enough at themes and screenshots.
- **Checked for iPhone:** the camera needs a sentence in `Info.plist` and one question by iOS. A share extension can't open its app: Apple allows that only to other kinds of extensions, and the known trick stopped working in iOS 18.
- **Known gaps, because there is no real iPhone and a simulator has no camera:** the camera with its question, a refusal and turned photos, the memory limit of the share sheet with very large photos, the lock of the shared file, and the speed of Gemma. On a simulator the photo picker and the share sheet can be checked, and that no camera is offered.

**Same code as the running tickets:** `NetworkRulesTest` (446), only in part 12. The Xcode project and the App Group belong to the widgets too, so part 13 starts after 446 and 447 are merged.

## Out of scope

- Several pictures, cutting a picture, and the picture itself inside a design.
- Remix or widgets from a picture, unless the words ask for a widget.
- Rebuilding a screenshot exactly.

## Assumptions

- A photo without words becomes a screen, as a typed request without a type does today.

## Decisions

- 2 January 2027: an iPhone gets all three ways, photo picker, camera and share sheet.
- 2 January 2027: when Gemma is too slow or too often wrong, "colors from a picture" stays as the whole feature.
- 2 January 2027: part 7 tries the Mac, an own simulator and an emulator first. The real phone is asked for when part 7 gets there.
