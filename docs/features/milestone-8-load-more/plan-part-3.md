# Milestone 8, part 3: new designs every night on Android, plan

Status: Done. Built on the developer's word "take the recommended one". Open: a night on the vivo (Decision 6)

Issue #378. With a new switch in Settings on, the phone makes up to 20 designs with the model while it charges at night. They are at the top of Feed the next time Motif is opened.

## Criteria

AC-14 to AC-19 of `plan.md`.

## Approach

- **`MakeNightlyDesigns` in shared code decides everything about a night:** how many designs are missing, the 9 minutes, closing the model, and whether there is something to tell. `DailyDropWorker` only calls it, shows the notification and sets the time of the next night. Part 4 calls the same use case on an iPhone.
- **It fills the night with `FillFeedPage`,** as Load more does. `ModelSession` gets a third kind of request, which waits for the user but not for the app to be in front.
- **WorkManager is the only place that knows whether the switch is on.** The nightly job exists or it doesn't.
- What lost: a saved switch like Appearance, as `plan.md` had it. Then the switch and the job could disagree, and it needs a repository, a use case and a check in the worker more.

## Signatures

```kotlin
// :domain:generation
enum class RequestedBy { USER, FEED, NIGHT }
class FillFeedPage { operator fun invoke(type, random, count: Int = DESIGNS_IN_A_PAGE, requestedBy: RequestedBy = FEED): Flow<FillStep> }
class MakeNightlyDesigns(designStorage, designRepository, tasteSettingsRepository, modelRepository, startFeedAgain, fillFeedPage, modelSession) {
    suspend operator fun invoke(onReady: (designs: Int) -> Unit)
}

// :domain:generation, new folder nightly/
interface NightlySchedule {
    val isAvailable: Boolean                          // false on iOS until part 4
    fun observeIsOn(): Flow<Boolean>
    suspend fun turnOn(): NightlyScheduleResult       // Changed or Failed
    suspend fun turnOff(): NightlyScheduleResult
}
fun firstNight(now: Instant, timeZone: TimeZone = <the phone's>): Instant
fun nextNight(now: Instant, timeZone: TimeZone = <the phone's>): Instant

// :domain:design, :domain:taste
DesignRepository.unseenNightlyDesigns(): Int?         // null: can't be read
TasteSettingsRepository.setFeedDay(day: LocalDate?)   // null: the next opening is a new day

// :data:generation, Android
internal class DailyDropWorker(context, parameters, makeNightlyDesigns, schedule, notification) : CoroutineWorker
internal class WorkManagerNightlySchedule(workManager: Lazy<WorkManager>, now: () -> Instant) : NightlySchedule {
    suspend fun waitForNextNight(id: UUID)
}
internal class NightlyNotification(context) { fun show(designs: Int) }
internal fun openAppIntent(context): PendingIntent?   // moves out of DownloadNotification, both use it

// :core:designsystem
@Composable fun SettingsSwitchRow(title, description, isOn, isEnabled, onChange: (Boolean) -> Unit, sticker)

// :feature:settings:impl
SettingsUiState(val nightlySwitch: NightlySwitch? = null)   // null: not read yet, or not on this phone
NightlySwitch(isOn: Boolean, hasModel: Boolean)
SettingsIntent { OpenTastes, OpenAppearance, OpenAiModels, TurnNightlyDesigns(isOn), OpenPhoneSettings, GoBack }
SettingsEffect { Navigate(key), ShowSaveFailure, OpenPhoneSettings, GoBack }
@Composable internal expect fun rememberNotificationQuestion(onAnswered: () -> Unit): () -> Unit
```

## Behavior

**A night**
- **Nothing happens** when the database or the count can't be read, when onboarding isn't finished ("Start over"), when 20 unseen night designs wait already, or when there is no model.
- **Changed tastes come first.** If they were changed and Feed was not opened since, the night calls `StartFeedAgain` before it counts. Otherwise Feed would start again at the next opening and drop the new designs. A page of Load more that still waits ends as soon as the tastes change, so it adds nothing in the morning.
- **Unseen night designs** have the source `DAILY` and are in Feed, not seen, not hidden and not expired. A planned design that replaces two bad replies gets `DAILY` too, so it counts and moves to the top like the others.
- **Heat or battery saver** ends the night: `FillFeedPage` ends for `NIGHT` without a further step. A model that fails ends it too.
- **The next opening is a new day.** With the first stored design the saved day of Feed is forgotten. Without this, designs that were made on the same date as the last opening would stay at the end of Feed.
- **At the end, however it came,** the model closes. If there are more unseen night designs than before, `onReady` gets their number. This runs in `NonCancellable`, so also when the job is stopped or the 9 minutes are over.

