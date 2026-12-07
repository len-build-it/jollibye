# Codebase audit: over-engineering and clean code

Created: 2026-12-05T23:05:00+08:00
Status: Report; findings 1, 4, 10, and 20 plus the related dead code were applied on 2026-12-06 (uncommitted, see `HANDOFF.md`)
Scope: `src/`, `scripts/`, `backend/schema.sql`, `src/main/resources/jollibye/jollibye.css`, read in full at branch `claude/project-thread-8ijody` (`6b262ef`).
Lenses: `ponytail-audit` (what to delete or simplify) and `clean-code` (readability, duplication, responsibilities).

## How to read this

Each finding is one line: `<tag> <what to cut>. <replacement>. [path]`.
Findings are ranked by the size of the cut, biggest first.
Line counts are estimates from reading the code, not from a trial refactor.
Correctness bugs, security, and performance are out of scope and are not listed here.
Every finding respects the course rules in `docs/product/CONSTRAINTS.md`: hand-written search and sort, the required data structures, the recursion, no libraries, and no test framework.
Findings marked **needs approval** touch something an approved document names, so they need Len's sign-off before anyone implements them.

## Ranked findings

1. `delete:` `ProductArtwork` (261 lines of hand-drawn vector fallback art) plus the fallback branches in `ProductCatalogUi.sectionVisual/headstoneVisual/addOnVisual/heroVisual` and `HeadstonePreview.fallbackBackground`. All 19 PNGs it stands in for ship in `src/main/resources/jollibye/images/`, so the fallback never runs; keep only a plain empty frame if an image is missing. About -280 lines. [`ui/common/ProductArtwork.java`, `ui/common/ProductCatalogUi.java:81-108`, `ui/kiosk/HeadstonePreview.java:89,129-138`]
2. `shrink:` `BookingsView` and `PlotsView` each carry a near-identical copy of the search, find-by-ID, sort, status-line, and "Clear Fields" plumbing (holder arrays, three Runnables, two FlowPanes). One generic staff helper that takes the three `RecordsService` calls and the table builds both screens. About -80 lines. [`ui/staff/BookingsView.java:63-122`, `ui/staff/PlotsView.java:73-131`]
3. `shrink:` The 5 PowerShell scripts repeat the same 8-line `JAVA_HOME` preamble and the same compile-and-copy-resources block, and `check.ps1` and `responsive-test.ps1` differ only in the main class. One dot-sourced helper (for example `scripts/_java.ps1` with a `Build-Classes` function) and a `-Main` parameter on `check.ps1`. About -60 lines. [`scripts/*.ps1`]
4. `delete:` Dead and test-only public methods: `ActivityService.hasEntries` and `clock()`, `SqlExporter.outFile()`, `TextFileDataStore.dataDir()`, `IdleTimer.stop()`, `SecretClickTracker.reset()`, `Images.exists`, `UiControls.plotStatusBadge` and `bookingStatusBadge`, `Copy.DISCLAIMER_SHORT`, CSS `.h-display` and `.scrim`. Test-only: `Validator.requireNonNegative`, `WaitlistService.hasWaiting`, `RecordsService.search/findById/sort` (tests can call the `...Timed(...).value()` versions), `LoadReport.warnings()`, `FamilyBundle.root()`, and `PersistenceException(String)`. Nothing replaces them. About -60 lines. [`activity/ActivityService.java:36,161`, `persistence/SqlExporter.java:42`, `persistence/TextFileDataStore.java:39`, `ui/common/IdleTimer.java:30`, `ui/common/SecretClickTracker.java:27`, `ui/common/Images.java:42`, `ui/common/UiControls.java:87-102`, `ui/common/Copy.java:12`, `records/RecordsService.java:200-218`, `waitlist/WaitlistService.java:92`, `domain/Validator.java:77`]
5. `shrink:` Ten enums each hand-write a `displayName` field, a `displayName()` getter, and a `toString()` that returns the same value, and six of them also hand-write a `fromString` loop that accepts the constant name or the display name. The codecs only ever write `.name()`, so `Enum.valueOf` covers parsing (the loader already catches any `RuntimeException`), and one of `displayName()` or `toString()` can go. About -45 lines. [`domain/ActivityAction.java`, `domain/AddOn.java`, `domain/BookingStatus.java`, `domain/Headstone.java`, `domain/PlotStatus.java`, `domain/RecordType.java`, `records/BookingSortField.java`, `records/PlotSortField.java`, `records/SortDirection.java`, `algorithms/SortAlgorithm.java`]
6. `yagni:` `BookingCodec`, `PlotCodec`, and `WaitlistCodec` are 19-line classes that only hold a header string and forward to `RecordSnapshot` with `FILE_SEP`. Call `RecordSnapshot` from `TextFileDataStore` and keep the header constants there. About -45 lines. **Needs approval**: `ARCHITECTURE.md` names "one codec per record type". [`persistence/BookingCodec.java`, `persistence/PlotCodec.java`, `persistence/WaitlistCodec.java`]
7. `shrink:` `CustomizeOrderScreen` builds the top bar twice: `refreshHeader` is always overwritten by `rebuildTop` right after, and every step change runs both. `FamilyDealScreen` copies `showStep1` inline inside its back-button lambda because `showStep1` is declared later. Declare the step functions first, build the bar once per step, and drop the `int[]`, `ComboBuilderPane[]`, and `ScrollPane[]` holder arrays by creating objects before the lambdas that use them. About -40 lines. [`ui/kiosk/CustomizeOrderScreen.java:36-56,86,141-153`, `ui/kiosk/FamilyDealScreen.java:42,103,180-214`]
8. `shrink:` Nine places build an activity entry the same way: `state.pushActivity(new ActivityEntry(state.nextActivityId(), action, text, LocalDateTime.now(clock), type, RecordSnapshot.encodeX(before, SNAP_SEP), RecordSnapshot.encodeX(after, SNAP_SEP)))`. One `CemeteryState.log(action, type, text, time, before, after)` method, or a `logBooking(...)` helper per service. About -40 lines. [`booking/BookingService.java`, `booking/ApprovalService.java`, `records/RecordsService.java`, `waitlist/WaitlistService.java`]
9. `shrink:` `UiControls` has five button factories that differ only in their CSS class. Use one `button(text, styleClass, action)`, or keep the five names as one-line calls to it. About -20 lines. [`ui/common/UiControls.java:27-60`]
10. `delete:` Dashboard data that nothing reads: `SectionMetric.sectionName/totalPlots/availablePlots/reservedPlots/occupiedPlots/usedPlots()`, the per-section `int[3]` counting loop that fills them, and `DashboardMetrics.totalBookings`. The service also hard-codes the joke values `100` and `0` and passes them through the record. Put the jokes as literals next to their labels in `Copy` or `DashboardView`, and replace the parallel `dailyRevenueLabels` and `dailyRevenueValues` lists with one ordered list of pairs. About -30 lines. [`analytics/AnalyticsService.java:39-56,107-121`, `analytics/SectionMetric.java`, `analytics/DashboardMetrics.java`]
11. `shrink:` `ApprovalService.approveNext` and `cancelNext` share the same poll-and-recheck preamble, and `cancelNext` repeats `RecordsService.cancelBooking` step for step (cancel, free the plot, log, save, build `CancellationResult`). Poll in one private method, then call the shared cancel path. About -25 lines. [`booking/ApprovalService.java:39-102`, `records/RecordsService.java:122-146`]
12. `shrink:` `BookingService.placeOrder` and `RecordsService.addBooking` do the same steps: find the plot, check it is free, find the section, price it, create the booking, set the plot status, enqueue, log, and save. Have staff "Add" call one shared method with an initial status. About -25 lines. [`booking/BookingService.java:39-83`, `records/RecordsService.java:46-84`]
13. `shrink:` `StaffTables.directionControl` and `algorithmControl` are the same 20 lines with different values. Use one generic `segmented(T... options)` that labels each toggle with `toString()`. Also, `column()` already turns sorting off, so `disableBuiltInSort` and the one-line `fitColumnsToWidth` can merge into a single `configure(table)`. About -25 lines. [`ui/staff/StaffTables.java:22-87`]
14. `yagni:` `Navigator.registerRoutes` takes 8 positional suppliers, stores them in 8 fields, and exposes 6 one-line `goX()` methods. The staff route is passed as a `String` and parsed back with `StaffSection.valueOf`. A `Route` enum with an `EnumMap<Route, Supplier<Parent>>` and one `go(Route)` method is shorter and type-safe. About -25 lines. [`ui/common/Navigator.java:22-136`, `App.java:76-89`]
15. `stdlib:` The hand loops in `CemeteryState.replaceBooking` and `removeBookingById`, the waitlist removal loop in `WaitlistService.offerNext`, and `ActivityService.findWaitlistIndex` can use `List.replaceAll` and `List.removeIf`. About -15 lines. Optional: these loops mutate lists and do not implement the graded search, but leave them if the team wants every loop to be hand-written for the presentation. [`store/CemeteryState.java:241-259`, `waitlist/WaitlistService.java:72-77`, `activity/ActivityService.java:146-153`]
16. `shrink:` The check "plot is Available and has no active booking" appears 6 times. Add `CemeteryState.isBookable(plot)`, and collapse `availablePlotCount` and `totalPlotCount` into one counting loop. About -15 lines. [`booking/BookingService.java`, `records/RecordsService.java:52`, `ui/staff/StaffBookingForm.java:77`, `ui/staff/WaitlistsView.java:120-124`, `store/CemeteryState.java:261-279`]
17. `shrink:` Duplicated error-label setup: `CustomizationForm` and `ComboBuilderPane` copy by hand the five lines that `UiControls.fieldGroup` already applies, and `StaffBookingForm` writes its "clear all field errors" block twice. Use `fieldGroup` and one local `clearErrors` Runnable. About -16 lines. [`ui/kiosk/CustomizationForm.java:59-63`, `ui/kiosk/ComboBuilderPane.java:217-221`, `ui/staff/StaffBookingForm.java:180-195`]
18. `shrink:` `CemeteryState.sortedRowNumbers` sorts row keys that `rebuildRowLinkedLists` already inserted in order into a `LinkedHashMap`. Iterate `rowsForSection(id).values()` directly, which also drops the `.get(rowNum)` and null check at both call sites. About -12 lines. [`store/CemeteryState.java:172-175`, `booking/BookingService.java:90-91`, `ui/kiosk/PlotMapScreen.java:73-77`]
19. `shrink:` The "write to `.tmp`, then atomic move, with a plain move as fallback" block appears in both `SqlExporter.export` and `TextFileDataStore.writeRecords`. Make it one static helper in `persistence`. About -8 lines. [`persistence/SqlExporter.java:54-62`, `persistence/TextFileDataStore.java:149-155`]
20. `yagni:` `AnalyticsService(state, store, clock)` ignores `store` and `clock`, and `AuthService(state, store, clock)` ignores `state` and `store`, only to keep every service constructor the same shape. Take only what each service uses. About -6 lines. [`analytics/AnalyticsService.java:26`, `auth/AuthService.java:22`]
21. `shrink:` `RecordQueryHelper.findBookingById` builds a fake `Booking` (with the dummy phone `09000000000` just to pass validation) only to have a search key, and `findPlotById` does the same with a fake `Plot`. Binary-search a `List<String>` of IDs taken from the ID-sorted list with `String.CASE_INSENSITIVE_ORDER`. This keeps the approved `BinarySearch.indexOf` signature. About -4 lines, and much clearer. [`records/RecordQueryHelper.java:41-55,88-99`]
22. `shrink:` Small redundancies:
    `Money.ofPesos` repeats the negative check that the constructor already makes.
    `RecordSnapshot.splitExact` special-cases `"|"` where `Pattern.quote(sep)` alone works.
    `SqlExporter` null-checks `epitaph` and `bundleId`, which the `Booking` constructor already turns into `""`.
    `Catalog.headstones()` and `addOns()` only wrap `values()`.
    `OrderDraft.familyDiscount` can be derived from `plots().size()`.
    `PlotMapScreen.applyStatusStyle` is a switch that `"plot-" + status.name().toLowerCase()` replaces.
    `BookingsView` and `WaitlistsView` take both `shell` and `showSubView`, which is always `shell::showSubView`.
    About -25 lines in total. [`domain/Money.java:21`, `store/RecordSnapshot.java:121`, `persistence/SqlExporter.java:120-121`, `domain/Catalog.java:15-21`, `ui/kiosk/OrderDraft.java`, `ui/kiosk/PlotMapScreen.java:164-170`]

