# Milestone 5, part 2: security report (two platforms, and the pure modules on iOS)

27 December 2026, commit `684cd30` on `milestone-5/2e-part-2-reports`, compared with `main`. The last commit of code is `4d7bbba`. The commits after it change documents only.
Device: the iPhone 18 Pro simulator with iOS 27.3, about one minute. No Android emulator and no real phone was used.

Security tester: Claude (Opus), did not build the part. File names such as `s05` are the saved outputs in `docs/features/milestone-5-ios-app/evidence/part-2/security/`, listed at the end. A claim that comes only from reading code says so.

## Verdict

**Ready.** 0 must fix, 0 should fix, 6 notes.

- **The name check on Android:** not one answer changed. The check before the part and the one now gave the same answer in all 14,316,736 cases.
- **The name check on iOS:** it refuses every invisible character that Android refuses, also those above U+FFFF. It finds a kind for every character, so it never stops the app. Two characters get another answer, and both are visible marks (note 1).
- **Libraries:** the release of Android has the same 245 libraries as in part 1. OSV knows no flaw in them and none in the libraries of the iOS modules.
- **The iOS app:** no team, no key, no entitlement, no URL scheme, no network use. Swift sees one function.
- **The Android release:** the same manifest, permissions and signer as in part 1.
- **The architecture rules** find faults in the moved folders, in `androidMain`, in `iosMain` and in `:shared`. They do not see the ways of iOS to open a connection, and they do not read Swift. That is no problem yet, and it is work for part 3 (note 4).

| # | Finding | Rating | State | Blocks merge? |
|---|---|---|---|---|
| 1 | Up to U+FFFF the iOS check asks a table inside Kotlin, not the one of iOS. It is older, so U+0890 and U+0891 are accepted on iOS and refused on Android. Two documents say otherwise | Note (docs, robustness) | New | No |
| 2 | No test holds an invisible character above U+FFFF. A broken iOS function passes all tests of today | Note (tests) | New. Best fixed now, with four lines | No |
| 3 | On iOS the check is slow with a very long name. The name field cuts at 30 characters, so no user can reach it | Note (robustness) | New. For part 6 | No |
| 4 | No rule finds a connection opened with `NSURLSession`, the Keychain, or anything in a Swift file | Note | New. Planned for parts 3 and 4 | No |
| 5 | Nothing holds that the Xcode project has no team, and `.gitignore` does not know signing files | Note | New. For part 3 and for the first signed build | No |
| 6 | The Android release is signed with the public fake key | Note | Carried. Milestone 12 | No |

## What needs protecting

- **The names of collections,** which the user types. The check keeps characters out that the user can't see.
- **The Mac of the developer,** because a build in Xcode now runs Gradle.
- **In:** nothing new. No screen of Android changed, and the iOS app takes no input. **Kept:** nothing new. **Out:** nothing.

## Problems

**None found.**

## Notes

### Note 1: the iOS check uses two tables

- **What the documents say:** the answer on iOS "comes from the Unicode tables of iOS" (`plan-part-2.md`, line 182), and "the iOS code those of iOS" (`docs/project-overview.md`, line 516).
- **What the code does** (`CharacterCategory.ios.kt`): a single `Char`, so U+0000 to U+FFFF, uses `Char.category`. That is a table inside Kotlin/Native. Only a pair, so U+10000 and above, asks iOS.
- **Every character was compared** between the JDK and iOS (`s01-kinds-compared.txt`):

| Characters | Other kind on iOS | Other answer of the name check on iOS |
|---|---|---|
| U+0000 to U+FFFF, 65,536 | 154. Except for one, iOS says "not assigned", so its table is the older one | **2:** U+0890 and U+0891 |
| U+10000 to U+10FFFF, 1,048,576 | 4,741. For all of them the JDK says "not assigned", so the table of iOS is the newer one | 0 |

- **The two characters** are "Arabic pound mark above" and "Arabic piastre mark above". They are signs for amounts of money, not hidden characters. Nobody can hide something with them.
- **What it means for later:** a new iOS does not bring a new table for U+0000 to U+FFFF. Only a new Kotlin does.
- **A side effect:** Kotlin on iOS does not know the upper and lower case of 10 rare letters, such as U+2C2F. So two names that differ only in the case of such a letter are both accepted (`s01-edges-compared.txt`).
- **What to do:** correct the two sentences. The code can stay.