**The job**
- One unique periodic work, 24 hours, that needs charging, an idle device and storage that is not low. No backoff policy.
- **Turned on** between 22:00 and 6:00 it may run at once, otherwise from 22:00.
- **After a run that ends by itself** the next one is at the next 22:00. The worker sets it with `updateWork` and its own id, because enqueueing by name could bring back a job that was just turned off.
- **A run that is stopped** (phone used or unplugged) keeps its time in the past. So it runs again when the phone charges and rests, and fills up to 20.
- **The sixth try of one night does nothing** and waits for the next one (`runAttemptCount` of 5). Otherwise a model that ends the process would start again and again. A stopped run counts as a try too.

**The notification**
- One id (2, the download has 1), so a second run of a night replaces the first one. Channel "New designs", importance low: no sound, no banner. Icon: the "Sticker M" of the launcher in one color.
- "1 new design is ready", "{n} new designs are ready". A tap removes it and opens Motif as the icon does, with the launch intent. It never opens a second `MainActivity`.

**The switch**, the last row of Settings, with a new icon of a moon

| State | Second line |
|---|---|
| Off or on | Up to 20 while the phone charges and nobody uses it. |
| No model | Needs an AI model on this phone. The switch is off and can't be moved |

- Title: "New designs every night". The whole row is one switch for TalkBack.
- Turning it on asks for the notification permission first, from Android 13 on. It turns on after either answer.
- While it is on, a line below it says "No new designs in the morning? Let Motif work in the background, and don't close it in the list of recent apps." The button "Open phone settings" opens Android's own page for Motif. The iPhone has neither.
- If WorkManager can't save it, the message "Couldn't save your choice. Try again." shows and the switch stays.
- The other rows look and work as before.

**Changed tastes** start Feed again, and the unseen night designs leave it with all others. They were made for the old tastes. The next night fills up to 20 again.

## Steps

Check for each step: the tests of the changed modules. For each pull request also format, architecture tests and coverage.

### Pull request 1: `milestone-8/3a-fill-a-night`, hidden
- [x] 1. `DesignDao.kt`, `DesignRepository.kt`, `RoomDesignRepository.kt`, `FakeDesignRepository.kt`, `FakeDesignDao.kt`, `TasteSettingsRepository.kt`, `DataStoreTasteSettingsRepository.kt`, `FakeTasteSettingsRepository.kt`. T-1, T-2
- [x] 2. `engine/ModelSession.kt`, `usecase/FillFeedPage.kt`. T-3, T-4
- [x] 3. `usecase/MakeNightlyDesigns.kt` (new), `GenerationDomainModule.kt`, `kotlinx-datetime` in the build file of `:domain:generation`, `MotifApplicationTest.kt`. T-5, T-6

### Pull request 2: `milestone-8/3b-nightly-job`, on top of the first, hidden
- [x] 4. `nightly/NightlySchedule.kt`, `nightly/NextNight.kt` (new), `fake/nightly/FakeNightlySchedule.kt` in `:core:testing` (new). T-7
- [x] 5. In `:data:generation`: `DailyDropWorker.android.kt` (new, beside `ModelDownloadWorker`), `nightly/WorkManagerNightlySchedule.android.kt`, `nightly/NightlyNotification.android.kt`, `OpenAppIntent.android.kt`, `drawable/ic_motif.xml` (new), `DownloadNotification.android.kt`, `strings.xml`, `GenerationDataModule.android.kt`. On iOS `nightly/NoNightlySchedule.ios.kt` (new), `GenerationDataModule.ios.kt`. T-8 to T-11
- [x] 6. `FolderRulesTest.kt` and the line about names in `conventions.md`. T-12

