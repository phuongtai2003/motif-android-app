---
paths:
  - ".maestro/**"
---

# End-to-end flows

Each flow, the device it needs and what it leaves behind.

| What | Command |
|---|---|
| End-to-end flows | `maestro test .maestro/smoke.yaml` (needs a device; passes on the `Pixel_10_Pro_XL` emulator. Add `--device <serial>` when more than one is connected) |
| Slider flow: a dragged slider changes the prompt | `maestro test .maestro/slider.yaml` (needs a device; passes on the `Pixel_10_Pro_XL` emulator) |
| Slider ends flow: a drag from the end of a slider does not leave Detail | `maestro test .maestro/slider-ends.yaml` (needs an emulator with gesture navigation. Its positions fit the `Pixel_10_Pro_XL`, and it passes there) |
| Blur flow: one picture with blur and one without, to look at | `maestro test --test-output-dir <folder> .maestro/blur.yaml` (needs a device; passes on the `Pixel_10_Pro_XL` emulator) |
| Appearance flow: the picks are still selected after a restart | `maestro test .maestro/appearance.yaml` (needs a device; passes on the `Motif_No_Model` emulator. Runs from any picks and leaves the default picks. So on a device with own picks, write them down before a run and put them back after it) |
| AI models flow: Settings opens the list with every model | `maestro test .maestro/ai-models.yaml` (needs a device; passes on an emulator with the `pixel_10_pro_xl` profile and no model file. Scrolls to each model, whichever card is first. Taps no button of a model card, so nothing is downloaded) |
| Save flow: a saved design is in Library, also after a restart, and Feed stays where the user left it | `maestro test .maestro/save.yaml` (needs a device on which nothing is saved; passes on the `Pixel_10_Pro_XL` emulator. Its first check fails when something is. Removes its save mark at the end) |
| Collections flow: a design that is put into a collection is saved and is still there after a restart, and it stays saved when the collection is deleted | `maestro test .maestro/collections.yaml` (needs a device on which nothing is saved and no collection exists; passes on the `Pixel_10_Pro_XL` emulator. Its first two checks fail when something is. Deletes its collection and removes its save mark at the end) |
| Shuffle flow: Shuffle keeps the colors of a locked panel, and says "Everything is locked" when every panel is locked | `maestro test .maestro/shuffle.yaml` (needs a device; passes on the `Pixel_10_Pro_XL` emulator. Also fails when Shuffle leaves the prompt as it was. Saves nothing) |
| Panes flow: Feed and Detail side by side in a wide window | `maestro test --device <serial> .maestro/panes.yaml` (needs an emulator on which nothing is saved, with a window of at least 840 x 480 dp; passes on the `Motif_No_Model` emulator with the window below. Before: `adb -s <serial> shell wm size 1280x800` and `adb -s <serial> shell wm density 160`. After, also when it fails: `adb -s <serial> shell wm size reset` and `adb -s <serial> shell wm density reset`) |
| Choose a model flow: the screen shows every model of the list until "Not now", then Feed is first | `maestro test --device <serial> .maestro/choose-model.yaml` (only for a second emulator with no model file, after `adb -s <serial> shell pm clear dev.taiphuong.motif`. Never clear a device that holds the model file. Taps no button of a model card) |
| Engine reuse flow: a second run of the test screen finds the model loaded | `maestro test --device <serial> .maestro/engine-reuse.yaml` (needs a debug build and a ready model on the device. Two runs, about 2 minutes on the `Pixel_10_Pro_XL` emulator) |
| Model benchmark flow: one run of the test screen ends with a result and a saved file | `maestro test --device <serial> .maestro/model-benchmark.yaml` (needs a debug build and Gemma 4 E2B on the device. Passes on the `Pixel_10_Pro_XL` emulator) |