### Note 2: four lines of a test that hold the characters above U+FFFF

- **The gap is known:** `docs/project-overview.md`, line 540, says that it was not shown for iOS. It is shown now (section 1).
- **Tried** (`s01-mutation-ios-function.txt`): the iOS function was changed so that it calls every pair a symbol. With this fault all tag characters get in. **All 7 tests of `CollectionNameTest` still passed on the simulator.** With the lines below, one of them fails.
- **The lines,** for the list in "a name with an invisible character is refused" in `CollectionNameTest.kt`, after `"Jazz \uD83D",`:

```kotlin
            "Jazz\uDB40\uDC01mood",
            "Jazz\uDB40\uDC20",
            "\uD83C\uDFF4\uDB40\uDC67\uDB40\uDC7F",
            "Jazz\uD834\uDD73",
```

- They are the language tag U+E0001, the tag space U+E0020, a black flag with a tag and the end of tags, and the hidden music sign U+1D173.
- **They pass** on the computer and on the simulator with the code of today. They were taken out again (`s01-proposed-test-lines.diff`).
- **What to do:** add them, and change line 540 of the overview.

### Note 3: a very long name on iOS

- For a pair, the function asks iOS up to 30 questions, one for each kind. And `checkCollectionName` looks at every character before it looks at the length.
- **Measured** on the simulator with a debug build (`s01-ios-long-names.txt`):

| Name | 30 characters | 1,000 | 10,000 | 100,000 |
|---|---|---|---|---|
| Letters | 0.02 ms | 0.7 ms | 7 ms | 72 ms |
| Emoji that are glued from two | 22 ms | 0.7 s | 7.5 s | 75 s |

- **On Android** 1,000,000 characters take 26 to 49 ms, before the part 10 to 15 ms (`s01-android-before-now.txt`). That is no problem.
- **Who could misuse it:** nobody today. The iOS app has no name field, and the field of Android refuses a text of more than 30 characters (`CollectionNameDialog.kt`).
- **What to do:** in part 6 the field must keep its limit on iOS, also for a pasted text. The other way is to check the length before the characters. That is one moved line, but a name that is too long and has an invisible character then gets the other message.

### Note 4: what the rules do not see on iOS

- 27 faults were planted at once, and the rules ran once (`s07-planted-faults.txt`). 23 were found. These 4 were not:

| Planted | Where |
|---|---|
| A request with `NSURLSession` | `domain/design/src/iosMain` |
| `NSURLSession` | `shared/src/iosMain` |
| `SecItemAdd` of the Keychain | `shared/src/iosMain` |
| `URLSession` and a made-up key in the code | `iosApp/iosApp/Planted.swift` |

- **No problem now:** a search finds no such name in a Kotlin or Swift file (`s10-search.txt`), and the built app names no class that opens a connection (section 4). The overview already says that no rule reads Swift.
- **It must be there before the first connection of iOS,** so in part 3, as `parts.md` plans. "For later parts" says what to change.

### Note 5: the team and the signing files

- The plan and the conventions say that no file of Xcode holds a team or a name. That is true today (section 4).
- **But Xcode writes the team into `project.pbxproj` by itself** when somebody picks one in its window. No test would notice, and the repository is public. A team id is no secret, but it belongs to one person. This is general knowledge about Xcode. It was not tried.
- `.gitignore` keeps out `build/` and `xcuserdata/`. It does not know `*.p12`, `*.mobileprovision` and `*.cer`. No such file exists today.
- **What to do:** let the rule of part 3 for `iosApp/` also look for `DEVELOPMENT_TEAM`. Add the three endings before the first signed build.

### Note 6 (carried): the fake key

- As in part 1: `CN=Motif Fake Release Key` (`s08-apk-manifest.txt`). A private key is planned for Milestone 12.

## 1. The name check of a collection

**Android: the same answers as before.** The file of `main` was put beside the new one in a scratch test, and both got the same names (`s01-android-before-now.txt`):

| Names | Cases | Other answer |
|---|---|---|
| Every character from 0 to U+10FFFF, halves of a pair included, in ten places: alone, between letters, at each end, beside the joiner, beside half of a pair | 11,141,120 | 0 |
| Mixed names of 0 to 11 pieces, with tags, joiners, emoji, accents and halves | 3,000,000 | 0 |
| Three halves of pairs in every order, from a sample | 175,616 | 0 |
| The kind of each character against `Character.getType` | 1,114,112 | 0 |