### Pull request 3: `milestone-8/3c-nightly-switch`, on top of the second
- [x] 7. `SettingsSwitchRow.kt`, `ic_bedtime.xml` (new), `MotifIcons.kt`. `component/NotificationPermission.kt` with both platforms (new) asks. `aimodels/component/NotificationQuestion.kt` keeps `withNotificationQuestion` for AI models and Choose a model, now only in shared code. T-13
- [x] 8. `home/SettingsContract.kt`, `SettingsViewModel.kt`, `SettingsScreen.kt` (new), `SettingsContent.kt`, `SettingsPreview.kt`, `SettingsEntry.kt`, `SettingsFeatureModule.kt`, `strings.xml`. The tests that draw Settings: `SettingsPicture.kt`, `SettingsScreenTest.kt`, `KoinWithFakes.kt`. T-14 to T-16
- [x] 9. T-17, T-18 as a short run. `docs/motif.md` 7.2 and 10, `docs/project-overview.md`, ticks here and in `parts.md`

### Pull request 4: `milestone-8/5-background-hint`, after a short run on the vivo
- [x] 10. In `:feature:settings:impl`: `component/PhoneSettings.kt` with both platforms (new), `home/SettingsContract.kt`, `SettingsViewModel.kt`, `SettingsScreen.kt`, `SettingsContent.kt`, `strings.xml`. T-16, T-19

## Test cases

| ID | Covers | Given / when / then | Test file |
|---|---|---|---|
| T-1 | AC-16 | Night designs that are unseen, seen, hidden, expired and out of Feed, and unseen others / counted / only the unseen in Feed. An unreadable table / null | `DesignDaoTest`, `RoomDesignRepositoryTest` |
| T-2 | AC-19 | A saved day / forgotten / none, and the next opening on the same date puts the night designs first | `DataStoreTasteSettingsRepositoryTest`, `StartNewDayTest` |
| T-3 | AC-15, 18 | A request of the night, the app in the background / asked / answered. One of the user waits too / the user's goes first | `ModelSessionTest` |
| T-4 | AC-15, 16 | A night of 7, one place with two bad replies / filled / 7 designs, all `DAILY`. Too hot or battery saver after 3 / 3 designs, nothing mixed, no more request | `FillFeedPageTest` |
| T-5 | AC-16, 17 | 0, 13 and 20 unseen, then five nights without an opening / a night / 20, 7 and 0 made, 20 in the end, the number told is 20, 20 and none, the model closed | `MakeNightlyDesignsTest` |
| T-6 | AC-15, 17, 18 | Stopped after 3, still writing after 9 minutes, the model fails at the first / a night / what is stored stays and is told, the model closes, nothing told without a design. An unreadable database, no model, onboarding not finished / nothing written or told. Tastes changed, Feed not opened since / Feed starts again first, and its next opening keeps the night designs. A page of Load more waits / the tastes change / it ends | `MakeNightlyDesignsTest`, `FeedViewModelTest` |
| T-7 | AC-15 | 14:00, 21:59, 22:00, 23:30, 2:00, 6:00, a night with a clock change / first and next night / as under "The job" | `NextNightTest` |
| T-8 | AC-14, 15 | Turned on / the saved job / one, with the three conditions, the right time and `observeIsOn` true. Turned on twice / one. Turned off / false, no job runs. WorkManager can't write / Failed | `WorkManagerNightlyScheduleTest` |
| T-9 | AC-15 | The conditions are met / the job runs and ends / the next run is at the next 22:00. It is stopped / it runs again without waiting for the next night. Turned off while it runs / no job is left | `WorkManagerNightlyScheduleTest` |
| T-10 | AC-15, 17 | The worker, first, fifth and sixth try / runs / makes designs twice, then none, and each one sets the next night | `DailyDropWorkerTest` |
| T-11 | AC-17 | 1 and 20 designs / shown / the texts, no sound, one notification after two calls, the launch intent of the icon. Without the permission / no error. The one of the download opens the same | `NightlyNotificationTest`, `DownloadNotificationTest` |
| T-12 | AC-18 | A moved or renamed `DailyDropWorker` / the rules run / found | `FolderRulesTest` |
| T-13 | AC-14 | On, off, disabled / drawn and tapped / one switch with its texts, reports the new value, nothing when disabled | `SettingsSwitchRowTest` |
| T-14 | AC-14 | With and without a model, the job on or off, not available / Settings opened / the switch as in the table, no row. Turned on, off, refused by WorkManager / the job follows, the message. Each row and Back / its effect | `SettingsViewModelTest` |
| T-15 | AC-14, 17 | Permission missing, granted, refused, Android 12 / turned on / asked once or not at all, on after each answer. Turned off / never asked. The download in AI models / as before | `SettingsScreenTest`, `NotificationQuestionTest` |
| T-16 | AC-14 | Off, on and no model in light and dark, off with font 2 / pictures on both platforms | `SettingsScreenScreenshotTest` |
| T-17 | AC-15 to 18 | The emulator on the Mac with the model, Motif closed, the screen locked, the job forced / a night / designs in the database, the notification, the next run at 22:00. The tap with Motif closed and in the background / one `MainActivity`, the night designs first. A job that is stopped / what is there stays, the next forced run fills up to 20 | By hand |
| T-18 | AC-15, 18, 19 | The vivo with both settings, Motif open in the background, on the charger for a night / opened in the morning / new designs first, no crash. The same in a short run, told to be idle (`am idle-maintenance`). Then Feed scrolled, once still and once while a page is made / 90% of the frames within 32 ms | By hand, `scripts/frame_times.py` |
| T-19 | AC-14 | The switch on, off, without a model / Settings opened / the line and its button only while it is on. A tap / Android's page for Motif opens | `SettingsViewModelTest`, `SettingsScreenTest` |

