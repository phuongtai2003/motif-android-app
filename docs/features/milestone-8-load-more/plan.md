# Milestone 8: Load more and nightly designs, overall plan

Status: Done. Open: a night on the vivo (AC-19) and on a real iPhone (AC-21)

A tap on "Load more" makes 20 designs with the model, one after the other. While the phone charges at night, up to 20 more are made, and the next day starts with them. This plan holds what all parts share. The parts are in `parts.md`, and each one gets its own plan with steps and test cases just before it is built.

## Criteria

F2 of the brief, cut into points that can be tested.

Load more:

- **AC-1** With a model on the phone, the end of Feed offers "Load more" beside "Quick mix". A tap makes 20 designs of the selected type, or of all. Each one shows at the end as soon as it is written, and nothing on screen moves.
- **AC-2** The footer says how many of the 20 are ready. "Cancel" stops the model and keeps what is there. The page goes on during a turn and a visit to Detail, Create or Library. Another type chip ends it (AC-26 in `plan-part-5.md`).
- **AC-3** Name, texts and colors come from the model, template, sizes and motion from the tastes, as in Quick mix. No name comes twice in a page. A design that looks almost like one of the last 30 (same template, nearly the same colors) counts as a bad reply.
- **AC-4** After two bad replies the mixed design that code had planned takes that place, so a page always ends with 20.
- **AC-5** With battery saver on, or a phone that is too hot, code mixes the rest of the page, and the footer says why. Without a model the footer stays as it is today.
- **AC-6** When the model fails (memory, space, time), the page ends. The footer names the reason, and what is there stays.
- **AC-7** When the user leaves the app, the design that is being written is still stored. Then the model closes, and the page goes on when the user is back.
- **AC-8** Each step of a request in Create waits for at most one design of the page.
- **AC-9** Replaced by AC-22 to AC-25 in `plan-part-5.md`: Feed asks the model by itself before the user reaches the end.
- **AC-10** On the vivo, Feed scrolls with 90% of the frames within 32 ms while the model writes.

A new day:

- **AC-11** A design counts as seen after at least half of it was visible for 1 second.
- **AC-12** The first time the app is opened on a new day, Feed starts at its top: the night's designs first, then the others that were not seen. With fewer than 20, code mixes the rest. Feed never changes like this while the app is in use.
- **AC-13** The seen ones are then in Library > History, the last seen first, until they are 30 days old. They can be opened and saved. Hidden ones are not there, and saved ones also stay in Saved.

At night:

- **AC-14** Settings has a switch "New designs every night". It is off until the user turns it on, and it needs a model.
- **AC-15** With it on, the app makes designs once a night while the phone charges, nobody uses it and storage is not low. It stops after 9 minutes, or when the phone is used, unplugged or too hot. Each design is stored at once, and the model closes at the end.
- **AC-16** The night fills up to 20 night designs that the user has not seen yet. After five nights without opening the app there are 20, not 100.
- **AC-17** One silent notification says "{n} new designs are ready", and a tap opens Motif. If nothing was made, there is none. The switch asks for the permission, and without it the designs are made anyway.
- **AC-18** The job works while the app is closed and the phone is locked. If the database can't be read, it changes nothing.
- **AC-19** After a night on the charger, the vivo shows new designs at the top of Feed. A short run worked, the night is open (`plan-part-3.md`, Decision 6 and "Risks").
- **AC-20** iOS has the same switch, notification and nightly job, with `BGProcessingTask`. AC-14 to AC-18 hold there whenever iOS starts the job, which may be rare.
- **AC-21** On a real iPhone, new designs are at the top of Feed after a night on the charger. This stays open until there is an iPhone.

## Approach

**One use case fills a page, for the tap and for the night.** `FillFeedPage` plans all 20 designs in code, as Quick mix does. Then it asks the model for one after the other and stores each. The step from a planned design to a finished one moves out of `CreateDesign`, so that both use it. A plan is also the design to fall back on.

**`ModelSession` decides who is next.** Every request says who asks: the user, the page or the night. The page waits while a request of the user waits, and while the app is in the background. No caller has to know about the others.

**A new day is one write in the database.** `StartNewDay` moves the seen designs out of Feed and puts the night's first. The columns `seenAt`, `feedId` and `position` are there already.

```mermaid
graph LR
    tap[Load more] --> fill[FillFeedPage]
    night[Nightly job] --> fill
    fill --> session[ModelSession, one at a time]
    create[Create] --> session
    fill --> feed[Feed]
    feed --> day[StartNewDay]
    day --> history[Library, History]
```

What lost:

- **Storing 20 mixed designs at once and letting the model improve them.** It never leaves a gap, but designs would change while the user looks at them.
- **Load more as a background job.** It could go on after the user leaves, but it needs a permanent notification on Android, and iOS has no match. The brief says that it pauses.

## Signatures

```kotlin
// :domain:generation
enum class RequestedBy { USER, FEED, NIGHT }
class FillFeedPage { operator fun invoke(type: ComponentType?, count: Int, requestedBy: RequestedBy): Flow<FillStep> }
sealed interface FillStep {
    data class Stored(val ready: Int, val mixedBecause: RestReason?) : FillStep
    data class ModelFailed(val reason: FailureReason) : FillStep
    data object NotStored : FillStep
}
enum class RestReason { BATTERY_SAVER, TOO_HOT }
interface PhoneCondition { fun reasonToRest(): RestReason? }
class MakeNightlyDesigns { suspend operator fun invoke(): Int }
interface NightlySchedule { val isAvailable: Boolean; suspend fun turnOn(); suspend fun turnOff() }

// :domain:taste
class StartNewDay { suspend operator fun invoke(): FeedWriteResult }

// :domain:design. DesignSource gets FEED for Load more, DAILY for the night is there already
interface DesignRepository { /* as today, and */
    suspend fun addToFeed(recipes: List<Recipe>, source: DesignSource): FeedWriteResult
    suspend fun markSeen(ids: Set<DesignId>)
    suspend fun unseenNightlyDesigns(): Int
    fun history(): Flow<PagingData<Design>>
}

// :domain:settings
interface NightlyDesignsRepository { /* one switch, saved and read like Appearance */ }

// :feature:library:api
@Serializable data object HistoryNavKey : NavKey
```

