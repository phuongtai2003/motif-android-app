# Milestone 3, part 4: the screens plan

Status: Approved

Approved by the developer on 25 December 2026, together with every point of "Needs approval". The developer answered the six questions before that, on the same day. The answers are at the end, under "Answers of the developer". The plan is written with these answers.

Part 4 of `parts.md`, in twenty-three pull requests: 4a to 4k, with the old 4d cut into 4d, 4d2 and 4d3, the old 4f cut into 4f and 4f2, and with 4e2, 4e3, 4k2, 4k3, 4k4, 4k5, 4k6, 4k7 and 4k8, which were added after the approval (answers 8, 9, 11, 14, 16, 17 and 18, a bug found at the end of the part, and the test report). It completes AC-10 to AC-13, AC-15, AC-20 to AC-31 and AC-49 to AC-60.

The builder follows `.claude/rules/preferences.md`, `conventions.md` and `clean-code.md`. That means: no comments, names that say what the code does, small functions, at most two levels of nesting, expected failures as sealed results, and `CancellationException` is never caught. Scratch files stay inside the project folder. Nothing is written to the system temp folder.

## Approach

- The three screens live in `:feature:settings:impl`, which already holds Appearance. No module is added (AC-46). `:feature:settings:api` gets three nav keys.
- "AI models" and "Choose a model" show the same list. One composable, `ModelList`, and one ViewModel class, `AiModelsViewModel`, serve both. "Choose a model" adds a welcome above the list and one button below it, with a small ViewModel of its own for that button.
- The screens talk to `ModelRepository` and to three use cases: `PickModel` and `DeleteModel` of parts 1 and 3, and the new `DownloadModel`. They never see the job. If AC-49 fails, only `:data:generation` changes.
- The answer to "Choose a model" is a second value in the DataStore file of the pick. `:domain:generation` owns the rule that says whether the screen shows. `:app` asks the rule once at the start and keeps the splash screen until it has the answer.
- The real downloads are tested as early as `parts.md` says: right after 4e, the first pull request in which a button starts a download. They run on a second emulator that holds no model, and on the vivo. `emulator-5554` keeps its model file through the whole part.

Paths below use `K` for `src/main/kotlin/dev/taiphuong/motif` and `T` for `src/test/kotlin/dev/taiphuong/motif`.

| Letter | Path |
|---|---|
| `S`, `ST` | `feature/settings/impl/K/feature/settings/impl`, `feature/settings/impl/T/feature/settings/impl` |
| `SA` | `feature/settings/api/K/feature/settings/api` |
| `SR` | `feature/settings/impl/src/main/res/values/strings.xml` |
| `F`, `FT` | `feature/feed/impl/K/feature/feed/impl`, `feature/feed/impl/T/feature/feed/impl` |
| `DS`, `DST` | `core/designsystem/K/core/designsystem`, `core/designsystem/T/core/designsystem` |
| `D`, `DT` | `domain/generation/K/domain/generation`, `domain/generation/T/domain/generation` |
| `G`, `GT` | `data/generation/K/data/generation`, `data/generation/T/data/generation` |
| `CT` | `core/testing/K/core/testing` |
| `AT` | `architecture-tests/T/architecture` |
| `E` | `docs/features/milestone-3-models-on-phone/evidence/part-4` (git-ignored) |

## Architecture

```mermaid
flowchart TD
    app[":app<br/>CHANGED: MainViewModel asks the rule, MainActivity keeps the splash,<br/>MotifApp starts on Choose a model or Feed and lists three new entries"]
    nav[":core:navigation<br/>CHANGED: Navigator.replaceCurrent"]
    feed[":feature:feed:impl<br/>CHANGED: the Appearance button becomes the Settings button"]
    api[":feature:settings:api<br/>NEW: SettingsNavKey, AiModelsNavKey, ChooseModelNavKey"]
    settings["SettingsScreen, SettingsEntry<br/>NEW: two sticker cards, no ViewModel"]
    models["AiModelsScreen, AiModelsEntry<br/>NEW"]
    choose["ChooseModelScreen, ChooseModelEntry, ChooseModelViewModel<br/>NEW: welcome, the list, one button at the bottom"]
    list["ModelList, ModelCard, ModelQuestions, ModelTexts<br/>NEW: shared by both screens"]
    vm["AiModelsViewModel<br/>NEW: one onAction, MVI"]
    ask["NotificationQuestion<br/>NEW: asks before a Download goes on"]
    ds[":core:designsystem<br/>NEW: MotifProgressBar, MotifBusyProgressBar,<br/>MotifIcons.Settings and Model"]
    usecases[":domain:generation use cases<br/>NEW: DownloadModel, IsModelChoicePending<br/>USED: PickModel, DeleteModel"]
    contract["ModelRepository<br/>CHANGED: isModelChoiceAnswered, answerModelChoice"]
    data[":data:generation<br/>CHANGED: ModelChoiceStore keeps the answer,<br/>HuggingFaceModelRepository hands it on"]
    testing[":core:testing<br/>CHANGED: FakeModelRepository shows any state and holds the answer"]
    rules[":architecture-tests<br/>CHANGED: NetworkRulesTest, ModelRulesTest"]
    flows[".maestro and scripts/frame_times.py<br/>NEW: ai-models.yaml, choose-model.yaml, shared/answer-choose-model.yaml<br/>CHANGED: five flows and the script answer the screen"]

    app --> usecases
    app --> nav
    app --> api
    feed --> api
    settings --> api
    models --> list
    choose --> list
    models --> vm
    choose --> vm
    models --> ask
    choose --> ask
    choose --> contract
    choose --> nav
    list --> ds
    vm --> usecases
    vm --> contract
    usecases --> contract
    data --> contract
    testing --> contract
    rules -.reads.-> vm
    flows -.drives.-> app
```

`settings`, `models`, `choose`, `list`, `vm` and `ask` are in `:feature:settings:impl`. Everything there is `internal` except the three new entry builders.

## Main flow

A new install with no model. The user downloads the recommended model on "Choose a model" and goes on to Feed.

```mermaid
sequenceDiagram
    participant Activity as MainActivity
    participant Main as MainViewModel
    participant Rule as IsModelChoicePending
    participant Screen as ChooseModelScreen
    participant Ask as NotificationQuestion
    participant VM as AiModelsViewModel
    participant Download as DownloadModel
    participant Repo as ModelRepository
    participant Leave as ChooseModelViewModel
    participant Nav as Navigator

    Activity->>Main: state
    Main->>Rule: invoke()
    Rule->>Repo: isModelChoiceAnswered, then models
    Note over Activity: the splash screen stays until the answer is there
    Rule-->>Main: true, because there is no answer and no ready model
    Main-->>Activity: startScreen = CHOOSE_MODEL
    Activity->>Screen: the back stack starts with ChooseModelNavKey
    Screen->>Ask: tap on Download
    Ask->>Ask: asks on Android 13 or later without the permission
    Ask->>VM: Download(id), whatever the answer was
    alt the model asks for more memory than the phone has
        VM-->>Screen: memory question
        Screen->>VM: ConfirmMemoryWarning, or DismissMemoryWarning and nothing starts
    end
    VM->>Download: invoke(id)
    Download->>Repo: download(id)
    alt too little space
        Repo-->>Download: NoSpace
        Note over Screen: the card says how much is missing, the button stays Not now
    else the job starts
        Repo-->>Download: Started
        Download->>Repo: answerModelChoice()
        Repo-->>Leave: isModelChoiceAnswered = true
        Leave-->>Screen: the button reads Open Motif
    end
    Screen->>Leave: tap on the button at the bottom
    Leave->>Repo: answerModelChoice()
    Leave-->>Screen: hasLeft = true
    Screen->>Nav: replaceCurrent(FeedNavKey)
    Note over Nav: Feed is the only screen on the back stack. Back leaves the app
```

## Data and API

`:feature:settings:api`, new. Each is one file, as `AppearanceNavKey`:

```kotlin
@Serializable data object SettingsNavKey : NavKey
@Serializable data object AiModelsNavKey : NavKey
@Serializable data object ChooseModelNavKey : NavKey
```

`:core:navigation`, changed:

```kotlin
class Navigator(private val backStack: MutableList<NavKey>) {
    fun navigate(key: NavKey)
    fun goBack()
    fun replaceCurrent(key: NavKey)
}
```

`:core:designsystem`, new in `ExperimentalMaterial.kt` and `MotifIcons.kt`:

```kotlin
@Composable fun MotifProgressBar(fraction: Float, isWaving: Boolean, modifier: Modifier = Modifier)
@Composable fun MotifBusyProgressBar(modifier: Modifier = Modifier)

object MotifIcons {
    @DrawableRes val Settings: Int
    @DrawableRes val Model: Int
}
```

`:domain:generation`, changed and new:

```kotlin
interface ModelRepository {
    val models: Flow<List<ModelItem>>
    val isModelChoiceAnswered: Flow<Boolean>
    suspend fun answerModelChoice()
    suspend fun pick(id: ModelId): ModelPickResult
    suspend fun pickedFile(): ModelFile?
    suspend fun download(id: ModelId): ModelDownloadResult
    suspend fun stop(id: ModelId)
    suspend fun delete(id: ModelId)
    fun phoneMemoryGb(): Int
}

class DownloadModel @Inject constructor(private val modelRepository: ModelRepository) {
    suspend operator fun invoke(id: ModelId): ModelDownloadResult
}

class IsModelChoicePending @Inject constructor(private val modelRepository: ModelRepository) {
    suspend operator fun invoke(): Boolean
}
```

`:data:generation`, changed:

```kotlin
internal class ModelChoiceStore {
    val isAnswered: Flow<Boolean>
    suspend fun saveAnswer()
    suspend fun readPick(): ModelId?
    suspend fun savePick(id: ModelId?): Boolean
}
```

`:feature:settings:impl`, new:

```kotlin
internal sealed interface AiModelsAction {
    data class Download(val id: ModelId) : AiModelsAction
    data class Stop(val id: ModelId) : AiModelsAction
    data class Use(val id: ModelId) : AiModelsAction
    data class AskToDelete(val id: ModelId) : AiModelsAction
    data object ConfirmDelete : AiModelsAction
    data object DismissDelete : AiModelsAction
    data object ConfirmMemoryWarning : AiModelsAction
    data object DismissMemoryWarning : AiModelsAction
    data object DismissPickFailure : AiModelsAction
}

internal data class AiModelsUiState(
    val isLoading: Boolean = true,
    val models: List<ModelItem> = emptyList(),
    val deleteQuestion: ModelInfo? = null,
    val memoryQuestion: MemoryQuestion? = null,
    val showsPickFailure: Boolean = false,
) {
    fun canStartDownload(id: ModelId): Boolean
}

internal data class MemoryQuestion(val model: ModelInfo, val phoneMemoryGb: Int)

internal data class ChooseModelUiState(val isAnswered: Boolean = false, val hasLeft: Boolean = false)

fun EntryProviderScope<NavKey>.settingsEntry(navigator: Navigator)
fun EntryProviderScope<NavKey>.aiModelsEntry(navigator: Navigator)
fun EntryProviderScope<NavKey>.chooseModelEntry(navigator: Navigator)
```

`:app`, changed:

```kotlin
internal enum class StartScreen { CHOOSE_MODEL, FEED }

internal data class MainUiState(val appearance: Appearance? = null, val startScreen: StartScreen? = null)

@Composable fun MotifApp(appearance: Appearance, startScreen: StartScreen, showDeveloperTools: Boolean)
```

Which screen has which kind of ViewModel:

| Screen | ViewModel | Why |
|---|---|---|
| Settings | none | It holds no data. Its three callbacks only navigate, and the entry builder passes them |
| "AI models" | `AiModelsViewModel`, MVI with one `onAction` | Nine actions, more than the five of `conventions.md` |
| "Choose a model" | the same `AiModelsViewModel` for the list, and `ChooseModelViewModel`, MVVM with one function `leave()` | The list is the same list. The button at the bottom is one action |

