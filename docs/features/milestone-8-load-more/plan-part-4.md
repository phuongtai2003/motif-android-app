# Milestone 8, part 4: new designs every night on an iPhone, plan

Status: Built on the developer's word "take the recommended one", without their review. They may still change what is under "Decisions". Open: a real iPhone (AC-21)

Issue #379. Settings on iOS gets the switch "New designs every night". With it on, iOS may start Motif while the iPhone charges and rests, and Motif makes up to 20 designs, as on Android.

## Criteria

AC-20 of `plan.md`, so AC-14 to AC-18 on iOS. AC-21, a night on a real iPhone, stays open.

## Approach

- **The night itself is done.** `MakeNightlyDesigns` and `NextNight.kt` from part 3 do the work. New is only what stands around them on iOS, in `nightly/` of `:data:generation`: a schedule, a job and a notification.
- **A saved switch says whether the night is on.** iOS takes a request out of its queue when it starts the job, and refuses requests at times. So its queue can't be the only truth, as WorkManager is on Android.
- **Everything is Kotlin, and `MotifApp.swift` stays as it is.** `startMotif()` already runs before the launch ends, which is where iOS wants the job to be registered.
- What lost: Swift registers the job and passes it on, as `parts.md` had it. Then the name of the job is in Swift too, the framework gets more public functions, and no test reaches that code. SwiftUI's own `.backgroundTask` knows this kind of job only from iOS 27, and Motif supports iOS 18.

## Signatures

```kotlin
// :domain:generation, nightly/
interface NightlySchedule {                    // isAvailable goes away, both platforms have the job
    fun observeIsOn(): Flow<Boolean>
    suspend fun turnOn(): NightlyScheduleResult
    suspend fun turnOff(): NightlyScheduleResult
}
sealed interface NightlyScheduleResult { Changed, Failed, NotAllowed }   // NotAllowed: only iOS
interface NightlyJob { fun register() }        // only iOS has one
class MakeNightlyDesigns { suspend operator fun invoke(onReady: suspend (designs: Int) -> Unit) }

// :data:generation, iosMain, nightly/
internal const val NIGHTLY_TASK = "dev.taiphuong.motif.nightly-designs"
internal interface NightlyTaskQueue {
    suspend fun isWaiting(): Boolean
    suspend fun submit(begin: Instant): Boolean          // false: iOS refuses
    suspend fun cancel()
}
internal class SystemNightlyTaskQueue : NightlyTaskQueue
internal fun nightlyTaskRequest(begin: Instant): BGProcessingTaskRequest

internal class BackgroundTaskNightlySchedule(dataStore, queue, askForNotifications: suspend () -> Unit, now: () -> Instant) : NightlySchedule {
    suspend fun waitForNextNight()                       // these three do nothing with the switch off
    suspend fun goOnTonight()
    suspend fun waitAgainIfLost()
}
internal class BackgroundTaskNightlyJob(schedule, makeNightlyDesigns: Lazy<MakeNightlyDesigns>, freeBytes: () -> Long, showNotification: suspend (Int) -> Unit, scope) : NightlyJob {
    fun start(onEnd: (isDone: Boolean) -> Unit): Job
    fun endEarly(night: Job)
}
internal class NightlyNotification { suspend fun askForPermission(); suspend fun show(designs: Int) }
internal fun nightlyNotificationRequest(designs: Int): UNNotificationRequest

// :feature:settings:impl
SettingsEffect.ShowNotAllowed
```

## Behavior

