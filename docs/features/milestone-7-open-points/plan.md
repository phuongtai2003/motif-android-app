# Open points before Milestone 7, plan

Status: Approved by the developer on 29 December 2026

Issue 325. A reply gets a time limit, a full storage no longer ends the app, and typed text stays out of the log. One pull request.

## What was found

29 December 2026, engine 0.21.0 on Linux with the files of `models.json`, Paging 3.5.3.

- **Limit:** a cancel ends a working reply. An engine that ignores the cancel keeps the lock of `ModelSession`, and with it every request, pick and delete.
- **Storage:** with 100 MB free, Qwen3 0.6B ends the process, and again at the next start with the unfinished cache file. The brief is wrong about the size of the cache: as large as the model for Qwen, but only 0.79 of 2.48 GB for Gemma 4 E2B. Android's CPU start uses the same cache, but was not tried.
- **Engine log:** a marker word in the prompt was in no line, at any log level, for a whole, a too long and a cancelled reply. The GPU was not tried.
- **Paging log:** iOS never logs. Android does after `adb shell setprop log.tag.Paging DEBUG`, also in a release build: first and last row of a page, with all texts and `userPrompt`.
- **Several templates:** 27 requests with the three templates of the app in one prompt. The goal named one of them, equally often at each place in the list. With one template in the prompt, all four models gave 9 of 9 valid recipes at the first try.

  | Model | Valid, first try | Valid after the retry | Valid, with the right template |
  |---|---|---|---|
  | Gemma 4 E2B | 27 | 27 | 27 |
  | Qwen2.5 1.5B | 23 | 27 | 26 |
  | Qwen3 1.7B | 23 | 23 | 20 |
  | Qwen3 0.6B | 12 | 20 | 14, and 14 copied the example |

## Criteria

- **AC-1** A reply that takes 60 seconds fails with `TIMED_OUT`, and the next request gets its reply.
- **AC-2** When the engine doesn't stop within 10 seconds after a limit or a cancel, the caller is free again. Later requests fail at once with `ENGINE_HUNG`, a pick and a delete work. When the reply ends after all, the engine closes, and the next request loads it.
- **AC-3** Without room for the engine's cache, a load on the CPU fails with `NO_SPACE` and names the missing megabytes. A cache that is already there needs no more room, and an unfinished one only the rest. A start on the GPU is not checked.
- **AC-4** In a release build, Paging writes nothing to the log, whatever `log.tag.Paging` says.
- **AC-5** The brief lists none of the four points as open and holds the decisions.

## Approach

`ModelSession` owns the limit, because it is the only caller of the engine and runs on both platforms with virtual time in tests. It runs `engine.reply` in its own scope, so that it can leave a reply behind. A limit inside each `LiteRtModelEngine` lost: two copies, no test without a model, and the lock would still wait for the hung call.

The space check is one common class that throws inside the start of the engine. Both engines already turn such an error into `EngineLoadResult.Failed`.

## Signatures

```kotlin
enum class FailureReason { MODEL_MISSING, OUT_OF_MEMORY, NO_SPACE, TIMED_OUT, ENGINE_HUNG, INVALID_OUTPUT, UNKNOWN }

class ModelSession {
    private var hungReply: Job? = null
    private suspend fun replyInTime(request: suspend () -> EngineReply): EngineReply
}

data class ModelInfo(/* as today */ val cacheBytes: Long = sizeBytes)

internal class EngineSpace(private val files: ModelFiles, private val freeBytes: () -> Long) {
    fun requireRoomForCache(info: ModelInfo)
}
internal class NoRoomForCache(missingBytes: Long) : IllegalStateException

internal class ModelFiles { fun cpuCacheBytes(info: ModelInfo): Long }
```

## Behavior

- The limit covers `engine.reply` only, not the load. `GenerateRecipe` doesn't retry after it.
- `replyInTime`: `scope.async`, `withTimeoutOrNull(60.seconds)`, and in `finally`, under `NonCancellable`, a cancel and `withTimeoutOrNull(10.seconds) { join() }`. If that join fails, the job becomes `hungReply`, and a launched coroutine joins it and then calls `close()`.
- Until `hungReply` has ended, `loadPickedModel` fails with `ENGINE_HUNG` before it reads anything, and `closeLoadedEngine` returns without a call of the engine. Its lock is held, so a call would wait.
- `models.json` gets `cacheSizeInBytes` for each model, in its order: 788412736, 2210334416, 1553141640, 973562840, 339215320. `ModelCatalog` requires it.
- Rest of the cache: `cacheBytes` - bytes of its `.xnnpack_cache` files. The GPU's files don't count, because the CPU can't use them. Nothing is checked when no rest is left. Else the load needs the rest + 100 MB. `toFailureReason()` turns `NoRoomForCache` into `NO_SPACE`.
- `DownloadSpace` on iOS counts `cacheBytes` in place of a second `sizeBytes`, so that both checks use one number. A download of Gemma 4 E2B then asks for 3.8 GB, not 5.5 GB.
- A pick or a delete during a reply still waits for it, now 70 seconds at most.
- iOS checks inside `resultOf` of `load`, after the old model is closed. Android checks inside `startCpu`.

## Steps

Check of each step: the tests of its module.