net: about -950 lines possible, -0 deps (the project already ships with no dependencies).

## Clean-code notes (not cuts)

- **Long screen builders.** `FamilyDealScreen.build` (about 250 lines), `CustomizeOrderScreen.build` (about 150), and `StaffBookingForm.build` (about 200) are each one method of nested lambdas that share mutable state through one-element arrays. Findings 7 and 17 shrink them, but splitting each into a small class with fields, like `ComboBuilderPane` already is, would read better.
- **Mode by null arguments.** `StaffBookingForm.build(nav, existing, prefillWaitlist, prefillPlotId, onDone)` chooses Add, Edit, or Offer by which arguments are null, with `isEdit` and `prefillWaitlist != null` checks spread through the method. The three public factories already name the modes, so an enum or three small setup methods would make each path explicit.
- **String field keys.** The UI maps errors to inputs by matching `ValidationException.field()` against literals such as `"buyerName"` and `"contactNumber"` in three screens. A typo there fails silently. Shared constants would catch it at compile time.
- **Result name mismatch.** `deleteBooking` returns a `CancellationResult`. A neutral name such as `FreedPlotResult` would match both uses.
- **UI reaches past the services.** `Services.state()` hands `CemeteryState` to the UI, and seven screens read or query it directly (for example `PlotsView`, `StaffBookingForm`, `WaitlistsView`, `PlotMapScreen`). `ARCHITECTURE.md` says screens call one service method each. This is a boundary note, not a bug, and changing it needs approval.
- **Serialization lives in `store`.** `RecordSnapshot` encodes and decodes records but sits in `jollibye.store` so that services can build undo snapshots without importing `persistence`. That is a reasonable trade-off, and naming it in `ARCHITECTURE.md` would stop the next reader from moving it.

