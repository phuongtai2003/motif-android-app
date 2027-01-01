# Milestone 10, part 1: four app icons, plan

Status: Done

Issue #420. Appearance gets the group "App icon". The user picks Lime Soda, Bubblegum, Tangerine or Blueberry, and the home screen shows Motif in these colors. One pull request.

## Criteria

AC-20, AC-21 and AC-22 of `requirements.md`. Look and texts: "App icon" in `design.md`.

## Tried first

A tiny app with the same entries, on an emulator with Android 17 and its own home screen:

- **The icon stays at its place** on the home screen and in the dock, and has the new colors after 2 to 5 seconds. The app list shows it once. Update, restart of the phone and the waiting job are fine.
- **Android closes the app once.** When the entry that opened it is switched off, Android ends its screens and takes it out of Recents. The process lives on, and the next tap on the icon opens the app from the start.
- **This also happens when only the screen turns off,** because the app counts as left then.
- **A notification that was made before the change does nothing any more,** because it names the old entry. One that names the activity still opens the app.
- Switching both entries in one call (Android 13 and later) makes no difference.

Not tried: the home screens of phone makers.

## Approach

- **The stored pick is the only truth.** Appearance stores it like a theme. Each platform compares the home screen with it and changes what differs: Android each time the user leaves Motif, iPhone at each start and at each pick. So an icon that was not changed in time is put right the next time.
- **Android:** the activity becomes `MotifActivity`. Four `activity-alias` entries open it. The first one has the old name `MainActivity`, because home screens remember an icon by that name.
- **iPhone:** three more icon sets and `setAlternateIconName`, called from Kotlin. Swift stays as it is.
- What lost: `AppearanceViewModel` changes the icon itself, through an interface in the domain. Then a switch that didn't happen stays wrong until the next pick, and Android would need to wait for the user to leave anyway.

## Signatures

```kotlin
// :core:model
enum class AppIcon { LIME_SODA, BUBBLEGUM, TANGERINE, BLUEBERRY }

// :domain:settings
data class Appearance(/* as today, */ val icon: AppIcon = AppIcon.LIME_SODA)
interface AppearanceRepository { /* as today, and */ suspend fun setIcon(icon: AppIcon): AppearanceSaveResult }

// :feature:settings:impl, appearance/
AppearanceIntent.PickIcon(val icon: AppIcon)
@Composable internal fun AppIconList(pickedIcon: AppIcon, onIconPick: (AppIcon) -> Unit)   // component/
internal expect val changesIconAfterLeaving: Boolean                                        // component/, true on Android

// :app
class MotifActivity : ComponentActivity()          // MainActivity until now
internal fun Context.showAppIcon(icon: AppIcon)    // AppIconEntries.kt

// :shared, MainViewController.ios.kt, the only file of :shared that may use UIKit
private fun UIApplication.showAppIcon(icon: AppIcon)
```

## Behavior

**Android**
- The entries are `MainActivity`, `BubblegumIcon`, `TangerineIcon` and `BlueberryIcon`, all `exported`. Only the first one is on in the manifest. `MotifActivity` stays `exported` and keeps its other attributes.
- `showAppIcon` asks Android which entries the app list shows. If that is exactly the picked one, it does nothing. So whoever never picks an icon gets no change at all. Otherwise it switches the picked entry on, then the others off. Two entries at once, after a crash between the two, are put right at the next leave. Never with a restart of the app (`DONT_KILL_APP`).
- `MotifActivity` calls it in `onStop`, but not when the phone is turned, when the screen is off (`PowerManager.isInteractive`), when Motif itself opened another screen on top, such as the phone's settings (its task in `ActivityManager.appTasks` has more than one activity), or before the stored pick was read. So none of these closes Motif.
- **The notifications** of the night and of a download open the entry that was on when they were made, and would do nothing after a change. So `openAppIntent` names the activity behind the entry (`targetActivity`).
- The icon that the phone tints is one shape for all four, as today.

**iPhone**
- `showAppIcon` compares with `alternateIconName` and asks only when it differs, because iOS shows a message for each change.
- If iOS refuses, the old icon stays, and Motif asks again at its next start.
- The icon sets are `AppIcon-Bubblegum`, `AppIcon-Tangerine` and `AppIcon-Blueberry`. Lime Soda is `null`.

**Appearance**
- As in the picture: 62 dp with a corner of 15 dp, 12 dp apart. The four always stay in one row and get smaller where there is less room, as beside the tiles at 600 dp. The picked one has a ring of 3 dp in `primary`, 2 dp away, and the check as a cookie in its corner. Heading and name of the pick are the row that `ThemeList` has.
- The sentence "When you leave Motif, it closes once and the home screen shows the new icon." stands only on Android. It replaces the one in `design.md`, which changes with it.
- Each icon is one drawable with its three colors from `docs/motif.md`, F16.

## Steps

Check for each step: the tests of the changed modules.

