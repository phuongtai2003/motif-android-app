---
paths:
  - ".maestro/**"
---

# End-to-end flows

Each flow, the device it needs and what it leaves behind.

## On Android

Two emulators are used: `Pixel_10_Pro_XL` (`emulator-5554`, holds Gemma 4 E2B) and `Motif_No_Model` (`emulator-5556`, no model file). **Never run `pm clear` or uninstall the app on `Pixel_10_Pro_XL`**, because that deletes the model file and saved benchmark results. Add `--device <serial>` whenever more than one device is connected.

| What | Command |
|---|---|
| Smoke flow: Feed opens Detail and Back returns to Feed | `maestro test .maestro/smoke.yaml` (needs a device; passes on the `Motif_No_Model` emulator) |
| Slider flow: a slider that is dragged to the right and to the left changes the prompt both times | `maestro test .maestro/slider.yaml` (needs a device; passes on the `Motif_No_Model` emulator) |
| Slider ends flow: a drag from the end of a slider does not leave Detail | `maestro test .maestro/slider-ends.yaml` (needs an emulator with gesture navigation, and Maestro 2.14.0 or newer. Each drag starts at a point of the slider itself, so no position is measured. Passes on the `Motif_No_Model` emulator) |
| Blur flow: one picture of a music player card with a strong blur and one with blur 0, to look at | `maestro test --test-output-dir <folder> .maestro/blur.yaml` (needs a device; passes on the `Motif_No_Model` emulator) |
| Appearance flow: the picks are still selected after a restart | `maestro test .maestro/appearance.yaml` (needs a device; passes on the `Motif_No_Model` emulator. Runs from any picks and leaves the default picks. So on a device with own picks, write them down before a run and put them back after it) |
| AI models flow: Settings opens the list with every model | `maestro test .maestro/ai-models.yaml` (needs a device; passes on `Motif_No_Model`, which has no model file. Scrolls to each model, whichever card is first. Taps no button of a model card, so nothing is downloaded) |
| Save flow: a saved design is in Library, also after a restart, and Feed stays where the user left it | `maestro test .maestro/save.yaml` (needs a device on which nothing is saved; passes on the `Motif_No_Model` emulator. Its first check fails when something is. Removes its save mark at the end) |
| Collections flow: a design that is put into a collection is saved and is still there after a restart, and it stays saved when the collection is deleted | `maestro test .maestro/collections.yaml` (needs a device on which nothing is saved and no collection exists; passes on the `Motif_No_Model` emulator. It also types a name that is too long, and says "Cancel" to "Remove from saved?". Its first two checks fail when something is. Deletes its collection and removes its save mark at the end) |
| Shuffle flow: Shuffle keeps the colors of a locked panel, and says "Everything is locked" when every panel is locked | `maestro test .maestro/shuffle.yaml` (needs a device; passes on the `Motif_No_Model` emulator. Opens a music player card and taps "Play" first. Also fails when Shuffle leaves the prompt or its colors as they were. Saves nothing) |
| Quick mix flow: Feed has designs from the start, "Quick mix" adds more at its end, Feed keeps its place after a turn and after Detail, "Buttons" shows no card, and "All" shows its first design again | `maestro --device <serial> test .maestro/quick-mix.yaml` (needs a device; passes on the `Motif_No_Model` emulator in about 2.5 minutes. To see that a new install fills Feed by itself, run `adb -s <serial> shell pm clear dev.taiphuong.motif` before, but never on a device that holds the model file. The flow clears nothing itself and also passes on a longer Feed. It leaves 120 more designs in Feed, which nothing takes away again) |
| Panes flow: Feed and Detail side by side in a wide window | `maestro test --device <serial> .maestro/panes.yaml` (needs an emulator on which nothing is saved, with a window of at least 840 x 480 dp; passes on the `Motif_No_Model` emulator with the window below. Before: `adb -s <serial> shell wm size 1280x800` and `adb -s <serial> shell wm density 160`. After, also when it fails: `adb -s <serial> shell wm size reset` and `adb -s <serial> shell wm density reset`) |
| Choose a model flow: the screen shows every model of the list until "Not now", then Feed is first | `maestro test --device <serial> .maestro/choose-model.yaml` (only for a second emulator with no model file, after `adb -s <serial> shell pm clear dev.taiphuong.motif`. Never clear a device that holds the model file. Taps no button of a model card) |
| Engine reuse flow: a second run of the test screen finds the model loaded | `maestro test --device <serial> .maestro/engine-reuse.yaml` (needs a debug build and Gemma 4 E2B on the device. Two runs, about 2 minutes on the `Pixel_10_Pro_XL` emulator) |
| Model benchmark flow: one run of the test screen ends with a result and a saved file | `maestro test --device <serial> .maestro/model-benchmark.yaml` (needs a debug build and Gemma 4 E2B on the device. Passes on the `Pixel_10_Pro_XL` emulator) |