## Behavior

The start of the app:

- **The rule:** `IsModelChoicePending` reads the answer first. With an answer it says no and does not read the models. Without an answer it reads the models once and says yes when none is ready.
- **`MainViewModel` asks once,** when it is made. `startScreen` is `null` until the rule has answered. `MainActivity` keeps the splash screen while the appearance or `startScreen` is `null`, with the `KeepSplashScreen` it has today. Feed is never drawn first (AC-51).
- **The back stack** starts with `ChooseModelNavKey` or `FeedNavKey`. A back stack that Android brings back after it closed the process wins over the rule, as today.
- **`MainActivity` still does not read its intent.** Only the rule picks the first screen.
- **From 4i on, every start makes the model repository,** and with it WorkManager. A download that a force stop cut off then goes on at the next start, and not only when "AI models" opens.

"Choose a model":

- **Nothing is chosen for the user.** No card is filled when the screen opens, and no request leaves the phone before a tap on Download (AC-52, AC-8).
- **The answer** is stored in two places: `DownloadModel` stores it when `download` gives `Started`, and `ChooseModelViewModel.leave()` stores it at a tap on the button at the bottom. `NoSpace`, `OtherDownloadActive`, `NotNeeded` and a Cancel in the memory question store nothing (AC-54).
- **`DownloadModel` serves both screens.** A download that starts on "AI models" stores the answer too. That is harmless: the user only reaches "AI models" after the question was answered or with a ready model.
- **The button at the bottom** reads "Not now" while there is no answer and "Open Motif" from then on. It stays "Open Motif" after Stop, because the answer is never taken back. The hint under the list changes with it.
- **Leaving:** `leave()` stores the answer first and then sets `hasLeft`. The entry builder sees `hasLeft` and calls `navigator.replaceCurrent(FeedNavKey)`. The order matters: the write belongs to the coroutine of the ViewModel, and that coroutine is cancelled when the screen goes away. A write that only starts at that moment could be lost.
- **An answer that can't be saved** shows no message. The user reaches Feed, and the screen shows once more at the next start.
- **The answer stays** when the last model is deleted, and no code removes it (`requirements.md`, assumptions).
- **Back on this screen leaves the app.** No code is needed: Navigation 3 handles Back only when the back stack has more than one screen. With no answer stored, the next start shows the screen again.

The list of models, on both screens:

- **One card for each model,** in the order of `models.json`. Until the first list arrives, `MotifLoadingIndicator` shows in the middle. The column is at most 600 dp wide.
- **Texts and buttons of each state** are the table "The states of a model card" of `design.md`. Download, Continue and Retry all send `Download(id)`. Continue is the button of a model that is not installed and has saved bytes.
- **A second tap can't start a second job (AC-12):** a card that waits, downloads or checks has no Download button, and the repository keeps one job for each model.
- **Another model is busy (AC-22):** a model is busy while it waits for Wi-Fi, downloads or is checked. `canStartDownload(id)` is false while another model is busy. Download, Continue and Retry are then disabled. Use, Stop and Delete stay on.
- **Stop** calls `ModelRepository.stop`. The card then shows "Paused" with the saved bytes, because that is what the repository reports.
- **Use** calls `PickModel`. `NotSaved` shows the message "Couldn't save your choice. Try again.", the text Appearance already has (`settings_save_failure`). `NotReady` shows nothing: the list already tells the truth.
- **Delete** opens the question. Confirm calls `DeleteModel`, which closes the engine first when the model is the picked one. Cancel changes nothing (AC-24). No screen calls `ModelRepository.delete`, `pick` or `download` directly, and an architecture rule checks it.
- **The memory question (AC-11)** shows at a tap on Download or Retry when the model asks for more memory than `phoneMemoryGb()` and has no saved bytes. A model with saved bytes was confirmed before, so Continue does not ask again.
- **The question about notifications (AC-15)** comes before everything else at a tap on Download, Continue or Retry. It shows on Android 13 or later while the permission is not granted. Whatever the user answers, the action goes on to the ViewModel. After two refusals Android stops showing the dialog and answers "no" by itself, so the tap still works. The id of the waiting model is kept with `rememberSaveable`, so a rotation during the dialog loses nothing.
- **Sizes:** GB with one decimal place, counted with 1000, and MB below 0.1 GB, as the notification writes them: "2.5 GB", "40 MB", "1.9 of 3.5 GB", "40 MB of 3.5 GB".
- **Progress** follows the reports of the job: about once a second.
- **What a screen reader gets:** the name of a model is a heading. The picked card has the state "In use". Each button carries the name of its model, such as "Download Gemma 4 E2B". The bar reports its value. An error sentence is a polite live region, so it is read once.
- **Motion:** the card color changes with `MaterialTheme.motionScheme.defaultEffectsSpec()`. The bar goes flat through its own `amplitude`. Compose follows "Remove animations" of Android by itself.
- **Rotation** keeps both questions, because they are in the state of the ViewModel. After the process was closed they are gone, and the list shows what is on the phone.

Settings and Feed:

- **Settings** has two cards. Each card is one button with its title and its line as the name. The screen has no loading, empty or error state.
- **Feed:** the Appearance button becomes the Settings button, in the same place and shape, with the gear icon and the name "Settings".
- **`:app` lists `settingsEntry` and `aiModelsEntry` from 4e on,** and `chooseModelEntry` from 4i on. Before that the screens exist, but nothing opens them.

The flows:

- **`.maestro/shared/answer-choose-model.yaml`** waits for the first screen and taps "Not now" or "Open Motif" when one of them is there. The six flows that start in Feed call it after their first `launchApp`: `smoke`, `slider`, `slider-ends`, `blur`, `appearance` and the new `ai-models`. `model-benchmark.yaml` does not change.
- **No flow clears the state of the app, taps Download or taps Delete.** `choose-model.yaml` needs a device with no model and no stored answer. It says so at its top, and its first step fails on any other device without changing anything.
- **`scripts/frame_times.py`** taps the same button after it opened the app, when it is there.

## Devices

No device is connected today. This is what each device holds and what it is used for.

| Device | Holds | Used for | Never |
|---|---|---|---|
| `emulator-5554`, the AVD `Pixel_10_Pro_XL` | The real E2B file, pushed with `adb`, a debug build and the saved benchmark results | The flows "with a model" at the end of the part | Uninstall, clear, an install with another key, a tap on Download or Delete |
| `emulator-5556`, a new AVD `Motif_No_Model` | Nothing | AC-50, the Wi-Fi cuts, AC-57, the flows "without a model", every release build | |
| vivo V2352A, `<vivo-serial>` | A debug build and both pushed model files | AC-49, once | Uninstall, clear, an install with another key |

**The second emulator.** It is made once, before 4e:

```
~/Library/Android/sdk/cmdline-tools/latest/bin/avdmanager create avd --name Motif_No_Model \
    --package "system-images;android-37.0;google_apis_playstore_ps16k;arm64-v8a" --device pixel_10_pro_xl
~/Library/Android/sdk/emulator/emulator -avd Motif_No_Model -port 5556
```

- The system image is the one `Pixel_10_Pro_XL` uses, so nothing is downloaded. `disk.dataPartition.size=10G` is set in its `config.ini`, as on the first emulator.
- **The guard:** before each command that clears, uninstalls or installs a release build, `adb -s emulator-5556 emu avd name` must answer `Motif_No_Model`. Each of these commands names `-s emulator-5556`. Maestro gets `--device emulator-5556`.
- Its Wi-Fi counts as unmetered. `adb -s emulator-5556 shell svc wifi disable` leaves only its mobile data, which is metered.

**The vivo.** Its `models` folder was made with `adb`, so the app may not be able to write a partial file there. The run moves that folder aside and lets the app make its own:

1. The developer says yes and connects the phone to Wi-Fi that is not metered. `adb -s <vivo-serial> shell df /storage/emulated/0` must show at least 3.5 GB free. If not, work stops and the developer decides which pushed file goes.
2. `./gradlew :app:assembleDebug`, then `adb -s <vivo-serial> install -r app/build/outputs/apk/debug/app-debug.apk`. The developer confirms on the phone. The debug key is the same, so the data stays.
3. `adb -s <vivo-serial> shell mv /storage/emulated/0/Android/data/dev.taiphuong.motif/files/models /storage/emulated/0/Android/data/dev.taiphuong.motif/files/models-pushed`. This is a rename. Both pushed files stay on the phone.
4. `adb logcat -G 16M`, `adb logcat -c`, and the time of the phone is noted. Feed, Settings, "AI models", Download on the recommended model, "Allow" for notifications. When the card says "Downloading", the speed is read from two sizes of the partial file.
5. The developer unplugs the phone and turns the screen off. Nobody touches it for the expected time plus 5 minutes, at most 60 minutes.
6. The developer plugs the phone in again and turns the screen on. The builder reads what is listed under "AC-49" below.
7. The phone is put back as it was: the downloaded file is removed with `adb shell rm -r` on the app's own `models` folder, and `models-pushed` gets its old name back. `ls -l` must then show both pushed files with their sizes of the list.

## Steps

Each pull request ends with `./gradlew spotlessApply`, a read of what it changed, and `./gradlew check`. The steps name this once as "the usual end".

### Pull request 4a: `milestone-3/4a-progress-bar-icons`

Hidden by: no screen uses the bar or the icons. Only the sticker sheet picture shows them.

- [x] 1. The plan and the cut of the part in the docs
      Files: `docs/features/milestone-3-models-on-phone/plan-part-4.md`, `docs/features/milestone-3-models-on-phone/parts.md` (change: 4d becomes 4d, 4d2 and 4d3 with the names and lines of this plan, the lines of the other rows, and `ChooseModelNavKey` moves from 4h to 4i), `docs/features/milestone-3-models-on-phone/design.md` (change: the sentence of a server error is "The download failed. Try again." in the table of the states and in "Text", and the open points say that the developer keeps the symbol, "Open Motif" and the wording)
      Check: the table of `parts.md` and "Decisions to check" 1 of this plan say the same
