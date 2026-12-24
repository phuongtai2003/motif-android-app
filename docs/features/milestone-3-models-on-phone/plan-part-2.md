# Milestone 3, part 2: Gemma 4 E4B measured plan

Status: Approved

Approved by the developer on 24 December 2026.

Part 2 of `parts.md`, in three pull requests: 2a to 2c. It completes AC-38 and AC-39.

The builder follows `.claude/rules/preferences.md`, `conventions.md` and `clean-code.md`. `clean-code.md` is written for Kotlin files. The developer asked on 24 December 2026 that the code of this part follows it too, so the Python scripts keep to it: no comments, names that say what the code does, small functions and at most two levels of nesting.

## Approach

- The measurement is made with the test screen that exists. No Kotlin code changes for it. The debug build goes onto the vivo, both model files are pushed with `adb`, and the picker of part 1 changes the model.
- Two small Python scripts turn the saved result files into answers. `check_runs.py` says for each run whether it passes the speed gate and the text rules. `blind_comparison.py` makes one page with the recipes of two runs side by side, without the model names, and counts the developer's picks.
- The scripts use Python's standard library only and are written like `scripts/frame_times.py`: `argparse`, a `CannotRun` error and the exit codes 0, 1 and 2.
- The result changes one file of the app: `models.json`. Its test pins the new values.
- The numbers of all six measurements go into `test-report-part-2.md`, because the evidence folder is not in git.

Paths below use `S` for `scripts`, `G` for `data/generation`, and `E` for `docs/features/milestone-3-models-on-phone/evidence/part-2`, which git ignores.

## Architecture

```mermaid
flowchart TD
    phone["vivo V2352A, debug build<br/>test screen of Milestone 0, picker of part 1"]
    results[("E/*.json<br/>one result file for each run")]
    shared["S/benchmark_results.py<br/>NEW: reads a result file and the template"]
    check["S/check_runs.py<br/>NEW: speed gate and text rules"]
    blind["S/blind_comparison.py and .html<br/>NEW: the page, the key, the count"]
    template[("music_card_03.json<br/>slots and colors")]
    cases[("BenchmarkCases.kt<br/>the 10 requests")]
    page[("E/comparison.html<br/>E/comparison-key.json")]
    list[("G/src/main/assets/models.json<br/>CHANGED: the result")]
    report["test-report-part-2.md<br/>NEW: every number"]

    phone -- "adb pull" --> results
    results --> shared
    template --> shared
    shared --> check
    shared --> blind
    cases --> blind
    blind --> page
    check --> report
    page -- "the developer's 10 picks" --> report
    report --> list
```

## Main flow

```mermaid
sequenceDiagram
    actor Dev as Developer
    participant Mac as Computer
    participant Phone as vivo, test screen
    participant Check as check_runs.py
    participant Blind as blind_comparison.py

    Mac->>Phone: debug build, both model files
    Dev->>Phone: taps Install
    Mac->>Phone: Run with E2B, once
    Mac->>Phone: picks E4B
    alt E4B loads
        Mac->>Phone: Run three times, then once with multi-token prediction
        Phone-->>Mac: five result files, memory, frames, cache size
        Mac->>Check: the five files
        Check-->>Mac: PASS or FAIL for speed and for text, each run
        Mac->>Blind: page from the first E2B and the first E4B run
        Blind-->>Dev: comparison.html, 10 pairs without names
        Dev-->>Mac: one line of picks
        Mac->>Blind: count with the key
        Blind-->>Mac: picks for each model
        Mac->>Mac: models.json follows the result
    else E4B does not load, or Android kills the app
        Phone-->>Mac: the error, the exit reason
        Mac->>Mac: one round of changes, then the result stands
    end
```

## Data and API

`S/benchmark_results.py`, shared by both scripts:

```python
class CannotRun(Exception)

@dataclass
class Row:            # one request of a run
    number, millis, valid, used_retry, repairs, tokens_per_second
    recipe            # the reply as a dict, or None when it is not JSON

@dataclass
class Run:            # one result file
    file, model_file, backend, multi_token_prediction, load_millis, rows

@dataclass
class Template:       # music_card_03.json
    slots             # ["title", "subtitle"]
    colors            # {"bg": "#1B1740", ...}, the keys with a color and their defaults

def read_run(path) -> Run
def read_template() -> Template
def is_color(value) -> bool      # "#RRGGBB", upper or lower case
```

`S/check_runs.py`:

```
python3 scripts/check_runs.py <result file>...
```

For each run it prints one line with the model file, the backend, the load time, the valid recipes, the retries, the slowest and the median recipe, the tokens a second and the repairs. Then it prints every problem, the names and texts of every recipe for a person to read, and `PASS` or `FAIL` for speed and for text.

`S/blind_comparison.py`:

```
python3 scripts/blind_comparison.py page --first <result file> --second <result file> --out <folder>
python3 scripts/blind_comparison.py count --key <folder>/comparison-key.json --picks "1A 2B 3A ..."
```

`page` writes `comparison.html` and `comparison-key.json`. `count` prints how often each result file was picked, with its model file.

## Behavior

**The scripts**

- **Exit codes,** as in `frame_times.py`: 0 for a pass, 1 for a fail, 2 when the script could not run (a missing file, a file that is no result file, a wrong line of picks). `--help` explains them. `page` and `count` end with 0 or 2.
- **A reply is read** from its first `{` to its last `}`, so a reply in a code block is read too. A reply that is not JSON gives a row with no recipe. It is printed in full, and it is no crash.
- **Which keys are colors** comes from the template file `music_card_03.json` in the assets of `:data:design`: every token whose value starts with `#`. The texts are `name`, the slots of the template and `tags`. No key is written a second time in a script.
- **Speed gate of a run,** from the brief: the backend is the GPU, at least 8 of 10 recipes are valid, and every recipe took under 15,000 ms. The time of a row already holds its retry.
- **Text rules of a run:** every color of every recipe that could be read matches `#RRGGBB`, and the repairs of the run add up to 2 or less. A problem names the run, the row, the key and the value.
- **The page** shows the 10 requests in their order. Each request has its theme, style and colors as a heading, and two recipes, A and B. Which run is A changes from pair to pair by chance. The page names no model, no file and no time.
- **One recipe on the page:** its name, its texts, its tags, a swatch with the hex value for each color, and a small music card drawn in HTML and CSS with these colors: the background, a circle in the accent color, the card surface, the album art as a gradient from primary to accent, the texts in the text color and a round button in the primary color. It follows the prompt of the template. It is not the renderer of the app.
- **What the page shows is the raw reply,** not the repaired recipe. A value that is not `#RRGGBB` gets an empty swatch with the text as the model wrote it, and the card uses the default of the template for it. A row with no recipe shows "No valid recipe".
- **The requests** are read from `BenchmarkCases.kt` with one pattern. When the pattern does not find as many requests as a run has rows, the script stops with exit code 2.
- **Text from the model is escaped** before it goes into the page. Only a value that passed `is_color` goes into a style.
- **The picks:** each pair has the buttons A and B. A line under the last pair reads `1A 2B 3A ...` and a button copies it. `count` needs exactly one pick for each request.
- **The key file** holds, for each request, which result file is A and which is B, and the model file of each. The developer does not open it before the picks are in.

**The measurement.** Every run is made on the debug build, on AC power, with the default settings of the test screen (the short reply). The battery temperature is written down before each run.

| # | Measurement of the brief | How | Passes when |
|---|---|---|---|
| M1 | Speed and valid recipes | Three runs of E4B. `check_runs.py` reads them | Speed: `PASS` for all three |
| M2 | Correct text | `check_runs.py` on the same three files, and the tester reads every name and text | Text: `PASS` for all three, and no word is garbled |
| M3 | Memory | `dumpsys meminfo dev.taiphuong.motif` during request 4 of the second run and 30 seconds after its end. The process id before and after, and `dumpsys activity exit-info` | The process id is the same, no exit for low memory, and the total PSS after 30 seconds is under 400 MB |
| M4 | Loading | The load time of each run. The longest frame while the model loads, from the histogram of `dumpsys gfxinfo` after a `reset`. The size of the app's `cache` folder with `run-as ... du -sk`, after the first load of each model | No limit. The numbers go into the report |
| M5 | Multi-token prediction | One more run of E4B with the switch on | The median recipe is at least 20% faster than the mean of the three medians of M1, and the run passes speed and text |
| M6 | Better recipes | The page from the E2B run and the first E4B run. The developer picks | E4B is picked in at least 6 of 10 |

- **E2B is run once** in the same session, before E4B, so the comparison has times from the same build and the same day, and the page has its recipes.
- **One round of changes,** only if a run of M1 is too slow or runs out of memory: first the three runs again with multi-token prediction. If that is not enough, `maxNumTokens` at 2048. The app has no setting for it today, so work stops there and the step is planned. Then the result stands.
- **From the result to the list** (decision 2, AC-39):