## On iOS

All fourteen flows of the table above run on both platforms with the same checks. `turn-ios.yaml`, `database-error-ios.yaml` and `start-fresh-ios.yaml` are for iOS only.

- Before: `scripts/run_ios.sh` builds the app and starts it on the iPhone 18 Pro simulator, and `scripts/run_ios.sh "iPad Pro 13-inch (M5)"` on the iPad. The simulator must be upright.
- Run: `maestro --device <simulator id> test .maestro/<flow>.yaml`. The id is in `xcrun simctl list devices booted`. One run at a time on each device.
- A new simulator: `xcrun simctl create "<name>" "iPhone 18 Pro"` prints its id, and `scripts/run_ios.sh "<name>"` builds, starts it and installs the app. After: `xcrun simctl shutdown <id>` and `xcrun simctl delete <id>`, which also deletes a model file in it.
- The model file, for `model-benchmark.yaml` and `engine-reuse.yaml`: start the app once, so that it makes its folders, and stop it with `xcrun simctl terminate <id> dev.taiphuong.motif`. Then copy the file with `cp -c models/gemma-4-E2B-it.litertlm "$(xcrun simctl get_app_container <id> dev.taiphuong.motif data)/Library/Application Support/models/"`. The app finds it at its next start. The first run of the engine writes a cache of 788 MB, so both need 3.3 GB. Do this in a new simulator and delete it after the run.
- After: `xcrun simctl shutdown "iPhone 18 Pro"`, or the iPad. `./gradlew check` needs no booted simulator.

| Flow | Simulator | What it leaves behind |
|---|---|---|
| `smoke.yaml`, `slider.yaml`, `blur.yaml`, `shuffle.yaml` | iPhone 18 Pro. They hold no positions that fit only one screen, but no other simulator was tried | Nothing. A changed value and a lock are gone when Detail closes |
| `choose-model.yaml` | A new iPhone 18 Pro only, because nothing clears the data of the app on iOS. Its first check fails when the question was answered before or a model is ready, so copy the model file after it | The answer, so it runs once on each simulator. The flows after it start in Feed |
| `ai-models.yaml` | iPhone 18 Pro | Nothing. It taps no button of a model card |
| `appearance.yaml` | iPhone 18 Pro | The default picks, as on Android. It also sees that iOS shows no "Dynamic" |
| `model-benchmark.yaml`, `engine-reuse.yaml` | A new iPhone 18 Pro with the model file, as above | Saved results, the model file and the cache of the engine. All go with the simulator |
| `save.yaml`, `collections.yaml` | iPhone 18 Pro, on which nothing is saved and no collection exists | Nothing. Each removes what it made at its end |
| `panes.yaml` | iPad Pro 13-inch (M5), upright, on which nothing is saved. Its window is wide enough, so nothing is set before | Nothing |
| `slider-ends.yaml` | iPhone 18 Pro. It holds no measured positions, but no other simulator was tried | Nothing. It turns the simulator back to portrait, also when it fails |
| `quick-mix.yaml` | iPhone 18 Pro, about 4 minutes. A new one shows that a new install fills Feed by itself | 120 more designs in Feed, and on a new simulator the answer "Not now". It turns the simulator back to portrait, also when it fails |
| `turn-ios.yaml` | iPhone 18 Pro and iPad Pro 13-inch (M5). For iOS only | Nothing. It turns the simulator back to portrait, also when it fails |
| `database-error-ios.yaml`, then `start-fresh-ios.yaml` | Only the one of `scripts/ios_error_screen.sh`. **Never run them on their own:** "Start fresh" removes every saved design | Nothing. The script deletes its simulator, also when a step fails. The SHA-256 sums and the pictures are in `build/ios-error-screen/` |