`DailyDropWorker` is in `:data:generation`, beside `ModelDownloadWorker`. Its name stays forever too, because WorkManager stores it.

## Behavior

- **One page at a time.** While it runs, the footer has only the progress and "Cancel". A fresh start of Feed, after changed tastes, cancels it.
- **The screen may turn off.** That counts as leaving the app, so the page pauses. If the system ends the app, the page ends with what is stored.
- **Both use the same `EngineSettings` as Create,** so the model isn't loaded again between them.
- **Seen marks are written together,** when Feed leaves the screen. Each write makes the grid read its pages again.
- **A new day** is a new date on the phone. Coming back from Detail or another tab after midnight changes nothing.
- **At night heat ends the job** instead of mixing the rest. Only a design with two bad replies is replaced by a mixed one.
- **Not before 22:00,** then as soon as the phone charges and rests. An interval of 24 hours would slip later each day, because WorkManager counts it from the end of the last run. So each run sets the time of the next one.
- **An interrupted night goes on** when the phone charges and rests again. AC-16 keeps it at 20.

## Decisions

1. **A new day and History are part of the milestone.** Issue 327 doesn't name them, but section 4.2 of the brief does. Without them the night's designs would be at the very end of Feed, below everything old.
2. **Without a model there is no "Load more".** The brief lets it mix designs then, which is what "Quick mix" beside it does already.
3. **The night's designs come first** the next day. The brief only says that unseen ones stay.
4. **The night fills up to 20 instead of adding 20 each time** (AC-16). So an app that nobody opens doesn't collect hundreds of designs.
5. **The nightly switch is off at first.** It uses power and asks for a permission.
6. **The iPhone night is built now, although nobody can see it run yet.** Apple says that the simulator ["doesn't support background processing"](https://developer.apple.com/documentation/backgroundtasks/bgtaskscheduler/error/unavailable), and there is no iPhone with a signing team. So as much as possible is in shared code that tests can run, and only the last night waits for the iPhone (AC-21).
7. **No design part.** The footer, the switch and History use components that exist. The plan of each part shows their look.

Parts 1 and 2 change the lines of the brief that say otherwise (2 and 3).

## Needs approval

- **Library:** kotlinx-datetime 0.9.1, already approved for Milestone 11, for "a new day" in shared code. Nothing else, no new module, and no change of the tables.
- **The vivo, twice:** about 10 minutes at the end of part 1 (AC-10), and a night on the charger in part 3 (AC-19). Each time only with your own OK.
- **For part 4 only:** two keys in `Info.plist` (`UIBackgroundModes`, `BGTaskSchedulerPermittedIdentifiers`). `IosProjectRulesTest` allows one key today.

## Risks

- **A page has to be worth more than Quick mix, so it was tried** on 30 December 2026: three pages of 20 with the real Gemma 4 E2B, on a Linux computer, with tastes for music, travel and food, playful and minimal, warm and cool.

  | Wording | Valid at the first try | Texts about the design itself | Names used twice | Pairs that look almost the same |
  |---|---|---|---|---|
  | Today's, without a typed text | 20 | 8, such as "Minimal Food Card" | 0 | 1 |
  | With the rule from Create, about one concrete thing | 20 | 1 | 2 | 4 |
  | The same, and with the names used before | 20 | 0 | 0 | 0 |

  The model invented all texts and at least 93 of 100 colors itself. Part 1 starts from the third wording. It was one run each, and the last column counts cards whose background, surface and main color differ by less than 12 (distance in Lab).
- **The model and the grid share the graphics chip** on the vivo only when the CPU has no room for its cache or a request of the user has just loaded the model. Otherwise Load more uses the CPU. If AC-10 fails, the next design waits until the grid stands still.
- **The vivo may not start the job.** Phones of this brand stop background work of many apps, and [dontkillmyapp.com](https://dontkillmyapp.com/vivo) names "Autostart" and battery settings that the user must change. Only a night can tell. So part 3 builds the job first, and Settings says what to change if it is needed.
- **The iPhone job may fail in ways that no test shows,** such as too little memory for the model in the background, or a start that iOS never gives. AC-21 finds that out.
- **The system can end the app at night,** because the model needs about 0.9 GB. What is stored stays.

## How it is proven

| Criteria | Proof |
|---|---|
| AC-1 to AC-9 | Unit tests with `FakeModelEngine` and virtual time, ViewModel tests, pictures of the footer. AC-3 also with the real model on a computer |
| AC-11 to AC-13 | Compose tests for AC-11, a set clock and an in-memory database for the rest, pictures of History |
| AC-14 to AC-18 | Unit tests, `work-testing` for the conditions and the times, a forced run on the emulator with the app closed |
| AC-10, AC-19 | On the vivo |
| AC-20 | Unit tests on the simulator that call the job's work directly, also when iOS ends it early. The switch and the texts in pictures |
| AC-21 | On a real iPhone, later |

Every part ends with all checks from scratch on both platforms.

## Checks

- [x] Review and security testing: in the plans of the parts
- [x] Testing: in the plans of the parts. AC-19 and AC-21 are open