- [x] 1. `AppIcon.kt` (new) in `:core:model`, `Appearance.kt`, `AppearanceRepository.kt`, `DataStoreAppearanceRepository.kt` (key `icon`), `FakeAppearanceRepository.kt`. T-1
- [x] 2. `:app`: `MainActivity.kt` and its test become `MotifActivity.kt` and `MotifActivityTest.kt`. `AndroidManifest.xml`. For each new icon `ic_launcher_<name>.xml` in `mipmap-anydpi`, `ic_launcher_background_<name>.xml` and `ic_launcher_foreground_<name>.xml` in `drawable`. `AppIconEntries.kt` (new). The new name also in `scripts/frame_times.py`, `InjectionRulesTest.kt`, `NavigationRulesTest.kt`, `NetworkRulesTest.kt` and `SharedCodeRulesTest.kt`. T-2, T-3
- [x] 3. `:data:generation`: `OpenAppIntent.android.kt`. T-4
- [x] 4. `:feature:settings:impl`: `app_icon_<name>.xml` (four, new, in `composeResources/drawable`), `AppIconList.kt` and `IconChange.kt` with both actuals (new), `AppearanceContract.kt`, `AppearanceViewModel.kt`, `AppearanceScreen.kt`, `strings.xml`. The heading with the picked name moves from `ThemeList.kt` to `GroupHeading.kt`. T-5, T-6, T-7
- [x] 5. iPhone: `MainViewController.ios.kt`, three names of UIKit in `SharedCodeRulesTest.kt`, three icon sets in `Assets.xcassets`, `ASSETCATALOG_COMPILER_ALTERNATE_APPICON_NAMES` in both settings of `project.pbxproj`. The pictures are ready and drawn from the same paths as on Android. `IosProjectRulesTest.kt`. T-8
- [x] 6. Record the pictures of Appearance on both platforms and look at each once. T-7
- [x] 7. `docs/motif.md` F16, the line of `:app` in `docs/project-overview.md`, part 1 in `parts.md`, ticks here

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-20 | Unit | Nothing stored / Lime Soda. Blueberry stored / a new repository on the same file gives it. An unknown name / Lime Soda, the themes stay | `DataStoreAppearanceRepositoryTest` |
| T-2 | AC-20, 21, 22 | Unit | The app as installed / the app list has one entry, `dev.taiphuong.motif.MainActivity`. Each icon, after each other one / shown / one entry, with its own picture, that opens `MotifActivity`. Lime Soda on a new install / nothing was switched. Two entries are on / one is left | `AppIconEntriesTest` |
| T-3 | AC-20 | Unit | Blueberry stored / the phone is turned, the screen turns off, Motif opens the phone's settings / nothing. The user leaves / Blueberry is the entry. The tests of `MainActivityTest` pass as before | `MotifActivityTest` |
| T-4 | AC-20 | Unit | A notification / made, then the icon changes / its tap still opens the app | `NightlyNotificationTest`, `DownloadNotificationTest` |
| T-5 | AC-20 | Unit | A pick / only the icon changes. It can't be saved / message, the old pick stays | `AppearanceViewModelTest` |
| T-6 | AC-20 | UI | Blueberry picked / four icons in order, only "Blueberry, app icon" is selected, its name beside the heading. A tap / the next one. Each has 48 dp | `AppearanceScreenTest` |
| T-7 | Look | Picture | Appearance as today: light, dark, all sizes, large text, both platforms. The sentence only on Android | `AppearanceScreenScreenshotTest`, `AppearanceSizesScreenshotTest` |
| T-8 | AC-20 | Rule | Each icon but Lime Soda / the rules run / its set exists and both settings of the project name it. A planted name / found | `IosProjectRulesTest` |
| T-9 | AC-20 to 22 | By hand, emulator | `main` installed, its icon on the home screen / update / it stays and opens Motif. Blueberry, leave / the home screen shows it, the app list has Motif once. Restart of the phone, one more update / the same | |
| T-10 | AC-20 | By hand, simulator | `main` installed / update / the same icon. Blueberry / the message of iOS, the new icon. Two picks in a row / the last one shows. Restart of the simulator, one more update / the same. Lime Soda / the first icon | |
| T-11 | AC-20 to 22 | By hand, real phone | The tiny app on a phone with its maker's own home screen / the steps of T-9 / the same | |

## Decisions

1. **Android changes the icon when the user leaves Motif,** as `plan.md` says, not at the tap.
2. **The themes and the icon stay apart.** A new theme never changes the icon.
3. **Settings keeps its line "Mode and color themes".**
4. **Motif closes once after a pick on Android.** Text typed in Create and changes in Customize that were not saved are lost then. The way around it is a second, empty activity that opens the real one. It would run at every start, for something that happens a few times in all. Not worth it.
5. **After a tap on a notification with Motif closed,** the small icon in Recents is Lime Soda, whatever was picked. It is right again after the next start from the icon.

## Approved by the developer on 2027-01-01

- Decision 4, because nobody knew it when the overall plan was approved.
- A real phone for about 10 minutes, with the tiny app and not with Motif. After the emulator, and only when the developer says that one is ready.

## Risks

- **The one fact that makes this safe:** the first entry keeps the name `dev.taiphuong.motif.MainActivity`. T-2 holds it.
- **An older version over this one:** Android remembers that the first entry is off after another icon was picked. An older version has only that one, so it would probably have no icon (not tried). Pick Lime Soda and leave Motif first. Taking this change back needs the entries to stay.
- **Home screens of phone makers** can behave differently from the one of the emulator. If one takes the icon off, the sentence gets the addition of `design.md`: "You find it among all apps."
- If the settings file can't be read, the icon goes back to Lime Soda like the themes, and returns when the file can be read again.
- **Two icons picked within a tenth of a second on iPhone:** Appearance has the second one, the home screen the first one until the next pick or start. iOS cancels a change (`NSCocoaErrorDomain` 3072) while its message for the first one closes, and `ON_RESUME` still comes too early for a new try. Any slower, the message covers the icons. Not worth more code.
- Clearing the app's data in the phone's settings resets the pick, and the icon follows at the next leave.

## Checks

- [x] Review: one problem, fixed (`fef4451`), and two accepted under "Risks" (2027-01-01)
- [x] Testing: ready on both platforms (2027-01-01, `158c113`)
- [x] T-11 with the tiny app on one real Android phone with its maker's own home screen: the icon keeps its place, has the new colors and is there once, also after an update. A restart was not tried there (2027-01-01)
- [x] Security testing: ready, no problem (2027-01-01, `158c113`)