`scripts/ios_error_screen.sh` takes no argument and needs Xcode and about 2 minutes. It makes the simulator "Motif Error Screen", deletes the Keychain of that one, and compares all files of the app before and after the error screen, apart from the shader cache that iOS writes at every drawing. It refuses to start when a simulator of that name is there already.

What differs from Android when you write a flow:

- A cell of a grid is named with its type, such as "Electric Passport, card". So a flow looks for `"<name>, .*"`, also in `assertNotVisible`, where the short name would never match and the check would always pass. `copyTextFrom` gives the name with its type here and only the name on Android, so a flow keeps the part before the comma.
- A cell whose title is below the edge of the screen has no name yet. In landscape on the iPhone that is every cell of Feed and of Library until it is scrolled, and the save button of the cell is missing too.
- A toggle has no `checked`. Its state is its text, such as "Locked" or "Saved". `shared/assert-locked.yaml` and `shared/assert-saved.yaml` read it on both platforms.
- There is no Back key. The item "Feed" of the bar or the rail leads from Library to Feed, and a swipe down closes a sheet.
- `notVisible` and `visible` go by the whole screen, so an element also counts when only its edge is on the screen or another one lies over it. Scroll a control above "Shuffle" before a drag.
- A selected cell is `selected: true` itself, and on Android it is a `checked` parent of the cell. `shared/assert-selected.yaml` reads it on both platforms.
- A picked theme is `selected: true` too, and `checked` on Android. `shared/assert-dark-theme.yaml` reads it on both platforms. A picked mode is `checked: true` on both.
- An open dialog hides the screen behind it.
- Whether a list is at the same place is checked with `takeScreenshot` and `assertScreenshot`, as in `turn-ios.yaml`. A name only says that the cell is somewhere on the screen.
- A swipe takes no variable in `start` and `end`, so different positions need `when: platform`.
- Maestro can't make the swipe from the left edge that leads back. It is tried by hand.

What holds on both platforms:

- Run `quick-mix.yaml` last. It leaves 120 more designs, and `save.yaml` and `turn-ios.yaml` scroll to the end of Feed, which takes the iPhone more than a minute longer then.
- Android and iOS can run at the same time: one `maestro` on the emulator and one on the simulator, each with its `--device`. Start only when both are up, so when `adb -s <serial> shell getprop sys.boot_completed` says `1` and `xcrun simctl bootstatus <id>` has ended.
- **No `visible` or `notVisible` in `while` or `when`.** One that is not true waits 7 seconds, so every such loop ends with a wait. Read the upper or the lower of two names with `copyTextFrom` and compare it in a script, as in `shared/scroll-to-control.yaml`. To the end of Feed, `scrollUntilVisible` is enough.
- The designs of Feed are random. So no flow names a design: `shared/read-first-names.yaml` reads the first two names, and `shared/open-music-card.yaml` makes a card with "Play".
- A cell behind the top bar is found too. After a scroll the first cell that Maestro finds may not be on the screen, so `quick-mix.yaml` taps a point below the chips and reads the name in Detail.
- A pattern ignores upper and lower case. `(?-i)` in front of it changes that.

Shared subflows in `.maestro/shared/` (used by other flows, not run alone): `add-quick-mix.yaml`, `assert-dark-theme.yaml`, `assert-locked.yaml`, `assert-only-buttons.yaml`, `assert-same-detail.yaml`, `assert-saved.yaml`, `assert-selected.yaml`, `lock-panel.yaml`, `open-music-card.yaml`, `read-first-names.yaml`, `scroll-back-to-prompt.yaml`, `scroll-to-control.yaml`, `scroll-to-quick-mix.yaml`, `start-in-feed.yaml`.