| Result | `models.json` |
|---|---|
| E4B passes M1, M2, M3 and M6 | E4B moves to the first place and gets `recommended`. E2B loses it. The texts stay |
| Only M1 fails, by time or by a run on the CPU | E4B gets `"slow": true`. E2B stays recommended |
| M2 fails, a run has fewer than 8 valid recipes, or Android kills the app | The entry of E4B is removed |
| Only M6 fails | No mark and no note. E2B stays recommended |

- **The line about E4B** stays "Better designs, slower" when M6 passes. When M6 fails and E4B stays in the list, it becomes "Larger model, slower", because the app must not promise what the comparison did not show.
- **A result that the table does not cover** stops the work, and the developer decides. One known case: the app is not killed, but its memory is not back under 400 MB.
- **M5 passes:** multi-token prediction would become the default for E4B. The list has no key for that and the engine no rule. Work stops, and the step is planned as one more pull request.
- **The cache size** changes no code here. The free-space rule is built in part 3. If the cache of E4B is larger than 400 MB, the report says so, and the plan of part 3 takes a larger margin than 500 MB.

## Steps

### Pull request 2a: `milestone-3/2a-run-check`

- [x] 1. Read a result file and the template
      Files: `S/benchmark_results.py` (new), `S/test_benchmark_results.py` (new)
      Check: `python3 -m unittest discover -s scripts -p "test_*.py"`
- [x] 2. The check of the runs (AC-38)
      Files: `S/check_runs.py` (new), `S/test_check_runs.py` (new)
      Check: the same command, then once on a real file of Milestone 0: `python3 scripts/check_runs.py docs/features/milestone-0-gemma-test/evidence/short-test-round2/short-test-1-short-benchmark-20261222-232750.json`
- [x] 3. The commands in the docs
      Files: `.claude/rules/conventions.md` (change: rows for `check_runs.py` and for the tests of the scripts), `docs/project-overview.md` (change: the `chmod 2775` line after `mkdir`, with one sentence that says why)
      Check: `./gradlew check`

### Pull request 2b: `milestone-3/2b-blind-comparison`

- [x] 4. The page and its key, without the card: the texts, the tags, the swatches and the picks (AC-38)
      Files: `S/blind_comparison.py` (new: `page`), `S/blind_comparison.html` (new: the page with its CSS and its script, and a place for the pairs), `S/test_blind_comparison.py` (new)
      Check: the unittest command. Then make the page once from two result files of Milestone 0 and look at it once in a browser, in a narrow and in a wide window

### Pull request 2b2: `milestone-3/2b2-card-and-count`

- [x] 4b. The card preview on the page (AC-38)
      Files: `S/blind_comparison.py` (change: the card of a recipe), `S/blind_comparison.html` (change: the CSS of the card), `S/benchmark_results.py` (change: the numbers of the template), `S/test_blind_comparison.py` (change)
      Check: the unittest command. Then make the page once from two result files of Milestone 0 and look at it once in a browser, in a narrow and in a wide window
- [x] 5. The count of the picks (AC-38)
      Files: `S/blind_comparison.py` (change: `count`), `S/test_blind_comparison.py` (change), `.claude/rules/conventions.md` (change: one row)
      Check: the unittest command, then `./gradlew check`

### On the phone

No pull request. Every file goes into `E`. The commands that were typed are saved there too.

- [x] 6. The files
      The E4B file is downloaded into `models/` and its size and SHA-256 are compared with the list. The release build is removed from the vivo, `./gradlew assembleDebug`, install (the developer taps), the app is opened once, `models/` is made and both files are pushed.
      Check: the test screen shows "Model: Gemma 4 E2B (2.48 GB)" and a picker with both names
- [x] 7. E2B, one run (AC-38)
      Check: `E/e2b-run-1.json` exists, with the cache size after the load
- [x] 8. E4B, three runs: M1, M3 and M4 (AC-38)
      Check: `E/e4b-run-1.json` to `e4b-run-3.json`, the two `meminfo` files, the `gfxinfo` file, the exit info and the cache size
- [x] 9. E4B with multi-token prediction: M5 (AC-38)
      Check: `E/e4b-mtp.json`
- [x] 10. The text of the runs: M2 (AC-38)
      Check: `python3 scripts/check_runs.py E/*.json`, its output saved, and every name and text read once