This ran on the JDK. A phone has its own table, but the old and the new code ask the same function there too.

**iOS** (`s01-ios-odd-names.txt`, `s01-kinds-ios.txt`):

| Question | Answer |
|---|---|
| Does an invisible character above U+FFFF get in? | **No.** All 127 characters of the kind "format" there are refused, the same 127 as on the JDK. Among them are U+E0001, U+E0020 to U+E007F and U+1D173 to U+1D17A |
| Can `first` find nothing and stop the app? | **No.** The function was asked for all 1,114,112 characters, and it answered each time. It never gets anything else than one `Char` or one whole pair |
| Half of a pair | Refused in all nine names that were tried: alone, at each end, in the middle, and in the wrong order |
| An empty name, or only spaces | "Empty", as on Android |
| The spaces that are cut off at the end | The same on both, for every character up to U+FFFF (`s01-edges-compared.txt`) |

**Accepted on both, as before the part:** the Hangul filler, the blank Braille pattern and the selectors, which the overview names. Also characters that are not assigned, such as U+E0002, and those for private use. They can draw nothing. Part 2 did not change this.

## 2. Libraries

- **Android:** the list was made new from Gradle. The 245 libraries are the ones of part 1, line by line (`s02-osv-result.txt`).
- **The iOS framework:** 8 libraries: the Kotlin library, coroutines, serialization, atomicfu, Koin and three of Stately. With their files for the two iOS targets that makes 22 names (`s02-ios-framework-libraries.txt`). All ten shared modules and their tests together have 73.
- **One question to OSV,** with 309 names: those 73, the 245 of Android (11 are in both) and two old versions as a control. OSV named flaws for both controls and **none for the others.** Only public names and versions were sent.
- **The files are the ones of Maven Central:** the SHA-1 of all 62 files of the framework's libraries in the Gradle cache is the published one (`s03-ios-checksums.txt`).
- **Repositories:** Google and Maven Central only, unchanged. No line in `gradle/` changed.
- **The compiler for iOS** in `~/.konan` comes from JetBrains. Its files were not compared with anything.

## 3. The build phase of Xcode

| Question | Answer |
|---|---|
| What does it run? | Two lines: `cd "$SRCROOT/.."` and `./gradlew :shared:embedAndSignAppleFrameworkForXcode`. The path is in quotes |
| What can it do? | Everything that the user of the Mac can do, as each `./gradlew` in a terminal. Without the sandbox, Xcode sets no limit |
| Is it what Kotlin asks for? | **Yes.** The Kotlin page "Direct integration" asks to switch off "User Script Sandboxing", to run the phase at each build and to put it before the Swift files. All three are done. The page also has a check for a variable of Android Studio, which only saves a second build. The project does not have it |
| Does something outside the repository decide what it runs? | Only what decides it for each `./gradlew`: the Java of the Mac (`JAVA_HOME`, `PATH`), `GRADLE_OPTS`, and own files in `~/.gradle`. This Mac has no `init.d` and no `gradle.properties` there. The Gradle version is pinned with its SHA-256, and the wrapper did not change |

**It opens nothing new.** One thing to know: whoever builds the Xcode project of a foreign branch runs the Gradle code of that branch. Android Studio does the same when it opens a project.

## 4. The Xcode project and the built app

| What | Result | Evidence |
|---|---|---|
| Team, name of a person, profile, identity, entitlement | None in `project.pbxproj` | `s10-search.txt` |
| Transport security exception, URL scheme, background mode, question for a permission | None in the `Info.plist` of the app | `s04-ios-app.txt` |
| Signature | Debug for the simulator: "adhoc", team "not set". That is how Xcode marks each simulator build | the same file |
| Content of the debug app | The program, `Motif.debug.dylib`, `__preview.dylib`, `Info.plist`, `PkgInfo`, the list of check sums | the same file |
| Content of a release build for a real iPhone, not signed | The program, `Info.plist`, `PkgInfo`. No test part, no home folder in its texts | the same file |
| What Swift sees | `SharedCodeProofKt.sharedCodeProof()`, and the base types that Kotlin always adds | `s04-framework-header-own-part.txt` |
| Classes of iOS that the program names | Lists, texts, numbers and errors. None that opens a connection. The program holds texts such as `URLSession:dataTask:didReceiveData:`. They are names from Kotlin's own files for iOS, and nothing calls them | `s04-ios-app.txt` |
| The running app | No open connection. Its container holds only files that iOS makes by itself. No line of its log names a host or an address | `s05-ios-run.txt` |