- [x] 2. `MotifProgressBar` and `MotifBusyProgressBar` (AC-12, AC-31)
      Files: `DS/ExperimentalMaterial.kt` (change: both wrap Material's `LinearWavyProgressIndicator`, the first with `amplitude` 0 when `isWaving` is false, in `primary` on a track of `surfaceContainerHighest`), `DST/MotifProgressBarTest.kt` (new)
      Check: `./gradlew :core:designsystem:testDebugUnitTest :architecture-tests:test`
- [x] 3. The icons `Settings` and `Model` (AC-26, AC-31)
      Files: `core/designsystem/src/main/res/drawable/ic_settings.xml`, `ic_model.xml` (new: the Material Symbols "settings" and "smart_toy" in the rounded style, the `android:tint` attribute removed), `DS/MotifIcons.kt` (change), `core/designsystem/licenses/MaterialSymbols-NOTICE.txt` (change: ten icons, two new lines, the day of the download), `DST/StickerSheetScreenshotTest.kt` (change: the sheet shows the two icons and the bar flat, waving and busy)
      Check: `./gradlew :core:designsystem:recordRoborazziDebug`, look at the two changed pictures once, then `./gradlew verifyRoborazziDebug` in its own call, then the usual end

### Pull request 4b: `milestone-3/4b-settings-screen`

Hidden by: `:app` does not list `settingsEntry`, and Feed still opens Appearance.

- [x] 4. `SettingsNavKey` and `AiModelsNavKey` (AC-26, AC-46)
      Files: `SA/SettingsNavKey.kt`, `SA/AiModelsNavKey.kt` (new), `feature/settings/api/api/api.api` (change, written by `./gradlew updateKotlinAbi`)
      Check: `./gradlew checkKotlinAbi`, and the dump differs only by the two keys
- [x] 5. The top bar and the icon sticker that the three screens share
      Files: `S/SettingsTopBar.kt` (new: the private `AppearanceTopBar` of `AppearanceScreen.kt` with the title as a parameter), `S/AppearanceScreen.kt` (change: uses it), `S/IconSticker.kt` (new: a box with `stickerShape()` as its background and an `Icon` in it)
      Check: `./gradlew :feature:settings:impl:testDebugUnitTest`, and the Appearance pictures still match
- [x] 6. The Settings screen (AC-26, AC-29, AC-31)
      Files: `S/SettingsScreen.kt` (new: `SettingsScreen(onAppearanceClick, onAiModelsClick, onBack)`, two `Card` with a click, one column of at most 600 dp), `S/SettingsEntry.kt` (new), `SR` (change: the four texts of "Feed and Settings" in `design.md`), `ST/SettingsScreenTest.kt`, `ST/SettingsScreenScreenshotTest.kt` (new: 412 dp and 200% font size, each in light and dark)
      Check: `./gradlew :feature:settings:impl:testDebugUnitTest`, record, look at the four new pictures once, verify, then the usual end

### Pull request 4c: `milestone-3/4c-ai-models-viewmodel`

Hidden by: nothing on screen changes.

- [x] 7. The fake shows any state
      Files: `CT/FakeModelRepository.kt` (change: `show(info, state)` sets the state of one model, and the `models` flow sends the new list. The parameters it has today stay)
      Check: `./gradlew :core:testing:assemble :feature:benchmark:impl:testDebugUnitTest`
- [x] 8. `AiModelsViewModel` with the list, Download, Stop and Use (AC-12, AC-23, AC-25, AC-27)
      Files: `feature/settings/impl/build.gradle.kts` (change: `implementation(projects.domain.generation)`), `S/AiModelsAction.kt` (new: `Download`, `Stop`, `Use`, `DismissPickFailure`), `S/AiModelsUiState.kt` (new: `isLoading`, `models`, `showsPickFailure`), `S/AiModelsViewModel.kt` (new: collects `models`, calls `ModelRepository.download` and `stop`, and `PickModel`), `ST/AiModelsViewModelTest.kt` (new)
      Check: `./gradlew :feature:settings:impl:testDebugUnitTest :architecture-tests:test`, then the usual end

### Pull request 4d: `milestone-3/4d-model-card`

Hidden by: no screen shows the card.

- [x] 9. The texts of a model (AC-27)
      Files: `S/ModelTexts.kt` (new: the size, the saved bytes of the total, and the state text of every state), `SR` (change: the texts of "AI models" in `design.md` for the size line, the mark, the note, the states and the errors), `ST/ModelTextsTest.kt` (new)
      Check: `./gradlew :feature:settings:impl:testDebugUnitTest`
- [x] 10. The card of a model that is not installed, ready or in use (AC-12, AC-27)
      Files: `S/ModelCard.kt` (new: `ModelCard(item, canStartDownload, onAction)`. The sticker, the name as a heading, the mark or the note, the line about the model, the size and the memory, the state text, and the buttons Download and Use with the name of the model for a screen reader. The picked card is filled, has the cookie sticker with the check and the state "In use"), `SR` (change: Download, Use, and their names with the model), `ST/ModelCardTest.kt` (new)
      Check: `./gradlew :feature:settings:impl:testDebugUnitTest`, then the usual end

### Pull request 4d2: `milestone-3/4d2-download-states`

Hidden by: no screen shows the card.

- [x] 11. The card of a download: paused, waiting for Wi-Fi, downloading, checking (AC-12, AC-13, AC-23)
      Files: `S/ModelCard.kt` (change: the bar flat, waving or busy as the table of `design.md` says, and the buttons Stop and Continue), `SR` (change), `ST/ModelCardStatesTest.kt` (new)
      Check: `./gradlew :feature:settings:impl:testDebugUnitTest`
- [x] 12. The card of the four errors (AC-10, AC-20, AC-21)
      Files: `S/ModelCard.kt` (change: the error sentence in `error` as a polite live region, the flat bar when bytes are saved, and Retry), `SR` (change), `ST/ModelCardStatesTest.kt` (change)
      Check: `./gradlew :feature:settings:impl:testDebugUnitTest`, then the usual end

### Pull request 4d3: `milestone-3/4d3-ai-models-screen`

Hidden by: `:app` does not list `aiModelsEntry`.

- [x] 13. The list that both screens share
      Files: `S/ModelList.kt` (new: `ModelList(state, onAction, header, footer)`: the loading indicator or one `ModelCard` for each model, at most 600 dp wide, with a place above and below the cards)
      Check: used by step 14
- [x] 14. The "AI models" screen (AC-27, AC-29)
      Files: `S/SaveFailureMessage.kt` (new: the private `SaveFailureMessage` of `AppearanceScreen.kt`, moved), `S/AppearanceScreen.kt` (change: uses it), `S/AiModelsScreen.kt` (new: `AiModelsScreen(state, onAction, onBack)` with `SettingsTopBar`, the intro text above the cards, and the message for a pick that was not saved), `S/AiModelsEntry.kt` (new), `SR` (change: the intro), `ST/ShowAiModels.kt` (new: fixed states for tests and pictures), `ST/AiModelsScreenTest.kt`, `ST/AiModelsScreenScreenshotTest.kt` (new: 412 dp in light and dark, with one model in use and one downloading)
      Check: `./gradlew :feature:settings:impl:testDebugUnitTest`, record, look at the two new pictures once, verify, then the usual end

### Pull request 4e: `milestone-3/4e-feed-opens-settings`

From here on, every button that shows also works. Delete and the memory question come with 4f.

- [x] 15. The question about notifications (AC-15)
      Files: `feature/settings/impl/build.gradle.kts` (change: `implementation(libs.androidx.activity.compose)`), `S/NotificationQuestion.kt` (new: a pure function that says whether to ask, from the Android version and the permission, and a composable that wraps `onAction`), `S/AiModelsEntry.kt` (change: uses it), `ST/NotificationQuestionTest.kt` (new, with Robolectric and an `ActivityResultRegistry` of the test)
      Check: `./gradlew :feature:settings:impl:testDebugUnitTest`
- [x] 16. Feed's button opens Settings (AC-26)
      Files: `F/FeedScreen.kt` (change: `onSettingsClick`, `SettingsButton`, `MotifIcons.Settings`), `F/FeedEntry.kt` (change: `navigator.navigate(SettingsNavKey)`), `feature/feed/impl/src/main/res/values/strings.xml` (change: `feed_settings` in place of `feed_appearance`), `FT/FeedScreenTest.kt`, `FT/ShowFeed.kt` (change), `app/K/MotifApp.kt` (change: lists `settingsEntry` and `aiModelsEntry`)
      Check: `./gradlew :feature:feed:impl:recordRoborazziDebug`, look at the changed Feed pictures once (only the icon may differ), verify, `./gradlew :app:assembleDebug`
- [x] 17. The flows (AC-26, AC-27)
      Files: `.maestro/appearance.yaml` (change: Feed, Settings, Appearance, and Back twice), `.maestro/ai-models.yaml` (new: Feed, Settings, "AI models", both names of the list, Back twice. No tap on a button of a card), `.claude/rules/conventions.md` (change: one line for the new flow)
      Check: the usual end. Then both flows once on `emulator-5556`
- [x] 18. AC-50 and the points of the security report on `emulator-5556`
      Check: the run "After 4e, on the second emulator" below. Its numbers go into the description of the pull request
- [x] 19. AC-49 on the vivo
      Check: the run "AC-49" below. If the download does not finish, work stops here and the developer decides

### Pull request 4f: `milestone-3/4f-delete-memory-questions`

- [x] 20. Delete with its question (AC-24)
      Files: `S/AiModelsAction.kt` (change: `AskToDelete`, `ConfirmDelete`, `DismissDelete`), `S/AiModelsUiState.kt` (change: `deleteQuestion`), `S/AiModelsViewModel.kt` (change: `DeleteModel`), `S/ModelQuestions.kt` (new: the `AlertDialog` of the delete question), `S/ModelList.kt` (change: shows it), `S/ModelCard.kt` (change: Delete where the table of `design.md` has it), `SR` (change), `ST/AiModelsViewModelTest.kt`, `ST/ModelCardStatesTest.kt` (change), `ST/ModelQuestionsTest.kt` (new)
      Check: `./gradlew :feature:settings:impl:testDebugUnitTest`
- [x] 21. The memory question (AC-11)
      Files: `S/AiModelsAction.kt` (change: `ConfirmMemoryWarning`, `DismissMemoryWarning`), `S/AiModelsUiState.kt` (change: `memoryQuestion`, new `MemoryQuestion`), `S/AiModelsViewModel.kt`, `S/ModelQuestions.kt`, `S/ModelList.kt`, `SR` (change), `ST/AiModelsViewModelTest.kt`, `ST/ModelQuestionsTest.kt` (change)
      Check: `./gradlew :feature:settings:impl:testDebugUnitTest`
- [x] 23. The end of AC-50 on `emulator-5556`: Delete
      Check: `ls -l` of the `models` folder before, a tap on Delete and on its confirm button on the card with the partial file of step 18, and `ls -l` after. The folder is empty

### Pull request 4f2: `milestone-3/4f2-busy-buttons`

- [x] 22. Buttons that are off while another model is busy (AC-22)
      Files: `S/AiModelsUiState.kt` (change: `canStartDownload`), `S/ModelList.kt` (change: passes it to each card), `ST/AiModelsViewModelTest.kt`, `ST/ModelCardStatesTest.kt` (change)
      Check: `./gradlew :feature:settings:impl:testDebugUnitTest`, then the usual end

### Pull request 4g: `milestone-3/4g-choose-model-rule`

Hidden by: nothing reads the rule.

- [x] 24. The answer in the file of the pick (AC-53)
      Files: `G/ModelChoiceStore.kt` (change: a second key, `isAnswered`, `saveAnswer`. A file that can't be read counts as not answered), `GT/ModelChoiceStoreTest.kt` (change)
      Check: `./gradlew :data:generation:testDebugUnitTest`
- [x] 25. The contract and the repository
      Files: `D/ModelRepository.kt` (change: `isModelChoiceAnswered`, `answerModelChoice`), `G/HuggingFaceModelRepository.kt` (change: hands both to the store), `CT/FakeModelRepository.kt` (change: holds the answer), `GT/HuggingFaceModelRepositoryTest.kt` (change)
      Check: `./gradlew :domain:generation:test :data:generation:testDebugUnitTest`
- [x] 26. `IsModelChoicePending` (AC-51, AC-53, AC-55)
      Files: `D/usecase/IsModelChoicePending.kt` (new), `DT/usecase/IsModelChoicePendingTest.kt` (new)
      Check: `./gradlew :domain:generation:test`
- [x] 27. `DownloadModel`, and "AI models" uses it (AC-54)
      Files: `D/usecase/DownloadModel.kt` (new), `DT/usecase/DownloadModelTest.kt` (new), `S/AiModelsViewModel.kt`, `ST/AiModelsViewModelTest.kt` (change)
      Check: `./gradlew :domain:generation:test :feature:settings:impl:testDebugUnitTest`
- [x] 28. Two architecture rules (AC-8, AC-24)
      Files: `AT/ModelRulesTest.kt` (change: no production file of a feature has the text of a call to `pick`, `download` or `delete` of a model repository), `AT/NetworkRulesTest.kt` (change: the rule reads the whole text of a file and not only its imports, and also names `com.google.ai.edge.litertlm.ModelSync`, `com.google.ai.edge.litertlm.RangeFetcher`, `android.app.DownloadManager` and `android.webkit`)
      Check: `./gradlew :architecture-tests:test`, then the usual end

### Pull request 4h: `milestone-3/4h-choose-model-screen`

Hidden by: there is no nav key and no entry for the screen yet.

- [x] 29. `ChooseModelViewModel` (AC-53, AC-54)
      Files: `S/ChooseModelUiState.kt`, `S/ChooseModelViewModel.kt` (new: collects `isModelChoiceAnswered`, and `leave()` stores the answer and then sets `hasLeft`), `ST/ChooseModelViewModelTest.kt` (new)
      Check: `./gradlew :feature:settings:impl:testDebugUnitTest`
- [x] 30. The screen (AC-52, AC-54, AC-56)
      Files: `S/ChooseModelScreen.kt` (new: `ChooseModelScreen(models, isAnswered, onAction, onLeave)`: a `Scaffold` with the button in its bottom bar, and `ModelList` with the sticker, the title as a heading and the intro above the cards and the hint below them), `SR` (change: the texts of "Choose a model" in `design.md`), `ST/ShowChooseModel.kt`, `ST/ChooseModelScreenTest.kt`, `ST/ChooseModelScreenScreenshotTest.kt` (new: 412 dp in light and dark)
      Check: `./gradlew :feature:settings:impl:testDebugUnitTest`, record, look at the two new pictures once, verify, then the usual end

### Pull request 4i: `milestone-3/4i-start-with-choice`

- [x] 31. `Navigator.replaceCurrent` (AC-53)
      Files: `core/navigation/K/core/navigation/Navigator.kt` (change), `core/navigation/T/core/navigation/NavigatorTest.kt` (change)
      Check: `./gradlew :core:navigation:testDebugUnitTest`
- [x] 32. `ChooseModelNavKey` and its entry (AC-51 to AC-54)
      Files: `SA/ChooseModelNavKey.kt` (new), `feature/settings/api/api/api.api` (change), `feature/settings/impl/build.gradle.kts` (change: `implementation(projects.feature.feed.api)`), `S/ChooseModelEntry.kt` (new: both ViewModels, the question about notifications, and `replaceCurrent(FeedNavKey)` when `hasLeft` is true)
      Check: `./gradlew checkKotlinAbi :architecture-tests:test`
- [x] 33. The app starts on the right screen (AC-51, AC-53, AC-55)
      Files: `app/build.gradle.kts` (change: `implementation(projects.domain.generation)` and `implementation(projects.feature.settings.api)`), `app/K/StartScreen.kt` (new), `app/K/MainUiState.kt`, `app/K/MainViewModel.kt` (change: asks `IsModelChoicePending` once), `app/K/MainActivity.kt` (change: the splash stays while `startScreen` is `null`), `app/K/MotifApp.kt` (change: the first key of the back stack, and `chooseModelEntry`), `app/T/MainViewModelTest.kt` (change)
      Check: `./gradlew :app:testDebugUnitTest :app:assembleDebug`
- [x] 34. Every flow and the script answer the screen (AC-57)
      Files: `.maestro/shared/answer-choose-model.yaml` (new), `.maestro/smoke.yaml`, `slider.yaml`, `slider-ends.yaml`, `blur.yaml`, `appearance.yaml`, `ai-models.yaml` (change: call it after the first `launchApp`), `.maestro/choose-model.yaml` (new: the screen shows, the app is stopped and opened and it shows again, "Not now" opens Feed, the app is stopped and opened and Feed is first), `scripts/frame_times.py` (change), `scripts/test_frame_times.py` (new: the button is found by its two texts), `.claude/rules/conventions.md` (change: one line for `choose-model.yaml`, with what it needs)
      Check: `python3 -m unittest discover -s scripts -p "test_*.py"`, then the usual end
- [x] 35. AC-57 on `emulator-5556`
      Check: the run "After 4i, on the second emulator" below

### Pull request 4j: `milestone-3/4j-state-pictures`

- [x] 36. A picture of every state of a card (AC-28)
      Files: `ST/ShowAiModels.kt` (change), `ST/ModelCardStatesScreenshotTest.kt` (new: three sheets, each in light and dark. Sheet 1: not installed, paused, waiting for Wi-Fi, downloading. Sheet 2: checking, ready, in use, and a model with the note. Sheet 3: no space and no access with saved bytes, check failed, and a server error without saved bytes)
      Check: record, look at the six new pictures once, verify
- [x] 37. The sizes of "AI models" (AC-29)
      Files: `ST/AiModelsSizesScreenshotTest.kt` (new: the sixteen pictures of `AppearanceSizesScreenshotTest`: 360, 412, 600, 840, 1280 and 1600 dp wide, 915 x 412 landscape and 200% font size, each in light and dark)
      Check: record, look at the sixteen new pictures once, verify
- [x] 38. The sizes of "Choose a model" (AC-56)
      Files: `ST/ChooseModelSizesScreenshotTest.kt` (new: 360 dp, 915 x 412 landscape and 200% font size, and 412 dp with "Open Motif" and a download in progress. Each test also checks that the button at the bottom is displayed)
      Check: record, look at the four new pictures once, verify, then the usual end

### Pull request 4k: `milestone-3/4k-touch-screen-reader`

- [x] 39. Touch targets on the three screens (AC-30, AC-56)
      Files: `ST/SettingsScreenTest.kt`, `ST/ChooseModelScreenTest.kt` (change), `ST/AiModelsAccessibilityTest.kt` (new), all with `assertControlsHaveRoomForAFinger()` of `ST/TouchTargets.kt`
      Check: `./gradlew :feature:settings:impl:testDebugUnitTest`
- [x] 40. What a screen reader gets (AC-30, AC-56)
      Files: `ST/SettingsScreenTest.kt`, `ST/AiModelsAccessibilityTest.kt`, `ST/ChooseModelScreenTest.kt` (change), `FT/FeedScreenTest.kt` (change, only if step 16 left a gap)
      Check: `./gradlew :feature:settings:impl:testDebugUnitTest :feature:feed:impl:testDebugUnitTest`
- [x] 41. The review of the components (AC-31)
      Check: a table "control, component in `design.md`, component in the code" for the three screens and Feed's button, in the description of the pull request. No color and no user-facing text is written in a composable. Then the usual end
- [x] 42. The end of the part
      Check: `./gradlew check --rerun-tasks`, `./gradlew verifyRoborazziDebug`, `./gradlew assembleRelease`, the Python tests, and the run "End of the part" below

## Work on a device

Evidence files go to `E`. That folder is git-ignored, so each number that matters is copied into the description of the pull request at once.

**Before 4e, on the computer.** Two requests to `huggingface.co` with the address the app builds, the `User-Agent` "Motif" and `Accept-Encoding: identity`:

- A `HEAD` request that follows the redirects. It shows each host on the way, the status 200 and its `Content-Length`. The length must be 2,481,831,936.
- A `GET` request with `Range: bytes=2481831836-`, written to a file in `build/planner-tmp/`. It shows the status 206, a `Content-Range` that starts at 2481831836 and a `Content-Length` of 100.

If one of the lengths is missing, no download can work (problem 5 of `security-report-part-3.md`). Work stops and the developer decides.

**After 4e, on the second emulator.** The emulator is started with `-tcpdump E/hosts.pcap` for step 1 only, and without it after that.

1. **A short download without the permission.** The debug build is installed, and the app's uid counter of `adb shell dumpsys netstats` is read. Feed, Settings and "AI models" are opened, and the counter is read again: it must not have grown (AC-8). Then Download, and "Don't allow" in Android's dialog. The card shows "Downloading" and its bytes grow, and `dumpsys notification` holds no notification of the app (AC-15). Stop on the card after about 30 MB. The emulator is closed. The names of the hosts are read from the capture into `E/hosts.txt`, and the capture file is deleted.
2. **AC-50.** `adb shell pm grant dev.taiphuong.motif android.permission.POST_NOTIFICATIONS`, then Continue. The notification shows with its text and its bar. At about 300 MB the size of the partial file is read and the app is closed with `adb shell am force-stop dev.taiphuong.motif`. The size is read again. The app is opened, then "AI models": the card shows the true state, and the size grows from where it was (AC-25).
3. **Six Wi-Fi cuts.** `svc wifi disable`: the card says "Waiting for Wi-Fi", and the size stands still although mobile data is on (AC-13). `svc wifi enable`: the size grows again and never drops. A size that drops means the server answered 200 and the file was loaded again. This is done six times. Then the run count and the stop reason of the job are read from WorkManager's database with `run-as`, and `run-as` lists `files/datastore/run_history.preferences_pb`.
4. **Stop in the notification.** The card shows "Paused" with the saved bytes and Continue. The log of the run is saved, and it is read for addresses and for anything about the user.

**AC-49, on the vivo,** with the seven steps of "Devices". After the developer has plugged the phone in again, the builder reads:

- Whether the card says "In use" or "Ready", and the size of the file.
- The time: from the tap to the last change of the file, by `stat`.
- How often and why Android stopped the job: the job history of `adb shell dumpsys jobscheduler`, the run count and the stop reason in WorkManager's database, `adb shell dumpsys activity exit-info dev.taiphuong.motif`, and the log.
- If the download did not finish: how far it got, and whether it goes on. The phone gets one more wait of the same length. After that, work stops and the developer decides about another kind of job (AC-49).

**After 4f, on the second emulator:** step 23, about 2 minutes.

**After 4i, on the second emulator,** after the guard:

1. `pm clear`, the debug build is installed. The uid counter is read, the app is opened, "Choose a model" shows, 30 seconds pass, and the counter is read again. It must not have grown (AC-52, AC-8).
2. `choose-model.yaml`, once.
3. `pm clear`, then `smoke.yaml`, which meets the screen and answers it. Then `slider.yaml`, `slider-ends.yaml`, `blur.yaml`, `appearance.yaml` and `ai-models.yaml`, each once, with no model on the device.
4. The debug build is uninstalled and the release build is installed. `python3 scripts/frame_times.py feed --serial emulator-5556 --out E/frames` runs once. The proof is that it passes the screen and writes its report, not the frame times of an emulator. The debug build is installed again.

**End of the part,** in 4k8. All tests ran again there, and every flow ran on its build: with a model on the emulator `smoke.yaml`, `slider.yaml`, `slider-ends.yaml`, `blur.yaml`, `appearance.yaml`, `ai-models.yaml` and `model-benchmark.yaml`, and without a model `choose-model.yaml`, `smoke.yaml`, `slider.yaml`, `slider-ends.yaml`, `blur.yaml`, `appearance.yaml` and `ai-models.yaml`, and `smoke.yaml` in the release build. One real download ran in the release build of 4k8, with Stop, Continue and a Wi-Fi cut. `test-report-part-4.md` has the numbers.

1. On `emulator-5554`, with the debug build installed with `install -r`: `smoke`, `slider`, `slider-ends`, `blur`, `appearance`, `ai-models` and `model-benchmark`, each once. Feed is the first screen there, because a model is ready (AC-55). After `model-benchmark.yaml`, `adb shell ls -l` on the `models` folder shows the cache files of the engine. Their names must start with the file name of the model and `_`, which is what `ModelFiles.delete` removes.
2. On `emulator-5556`, after the guard: `pm clear` and `choose-model.yaml` once with the debug build. Then the release build: `smoke.yaml` once, and one download that is started, seen at "Downloading" with growing bytes, stopped and deleted. This shows that Hilt makes the worker after R8.
3. One request to `https://api.osv.dev/v1/querybatch` with four names and versions: `androidx.work:work-runtime` 2.12.0, `androidx.hilt:hilt-work` 1.4.0, `androidx.room:room-runtime` 2.7.0 and `androidx.sqlite:sqlite` 2.5.0. A known vulnerability stops the part and goes to the developer.

## Test cases

"UI" is a Compose test with Robolectric. "device" is one run on the named device, with its evidence in `E`.

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-12, AC-30 | UI | Given `MotifProgressBar` at 0.54, then it reports 0.54 of the range 0 to 1. Given `MotifBusyProgressBar`, then it reports no fixed value | `MotifProgressBarTest` |
| T-2 | AC-31 | screenshot | The sticker sheet shows the icons `Settings` and `Model` and the bar flat, waving and busy, in light and dark | `StickerSheetScreenshotTest` |
| T-3 | AC-26 | UI | Given Settings, when a row is tapped, then its callback is called once. When Back is tapped, then `onBack` is called | `SettingsScreenTest` |
| T-4 | AC-29 | screenshot | Settings at 412 dp and at 200% font size, in light and dark. Nothing is cut | `SettingsScreenScreenshotTest` |
| T-5 | AC-46 | check | `./gradlew checkKotlinAbi` passes, and the dump of `:feature:settings:api` changed only by the new keys | `feature/settings/api/api/api.api` |
| T-6 | AC-27 | unit | Given no list yet, then the state is loading. Given the repository shows two models, then the state holds both in the order of the list | `AiModelsViewModelTest` |
| T-7 | AC-12 | unit | When `Download(id)` arrives, then one download of this id is asked for | `AiModelsViewModelTest` |
| T-8 | AC-23 | unit | When `Stop(id)` arrives, then the repository is asked to stop this id | `AiModelsViewModelTest` |
| T-9 | AC-27 | unit | When `Use(id)` arrives for a ready model, then it is picked and the engine is closed. Given the pick can't be saved, then `showsPickFailure` is true, and `DismissPickFailure` sets it back | `AiModelsViewModelTest` |
| T-10 | AC-25 | unit | Given the repository already shows a download with saved bytes when the ViewModel is made, as after a restart, then the state holds that state | `AiModelsViewModelTest` |
| T-11 | AC-27 | unit | 2,481,831,936 bytes read "2.5 GB". 40,000,000 read "40 MB". 100,000,000 read "0.1 GB". 1.9 GB of 3,486,040,064 read "1.9 of 3.5 GB". 40 MB of it read "40 MB of 3.5 GB" | `ModelTextsTest` |
| T-12 | AC-27 | UI | The card shows the name, the line about the model and "2.5 GB · needs 8 GB of memory". The recommended model has "Recommended". A slow model has "Slow on this phone" and no "Recommended" | `ModelCardTest` |
| T-13 | AC-12 | UI | Given a model that is not installed, then the card says "Not installed", and a tap on Download sends `Download(id)` | `ModelCardTest` |
| T-14 | AC-27 | UI | Given a ready model, then the card says "Ready", and a tap on Use sends `Use(id)`. Given the picked model, then it says "In use" and has no Use button | `ModelCardTest` |
| T-15 | AC-12 | UI | Given a download at 1.9 of 3.5 GB, then the card says "Downloading · 1.9 of 3.5 GB", has a bar at that part and Stop, and has no Download button | `ModelCardStatesTest` |
| T-16 | AC-13 | UI | Given a download that waits, then the card says "Waiting for Wi-Fi · 1.9 of 3.5 GB" and has a bar and Stop | `ModelCardStatesTest` |
| T-17 | AC-23 | UI | Given a model that is not installed with saved bytes, then the card says "Paused · 1.9 of 3.5 GB", and a tap on Continue sends `Download(id)` | `ModelCardStatesTest` |
| T-18 | AC-20 | UI | Given a file that is checked, then the card says "Checking the file" and has a bar with no fixed value and Stop | `ModelCardStatesTest` |
| T-19 | AC-10 | UI | Given the failure "no space" with 1.3 GB missing, then the card says "Not enough space. Free up 1.3 GB.", and a tap on Retry sends `Download(id)` | `ModelCardStatesTest` |
| T-20 | AC-21 | UI | Given the failure "no access" with saved bytes, then the card says "The server refused the download." and has the bar and Retry | `ModelCardStatesTest` |
| T-21 | AC-20 | UI | Given the failure "check failed", then the card says "The file was damaged and was removed." and has Retry and no bar. Given a server error, then it says "The download failed. Try again." and has Retry | `ModelCardStatesTest` |
| T-22 | AC-27 | UI | Given a loading state, then the indicator shows and no card. Given two models, then two cards show in the order of the list. Back calls `onBack` | `AiModelsScreenTest` |
| T-23 | AC-27 | UI | Given `showsPickFailure`, then the message "Couldn't save your choice. Try again." shows | `AiModelsScreenTest` |
| T-24 | AC-29 | screenshot | "AI models" at 412 dp in light and dark, with one model in use and one downloading | `AiModelsScreenScreenshotTest` |
| T-25 | AC-15 | unit | Android 13 or later without the permission: ask. With the permission: do not ask. Android 12: do not ask | `NotificationQuestionTest` |
| T-26 | AC-15 | UI | Given no permission, when `Download` arrives, then the permission is asked for and the action waits. When the answer is "no", then the action goes on. Given the permission, then the action goes on at once. `Stop` and `Use` never ask | `NotificationQuestionTest` |
| T-27 | AC-26 | UI | Feed's button has the name "Settings" and calls `onSettingsClick` | `FeedScreenTest` |
| T-28 | AC-26 | screenshot | The Feed pictures match their new baselines, which differ from the old ones only by the icon | the screenshot tests of `:feature:feed:impl` |
| T-29 | AC-26 | e2e | `appearance.yaml`: Feed, Settings, Appearance, the picks stay after a restart, Back twice leads to Feed | `.maestro/appearance.yaml` |
| T-30 | AC-26, AC-27 | e2e | `ai-models.yaml`: Feed, Settings, "AI models" with both names of the list, Back twice leads to Feed | `.maestro/ai-models.yaml` |
| T-31 | AC-8, AC-15 | device, second emulator | Opening "AI models" moves no byte. With "Don't allow" the download runs, the card shows the progress, and no notification shows. The hosts of the download are listed | `E/short-download.md` |
| T-32 | AC-50, AC-25, AC-12 | device, second emulator | The real E2B file. The app is force-stopped at about 300 MB and opened again. The card shows the true state, and the size goes on from the saved bytes. Evidence: the size before the stop, after it and one minute later | `E/ac-50.md` |
| T-33 | AC-13 | device, second emulator | Six Wi-Fi cuts. While Wi-Fi is off the card waits and the size stands still. With Wi-Fi back the size grows and never drops | `E/wifi-cuts.md` |
| T-34 | AC-23 | device, second emulator | Stop in the notification pauses the card with the saved bytes | `E/ac-50.md` |
| T-35 | AC-49 | device, vivo | One real download of E2B with the phone unplugged and the screen off. The report says whether it finished, how long it took, and how often and why Android stopped the job | `E/vivo/`, `E/vivo-run-2/`, `E/vivo-run-3/` |
| T-36 | AC-24 | unit | When `AskToDelete(id)` arrives, then the state holds the question and nothing is deleted. When `DismissDelete` arrives, then the question is gone and nothing is deleted | `AiModelsViewModelTest` |
| T-37 | AC-24 | unit | Given the question for the picked model, when `ConfirmDelete` arrives, then the engine is closed first and the model is deleted after it | `AiModelsViewModelTest` |
| T-38 | AC-11 | unit | Given a phone with 8 GB and a model that asks for 12 GB, when `Download` arrives, then the state holds the question with both numbers and no download starts. `ConfirmMemoryWarning` starts it. `DismissMemoryWarning` starts nothing | `AiModelsViewModelTest` |
| T-39 | AC-11 | unit | Given a phone with 12 GB, then there is no question. Given 8 GB and a model with saved bytes, then there is no question | `AiModelsViewModelTest` |
| T-40 | AC-22 | unit | Given one model that waits, downloads or is checked, then `canStartDownload` is false for the other model and true for itself | `AiModelsViewModelTest` |
| T-41 | AC-22 | UI | Given `canStartDownload` is false, then Download, Continue and Retry are disabled, and Use and Delete are enabled | `ModelCardStatesTest` |
| T-42 | AC-23, AC-24 | UI | Delete shows on a paused, a ready and a picked card and on an error with saved bytes. It does not show while a model is not installed, waits, downloads or is checked, or after a failed check | `ModelCardStatesTest` |
| T-43 | AC-24, AC-11 | UI | The delete question names the model and "2.5 GB". Delete and Cancel call their callbacks. The memory question names 12 GB and 8 GB. "Download anyway" and Cancel call their callbacks | `ModelQuestionsTest` |
| T-44 | AC-50, AC-24 | device, second emulator | Delete on the card with the partial file of T-32, with its question. The `models` folder is empty after it | `E/ac-50.md` |
| T-45 | AC-53 | unit | An answer that was saved is read by a new store on the same file. Saving the answer keeps the pick, and saving the pick keeps the answer. A file that can't be read is "not answered" | `ModelChoiceStoreTest` |
| T-46 | AC-54 | unit | After `answerModelChoice()` the repository reports the answer, and it stays after a delete | `HuggingFaceModelRepositoryTest` |
| T-47 | AC-51, AC-53, AC-55 | unit | No answer and no ready model: pending. No answer and a model that only downloads: pending. An answer and no ready model: not pending. A ready model: not pending | `IsModelChoicePendingTest` |
| T-48 | AC-54 | unit | `Started` stores the answer. `NoSpace`, `OtherDownloadActive` and `NotNeeded` store nothing. The result is handed on unchanged | `DownloadModelTest` |
| T-49 | AC-54 | unit | A download that starts leaves the answer in the repository. A Cancel in the memory question leaves none | `AiModelsViewModelTest` |
| T-50 | AC-24 | architecture | No production file of a feature calls `pick`, `download` or `delete` of a model repository | `ModelRulesTest` |
| T-51 | AC-8 | architecture | Only `ModelTransfer.kt` names a network package, also when the name is written in full. No file names `ModelSync`, `RangeFetcher`, `DownloadManager` or `android.webkit` | `NetworkRulesTest` |
| T-52 | AC-54 | unit | Given no answer, then `isAnswered` is false. When a download starts through an `AiModelsViewModel` on the same repository, then it is true, and it stays true after `Stop` | `ChooseModelViewModelTest` |
| T-53 | AC-53 | unit | When `leave()` is called, then the answer is stored, and `hasLeft` is true after it | `ChooseModelViewModelTest` |
| T-54 | AC-52 | UI | The screen shows a card for every model. With no pick, no card has the state "In use". A delete question in the state shows its dialog | `ChooseModelScreenTest` |
| T-55 | AC-53, AC-54 | UI | Without an answer the button reads "Not now" and the hint "You can do this later in Settings." With an answer they read "Open Motif" and "The download goes on while you use Motif." A tap calls `onLeave` | `ChooseModelScreenTest` |
| T-56 | AC-56 | UI | Given a loading state, then the indicator and the button at the bottom both show | `ChooseModelScreenTest` |
| T-57 | AC-56 | screenshot | "Choose a model" at 412 dp in light and dark | `ChooseModelScreenScreenshotTest` |
| T-58 | AC-53 | unit | `replaceCurrent` on a back stack of one screen leaves only the new screen, and `goBack` then changes nothing. On a back stack of two it keeps the first | `NavigatorTest` |
| T-59 | AC-51, AC-53, AC-55 | unit | Before the rule answers, `startScreen` is `null`. No answer and no ready model: `CHOOSE_MODEL`. A ready model: `FEED`. An answer and no ready model: `FEED` | `MainViewModelTest` |
| T-60 | AC-57 | unit | A node with the text "Not now" or "Open Motif" is the button of the screen, and no other node is | `scripts/test_frame_times.py` |
| T-61 | AC-52, AC-8 | device, second emulator | On a new install the first screen moves no byte: the uid counter is the same before and after | `E/step-35/` |
| T-62 | AC-57, AC-51, AC-53 | e2e, second emulator | `choose-model.yaml`: the screen shows, shows again after a restart with no answer, "Not now" opens Feed, and after a restart Feed is first | `.maestro/choose-model.yaml` |
| T-63 | AC-57 | e2e, second emulator | The six flows that start in Feed pass with no model. `smoke.yaml` meets the screen and answers it | `.maestro/` |
| T-64 | AC-57 | device, second emulator | `scripts/frame_times.py feed` passes the screen and writes its report | `E/step-35/` |
| T-65 | AC-28 | screenshot | Three sheets hold every state of a card, in light and dark | `ModelCardStatesScreenshotTest` |
| T-66 | AC-29 | screenshot | "AI models" at 360, 412, 600, 840, 1280 and 1600 dp wide, at 915 x 412 landscape and at 200% font size, in light and dark. Nothing is cut | `AiModelsSizesScreenshotTest` |
| T-67 | AC-56 | screenshot and UI | "Choose a model" at 360 dp, at 915 x 412 landscape and at 200% font size, and with "Open Motif". Nothing is cut, and the button at the bottom is displayed in each | `ChooseModelSizesScreenshotTest` |
| T-68 | AC-30, AC-56 | UI | Every control of Settings, of "AI models" in every state of T-65, and of "Choose a model" has at least 48 x 48 dp | `SettingsScreenTest`, `AiModelsAccessibilityTest`, `ChooseModelScreenTest` |
| T-69 | AC-30 | UI | Each row of Settings is one button with its title and its line as the name | `SettingsScreenTest` |
| T-70 | AC-30 | UI | The name of a model is a heading. The picked card has the state "In use" and the other card none. Each button has the role button and a name with the model. A disabled button is reported as disabled. An error is a polite live region | `AiModelsAccessibilityTest` |
| T-71 | AC-56 | UI | The title of "Choose a model" is a heading and comes first. The button at the bottom has the role button and the name "Not now" or "Open Motif" | `ChooseModelScreenTest` |
| T-72 | AC-31 | review | Every control is the component that `design.md` names, with its colors from the theme and its texts from string resources | the description of pull request 4k |
| T-73 | AC-55, AC-57 | e2e, both emulators | With a model on `emulator-5554`, the seven flows pass and Feed is first. With no model on `emulator-5556`, `choose-model.yaml` passes. The cache files of the engine have the names that Delete removes | `.maestro/` |
| T-74 | AC-12 | device, second emulator | In the release build `smoke.yaml` passes, and one download starts, shows growing bytes, stops and is deleted | `E/end-of-part/point-2.md` |
| T-75 | AC-58 | unit | A server that ignores the range and cuts one byte later each time is stopped in the eighth run. Stopped runs that load the file again end the job before one more request. A good download that is cut four times loads each byte once. A new job after the limit counts from zero | `ModelDownloadWorkerTest` |
| T-76 | AC-58 | unit | The loaded bytes add up for their model only, stay when the size grows, and are still there after a restart | `RunHistoryStoreTest` |
| T-77 | AC-30 | UI | The buttons of the delete question and of the memory question have at least 48 x 48 dp, the role button and their names | `ModelQuestionsTest` |
| T-78 | AC-59 | unit | A reply that names `Transfer-Encoding` and the right length is a server error. A new download saves nothing, and a resumed one keeps its saved bytes | `ModelTransferTest` |
| T-79 | AC-59 | unit | A stop ends a reply that never starts and a reply that stands still, each within 5 seconds, and the saved bytes stay. A reply that does not start within the limit interrupts the download. These run with the HTTP client of Android | `ModelTransferOnAndroidTest` |
| T-80 | AC-17 | unit | A resumed download follows a redirect and adds the missing bytes | `ModelTransferTest` |
| T-81 | AC-60 | unit | Given a start intent with a Java-serialized object, when the real `MainActivity` is created and its `MainViewModel` exists, then the object was never read | `MainActivityTest` |

## Points of the earlier reports

Every point that an earlier report gave to part 4 is a step above or has a reason here.

| Point | From | Where it goes |
|---|---|---|
| Read the `Content-Length` of the real 200 and 206 first | security part 3, "For part 4" 1, problem 5, and test part 3 | "Before 4e, on the computer" |
| The log, the hosts, the notification with and without the permission | security part 3, 1 | T-31, T-32, T-34 |
| The real `User-Agent` of a phone | security part 3, 1, and test part 3 | **Not done.** The request is HTTPS, so nobody on the way can read it. Reading it needs a proxy that the app trusts, and that is test-only code in the app (decision 7). The header is set in one line and is tested against the test server of part 3 |
| Cut the Wi-Fi more than five times | security part 3, 2, problem 1 | T-33 |
| Delete only through `DeleteModel` | security part 3, 3 | Steps 20 and 28, T-37, T-50 |
| Keep the network quiet until the tap, and read the uid counter | security part 3, 4 | T-31, T-61 |
| One download in the release build | security part 3, 5, and test part 3 | T-74 |
| Ask osv.dev | security part 3, 6 | "End of the part" 3 |
| The engine's own downloader, and names written in full | security part 3, problem 3 | Step 28, T-51 |
| Runs with new bytes can count as runs without progress | security part 3, problem 6 | **Nothing to build.** The developer said "Keep as built". The card shows the error with Retry and the saved bytes (T-21) |
| Should a second 200 end a job that has saved bytes | security part 3, open question | Answer 4: decided after T-33, which shows whether the real host ever answers 200 to a resume |
| How WorkManager counts the runs on a phone, and the file of `RunHistoryStore` on Android | security part 3 and test part 3 | "After 4e" 3 |
| How long Android lets a run go on, and the next run after a stop | security part 3 | T-35 |
| A real download on Android, Stop in the notification, Hilt makes the worker, a job over a restart | test part 3 | T-32, T-34 |
| A redirect to HTTP that is refused, Android's time limit for the service, a very large header | security part 3 | **Not done.** The real host does none of them, and a server that does is a test server (decision 7). The redirect has its test of part 3. The security test of this part can try the header on the computer |
| The certificate check of the real host | security part 3 | **Not done.** The app uses Android's own check and has no code for it. A wrong certificate needs a test server |
| A stop or a delete of a real job while bytes are loaded or checked | test part 3 | Stop while loading: T-32, T-34. **Delete while loading is not done:** the card offers only Stop then. **Stop while checking is not done:** the check takes seconds and only happens at the end of AC-49, which must not be cut |
| The delete of the engine's cache on a device | test part 3 | Half: the names of the real cache files are compared with what Delete removes (T-73). A Delete of a ready model on a device belongs to the final test of part 6, where the vivo gets a new install and a downloaded model (AC-40) |
| The 4.5 seconds in which the screen stands still while E4B loads | test part 2 | **Not in this part.** These screens never load the engine. They only close it, at Use and at Delete, and `LiteRtModelEngine.close` runs off the main thread. Part 5 owns the load |
| A pick that could not be saved shows a message on "AI models" | plan part 1 | Steps 8 and 14, T-9, T-23 |
| The vivo keeps the debug build and both model files | plan part 2, decision 15 | "Devices", step 7 of the vivo |
| The engine with the GPU, the x86 files, a hostile file in the real engine | security parts 1 and 3 | **Not in this part.** Part 4 does not touch the engine |
| `fd.sync()` before the check, a folder in the place of a file | security part 3, "for the developer to know" | **Not built.** Both are in the data layer of part 3, and the developer did not ask for them |
| `./gradlew check` at the commits of 3a to 3h, the release APK with the developer's own key | test part 3 | **Not done.** The first is history. The repository only has the fake key |

## Decisions to check

1. **The pull requests.** `parts.md` has eleven. This plan had thirteen when it was approved, in the same order. 4e2, 4e3 and 4f2 came after it:

   | PR | Lines | Against `parts.md` |
   |---|---|---|
   | 4a | 160 | Same |
   | 4b | 290 | Also holds the pictures of Settings, which were in 4j |
   | 4c | 290 | Same. Delete, the memory question and "busy" stay in 4f |
   | 4d | 290 | The old 4d, 330 lines, is about 800 lines with its tests. 4d is the card of a model with no download |
   | 4d2 | 260 | New: the card of a download and of the four errors |
   | 4d3 | 250 | New: the list, the screen and its entry |
   | 4e | 230 | Same |
   | 4e2 | 40 | New, after the approval: the "Free up" size rounds up (answer 8) |
   | 4e3 | 79 | New, after the approval: a short, linear wait between the runs of a download (answer 9), and a limit of ten runs without progress (answer 11) |
   | 4f | 389 | Delete and the memory question. "Busy" moved to 4f2 while it was built |
   | 4f2 | 85 | New, cut from 4f: the buttons that are off while another model is busy |
   | 4g | 274 | Also holds `DownloadModel` and the two architecture rules |
   | 4h | 382 | `ChooseModelNavKey` moves to 4i, where its entry is |
   | 4i | 257 | Also holds `ChooseModelNavKey` and `chooseModelEntry` |
   | 4j | 259 | Without the pictures of Settings |
   | 4k | 369 | The end of the part moves to 4k8 |
   | 4k2 | 34 | New, cut from 4k: the titles of the top bars are headings (answer 14) |
   | 4k3 | 50 | New, a bug found at the end of the part: the memory of the phone |
   | 4k4 | 170 | New, after the security test: a limit for the bytes that one download loads (answer 16) |
   | 4k5 | 8 | New, after a request to osv.dev: guava is pinned to the version without a known vulnerability (answer 17) |
   | 4k6 | 33 | New, after the test report: tests of the buttons of the two questions (AC-30), and corrections of the documents |
   | 4k7 | 190 | New, after the security test: three limits for the reply of the server (answer 18) |
   | 4k8 | 49 | New, after the security test: the start screen drops the extras of its intent (answer 18). Also holds the end of the part |

2. **AC-49 and AC-50 run right after 4e,** as `parts.md` and decision 1 of `requirements.md` say. Delete does not exist then. So AC-50 ends with Stop after 4e, and its Delete is tapped after 4f on the same partial file (step 23). The developer chose this order (answer 1).
3. **"Closed" in AC-50 is a force stop.** It is the hardest kind of close: the process is gone and Android cancels the job. Before 4i the download then goes on when "AI models" is opened, and from 4i on at the start of the app.
4. **The answer has no result type.** `answerModelChoice()` returns nothing. When the write fails, the user is asked once more at the next start. A message for this would be one more state on a screen the user is leaving.
5. **The answer is part of `ModelRepository`,** as `phoneMemoryGb()` is since part 3. A second contract with its own fake for one flag is more than the flag is worth.
6. **`DownloadModel` is a use case because it holds a rule:** a download that starts is the answer. Both screens use it, so the rule is in one place. Stop has no rule and stays a call to the repository.
7. **The memory question depends on saved bytes,** not on a list of what the user confirmed. It is asked again after a failed check or after "no space" with nothing saved. That is rare and costs one tap.
8. **The question about notifications is asked in the entry builder,** before the action reaches the ViewModel. A ViewModel can't ask for a permission, and the screen stays free of Android's activity code for its picture tests.
9. **The feature has its own size text,** and the notification of part 3 keeps its own. The rule is in two modules that can't see each other, and each has its own string resources. Both tests use the same numbers (T-11).
10. **`IconSticker` stays in `:feature:settings:impl`.** Only these three screens use it.
11. **`:app` uses an enum, `StartScreen`,** and not a nullable boolean. `null` means "not known yet".
12. **The rule is asked once for each start.** It is not watched. A model that becomes ready while "Choose a model" shows does not close the screen: the card says "In use", and the button reads "Open Motif".
13. **Progress on the card is about once a second,** because the job reports once a second. `design.md` says "a few times a second". Faster reports are a change to part 3.
14. **The architecture rule for `pick`, `download` and `delete` reads the text of the files.** A repository under another name would pass. It catches the plain mistake, and T-37 shows the behavior.
15. **The picture tests stop the clock** before they draw, because the wave of the bar moves.
16. **`.claude/rules/conventions.md` gets one line for each new flow,** in the pull request that adds the flow. The rest of the docs is part 6.
17. **The vivo run does not hold the build back.** When 4e is built, the builder stops and asks for the phone. If the phone is not free then, 4f and the pull requests after it are built, and AC-49 runs as soon as the phone is there. A download that cannot finish on the vivo changes only `:data:generation`, so no screen is built twice.

## Needs approval

- **Traffic.** On the second emulator about 0.7 GB, and at most 1.5 GB: AC-50, the Wi-Fi cuts and two short downloads. On the vivo 2.48 GB for AC-49. From the computer two small requests to `huggingface.co` and one to `api.osv.dev`, which carries four library names and nothing about the project.
- **Device time above 15 minutes.** 4e: up to 45 minutes on the second emulator, because WorkManager may wait longer after each cut. 4k: up to 30 minutes on two emulators. The other pull requests stay under 15 minutes. A run that reaches its limit stops and is reported.
- **The vivo,** once, after 4e: an install over the debug build, which the developer confirms on the phone, the rename of the pushed `models` folder and back, and the removal of the downloaded file at the end. The developer unplugs the phone, waits up to 60 minutes, and plugs it in again.
- **The second emulator.** `avdmanager` makes `Motif_No_Model` in `~/.android/avd/`, outside the project. It can grow to about 10 GB. The computer has 277 GB free. The app is cleared and uninstalled only there.
- **Two icon files** from `github.com/google/material-design-icons`, folder `symbols/android`, about 1 KB each, under the Apache License 2.0, as the eight icons of Milestone 2.
- **A library in one more module:** `androidx.activity:activity-compose` 1.13.1 is in the catalog and in `:app`. `:feature:settings:impl` needs it for the permission dialog. No new library.
- **Git:** as in part 3. One branch and one pull request for each of 4a to 4k, with no attribution line. Each branch is on top of the one before. The base of each pull request is the branch below it, and only 4a targets `main`. The plan and the changed `parts.md` are the first commit of 4a.

## Risks

- **The vivo stops the job so often that the download can't finish.** That is what AC-49 measures. Work stops at step 19, and the developer decides about a user-initiated data transfer job. Only `:data:generation` would change.
- **A plugged-in phone proves little.** While a phone charges, Android does not hold jobs back. So the run of AC-49 is unplugged (answer 3).
- **The Wi-Fi cuts take long.** When the transfer notices a cut before WorkManager does, the next try waits 30 seconds, then 60, and so on. Six cuts can then take half an hour. The run stops at 45 minutes and reports how many cuts it did.
- **The emulator's capture file stays empty or grows large.** Step 1 is short, about 30 MB, to keep it small. If it is empty, the hosts come from the redirects that the computer saw.
- **The vivo has too little free space** for a third model file. The run checks first and stops.
- **`adb` can't rename the `models` folder on the vivo,** or can't put it back. Nothing is deleted before the rename worked, so both pushed files stay. Work stops and the developer decides.
- **The second emulator has no Wi-Fi that counts as unmetered.** The card then stays at "Waiting for Wi-Fi". The run reports it, and the developer decides between another network setting of the emulator and the vivo.
- **`choose-model.yaml` on the wrong device.** It never clears anything, and its first step fails on a device with a model. The clear is a separate command that needs the guard.
- **The splash screen stays longer.** With no answer stored, the rule reads the models, and that waits for WorkManager's first answer. It is a matter of milliseconds on the emulator, and it is not measured. If the first step of `choose-model.yaml` is slow, the report says so.
- **Maestro waits when the button is not there.** The shared flow can add a few seconds to each flow on a device with a model.
- **Robolectric and the permission dialog.** The test uses its own `ActivityResultRegistry`. If Compose does not take it under Robolectric, T-26 tests the wrapped callback without the dialog, and T-31 is the proof on a device.
- **A pull request grows past 400 lines.** It is cut again and gets a name such as 4f2. 4f and 4h are the most likely.
- **The evidence folder is git-ignored,** and a builder in its own worktree loses it with the worktree. Each number goes into the description of its pull request at once.
- **`./gradlew check` fails in the developer's checkout** on a file that git ignores (part 1). The checks run on a clean copy of each commit.

## Answers of the developer

Asked and answered on 25 December 2026, before the plan was approved. With the approval the developer also said yes to every point of "Needs approval": the vivo run with its 2.48 GB, the second emulator, the two icon files, the requests to `huggingface.co` and `api.osv.dev`, `activity-compose` in `:feature:settings:impl`, and git as in part 3.

1. **One device session or two for AC-50?** Two. The order of `parts.md` stays: AC-49 and the first half of AC-50 run after 4e, and Delete is tapped after 4f on the same partial file.
2. **Where do the runs without a model happen?** On a second emulator, `Motif_No_Model`, on port 5556. `emulator-5554` is never cleared.
3. **How does the vivo run?** Unplugged, with the screen off, left alone for up to 60 minutes, and read afterwards. After the run the phone is put back as it was: the downloaded copy is removed, and `models-pushed` gets its old name back.
4. **Should a second 200 end a job that has saved bytes?** Decided after T-33. If Hugging Face never answers 200 to a resume in the six Wi-Fi cuts, the code stays as built. If it does, the change is its own pull request in `:data:generation` before the vivo run, and AC-17 is rewritten. **Result, 25 December 2026:** the device run of 4e made six cuts. All six resumes went on from the saved bytes, and the size never dropped in 1,979 readings, so the host never answered 200 to a resume. The code of part 3 stays as built, and AC-17 does not change.
5. **The open points of `design.md`.** All three stay: the symbol "smart_toy", "Open Motif", and the wording of the title, the intro and the two hints.
6. **The sentence of a server error.** "The download failed. Try again." It replaces "The server answered with an error." in `design.md` (step 1).
7. **Traffic and device time on the second emulator.** Approved: about 0.7 GB of traffic and at most 1.5 GB, up to 45 minutes of device time in 4e and up to 30 minutes in 4k. A run that reaches its limit stops and is reported.
8. **Should the "Free up" size round up?** Yes. Asked and answered on 25 December 2026, after the plan was approved. The size rounded like every other size, so 1.34 GB missing read "1.3 GB", and a user who freed exactly that saw the error again. Only this size rounds up. Built as pull request 4e2.
9. **How long should a download wait between two runs?** A short linear wait: 10 seconds, the smallest wait of WorkManager, and 10 seconds longer after each run. Asked and answered on 25 December 2026, after the six Wi-Fi cuts of 4e. With Wi-Fi back, the job still waited 6, 12, 96, 217, 457 and 937 seconds, because WorkManager's default wait of 30 seconds doubles with every run. The rule that ends a download after runs in a row without progress stays, with a new number (answer 11). Built as pull request 4e3.
10. **When does AC-49 run on the vivo?** After the fix of answer 9 is built. Answered on 25 December 2026.
11. **How many runs in a row without progress end a download, now that the wait is short?** "10 runs, not 5". Asked and answered on 25 December 2026. With the wait of answer 9, five runs end a new download after about 100 seconds of Wi-Fi that is connected but gives no data. Ten runs take about 7.5 minutes, as five did with the old wait. Both times are by calculation, without the time of the runs. The known cost: a broken server gets ten requests in place of five. Built in pull request 4e3.
12. **Which color has the bar at the bottom of "Choose a model"?** `surfaceContainerHigh`. Asked and answered on 25 December 2026, after the pictures of 4j. The bar had the color of the cards, so a card that scrolled under it had no visible edge. Built in 4k.
13. **Which size does the delete question name?** The size on disk. Asked and answered on 25 December 2026, after a run on the emulator: the question said "the 2.5 GB file" with 1,322,887,336 bytes saved. The sentence stays, and a partial file is named with its saved size. Built in 4k.
14. **Are the titles of the top bars headings for a screen reader?** Yes, on "Settings", "AI models" and "Appearance". Asked and answered on 25 December 2026, after step 40.
15. **Is AC-49 met, after three runs on the vivo?** "Met, keep as built". Asked and answered on 25 December 2026. Run 1 finished in 207 s, but the screen was on. In run 2 the phone went into deep idle 174 s into the download and the developer turned the screen on, so it did not show whether the download goes on by itself; it lost about 52 s. The developer then chose one more run, untouched for 20 minutes, with Gemma 4 E4B, so that about 2 minutes of download were left when deep idle began. Run 3 finished by itself: 3,486,040,064 bytes in 313 s, 137 s of it in deep idle, in one run of the worker, with at most 1.43 s between two progress lines during the download and 1.71 s between the first two at its start, and with the right hash. Android ended its job entry with `device_idle`, and the worker went on in its foreground service. There is no other kind of job. Known limits: the 52 s of run 2 are not explained, and a Wi-Fi cut during deep idle was not tested. After such a cut the download needs a new start of the job, which Android may hold back until the phone wakes. The saved bytes stay.
16. **What happens when a broken or hostile server ignores "resume" and the app loads the model again and again?** "Limit bytes per download". Asked and answered on 25 December 2026, after the security test of the part (`security-report-part-4.md`, problem 1). A download that has loaded more than 3 times the size of its file ends with "The download failed. Try again." The other options were to end at the second full reload, which changes AC-17 and misses other variants, and to keep it as built. By calculation the short wait of answer 9 had raised the volume from 32 GB to about 280 GB on the first day for Gemma 4 E2B. The real server answered every resume correctly in all runs. Built in pull request 4k4.
17. **What happens with the known vulnerability in guava 33.5.0-android?** "Pin guava 33.7.2 now". Asked and answered on 25 December 2026, after the second request to osv.dev. The vulnerability is `GHSA-xxph-c9ww-hj94` (CVE-2026-102554, high): reading hostile Java-serialized data can use up the memory and crash the app. The code of Motif reads no such data, so the risk here is low. A library does read some: Hilt's `SavedStateHandle` of `MainViewModel` reads the extras of the start intent, which another app can set (`security-report-part-4.md`, note 7). Built in pull request 4k5.
18. **Are notes 6 and 7 of the security report fixed, in two small pull requests?** "Fix both". Asked and answered on 25 December 2026, after round 2 of the security test (`security-report-part-4.md`). The other option was to keep it as built. Note 6 is built in pull request 4k7: the byte limit did not count all traffic, and Stop did not end every reply. Note 7 is built in pull request 4k8: another app can hand Java-serialized data to the start screen.
19. **Is what is left of note 6 kept as built?** "Keep as built". Asked and answered on 25 December 2026, after round 3 of the security test. The other option was to also count the traffic that Android measures for the app (`TrafficStats`), in its own small pull request. Notes 6a, 6b and 6c of `security-report-part-4.md` stay open as notes: each needs control of the download host, and Stop ends the traffic.

## Changes to the plan

- **4b, step 6:** `design.md` asks for `titleMediumEmphasized` in rounded letters for the rows of Settings and the names of the models. The theme had this style without the rounded letters, and nothing used it. `Type.kt` of `:core:designsystem` now makes it rounded, and `MotifTypographyTest` checks four rounded styles in place of three.
- **4d, step 10:** the buttons of a card are in their own file, `S/ModelButtons.kt`, so that `ModelCard.kt` stays short when 4d2 and 4f add to it.
- **4d, step 10:** the line about the model and the size are `onPrimaryContainer` on the picked card, as its name. The table of `design.md` names `onSurfaceVariant`, which is not a pair of `primaryContainer` in the theme. On the other cards they are `onSurfaceVariant`.
- **4d, step 10:** `IconSticker` draws its icon at 0.6 of the sticker, so the check fits the 24 dp sticker of a card. The icons of Settings keep their 24 dp on a 40 dp sticker. The color animation of `PreviewTile.kt` is now `internal`, and the card uses it.
- **4d2, step 11:** the bar of a card is in its own file, `S/ModelProgress.kt`. The card grows and shrinks with `animateContentSize` and the default spatial spec, for the line "Taps Download" under "Interactions" of `design.md`.
- **4d3, step 13:** `ModelList` also takes the `contentPadding` of the `Scaffold`, so the cards scroll behind the system bars. While the list loads, the places above and below the cards are not drawn. `ContentMaxWidth` of `SettingsScreen.kt` is now `internal`, and the list uses it.
- **4d3, step 14:** `SaveFailureMessage` returns early when there is no failure, in place of an `if` around its body. It does the same as before.
- **4e, step 15:** `NotificationQuestion.kt` names the permission in one constant with `@SuppressLint("InlinedApi")`. The name of the permission is newer than the oldest Android of the app, and lint warns about it. It is only a text, and the question asks from Android 13 on.
- **4e, step 17:** in the middle of `appearance.yaml` the flow goes Back to Settings and opens Appearance from there again, in place of the way through Feed. At the end it goes Back twice.
- **4e, step 18:** the capture of the emulator does not see its Wi-Fi, so the hosts come from the redirects and from the open connections of the emulator on the computer. The first Wi-Fi cut came 14 seconds after the app was opened again, because the download ran at about 12 MB a second and a full minute would have cost about 0.7 GB more. The traffic of the app was 1.36 GB, below the limit of 1.5 GB.
- **4e2, a new pull request:** the size in "Not enough space. Free up %1$s." rounds up, to the next 0.1 GB from 0.1 GB on and to the next whole MB below that (answer 8). `missingSizeText` in `S/ModelTexts.kt` does it, and six tests in `ModelTextsTest` check it. A size above 99 MB and below 0.1 GB rounds up to 0.1 GB and is written "0.1 GB", as `sizeText` writes that size everywhere.
- **4e3, a new pull request:** `DownloadJobs` of `:data:generation` sets a linear backoff with `WorkRequest.MIN_BACKOFF_MILLIS` (answer 9). A test in `DownloadJobsTest` reads the next run time after three runs: 10, 20 and 30 seconds. This replaces decision 10 of `plan-part-3.md`. That decision also said that a stop by Android has no wait. The run of 4e shows that it can have one: WorkManager then counts the wait from the last time the job was put in the queue, and not from the stop. The job was queued at 17:19:06, and the runs after cuts 2 to 6 started 2, 4, 8, 16 and 32 minutes after that. A run on the emulator with 4e3 and three Wi-Fi cuts (`E/wait-after-fix.md`) did not show the new wait itself: the first byte came 4.7 to 5.1 seconds after Wi-Fi was turned on, and the planned waits were already over by then, because they count from the start of the job. `ModelDownloadWorker` now ends a job at the tenth run in a row without progress, not at the fifth (answer 11), and the tests of `ModelDownloadWorkerTest` that count to the limit follow.
- **4f, step 20:** the buttons of a card are in `S/ModelButtons.kt` since 4d, so Delete is there and not in `ModelCard.kt`. `S/ModelStates.kt` is new: it says which state can be deleted and which can go on from saved bytes. Delete and the memory question both use it. The two pictures of "AI models" changed, because the card in use now has Delete.
- **4f, step 21:** a tap on Download waits until the first list of models is there before it decides about the memory question. Without this, a download that goes on after the notification dialog in a new process could start with no question.
- **4f is cut after step 21.** Steps 20 and 21 have 389 lines of code, strings and tests, so step 22 would pass 400. It has its own pull request, 4f2, and its own heading above. Step 23 stays with 4f, because it only needs Delete.
- **4f2, step 22:** `isBusy` is in `S/ModelStates.kt`, next to the other questions about a state. One more test, in `AiModelsScreenTest`, checks that the list passes the value to the cards.
- **4g, step 28:** `NetworkRulesTest` has two tests in place of one. The first lets only `ModelTransfer.kt` name a network library, and the second lets no file at all, `ModelTransfer.kt` included, name one of the four other ways to download. Both read production files only and look for the full name, so a text that says only "DownloadManager" does not fail. A full name in a text, such as "java.net", fails too.
- **4h, step 30:** `models` of `ChooseModelScreen` is the whole `AiModelsUiState`, because `ModelList` draws the loading state and the two questions from it. The screen also shows the message about a pick that was not saved, as "AI models" does, because its cards have Use too. `design.md` names no color for the bar at the bottom. It is `surfaceContainer`, the default of Material for such a bar.
- **4i, step 33:** `MotifApp` is `internal` now, because it takes the `internal` enum `StartScreen`. Only `MainActivity` calls it.
- **4i, step 34:** two more tests in `scripts/test_frame_times.py` check that the script taps the button when "Choose a model" shows and taps nothing when Feed shows.
- **4j, steps 37 and 38:** a picture holds only what fits the screen. At 915 x 412 landscape and at 200% font size the last card goes on below the edge, or under the fixed button of "Choose a model", and the user scrolls to it. The four pictures of "Choose a model" are in light mode. `ChooseModelScreenScreenshotTest` of 4h has dark mode at 412 dp.
- **4k, step 39:** the cards of the three sheets moved from `ModelCardStatesScreenshotTest` to `ST/ShowAiModels.kt`, so the pictures and the tests of the touch targets use the same states.
- **4k, step 40:** two gaps for a screen reader, both fixed with semantics only. The state "In use" was on the card, where a screen reader never stops, because the card is not one element for it. It is now on the name of the model. The spoken name of a button was next to its label, so a button had both "Stop Gemma 4 E2B" and "Stop". It is now on the label and replaces it, as on the cards of Feed. `ST/ScreenReader.kt` is new and holds the matcher for a button.
- **4k, step 40:** a disabled button is checked by the tests of 4f2 in `ModelCardStatesTest` and by `AiModelsScreenTest`, and the value of the bar by `ModelCardStatesTest`. `FeedScreenTest` did not change, because step 16 left no gap.
- **4k, step 41:** the code differs from the names in `design.md` in two places, and both look the same. Stop is a `Button` with `filledTonalButtonColors()`, because the five main buttons of a card share one composable. The sticker with an icon is `IconSticker` of `:feature:settings:impl` (decision 10). The message about a pick that was not saved uses `SnackbarHost`, which `design.md` does not name.
- **4k, after step 41:** the bar at the bottom of "Choose a model" is `surfaceContainerHigh` (answer 12), and its six pictures are recorded again.
- **4k, after step 41:** the delete question names the size saved on the phone (answer 13). `AiModelsUiState` now holds the ID of the model in question, so the size comes from the current list. `partialBytes()` moved from `S/ModelProgress.kt` to `S/ModelStates.kt`, because the bar and the question both use it.
- **4k2:** the titles of the top bars of Settings, "AI models" and Appearance are headings (answer 14). It is its own pull request, because 4k would have 403 changed lines with it. The end of the part (step 42) runs on the top of the stack. That was 4k2 until 4k3 came, and it is 4k8 now.
- **4i, step 35:** run on 25 December 2026 with the build of 4i, in 7 minutes and with 0 bytes of traffic of the app. Its evidence is in `E/step-35/`, not in `E/first-screen.md` and `E/frames/`. The app was cleared once, before `smoke`, so only `smoke` met "Choose a model" and the five flows after it found Feed. No flow presses Back from Feed, so that half of AC-53 has its proof in `NavigatorTest`.
- **4e, step 19:** AC-49 took three runs on the vivo instead of one (answer 15), all with the debug build of 4e3. Runs 1 and 2 loaded Gemma 4 E2B, run 3 Gemma 4 E4B. After each run the downloaded copy was deleted and the pushed files were put back. Their evidence is in `E/vivo/`, `E/vivo-run-2/` and `E/vivo-run-3/`.
- **4k3, a new pull request:** at the end of the part, the emulator with 4,061,984 kB of memory (3.87 GB, in units of 1024) said "This phone has 7 GB." and warned about Gemma 4 E2B, which asks for 8. The app read `advertisedMem`. When the maker of the phone states no size, Android rounds the memory up to the next of 1, 2, 4, 8, 16 and so on in units of 1000. That gives 8,000,000,000 bytes, which is 7.45 in units of 1024, and the app rounded it down. So a phone with 8 GB could get a warning, and a phone with 12 GB read 14. The app now reads `totalMem` on every Android version and rounds it up to the next whole GB in units of 1024, because the system always sees a little less than the size the phone is sold with: 3.87 reads 4, and the 11,555,136 kB of the vivo (11.02) read 12. This changes the sentence about the memory in `plan-part-3.md`.
- **End of the part, point 1:** the cache files of the engine are not in the `models` folder. They are in the internal `cache` folder of the app, where `LiteRtModelEngine` puts them and where `ModelFiles.delete` looks. On `emulator-5554` there were two, and their names start with `gemma-4-E2B-it.litertlm_`, as Delete expects.
- **4k4, a new pull request:** the run history of a download also counts the bytes that all runs of the job received (answer 16, AC-58). The count is saved when a run ends, also when Android stops it. `ModelDownloadWorker` compares it with 3 times the size of the file after a cut and before each run opens a connection, because a stopped run has no result of its own. A run that has started may finish, so a job loads less than 4 times its file: under 9.9 GB for Gemma 4 E2B. `ModelTransfer` now takes a `TransferListener` in place of a function, which tells the worker the received bytes too. In `ModelDownloadWorkerTest`, the runs without progress now come from a server that answers 206 and sends nothing, because ten runs of the old server loaded 4 times the file and met the new limit first. For the same reason the test with cuts at changing places cuts at 10,000 and 20,000 bytes, not at 10,000 and 90,000.
- **4k4, what the count does not hold:** the bytes of a run whose process Android kills, because that run can't save anything. The saved numbers of the runs before it stay.
- **4k5, a new pull request:** guava goes from 33.5.0-android to 33.7.2-android, because of `GHSA-xxph-c9ww-hj94` (answer 17). The engine brings guava in: `litertlm-android` 0.21.0, then `litert-ynnpack` 2.5.0, then `litert-api` 2.5.0, which asks for guava itself and through `kotlinx-coroutines-guava`. The pin is a dependency constraint in `data/generation/build.gradle.kts`, next to the engine, and it reaches the debug and the release build of `:app`. It is not a direct dependency, because the app does not use guava itself.
- **4k6, a new pull request:** the test report found no test of the buttons in the two questions of "AI models" (AC-30). `ModelQuestionsTest` now checks their touch size, role and name (T-77). The two tests of the touch size passed at once. The two tests of the names failed at first, because they expected the buttons in another order: the tests were changed, not the app. No production code changed. The same pull request corrects the places where this plan, `parts.md` and `requirements.md` said something else than the evidence.
- **4k7, a new pull request:** `ModelTransfer` refuses a reply with a `Transfer-Encoding` header, ends the connection when the download is stopped, and waits at most 30 seconds until a reply starts (answer 18, AC-59). One function, `disconnectOnCancel`, does the last two: the time limit cancels the wait for the reply in the same way as Stop cancels a download. It disconnects again every 100 milliseconds until the read has ended, because a disconnect before the connection is open, or between two redirects, does nothing. The two stop tests and the test of the time limit run with the HTTP client of Android, which Robolectric holds. In the client of the computer's Java, `disconnect` waits for a read of the body that stands still, so it can't show this.
- **4k8, a new pull request:** `MainActivity` replaces the extras of its intent with an empty bundle before `super.onCreate` (answer 18, AC-60). Nothing in the project starts it with an extra: the notification of the download uses the plain launch intent, and no flow, script or deep link passes one. The test runs the real activity with Hilt, so `:app` gets Robolectric as a test library, as other modules have it.
- **Step 42 again:** it stays ticked, because it was done on 4k6. Its checks on the computer run once more on 4k8, which is the last pull request now.