- [x] 11. The comparison: M6 (AC-38)
      Check: the page is shown to the developer, the line of picks is saved, and `count` prints the picks for each model

### Pull request 2c: `milestone-3/2c-e4b-result`

- [x] 12. The list follows the result (AC-39)
      Files: `G/src/main/assets/models.json` (change), `G/src/test/kotlin/dev/taiphuong/motif/data/generation/ModelCatalogTest.kt` (change)
      Check: `./gradlew :data:generation:testDebugUnitTest`
- [x] 13. The docs say what was measured
      Files: `docs/motif.md` (change: the row "Speed on the vivo V2352A" of the table in section 11), `parts.md` (change: the status of part 2, and a note for part 3 if the cache is large)
      Check: `./gradlew spotlessApply`, then `./gradlew check`
- [x] 14. The test report
      Files: `test-report-part-2.md` (new, written by the tester)
      Check: every number of M1 to M6 is in it, and each one can be found again in a file of `E`

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-38 | unit | Given a result file, then `read_run` gives its model file, backend, load time and 10 rows. Given a reply in a code block, then its recipe is read. Given a reply that is not JSON, then the row has no recipe | `test_benchmark_results.py` |
| T-2 | AC-38 | unit | Given the real template file, then the slots are `title` and `subtitle` and the colors are `bg`, `surface`, `primary`, `accent` and `text` | `test_benchmark_results.py` |
| T-3 | AC-38 | unit | Given `#0A192F` and `#0a192f`, then `is_color` says yes. Given `#0A192`, `#0A192FF`, `0A192F` and `#0A19ZF`, then it says no | `test_benchmark_results.py` |
| T-4 | AC-38 | unit | Given a run on the GPU with 8 valid recipes, each under 15,000 ms, then speed passes. Given a run on the CPU, 7 valid recipes, or one recipe of 15,000 ms, then speed fails and the problem names the reason | `test_check_runs.py` |
| T-5 | AC-38 | unit | Given a run with a color of five digits, then text fails and the problem names the run, the row, the key and the value. Given 2 repairs, then text passes. Given 3, then it fails | `test_check_runs.py` |
| T-6 | AC-38 | unit | Given one run that passes and one that fails, then the exit code is 1. Given all pass, then 0. Given a missing file or a file that is no result file, then 2 | `test_check_runs.py` |
| T-7 | AC-38 | unit | Given two result files, then the page holds 10 pairs, each with the theme of its request, the names and texts of both recipes and a swatch for each color, and it holds no model file name and no result file name | `test_blind_comparison.py` |
| T-8 | AC-38 | unit | Given a fixed seed, then the first file is A in some pairs and B in others, and the key says the same as the page | `test_blind_comparison.py` |
| T-9 | AC-38 | unit | Given a text `<script>` in a reply, then the page holds it escaped. Given a color that is not `#RRGGBB`, then no style of the page holds it. Given a row with no recipe, then its side reads "No valid recipe" | `test_blind_comparison.py` |
| T-10 | AC-38 | unit | Given a key and a line of 10 picks, then `count` gives the picks for each result file with its model file. Given 9 picks, a request twice, or a letter other than A and B, then the exit code is 2 | `test_blind_comparison.py` |
| T-11 | AC-38 | manual | Given the page of step 4 in a browser at a narrow and a wide width, then no text is cut, both cards of a pair can be seen together at the wide width, a click marks the pick, and the line of picks follows | Looked at once |
| T-12 | AC-38, M1 | manual, phone | Given the vivo with E4B picked, when the benchmark runs three times, then `check_runs.py` gives `PASS` or `FAIL` for the speed of each run | `E/e4b-run-*.json` |
| T-13 | AC-38, M2 | manual | Given the three result files, then `check_runs.py` gives `PASS` or `FAIL` for their text, and the tester has read every name and text | The saved output |
| T-14 | AC-38, M3 | manual, phone | Given the second run, then the memory during request 4 and 30 seconds after the end is written down, with the process id before and after and the exit info | The `meminfo` files |
| T-15 | AC-38, M4 | manual, phone | Given the first load of each model, then the load time, the longest frame and the size of the cache are written down | The `gfxinfo` file, the cache sizes |
| T-16 | AC-38, M5 | manual, phone | Given one run with multi-token prediction, then its median is compared with the mean of the three medians of M1 | `E/e4b-mtp.json` |
| T-17 | AC-38, M6 | manual | Given the page from the E2B run and the first E4B run, when the developer has picked 10 times, then `count` gives the picks for each model | `E/comparison.html`, the key, the line of picks |
| T-18 | AC-39 | unit | Given the real `models.json` after the result, then its models, their order, their marks and their texts are those of the row of the table "From the result to the list" that fits the result, and exactly one model is recommended | `ModelCatalogTest` |
| T-19 | AC-46 | project | Given the end of each pull request, then `./gradlew check` passes and no module was added | |

