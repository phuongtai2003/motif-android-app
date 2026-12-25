# Models on the phone, part 7: security report

Two rounds. No device was used by this test.

- **Round 1:** 25 December 2026, commit `a489148`, compared with `main` (`d8e8f91`). It covers pull requests 7a to 7d (#118 to #121).
- **Round 2:** 26 December 2026, commit `4ae3b16` on `milestone-3/7e-rule-reads-spaced-keys`. It checks the fix of note 1 only. Since round 1, apart from the docs, only one test file changed, `ModelRulesTest.kt` of `:architecture-tests` (`round-2/diff-7e.txt`). No production code, no build file and no `models.json` changed. So the rest of round 1 still holds.

Security tester: Claude (Opus 5.6), did not build the feature.

The code was read, probes ran on the computer, and the builder's saved logs and result files were searched. Three addresses were asked with a HEAD request. No model file was downloaded, and nothing here ran the real engine. What is said about a device comes from the builder's evidence files.

## Verdict

**Ready, at commit `4ae3b16`.** There is no must-fix and no should-fix problem. Note 1 is fixed, with one small gap left. Note 2 is kept by the developer's decision. Note 3 is open. The part adds no permission, library, module, nav key or open door, and no request or reply was found in the saved logs. The log on the phone's GPU was only saved in part, so that point stays open for part 6.

| # | Problem | Severity | State |
|---|---|---|---|
| 1 | The architecture rule can lose a model of the list without a word | Note | **Fixed** in 7e, commit `53268c0`. What is left takes intent |
| 2 | The mark takes the memory question away on phones with less memory than was measured | Note | Kept by the developer's decision. New. Not a way in for an attacker |
| 3 | A checksum does not say that a model file is safe | Note | Open since part 3. Three more files, and another part of the engine reads them |

## What needs protecting

- **The phone, from the model file.** Native code reads it, inside the app's own process.
- **The user's text.** There is none yet. The benchmark uses 10 fixed requests.
- **Traffic, storage and memory.** The mark suggests a download of 1.60 GB to phones with 4 to 7 GB.
- **In:** three more model files. **Kept:** the same files as before, under new names. **Out:** the same kind of request to `huggingface.co`, for three more addresses.

## Problems

### 1. Fixed: the rule could lose a model of the list without a word

- **What was wrong:** `architecture-tests/src/test/kotlin/dev/taiphuong/motif/architecture/ModelRulesTest.kt` read `models.json` with a text pattern that wanted the colon directly after the key. The app reads the same file with a real JSON parser. In round 1 the Qwen entries were written as `"name" : "Qwen..."`, and a code file that names "Qwen3" passed the rule.
- **The developer's answer:** "Fix now in 7e".
- **The fix:** `53268c0`. The pattern allows white space around the colon (now lines 117-118), a new test holds that, and the rule fails when the number of names and the number of file names differ.
- **How it was tried:** the real rule ran again on a small project folder, with the Qwen entries written in other ways and a planted file that names "Qwen3" (`round-2/probe-list.txt`). The same lists were given to the app's own parser (`round-2/probe-app-reads.txt`).

| How the Qwen entries are written | Round 1 | Round 2 | The app reads |
|---|---|---|---|
| A space before the colon, in both keys | **Not caught** | Caught | The same five models |
| A space before the colon, only in `name` | Not tried | Caught | The same |
| A line break, a Windows line break, or a tab before the colon | Not tried | Caught | The same |
| No space at all, or the whole list in one line | Not tried | Caught | The same |
| One of the two keys with a letter as a unicode escape (`"n\u0061me"`) | Not tried | The rule fails, also with a harmless file: the numbers differ | The same |
| `name` in capitals | Not tried | The rule fails, for the same reason | Nothing, `"name" is missing` |
| Both keys renamed, in the Qwen entries only | Not tried | **Not caught by the rule** | Nothing, `"name" is missing`. So `ModelCatalogTest` fails (by reading) |
| Both keys with a letter as a unicode escape | Not tried | **Not caught** | The same five models |
| `name` with such an escape, and an unknown key that holds another `"name"` | Not tried | **Not caught** | The same five models |

- **What is left:** the last two rows. This is the limit that the builder named: an entry that loses both values, or loses one and gains another, keeps the numbers equal. The app still reads the entry, so no other test would notice. It takes somebody who writes a plain letter as an escape on purpose. A file name with `.litertlm` is caught even then.
- **Fix, if wanted:** none is needed. Reading the list with a JSON parser would close it.

**When it reads nothing, the rule fails loudly.** The rows about names were tried in round 1, and 7e did not change how a name is used:

| The list | Result |
|---|---|
| No `models.json` | All 7 tests fail |
| Empty file, empty list, or text that is no JSON | "the rules read ..." fails |
| Both keys renamed in every entry | "the rules read ..." fails (round 1) |
| Cut in the middle | "the rules read ..." fails now, because a name has lost its file. In round 1 it passed. A cut between two entries keeps the numbers equal, and then `ModelCatalogTest` fails (by reading) |
| A name that starts with a digit or a space | Every file is reported, also a harmless one. Loud, but the message does not say why |
| A short name, such as "Phi 4" | The word "graphics" is reported too. Loud |
| A name of one letter, "Q 3" | Works for the probe. Such a name would report every file with that letter |

**What a planted file can still do, with the list of today.** The same in both rounds (`round-2/probe-a-compared.txt`):

| Caught | Not caught |
|---|---|
| The full name, lower case, a name inside another word (`isQwenModel`) | A name split in two strings, a wildcard (`Q*3`), a letter written as a unicode escape |
| The file name, with and without its ending, and any `.litertlm` | The file name without its first word (`0.6B_dynamic_wi4b32_afp32`), "0.6B" alone, `litertlm` without its dot |
| `strings.xml`, also of another language | Another resource file (`plurals.xml`), the manifest, another file in `assets` |
| A Java file, `src/debug` | The maker, the owner of the repository, a SHA-256 |
| | SmolLM2, because it left the list |

The right column takes intent, or names no model. The resource files and assets were not read before this part either. A search of the project, without its tests and docs, found the names of the new models only in `models.json`.

### 2. Kept: the mark takes the memory question away on phones with less memory than was measured

- **Where:** `minDeviceMemoryInGb: 4` of the three new entries in `models.json`, with `PhoneMemory.kt:14`, which rounds up to a whole GB.
- **What happens:** the emulator of the measurement had 4,159,471,616 bytes. A phone with one byte more than 3 GB (3,221,225,473 bytes) also reads as 4 GB. It gets the mark on Qwen2.5 1.5B and no question (`probe-data.txt`, E).
- **Why it matters a little:** in the builder's measurement the app used up to 2,324,859 kB on the emulator with 4 GB (Qwen3 1.7B) and up to 2,104,460 kB with Qwen2.5 1.5B. A real phone also has the maker's own apps in memory. If Android ends the app, the user has loaded 1.60 GB for nothing. The plan names this risk.
- **Why it is only a note:** no data is at risk, and the download still needs a tap and Wi-Fi. The rounding is older than this part. New is that a model with a mark sits at this limit.
- **The developer's answer:** "Keep 4 GB". The list stays as it is. It can be tried when a real phone with 4 GB is at hand.

### 3. Note: a checksum does not say that a model file is safe

**What the pinning proves.** The file on the phone is, byte for byte, the file that was looked at on 25 December 2026.

- If Hugging Face, the account or the network later sends other bytes, the file is deleted and never gets its final name (by reading, the worker did not change). The check refused a file with one changed byte in 1,000 (`probe-data.txt`, H).
- The SHA-256 of the list is the same in the builder's check of the files on the computer and in the answer of Hugging Face, for all three (`checksums.txt`). For Qwen2.5 1.5B it was also read from the real download on the emulator.

**What it does not prove.**

- **Not who made the file, or that it is harmless.** The size and the checksum come from the same place as the file. Nobody signed it. The account `litert-community` offers the files. The original models come from another maker than Gemma. This test did not look at how they were turned into this format.
- **Not that the engine is safe.** A file that was already hostile on that day would be accepted, and native code would read it with the rights of the app. Nothing suggests that one is.
- **Not a file that somebody copies onto the phone.** The right size is enough there (decision 6). The probe confirmed it. It needs `adb` or the app itself.

**What is new.** By the log, these files hold no `SP_Tokenizer` section, and the Gemma file did not give that message (`tokenizer-sections.txt`). So another part of the native code seems to read their word list. It worked in every saved run, but the runs with Gemma say nothing about that code.

**Why it is only a note:** the source is the same account as before, over HTTPS. A bad model text can't do more than before: the reply goes through the same parser, and part 7 did not change it.

**Fix, if wanted:** none inside the app now. Updating LiteRT-LM brings fixes of its native code. A new checksum should only go into the list together with a look at what changed.

### Looked risky, but isn't

- **A hostile entry in the list.** `ModelInfo` refuses folders, `..`, a wrong repository, a wrong revision and a wrong checksum. It accepts four odd things: `?`, `#`, `%2e%2e%2f` or a line break in a file name, a size without an upper limit, a memory of 4,294,967,300 GB (read as 4), and two entries with the same name. None can be used: the list is inside the signed APK, no server or user can change it, and `ModelCatalogTest` compares every value and refuses doubles. If a list ever comes from a server, these four must be closed first.
- **`evil.com/x` as a repository** is accepted, but it only becomes a folder of `https://huggingface.co/`.
- **The mark hiding a warning.** For every memory from 1 to 16 GB, the marked model never needs the question, and every model that is too large still asks. From 4 to 7 GB, Gemma 4 E2B lost the mark and still asks.
- **The mark and a full phone.** The mark does not look at free space. The tap does, as before: with 1 GB free, Qwen2.5 1.5B is refused with 1,097,922,856 bytes missing.
- **Delete with similar names.** Deleting one of the five models left all files and caches of the other four, 12 of 15 files each time.

## What was checked and is fine

### 1. The download addresses

| Model | Request | Answer |
|---|---|---|
| Qwen2.5 1.5B | `https://huggingface.co/`, pinned revision | 302 to `https://us.aws.cdn.hf.co`, size, checksum and revision as in the list |
| Qwen3 1.7B | The same | The same |
| Qwen3 0.6B | The same | The same |

- The host is the one that was seen for the Gemma files. The app's own code built the five request lines, and they were read (`probe-data.txt`, F).
- The builder's `download/hosts.txt` is empty. So the hosts of the real download were not seen, as the plan says.

### 2. The logs

- **The app's own lines** are still "Model loaded" and "Model closed" with the name of the list (by reading). Only the names are new. The saved logs of this part hold only "Model loaded", because each run ended before the model was closed.
- **Emulator, whole log:** 9 runs, 3,255 lines of the app, 161 different ones with the numbers replaced. Each was read. The 10 themes, sentences of the prompt, and every text of 7 letters or more in the saved replies were searched. The only hit was the word "surface", a key of the reply that Android also uses.
- **vivo, GPU:** 365 saved lines of 3 runs, no hit. **But the log was filtered before it was saved** (`scripts/vrun.py`): only the lines of the tag "Motif" and the lines with "litert" or "Fatal". A line that holds only a request or a reply would be missing. So this does not close the point of part 5.

### 3. Result files, notification, tracked files

- The 12 saved result files have the keys of part 5 and nothing new. Under "device" are only the phone's model, the Android version and the SDK.
- The notification code did not change. It shows the name of the list.
- The added lines of the tracked files hold no key, no token, no mail address and no home folder, and nothing that looks like a serial number.
- The evidence: nothing that looks like a serial number in `vivo/` and `scripts/`. The builder's script replaces it before it saves. Three files hold the path of a home folder. They are not in the repository.

### 4. Nothing that widens the app

- The merged release manifest is the same as the one saved in part 5, line for line: the same eight permissions and the same four exported parts. It has no `debuggable`, no `usesCleartextTraffic`, and backup is off.
- Of all manifests, Gradle files, versions, R8 rules, keys, nav keys, ABI dumps and `strings.xml` files, only `architecture-tests/build.gradle.kts` changed. It got `models.json` as an input of its tests.
- The `models.json` in the release APK is the file of the project.

### 5. The skill's list

| Check | Result | How it was checked |
|---|---|---|
| Secrets | PASS | All added lines searched |
| Logs, crash reports, analytics | PASS on the CPU, INCONCLUSIVE on the GPU | Point 2 |
| Stored data | PASS | Point 3 |
| Network | PASS | Point 1. No network code in the diff |
| Open doors | PASS | Merged release manifest |
| Input from outside | PASS | Probes C, F and H. The engine itself is note 3 |
| Permissions | PASS | The same eight |
| Libraries | PASS | None added or updated, so osv.dev was not asked again |
| Release build | PASS | The builder's `assembleRelease` ended with `BUILD SUCCESSFUL`. APK: 68,661,530 bytes, SHA-256 starts with `dd69fb12b22f25e1` |
| Release lint | PASS | `:app`, `:data:generation` and `:feature:settings:impl`: 0 findings in the `Security` category |
| The project's tests | NOT RUN | The builder's saved run on `a489148`: `BUILD SUCCESSFUL in 57s`, 868 tests, 0 failed. For 7e, on `4ae3b16`: `BUILD SUCCESSFUL in 55s`, 869 tests, 0 failed |
| WebView, login, biometrics, own encryption, sensitive screens, ads | Doesn't apply | Part 7 has none of them |

## The points of the earlier reports

| Point | From | Result |
|---|---|---|
| Check the repository and the revision of an entry | Part 1 | Closed. It holds for the new entries (probe C) |
| A hostile file in the real engine | Part 3 | **Open.** Note 3 |
| The hosts of a download | Parts 3 and 4 | Closed for the redirect. The hosts of a running download: **part 6** |
| A file with the right size is ready without a check | Part 4 | Open on purpose (decision 6). The pushed files were checked on the computer first |
| Load only through `pickedFile()`, delete only through `DeleteModel` | Parts 3 and 4 | Closed. Part 7 changes neither, and the rules still hold |
| Short names of the screens in the release build (note 3) | Part 4 | **Part 6.** No screen was added |
| Read the whole log on the vivo's GPU | Part 5 | **Part 6.** The log of this part was filtered |
| Delete a loaded model, and leave the app during a load | Part 5 | **Part 6.** Not touched |
| Notes 2 to 4: an exception while closing, no time limit for a reply, a Delete that is lost | Part 5 | Open. Not touched |
| Read the log again with typed text | Part 5 | Milestone 6. It now needs one run for each kind of model |

## For part 6

1. **Save the whole log of the app on the vivo, without a filter,** during a run on the GPU. Do it once with a Gemma model and once with a Qwen model, because their files are read differently. Then search it for the 10 requests and for parts of the replies.
2. **Delete a loaded Qwen model on the vivo,** and look into the cache folder before and after. The app deletes cache files whose name starts with the file name of the model. The names that the engine uses on the GPU were not seen.
3. **Put the three Qwen files on the phone into the plan.** They were still in `models/` at the end of the builder's run, next to E2B and E4B. The new install of AC-40 deletes them too.
4. **The mark in the release build:** the vivo should show "Recommended" on Gemma 4 E2B only.
5. **Look at the hosts of the real download** if the phone allows it.
6. **The brief:** `docs/motif.md` should name the source of the new models and their license, and say that no phone with 4 GB was tried.

## Not checked

- **The real engine** with a broken or hostile file, and its code for the new files.
- **A real phone with 4 or 6 GB.** Only the emulator was measured.
- **The unfiltered log on the GPU,** the log of the release build, and of a failed or cancelled reply.
- **The model files themselves.** They were not opened, and nobody compared them with the files of the original maker.
- **The serial number by its value.** It is not known to this test, so only its form was searched for. The pictures of the evidence were not all looked at: two were.
- **The logs of the flows** (`7b`, `7c`, `7d-flows`, `download/maestro-*`) were not read. No model ran in them.
- **That Gradle runs the rule again after a change of `models.json`.** By reading only.
- This looks for common mistakes. It is not a penetration test.

Evidence is in `evidence/part-7/security/` (git-ignored): the outputs `probe-rule.txt` and `probe-data.txt` with the code of both probes, `head-requests.txt`, `log-search.txt`, `app-log-each-line-once.txt`, `tokenizer-sections.txt`, `checksums.txt`, `private-data.txt`, `manifest-and-apk.txt`, `diff-surface.txt` and `lint-release.txt`. The probes were removed from the project. Round 2 is in `round-2/` of the same folder.

## Answers of the developer

All from 26 December 2026.

- **Note 1** (the rule can lose a model of the list): "Fix now in 7e". Done in `53268c0`.
- **Note 2** (4 GB for the three models without a try on a real phone with 4 GB): "Keep 4 GB".
- **The tester's question about odd words on the vivo** ("Sunrise Melod" and "Coffin Play" from Qwen3 1.7B, "DuskLarva" and "Earthful Records" from Qwen3 0.6B): "Keep both models".

## Questions for the developer

None.
