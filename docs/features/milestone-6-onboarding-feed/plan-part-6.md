# Milestone 6, part 6: measurements and the final test

Status: Tested on the vivo on 30 December 2026. AC-36 to AC-38 pass

Issue #324.

## Results on the vivo

Both builds in turns, thermal status 0, six cold starts in each block:

| Block | Median of `TotalTime` |
|---|---|
| Before | 301.5 ms |
| After | 322 ms |
| Before | 328 ms |
| After | 303 ms |

- **AC-37:** all 12 starts together have a median of 316.5 ms before and 303 ms after. Single starts took 266 to 394 ms, so there is no clear difference.
- **AC-36:** all 100 designs, 1,296 frames, 100% within 32 ms, 90th percentile 14 ms. Saved pictures of the cells are not needed.

## How to measure again

About 10 minutes. The phone may ask to allow each install. "Before" is `e6b45cd`, the last commit before the milestone.

**Measure the old build first:** it can't open the database of the new one. So both builds get an app id of their own. They sit beside the real Motif and never touch its designs and models. Don't install or uninstall `dev.taiphuong.motif` itself.

1. Build both copies, from the main checkout. `after` is the last commit of the milestone:

```bash
git worktree add --detach ../motif-before e6b45cd
git worktree add --detach ../motif-after main
for build in before after; do
  cp local.properties ../motif-$build/
  (cd ../motif-$build &&
    perl -pi -e 's/applicationId = "dev.taiphuong.motif"/applicationId = "dev.taiphuong.motif.measure"/' app/build.gradle.kts &&
    ./gradlew :app:assembleRelease)
done
```

2. Let the phone rest, on power and not warm. `export ANDROID_SERIAL=<serial of the vivo>`. Then in the order before, after, before, after:
   - **Before:** from the second time on, `adb uninstall dev.taiphuong.motif.measure` first. Then `adb install --no-incremental ../motif-before/app/build/outputs/apk/release/app-release.apk`. Open the copy, "Not now", wait for Feed.
   - **After:** `adb install --no-incremental -r ../motif-after/app/build/outputs/apk/release/app-release.apk`, over the old copy. Open it, "Skip", wait for Feed.
   - Then seven starts. The first one doesn't count:

```bash
adb shell cmd package compile -m speed-profile -f dev.taiphuong.motif.measure
for start in 0 1 2 3 4 5 6; do
  adb shell am force-stop dev.taiphuong.motif.measure; sleep 3
  adb shell am start -W -n dev.taiphuong.motif.measure/dev.taiphuong.motif.MainActivity | grep TotalTime; sleep 4
done
```

3. **AC-37:** compare the four medians.
4. **AC-36,** in the new copy: Settings > Tastes > Styles with only Glassmorphism and Futuristic, "Fill Feed again", then "Quick mix" up to 100 designs, and back to the top. In `../motif-after`:

```bash
app=dev.taiphuong.motif.measure
adb shell dumpsys gfxinfo $app reset > /dev/null
for swipe in $(seq 40); do adb shell input swipe 600 2000 600 800 400; done
adb shell dumpsys gfxinfo $app | python3 -c "import sys; sys.path.insert(0, 'scripts'); from frame_times import frame_times; print(frame_times(sys.stdin.read()))"
```

   It prints the frames, the percent within 32 ms and the 90th percentile. The footer has to show at the end, otherwise swipe more. It passes from 90% on. With less, after one retry, saved pictures of the cells are built. `frame_times.py feed` stays near the top of Feed, so it doesn't answer this.
5. `adb uninstall dev.taiphuong.motif.measure`, and `git worktree remove --force` for both worktrees.

## Decisions

1. **Robolectric 4.19-beta-1 in place of 4.18.1,** for tests only. 4.18.1 drops a frame of SDK 37 that comes less than 2 ms after the one before, so on a fast computer pictures stay empty. Tests on SDK 36 would avoid it too, but change every Android picture. Go to 4.19 when it is out.
2. **Two app ids for the measurement,** so the designs and models on the vivo stay untouched and the order can be repeated.

## Checks

- [x] Testing: AC-36 to AC-38 pass (2026-12-30, `25ad85e`, the vivo with the same app code). Saved designs survive the update on the iOS simulator (2026-12-30, `d6b7e421`)