Part 1 left three things not verified that this part sees on the way: the picker with two real models on a device, E4B on a device, and the engine that loads another model after a new pick. The test report says what was seen.

## Decisions to check

1. **Three pull requests in place of one.** `parts.md` had one pull request of 220 lines. With the card preview, the picks in the page and tests for the scripts, the two scripts come to about 550 lines. 2a holds the check of the runs, 2b the comparison page, 2c the result.
2. **The scripts have tests,** in Python's own `unittest`, run with one command. `./gradlew check` does not run them. `frame_times.py` has none, because it only drives a device.
3. **One script checks speed and text.** `parts.md` names only the text rules for it. The speed gate is three lines more, and the report then takes every verdict from one output.
4. **Nothing is written twice.** The color keys and the slots come from the template file. The requests come from `BenchmarkCases.kt`, read with one pattern, because the result file does not hold its requests. The other way is to save the request in each row of the result file, which changes Kotlin code and the format of the file.
5. **The page shows the raw reply,** not the recipe after the repairs of the app. A repair would hide a mistake of the model.
6. **The card on the page is drawn in HTML,** after the prompt of the template. It is close to the app's card, but it is not the app's renderer.
7. **E2B runs once more on the vivo,** in the same session. The other way is to take its recipes from the files of Milestone 0, which were made with the same prompt.
8. **"At least 20% faster"** compares the median recipe of the run with multi-token prediction with the mean of the three medians without it.
9. **A run on the CPU counts as too slow,** and a run with fewer than 8 valid recipes counts as wrong text.
10. **The texts and the order of the list** after each result, as in the table "From the result to the list": E4B first when it is recommended, and "Larger model, slower" when the comparison is lost.
11. **Three runs with fixed seeds** very likely give the same replies three times, as in Milestone 0. They then measure the time three times and the text once. The report says so.
12. **No committed script drives the phone.** The taps are sent with `adb` by hand, as the tester of Milestone 0 did. The commands are saved in `E`.
13. **Who does what:** the main session installs the app, because the developer has to tap on the phone at that moment. The builder runs the measurement. A new tester checks every number against the files and writes the report.
14. **No security report for this part.** The app changes by values in `models.json` only. The scripts read local files and write a local page. The escaping of the page is test case T-9.
15. **The vivo keeps the debug build and both model files** after this part. The release build that is on it today is removed, and with it the picks of Appearance.

## Needs approval

- **The download and the phone:** approved by the developer on 24 December 2026. `gemma-4-E4B-it.litertlm`, 3,486,040,064 bytes, from `huggingface.co/litert-community/gemma-4-E4B-it-litert-lm` at the revision of the list, into `models/` on the computer.
- **Device time of about 20 minutes,** above the 15 minutes of the testing budget: about 5 minutes to push 6 GB, and about 12 minutes for five runs of E4B and E2B with the memory and frame readings. The one round of changes would add three runs.
- **Git:** as in part 1, one branch and one pull request for each of 2a to 2c against `main`, each branch on top of the one before, made after the checks of the pull request pass, with no attribution line. The plan and the changed `parts.md` are the first commit of 2a. Say so if you want to do git yourself.
- **No new library.** The scripts use the standard library of Python 3.9.

## Risks

- **The vivo refuses the install or the taps from `adb`.** Then the developer taps: Install once, and Run for each of the five runs.
- **`models/` on the vivo can't be read by the app,** as on the emulator in part 1. Then `chmod 2775`, which step 3 adds to the docs.
- **E4B does not start on the GPU** and falls back to the CPU. That is a result: too slow, after the one round of changes.
- **The phone gets warm.** In Milestone 0 the speed fell by about 15% after three runs. The temperature is in the report beside each run. The runs are not made again when it is cool, because the brief allows one round of changes only.
- **The download from Hugging Face is slow or stops.** `curl` goes on from the saved bytes. The scripts and the plan do not wait for it.
- **Python on this computer is 3.9.** The scripts use no newer syntax.
- **`BenchmarkCases.kt` gets another shape later.** Then `page` stops with exit code 2 and says how many requests it found.
- **The developer's picks are one person's taste.** The brief asks for exactly that.