## Decisions

1. **The number in the notification counts all night designs that wait,** also those of an earlier night or an interrupted run. So it is what the user finds at the top of Feed.
2. **After a night Feed starts anew at the next opening,** also when the date is still the same (see "Behavior"). This holds for a missed night too: `plan.md` lets it run by day, as soon as the phone charges and rests.
3. **The night designs leave Feed after changed tastes,** unseen ones too.
4. **A deleted model leaves the job in place.** The switch shows "off" and can't be moved, and with a new model it is on again.
5. **The iPhone is part 4.**
6. **The milestone is closed before the vivo had its night** (T-18, AC-19). The developer decided that on 31 December, after a short run that worked. A fix from the night gets its own pull request.
7. **Settings on Android says what to do when no designs come,** on every phone. It names no setting, because each brand has its own names.
8. **After a tap on the notification, Back closes Motif's screen,** as Android does for each app that its icon didn't open. A running page of Load more ends then, and its designs stay.

## Needs approval

- No new library, module or change of the tables. The vivo only with your own typed OK.

## Risks

- **The vivo stops the job until its user changes its settings.** It worked with "Autostart" and with "Allow background power usage" under "Background power control". "Autostart" alone wasn't enough, and the second alone was not tried. Without them the job ends seconds after Motif is left.
- **On the vivo the job starts only while Motif is still open in the background,** also with both settings. Once its process has ended, no job runs until Motif is opened again. How long it lives in a real night is open (T-18), and [no fix in code is known](https://dontkillmyapp.com/vivo).
- **The vivo also ends the job when it gets warm.** In the short run that came after 9 designs. The next run fills up to 20.
- **On the emulator Motif crashes once when it is opened in the process of the job** (5 of 5 times, and 0 of 3 with the engine on the CPU only). Without OpenCL the engine tries OpenGL before Motif has a window, and then the emulator's own driver fails. The vivo starts no process for the job, so it can't happen there. No other phone was tried.
- **A model that crashes the app at night** is tried five times and then rests until the next night. Picking up the phone five times during the job ends the night as well.
- **The notification stays** until it is tapped or swiped away, also when Motif was opened by its icon.

## Checks

- [x] Review: one problem, fixed (30 December, `3aa8dc52`)
- [x] Testing: passes on Android, iOS and the emulator, except for the crash under "Risks" (31 December, `f97ca720`). A short run and scrolling pass on the vivo, the night is open
- [x] Security testing: ready (30 December, `3aa8dc52`)