**The request to iOS**
- A `BGProcessingTaskRequest` that needs external power and no network. The power also turns off the limit that ends apps with a busy processor ([Apple, WWDC19](https://developer.apple.com/videos/play/wwdc2019/707/)). iOS starts such a job only while nobody uses the iPhone, and ends it when somebody does or when the conditions are gone. It never starts one before the first unlock after a restart.
- Its first time is `firstNight` and `nextNight`, as on Android. iOS decides when after that, and whether at all.
- `submitTaskRequest` can block, so it runs on `ioDispatcher`. Its successor needs iOS 27.

**A run**
1. With the switch off it does nothing.
2. It asks iOS for the next night first. So if the model ends the process, Motif rests until the next 22:00, and it needs no count of tries.
3. With less than 500 MB of free storage it ends. iOS has no such condition, and 500 MB is about where Android calls storage low.
4. `MakeNightlyDesigns` fills the night, closes the model and tells how many wait.
5. **When iOS ends the run early,** a new request without a waiting time first replaces the one for the next night, so that Motif goes on when the iPhone charges and rests again. Then the coroutine is cancelled, and what is stored stays and is told. The request comes first, because closing the model can take seconds that iOS may not give.
6. Whatever happens, iOS is told that the task ended: done when the run came to its own end, not done after a cancel or an exception. No exception leaves the coroutine, because it would end the app.

**The switch**
- **On:** ask for the notification permission, submit the request, then save the switch. If iOS refuses the request, the result is `NotAllowed` and nothing is saved. If saving fails, the request is taken back and the result is `Failed`.
- **Off:** save it, then take the request back. If saving fails, nothing changes.
- One `Mutex` for all writes. `waitForNextNight`, `goOnTonight` and `waitAgainIfLost` hold it from reading the switch until the request is submitted. So a run can't bring back a night that was just turned off, and the look at the start can't replace the request of a run that iOS started Motif for. The question for the permission waits outside of it. The schedule is a `single`, because two of them would have two locks.
- A switch that can't be read counts as off.
- **At each start of Motif** `register()` also looks whether a request waits. If the switch is on and none does, it submits one with `firstNight`.
- The permission is asked by `turnOn()`, not by the screen: screen modules use nothing of iOS, and the shared question also belongs to the download in AI models, which has no notification on iOS. The one of iOS stays `onAnswered` at once.

**Refused:** the message "Turn on Background App Refresh for Motif in the iOS Settings app first." shows, and the switch stays off. A simulator always refuses, so there it always shows.

**The notification**
- "1 new design is ready", "{n} new designs are ready". No sound, no badge, and the level `passive`, so the screen stays dark. The permission asks for alerts only.
- One name, `new_designs`, so a second run of a night replaces the first one. A tap opens Motif, which iOS does by itself.
- The texts are in Kotlin, because a data module has no texts for iOS and the app has only English.
- `show` waits until iOS has it, so that the process isn't stopped before.

## Steps

Check for each step: compile what Linux can, and the tests of the changed modules that run here. The iOS tests run on the Mac after step 5.

- [x] 1. `NightlySchedule.kt`, `nightly/NightlyJob.kt` (new), `MakeNightlyDesigns.kt`, `FakeNightlySchedule.kt` (`isAvailable` and `failsWrites` go, `result` comes), `WorkManagerNightlySchedule.android.kt`, and the lines of `SettingsViewModel.kt`, `SettingsViewModelTest.kt` and `SettingsScreenTest.kt` that use what goes. The test "a phone without the job has no switch" goes with it
- [x] 2. In `iosMain` of `:data:generation`, `nightly/`: `NightlyTaskQueue.ios.kt`, `BackgroundTaskNightlySchedule.ios.kt`, `NightlyNotification.ios.kt`, `BackgroundTaskNightlyJob.ios.kt` (all new), `NoNightlySchedule.ios.kt` (deleted), `GenerationDataModule.ios.kt`. The switch is one more key in the file that `ActiveDownloadStore` uses. `NightWithFakes.kt` moves from `androidHostTest` to `commonTest`, and with it `projects.domain.taste` in `build.gradle.kts`. The time for iOS is an `NSDate` from the milliseconds, so no library is needed. T-1 to T-5
- [x] 3. `SettingsContract.kt`, `SettingsViewModel.kt`, `SettingsScreen.kt`, `strings.xml`. T-6, T-7
- [x] 4. `iosApp/Info.plist` with `UIBackgroundModes` (`processing`) and `BGTaskSchedulerPermittedIdentifiers`, `MotifApplication.ios.kt`. T-8
- [x] 5. `SharedCodeRulesTest.kt` (`platform.BackgroundTasks` and `platform.UserNotifications` for `:data:generation`), `IosProjectRulesTest.kt`. T-8
- [x] 6. T-9. `docs/motif.md` 10, `docs/project-overview.md` (the line of `:data:generation`, "Known gaps"), the row of part 4 in `parts.md`, ticks here

## Test cases

T-1 to T-5 run on the iOS simulator, with a queue in memory and a real DataStore file.

| ID | Covers | Given / when / then | Test file |
|---|---|---|---|
| T-1 | AC-14, 15 | 14:00 and 23:00 / turned on, twice / one request, for 22:00 and for now, and on. Turned off / none, and off. A new schedule on the same file / still on | `BackgroundTaskNightlyScheduleTest` |
| T-2 | AC-14 | iOS refuses / turned on / `NotAllowed`, off. The file can't be written / turned on or off / `Failed`, as before. The question for notifications comes before the request | `BackgroundTaskNightlyScheduleTest` |
| T-3 | AC-15, 16, 17 | On, no designs / a run / the next request is for the next 22:00 before the model is asked, 20 designs, 20 told, the model closed, `isDone`. Off, or 499 MB free / nothing made or told | `BackgroundTaskNightlyJobTest` |
| T-4 | AC-15, 17 | 3 designs are stored / the run is ended early / the request is for now before the model closes, they stay, 3 told, not `isDone`. Turned off before that / no request. An exception / not `isDone`, no crash, the next night waits | `BackgroundTaskNightlyJobTest` |
| T-5 | AC-15, 17 | A request / built / its name, external power, no network, its time. 1 and 20 designs / built / the texts, no sound, `passive`, one name. On without a waiting request, on with one, off / Motif starts / one for `firstNight`, unchanged, none. Two parts of the app ask for the schedule / the same one | `NightlyRequestsTest`, `BackgroundTaskNightlyScheduleTest`, `GenerationDataModuleTest` |
| T-6 | AC-14 | `Changed`, `Failed`, `NotAllowed` / the switch is moved / it follows, or stays with its message. The other tests of Android pass as before | `SettingsViewModelTest` |
| T-7 | AC-14 | iOS refuses / tapped / the message, the switch stays off | `SettingsScreenTest` |
| T-8 | AC-15, 20 | The property list / the rules run / three keys, only `processing`, and the one name is `NIGHTLY_TASK`. A planted other name / found | `IosProjectRulesTest` |
| T-9 | AC-14 to AC-17 | The app on the simulator / started / registered without a crash. The switch tapped / the question of iOS, then the message, off. A copy that is not committed, whose queue accepts everything and which starts the run itself, with the real model / designs at the top of Feed at the next opening, the notification, a tap opens Motif | By hand |

AC-16 and AC-18 (unreadable database, no model, unfinished onboarding) are shared code, proven by T-5 and T-6 of part 3, which run on the simulator too. The pictures of Settings on iOS exist since part 3 and don't change.

## Decisions

1. **On a simulator the switch stays off, with the message.** iOS refuses the request there, as it does on an iPhone without Background App Refresh. The alternative, a switch that is on although nothing can happen, would promise too much.
2. **If Background App Refresh is turned off later, the switch stays on** and no night runs. After it is allowed again, the next start of Motif asks iOS again.
3. **No count of tries.** Android tries a night five times. Here a crash waits for the next night, and iOS decides how often an interrupted run goes on.
4. **The row says the same as on Android,** without the hint that Android has below it. It doesn't say that iOS may never start the job.
5. **One pull request,** which closes #379. #327 stays open until the vivo had its night (#378), and the entry in `history.md` waits for that too.

## Needs approval

- `platform.BackgroundTasks` and `platform.UserNotifications`, both part of iOS, and the two keys in `Info.plist` that `plan.md` names. No new library, module or table.

## Risks

- **The change is safe as long as nothing runs without the switch.** On Android only `isAvailable` goes away and `onReady` may suspend. Of the tests of part 3, only those of Settings change, where they use what goes.
- **Nobody has seen iOS start the job.** Open until AC-21: whether it does at all, whether iOS gives the model about 0.9 GB in the background, how fast the processor is, and whether the seconds after an early end are enough to close the model. If they are not, iOS ends the process. The designs stay, but no notification tells them.
- **iOS could build Motif's screen when it starts the app in the background.** Then the new day would start before the night, and the night's designs would come first only at the opening after the next. Apple's pages don't say. AC-21 shows it.
- **Swiping Motif out of the app switcher** can delay its nights until it is opened again.

## Checks

- [x] Review: no problem (31 December, `2974e92`)
- [x] Testing: passes on the computer, Android and iOS, and by hand on the simulator. A real iPhone (AC-21) is open (31 December, `2974e92`)
- [x] Security testing: ready (31 December, `2974e92`)