## 5. `scripts/run_ios.sh`

- **All uses of the argument are in quotes.** Seven odd arguments were given, with stand-ins for `xcodebuild` and `xcrun` (`s06-run-ios-arguments.txt`). `$(touch ...)`, `` `touch ...` `` and `"; touch ...` arrived as plain text, and no file was made.
- **An empty argument** means `iPhone 18 Pro`. A second argument is ignored.
- **A wrong name** stops at `xcodebuild` with exit code 70, before a simulator starts (`run-ios-wrong-name-2d.txt` of the builder, read, not run again).
- **A name with a comma,** such as `iPhone 18 Pro,OS=18.0`, gives `xcodebuild` one more setting. That is harmless.
- One real run without an argument worked.

## 6. `.gitignore` and the diff

- 24 commits, each looked at on its own (`s10-search.txt`). In the added lines and messages: no home folder, no user name, no key or password, no mail or web address, and no word with the shape of a serial number.
- No tracked file is in an `evidence` folder. The part adds no picture, no APK and no key file.
- `iosApp/build/`, `shared/build/` and the user files of Xcode are kept out. After two builds with Xcode `git status` was clean.

## 7. The architecture rules in the new folders

23 of the 27 planted faults were found (`s07-planted-faults.txt`):

| Rule | `commonMain` | `androidMain` | `iosMain` | `:shared` |
|---|---|---|---|---|
| Network | Found (Ktor) | Found (`java.net.URL`) | **Not found** (`NSURLSession`) | Found (Ktor), **not found** (`NSURLSession`) |
| Injection and Koin definitions | Found | Not tried | Not tried | Found, also a definition built at the start |
| Model names and the engine | Found | Not tried | Not tried | Found |
| Database, SQLCipher, Keystore | Not tried | Found | Found (Room) | Found, **not found** for the Keychain |
| Layers of the domain | Found | Found (`android.util.Log`) | Found | No rule |
| `api` modules, use cases, nav keys | Found | - | - | - |
| Caller of the name check | Not tried | Not tried | Not tried | Found |
| Place and name of a file for one platform | - | Found | Not tried | - |

"Not tried" is no hole that was seen: these rules read one list of files, and that list holds all four folders. All planted files are gone, and the 80 rules pass (`s09-tests.txt`).

## 8. The release build of Android

| What | Result | Evidence |
|---|---|---|
| Manifest | Equal, line by line, 233 lines, read again from both APKs | `s08-manifest-part-1.txt`, `s08-manifest-part-2.txt` |
| Permissions | The same | `s08-apk-manifest.txt` |
| Signer | The same fake key | the same file |
| Content | Only `classes.dex`, the two profile files and three short names in `META-INF/services` differ | the same file |
| Release lint of `:app` and `:core:database` | No finding in the category Security | `s08-lint-release.txt` |

The checksums of both APKs are those that the builder wrote down.

## Checks

| Check | Result | How it was checked |
|---|---|---|
| Secrets | PASS | Section 6 |
| Logs, crash reports, analytics | PASS | No log call is new. Section 4 for iOS |
| Stored data | PASS | No stored data changed. The iOS app stores nothing |
| Backup | Doesn't apply on iOS yet | It has no data. On Android the setting is unchanged |
| Network | PASS, with note 4 | Sections 4 and 7 |
| Open doors | PASS | Sections 4 and 8 |
| Input from outside | PASS, with notes 1 to 3 | Section 1 |
| Permissions | PASS | Section 8. iOS asks for none |
| Libraries | PASS | Section 2 |
| Release build | PASS | Section 8 |
| Tests | PASS | Run again here: `:architecture-tests` 80, `:domain:design` 105 on the computer and 105 on the simulator. No failure (`s09-tests.txt`) |
| Its own encryption | Doesn't apply | Not changed, and none on iOS yet |
| WebView, login, biometrics, passwords or cards on screen, ads | Doesn't apply | The part has none |

**The criteria:** the part of AC-11 that says "every source set" holds for Kotlin files (section 7). Its part about iOS and Swift is for parts 3 and 7. AC-25 to AC-27 are for parts 4 and 5, and AC-35 is for part 8.