## Looks cuttable, but keep

- `algorithms/*`: the hand-written `LinearSearch`, `BinarySearch`, `MergeSort`, and `InsertionSort` are graded course requirements.
- `BinarySearch.indexOfRecursive`: no production code calls it, but `docs/team/TEAM_GUIDE.md` presents it.
- `LinearSearch.findFirst`: only tests call it. The better move is to use it inside `CemeteryState.findSection/findPlot/findBooking`, which repeat the same loop, rather than delete it.
- `BundleNode` and `FamilyBundle`: the required recursive operation.
- `LinkedList` rows, `Queue` waitlists and pending queue, and the `Deque` activity stack: required data structures.
- The `DataStore` interface: it has two implementations, `TextFileDataStore` and the test fake `InMemoryDataStore`.
- `CheckRunner`, `Assert`, `Check`, and `SourceScanner`: JUnit is ruled out, and the scanner enforces the approved layer and banned-API rules.
- `TimedResult`: it drives the visible algorithm-timing line in the staff screens, which is useful in the demo.

## Outside the Java code

- `.agents/skills/` (440 tracked files, about 120,000 lines) and `.claude/skills/` (430 tracked files) are committed in this course repository.
  Many of them are unrelated to the project (stock valuation, earnings, Hormuz Strait, Discord readers).
  The `len-toolkit` manages them, so this report does not count them, but they make up most of the repository's tracked files.
  If the submission is the repository itself, consider excluding them from the zip, or ignoring them in Git.
- `backend/jollibye_data.sql` is generated output that the app rewrites on every start, exit, and export, and it is tracked.
  The working tree is dirty right now because of it.
  This matches the agreed SQL export, so it is noted only.

## Suggested order, if approved

1. Findings 1, 4, and 10 (pure deletions, lowest risk, about -370 lines).
2. Findings 8, 11, 12, and 16 (service duplication, covered by the existing service checks).
3. Findings 2, 7, 9, 13, and 17 (UI duplication; rerun `scripts/responsive-test.ps1` and retake screenshots after them).
4. Finding 3 (scripts).
5. Findings 5, 6, and 14 last, because 6 needs approval and 5 and 14 touch many files.

## Verification

- Method: read every file under `src/`, `scripts/`, and the CSS, then searched for call sites of each candidate method with `grep` over `src/main` and `src/test`.
- I checked that all 19 images exist with `ls src/main/resources/jollibye/images/`.
- No checks were run and no code was changed, because this audit only reads code.