- [x] 1. T-1 to T-5, seen failing, with `ignoresCancel` in `FakeModelEngine`. `ModelSessionTest.kt`, `FakeModelEngine.kt`. The reply of 90 seconds in the old test becomes 50 seconds, 30 seconds after the first one
- [x] 2. The limit (AC-1, AC-2). `ModelEngine.kt`, `ModelSession.kt`
- [x] 3. T-6 to T-9, seen failing. `EngineSpaceTest.kt` (new), `ModelFilesTest.kt`, `ModelCatalogTest.kt`, `BackendFallbackTest.kt`, `LiteRtModelEngineTest.kt` in `iosTest`
- [x] 4. The space check (AC-3). `Model.kt`, `models.json`, `ModelCatalog.kt`, `engine/EngineSpace.kt` (new), `ModelFiles.kt`, `BackendFallback.kt`, both `LiteRtModelEngine`, both `GenerationDataModule`
- [x] 5. T-10, seen failing, then the rule (AC-4). `DatabaseRulesTest.kt`, `app/src/main/keepRules/rules.keep`:
  `-assumevalues class androidx.paging.PagingLogger { boolean isLoggable(int) return false; }`
- [x] 6. The decisions (AC-5). `docs/motif.md`: the first line of "Still open" goes, 7.1 gets the limit, 7.2 the log and the real cache size, 7.4 and 7.5 one template for each prompt. `docs/project-overview.md`: the known gaps about the time limit and the storage go, and "Three R8 keep rules" becomes four. `.claude/rules/ios.md`: a new version of the engine also needs new cache sizes
- [x] 7. Fix: the GPU's cache counted as the CPU's, so the check passed without room. Found by the review, with a test in `EngineSpaceTest`. `ModelFiles.kt`, `EngineSpace.kt`, `ModelFilesTest.kt`

## Test cases

| ID | Covers | Given / when / then | Test file |
|---|---|---|---|
| T-1 | AC-1 | A reply of 61 s / asked / `TIMED_OUT` after 60 s, and the next request gets a reply from the same engine | `ModelSessionTest` |
| T-2 | AC-1 | A reply of 59 s / asked / its text | `ModelSessionTest` |
| T-3 | AC-2 | An engine that ignores the cancel / asked, then asked again / `ENGINE_HUNG` after 70 s, then at once, one `reply` in all | `ModelSessionTest` |
| T-4 | AC-2 | The same engine / `close` and `withModelClosed` / both return at once, the action ran, the engine got no `close` | `ModelSessionTest` |
| T-5 | AC-2 | The same engine / the caller is cancelled, and the reply ends later / the caller is free after 10 s, then one `close`, and the next request loads and gets a reply | `ModelSessionTest` |
| T-6 | AC-3 | No cache and a part of it / exactly enough room and one byte less / passes, throws with the missing size. All of it and 0 bytes free / passes | `EngineSpaceTest` |
| T-7 | AC-3 | Cache files of two models / the bytes of one / only its own files count. `models.json` / read / the five sizes above | `ModelFilesTest`, `ModelCatalogTest` |
| T-8 | AC-3 | The CPU start throws `NoRoomForCache` / the fallback runs / `NO_SPACE` with the size in the detail | `BackendFallbackTest` |
| T-9 | AC-3 | iOS, 0 bytes free / a load / `NO_SPACE`, and the engine was not called | `LiteRtModelEngineTest` (iOS) |
| T-10 | AC-4 | `rules.keep` with and without the rule / read / only the second is found | `DatabaseRulesTest` |

By hand:

- AC-4: `assembleRelease`, then no `Presenting data (` in the dex files. Tried once for this plan: it is there today and gone with the rule.
- On the vivo, about 3 minutes: a run of the test screen, then `adb logcat -d | grep -ci "late night radio"` gives 0. This is the engine's log with the GPU.

## Decisions

- **60 seconds.** The slowest recipe on the vivo took 10.3 s, and the gate is 15 s. A slower phone gets four times that. With one retry a request can take two minutes.
- **After a hang only a restart of the app helps.** Closing the engine under a running call can crash it, and a second engine would need the memory of two models.
- **Too little room refuses the load** instead of loading without a cache. Without it, Qwen3 0.6B took 2.1 GB in place of 1.1 GB.
- **Android's CPU start gets the check too,** beyond the issue, because it shares the cache code.
- **The R8 rule in place of a `toString` without texts:** one line for everything that Paging writes. A debug build still logs when asked.
- **The cache of multi-token prediction is not checked.** It is 44 MB for Gemma 4 E2B, and only the test screen of a debug build can switch it on.
- **One template in each prompt, for every model.** Code picks it, as it picks theme, style and tone. The brief wanted up to three. Gemma could choose, but that would be a second way for two of five models. The price: among templates of one type the pick is random, until the short call of 7.7 can name one.

## Left out

- A limit for the load. It was never seen hanging, and leaving the app can pause it for minutes.
- New texts on a screen. Create shows the reasons in Milestone 7. The test screen shows the detail already.

## Risks

- The cache sizes come from Linux. The 788 MB in `ios.md` match Gemma 4 E2B, the others were not seen on iOS. A larger cache than expected has 100 MB to grow before the app ends.
- The template numbers come from one wording of the prompt, on a computer. They show which model gets confused, not how fast a phone is.
- A new version of Paging can rename `PagingLogger`, and then the rule does nothing. Search the release build for `Presenting data (` after an update.
- A load with full storage was not tried on a phone. On Android the call of the check in the CPU start was only read.

## Checks

- [x] Review: Ready after step 7, 2026-12-29, 5936936
- [x] Testing: Ready, 2026-12-29, 3b7c57b
- [x] Security testing: Ready, 2026-12-29, 73ef58f