## For later parts

- **Part 3, the rules for iOS.** Four places need a change:
  - `architecture-tests/build.gradle.kts` must list `**/*.swift` and `**/project.pbxproj` as inputs. Else Gradle keeps the old result when only such a file changes.
  - `ProductionFiles.kt` reads only `.kt` and `.java`, and only below a folder `src`. `iosApp/iosApp/` has none.
  - Look for the names of classes, not of imports, because `import platform.Foundation.*` hides them. In Kotlin: `NSURLSession`, `NSURLConnection`, `dataWithContentsOfURL`, `stringWithContentsOfURL`, `platform.Network`, `platform.posix` sockets, `WKWebView`. In Swift: `URLSession`, `import Network`, `WebKit`, `AsyncImage`, `Data(contentsOf:`.
  - In the project file and in each `Info.plist`: no `NSAppTransportSecurity`, no `DEVELOPMENT_TEAM`, no signing identity.
- **Part 3, the domain:** a domain file in `iosMain` may import any library of iOS. Today it is only Foundation. Decide which ones are allowed.
- **Parts 3 and 4, libraries outside Maven:** the C library of LiteRT-LM and SQLCipher for iOS may come from another place. Then pin a SHA-256, and ask OSV in another way than by a Maven name.
- **Part 4, the Keychain and the log:** the database rules must learn `platform.Security`, and their list of log calls must learn `NSLog` and `os_log`. They do not know them (read in `DatabaseRulesTest.kt`).
- **Part 5:** ask OSV when Compose Multiplatform comes in. Also from part 1: no logger for Koin on iOS, and no start address may reach a nav key.
- **Parts 5 and 8:** iOS keeps saved states and pictures of the app in its container (`s05-ios-run.txt`). Look at what they hold once real screens are there.
- **Part 6:** note 3, and the lines of note 2 at the latest.
- **The first signed build:** note 5.

## Not covered

- **Android's own table of characters.** The comparison ran on the JDK. The new code calls the same function as before, so the answer can't change, but no phone was asked.
- **Another version of iOS.** The table for the characters above U+FFFF comes from iOS. Only 27.3 was tried, and the app allows 18.0.
- **A real iPhone,** and a signed app.
- **The Android flows** were not looked at. Another agent ran them at the same time.
- **The files of the Kotlin/Native compiler,** and the signatures of the libraries.
- **OSV** knows only what was reported to it. An empty answer does not prove that a library has no flaw.
- This finds common mistakes. It is not a penetration test.

## State left

- The iPhone 18 Pro simulator is shut down. The app is still installed on it, as before.
- The project: only this report is new. All scratch tests, planted files and the changed iOS function are gone again, and `build/security-tmp/` is deleted. The results in the build folders of `:domain:design` and `:architecture-tests` are from the last run here. The copies in `evidence/part-2/end-of-part/` were not touched.

## Evidence

In `docs/features/milestone-5-ios-app/evidence/part-2/security/`, git-ignored.

| File | What |
|---|---|
| `s01-android-before-now.txt` | The name check before the part and now, and its times |
| `s01-kinds-jdk.txt`, `s01-kinds-ios.txt`, `s01-kinds-compared.txt` | The kind and the answer for every character, and where they differ |
| `s01-ios-odd-names.txt`, `s01-ios-long-names.txt`, `s01-edges-compared.txt` | Odd names and long names on iOS, and the end of a name on both |
| `s01-proposed-test-lines.diff`, `s01-mutation-ios-function.txt` | The lines of note 2, and the fault that only they find |
| `s02-*` | The lists of libraries, the question to OSV and its answer |
| `s03-ios-checksums.txt` | SHA-1 of the files of the framework's libraries against Maven Central |
| `s04-ios-app.txt`, `s04-framework-header-own-part.txt` | The debug and the release app, and what Swift sees |
| `s05-ios-run.txt` | Connections, files and log of the running app |
| `s06-run-ios-arguments.txt` | The script with odd arguments |
| `s07-planted-faults.txt` | The 27 planted faults and the rule that found each |
| `s08-*` | Both release APKs, and release lint |
| `s09-tests.txt`, `s10-search.txt` | The last test run without any change, and the search of the commits |
| `scripts/` | The scratch tests and the scripts |

## Questions for the developer

None.