## Changes to the plan

Pull request 2a:

- **`Row` also holds `reply`,** the raw text. `check_runs.py` needs it to print a reply that is not JSON in full.
- **The line of a run also says whether multi-token prediction was on,** so the run of M5 can be told apart from the three runs of M1. Its tokens a second are the median of the rows.
- **A color key that is missing in a recipe is a problem of the text,** like a color with a wrong value. A recipe without its colors would pass otherwise.
- **A result file with no rows** ends with exit code 2.
- **`.gitignore`** (change, not in the plan): `__pycache__/`, which Python makes when the tests run.
- **`./gradlew check` ran on a clean copy of the commit,** as in part 1: in the developer's checkout it fails on a file that git ignores, `docs/features/milestone-2-app-look/evidence/security/part-6-retry-probe-test.kt`. It passed there: 626 tasks, 295 run and 331 from the cache. No Kotlin file changed, so the Kotlin tests came from the cache. The 18 tests of the scripts ran again in the main session.
- **Review by the main session,** three changes: `check` works out the verdict of a run and `print_verdict` prints it, where one function did both. A missing color key got its test. The tests name a made-up model file, `small.model`.
- **The size:** 416 lines of code and tests, more than the 260 that were expected. Nothing was added to the scope.

Pull request 2b:

- **2b was cut in two,** because step 4 alone had 447 lines. 2b holds the page without the card, with 378 lines of code and tests. 2b2 holds the card preview and `count`. Part 2 now has four pull requests, where the head of this file and decision 1 name three.
- **`write_result_file` of the tests takes a model file name,** so a test can compare two different runs.
- **The rows of a run must be numbered 1 to the number of requests,** not only be as many. The recipe of a row would stand under a wrong request otherwise.
- **A key that is missing in a recipe** is shown as `null`, as `check_runs.py` prints it.
- **The button that copies the picks** works only when every request has a pick, because `count` will need all of them. Below the line the page says how many are picked.
- **The commands table gets a row for `page` here.** The row for `count` comes with 2b2.

Pull request 2b2:

- **`Template` also holds `numbers`,** the tokens with a whole number as value (`surfaceAlpha`, `radius`, `blur`, `space` and `pressDuration`). The card on the page uses the first four, so no number of the template is written a second time.
- **The accent circle is drawn at full strength,** as the prompt of the template says. The app draws it at 55%.
- **The play symbol has the `bg` color.** The prompt names no color for it.
- **The commands table gets a second row,** for `count`. The plan had one row for both commands.
- **The size:** 136 changed lines of code and tests.
- **`./gradlew check` ran on clean copies** of the commits of 2b and of 2b2 and passed both times. No Kotlin file changed, so the Kotlin tests came from the cache. The main session looked at the page of each of the two once, at 1100 px and at 375 px.

On the phone:

- **The test screen was stale at the start.** It was open from before the push and showed "Model file not found". Leaving the screen and opening it again showed both models.
- **`dumpsys gfxinfo` ran every second,** not once: during the whole E2B run and for the first 26 seconds of the first E4B run. It can have slowed those requests a little.
- **The cache was read after the run,** not right after the load. The times of its files are from the load.
- **No round of changes was made.** Every recipe took under 15,000 ms on the GPU, and nothing ran out of memory.
- **The main session made the comparison page and counted the picks,** not the tester.

Pull request 2c:

- **E4B stays in the list, although M2 failed.** The table "From the result to the list" removes the entry of E4B when M2 fails. The developer decided on 25 December 2026: "Keep E4B, no mark". A color in another notation, which the app replaces with the default color of the template, is not "wrong text", and parts 4 and 6 keep two real models for their checks on the phone. This is decision 14 of `requirements.md`.
- **The list follows the row "Only M6 fails":** no mark and no note, E2B stays first and recommended, and the line about E4B is "Larger model, slower". T-18 is checked against this row.
- **`requirements.md` and `design.md` changed too** (not in step 13): decision 14, a clause in AC-39, and the new line about E4B.
- **No note for part 3.** The cache of E4B is about 17 MB, far below 400 MB, so the margin of 500 MB stays.
- **The tester ran more than step 14 names,** because 2c is the last pull request of the part: every test of the project from scratch on a clean copy of the commit, and all six flows once on the emulator. The numbers are in `test-report-part-2.md`.
