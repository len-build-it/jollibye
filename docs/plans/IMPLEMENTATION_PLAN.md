# Implementation plan: Jollibye, all features

Created: 2026-11-25T09:45:00+08:00
Updated: 2026-11-25T10:00:27+08:00
Revision: 2
Status: Approved
Feature spec and revision: None; this one plan replaces per-feature specs, as Len agreed in chat on 2026-11-25T09:35:52+08:00.
Approved baseline and architecture revisions: OVERVIEW r5, CONSTRAINTS r8, DATA_MODEL r4, ARCHITECTURE r5.
Len's chat approval: Len approved the phased outline and a single combined plan on 2026-11-25T09:35:52+08:00; Len approved written revision 2, including D-01 to D-22 and the Gemini execution rules, in chat on 2026-11-25T10:00:27+08:00.
Revision 2 changes: adds the Gemini execution rules, the architecture guardrails and their automated checks, a launch smoke check, a JAR packaging script, and states which checks are Len's; no product behavior changes.
Target branch: `main` of `len-build-it/jollibye`, local folder `C:\Users\User\Desktop\cc104-final`.

## Scope

This plan builds every feature in `OVERVIEW.md` (FEAT-001 to FEAT-010) at full scope, plus the course deliverables.
Len is building the project solo, so no work is assigned to teammates.
Each phase below lists acceptance criteria as requirement IDs (REQ-NNN), because there are no separate feature specs.
The mockups on the design canvas are the visual reference for every screen, and the screen numbers below (S01 to S27) match `docs/design/DESIGN_HANDOFF.md`.

Existing work to preserve:
- All approved documents under `docs/product/`.
- `docs/design/DESIGN_HANDOFF.md`.
- The untracked `.idea/` folder, which phase 1 reconciles rather than deletes.
- The design assets added with this plan: `src/main/resources/jollibye/jollibye.css`, `src/main/resources/jollibye/images/*.png`, and their SVG sources in `docs/design/art/`.

## Decisions this plan makes

These settle the open questions in the approved documents.
They stay inside the approved architecture; Len approved them with revision 2, and any of them can be changed by Len.

| ID | Decision |
| --- | --- |
| D-01 | Sorting algorithms are merge sort (recursive) and insertion sort. |
| D-02 | The idle timeout is 60 seconds; it returns the kiosk to the attract screen and ends any staff session. |
| D-03 | The secret staff trigger is clicking the logo five times within 3 seconds, and `Ctrl+Shift+A`; both open the same Staff Login screen. |
| D-04 | Success banners show for 4 seconds; errors stay until closed. |
| D-05 | Sections and prices: Premium Hillside `HILL` ₱185,000 (40 plots), Garden of Rest `GRDN` ₱95,000 (60), Sunrise Lawn `SUNR` ₱120,000 (36, seeded sold out), Family Terrace `FAMT` ₱140,000 (16), Quiet Corner `QUIE` ₱65,000 (24); 176 plots in total. |
| D-06 | Headstones: Granite ₱18,000, Marble ₱25,000, Bronze plaque ₱12,000; one is required. |
| D-07 | Add-ons: Jolly Spook-ghetti (flowers) ₱3,500, Rest in Peach Mango Pie (candle set) ₱1,200, Burial Steak (lifetime lawn care) ₱15,000, Tomb-burger (photo plate) ₱4,800, Coffinjoy Bucket (family visit bench) ₱8,000. |
| D-08 | The slogan is "Bida ang himlay." and the tagline stays "A service to die for." |
| D-09 | The epitaph is optional and at most 120 characters. |
| D-10 | A Family Meal Deal is 2 to 6 Available plots next to each other in one row, found by walking the row's linked list; each plot gets its own booking, all share `bundleId` equal to the lead booking's ID, and every plot in a deal of 3 or more gets 10% off its section base price. |
| D-11 | The bundle tree has the lead booking as its root; each next plot in row order is the child of the one before it, so the tree is a chain that recursion walks; total and plot count are computed recursively over it. |
| D-12 | Kiosk orders and waitlist joins are recorded in the activity log, as ARCHITECTURE r5 flow 1 says; the mockup assumption that kiosk orders are not logged is dropped. |
| D-13 | One activity entry holds one booking, plot, or waitlist record; a Family Meal Deal pushes one entry per booking, so undo reverts one booking at a time. |
| D-14 | Undoing a booking action also resets its plot status with the same rule booking actions use (Pending or Approved means Reserved, Occupied means Occupied, Cancelled or deleted means Available). |
| D-15 | "Offer freed plot" takes the person at the front of the section's waitlist off the queue and opens the staff booking form prefilled with their name, contact number, and the freed plot; saving creates a Pending booking. |
| D-16 | A section shows "Sold out" on the kiosk when it has no Available plot. |
| D-17 | Exit asks for confirmation only, not a password, because only a logged-in staff member can reach it. |
| D-18 | Dashboard charts show values as labels, without tooltips. |
| D-19 | The demo staff username and password are chosen in phase 5, stored only as a SHA-256 hash in code, and told to Len in chat, never in a document. |
| D-20 | IDs are zero-padded to four digits: `B-0001`, `W-0001`, `A-0001`. |
| D-21 | Phone numbers are 11 digits starting with `09`, spaces allowed, and stored without spaces. |
| D-22 | Plot IDs are `SECTION-R<row>-<two-digit position>`, for example `HILL-R2-07`. |

## Environment

- JDK: BellSoft Liberica Full JDK 21, which includes JavaFX.
- Install on Windows with `winget install BellSoft.LibericaJDK.21.Full`, or from the BellSoft website.
- Confirm with `java -version` (shows 21 and BellSoft) and `java --list-modules | findstr javafx` (lists `javafx.controls`).
- If Oracle JDK 24 stays installed, `JAVA_HOME` and `PATH` must point to Liberica 21 first.
- The scripts below are plain PowerShell wrappers around `javac` and `java`; they are not a build tool.
- Checks: `.\scripts\check.ps1` compiles `src\main\java` and `src\test\java` into `out\checks` and runs `jollibye.checks.CheckRunner`.
- `check.ps1` exits non-zero when `javac` fails or when `CheckRunner` exits non-zero, by ending with `exit $LASTEXITCODE` after each step.
- App: `.\scripts\run.ps1` compiles `src\main\java`, copies `src\main\resources`, and runs `jollibye.Launcher`.
- Smoke: `.\scripts\smoke.ps1` builds like `run.ps1`, starts the app as a separate process, waits 10 seconds, fails if the process has exited or printed an exception, then stops it.
- Package: `.\scripts\package.ps1` (added in phase 9) builds `out\jollibye.jar` with the JDK `jar` tool and `Main-Class: jollibye.Launcher`; the IntelliJ JAR artifact stays available to Len.
- The run and check configurations also exist in IntelliJ.
- Observed on 2026-11-25T09:48:22+08:00: only Oracle JDK 24 is on `PATH` (`java -version` reports 24.0.2), and no BellSoft folder exists under `C:\Program Files`, so Liberica 21 must be installed before phase 1.
- The PowerShell execution policy is `RemoteSigned` for the current user, so local scripts run as `.\scripts\name.ps1`.

## Execution by Gemini

Gemini executes this plan as the implementing agent under `AGENTS.md`, `GEMINI.md`, and `HANDOFF.md`.

### Continuous execution

- Run phases 1 to 10 in order without asking Len for routine sign-off between phases.
- A phase passes its gate when every automated check listed for it passes, the diff review below finds no violation, evidence is written, and Git confirms the phase commit.
- After a gate passes, update `HANDOFF.md` and start the next phase in the same session.
- Checks that need a person, such as clicking through screens, are written in evidence as "Not run - pending Len" and never as passed; they do not hold up the next phase.
- Collect every pending-Len item in the "Pending Len checks" list in `HANDOFF.md` so Len can run them in one sitting.
- If Gemini can capture the screen during `smoke.ps1` with built-in Windows PowerShell features, it saves that screenshot as evidence of the opening screen only; screens it cannot reach stay pending Len.

### Gate for every phase

1. `.\scripts\check.ps1` exits 0, including the architecture checks below and every earlier phase's checks.
2. Every REQ in the phase has at least one named check or, for UI-only REQs, a named smoke step or pending-Len scenario, and the evidence file maps each REQ to it.
3. From phase 6 on, `.\scripts\smoke.ps1` exits 0.
4. The diff review checklist below finds nothing.
5. `git diff --cached --stat` shows only this phase's paths, and `git commit` succeeds and `git log -1 --format=%H` returns the new hash.

### Diff review checklist

- Every change traces to a task or REQ in this plan, a decision D-01 to D-22, or an approved document; nothing else is added.
- No new dependency, library, build tool, test framework, FXML file, font, or network call.
- No product code under `src/main/java` calls `List.sort`, and every `TableColumn` created calls `setSortable(false)`.
- Pun copy lives only in `jollibye.ui.common.Copy`; services return plain facts and plain exception messages.
- No credential, password, or hash value appears in any document, evidence, or commit message.
- Files over 300 lines are split, or the reason they stay is written in the phase evidence.
- Existing working features and checks still pass; no check is deleted or weakened to make a gate pass.

### Stop and report to Len

Stop the affected work, update `HANDOFF.md`, and report when any of these happen:

- Liberica Full JDK 21 is not installed or `javafx.controls` is missing from `java --list-modules`.
- The same problem fails three fix-and-check attempts, counted as `AGENTS.md` describes.
- Following this plan would break an approved document, or needs an architecture, behavior, or scope change.
- A needed product decision is not settled by an approved document or by D-01 to D-22.
- A dependency, tool, or access outside the JDK would be needed.

Visual details that the approved documents leave open, such as spacing or exact wording of a pun, are not stop conditions: follow `docs/design/DESIGN_HANDOFF.md` and the classes in `jollibye.css`, keep the result consistent, and note the choice in evidence.
The Claude Design canvas is not in the repository; `DESIGN_HANDOFF.md`, `jollibye.css`, and the images under `src/main/resources/jollibye/images/` are the design sources Gemini has.

## Architecture guardrails

These restate ARCHITECTURE r5 and CONSTRAINTS r8 so they can be checked automatically; they add no new rule.
`jollibye.checks.ArchitectureChecks` scans every `.java` file under `src/main/java` and fails with the file and line for each violation.
Code under `src/test/java` is the checks and is exempt from the import rules.

| Package | May import from `jollibye` | Must not import |
| --- | --- | --- |
| `jollibye.domain` | `jollibye.domain` only | `javafx`, `java.io`, `java.nio.file`, any other `jollibye` package |
| `jollibye.algorithms` | Nothing from `jollibye` | `javafx`, `java.io`, `java.nio.file`, any `jollibye` package |
| `jollibye.store` | `domain`, `algorithms`, `store` | `javafx`, `java.io`, `java.nio.file`, features, `persistence`, `ui` |
| Features: `booking`, `waitlist`, `records`, `activity`, `analytics`, `auth` | `domain`, `algorithms`, `store`, other features | `javafx`, `java.io`, `java.nio.file`, `persistence`, `ui` |
| `jollibye.persistence` | `domain`, `algorithms`, `store`, `persistence` | `javafx`, features, `ui` |
| `jollibye.ui.*` | `domain`, `algorithms`, `store`, features, `ui` | `java.io`, `java.nio.file`, `persistence` |
| `jollibye.Launcher`, `jollibye.App` | Anything | Nothing; no other class imports them |

Also failed anywhere under `src/main/java`:
- `Collections.sort`, `Arrays.sort`, `Arrays.parallelSort`, `Collections.binarySearch`, `Arrays.binarySearch`, `.sorted(`, `SortedList`, `FilteredList`, `TreeMap`, `TreeSet`, and `PriorityQueue`.
- `java.util.Stack`, `java.util.concurrent`, `javafx.concurrent`, `new Thread`, `synchronized`, `java.util.Timer`, and `javafx.fxml`.
- A `module-info.java` file, or a `.java` file that declares more than one top-level type.
- Any `java.net` or `java.sql` import.

Warned, not failed:
- Every Java file over 300 lines, with its line count.

## Phase 1: Project skeleton runs and checks run

Requirements: FEAT-001 (window only), project setup from ARCHITECTURE r5.
State: Approved, not started

### Tasks

- [ ] Confirm Liberica Full JDK 21 is installed and on `PATH`; if not, stop and ask Len to install it.
- [ ] Commit the uncommitted planning files and design assets first, if Len has not, as `docs: add implementation plan, handoff, team guide, and design assets`, so phase 1 starts from a clean tree.
- [ ] Reconcile the untracked `.idea/` folder: rename the module to `jollibye` (`jollibye.iml`), set the project SDK to Liberica 21 and language level 21, and mark `src/main/java`, `src/main/resources`, and `src/test/java` as roots.
- [ ] The SDK name in `misc.xml` must match what Len's IntelliJ calls the Liberica 21 SDK; record the name used and add "open the project in IntelliJ and confirm the SDK resolves" to the pending-Len list.
- [ ] Add `out/` and `data/` to the root `.gitignore`; `.idea/.gitignore` already ignores `workspace.xml` and `shelf/`; then commit only the shared `.idea` files.
- [ ] Create `jollibye.Launcher` with `main` that calls `Application.launch(App.class, args)`.
- [ ] Create `jollibye.App` that opens a full-screen stage with the logo and loads `/jollibye/jollibye.css`.
- [ ] Create `jollibye.checks.CheckRunner`, a small `Check` interface, and a tiny assertion helper, all in `src/test/java`.
- [ ] Add `ArchitectureChecks`, the boundary check: fail if `javafx` is imported outside `jollibye.ui`, `jollibye.App`, and `jollibye.Launcher`, or if `java.io` or `java.nio.file` is imported outside `jollibye.persistence` and `jollibye.checks`, plus every rule in "Architecture guardrails".
- [ ] Give `ArchitectureChecks` its own self-check: run its scanner over a few in-memory sample sources (one clean, one per rule) and confirm it flags exactly the bad ones.
- [ ] Add the file-size warning for every Java file over 300 lines.
- [ ] Add `scripts/check.ps1`, `scripts/run.ps1`, and `scripts/smoke.ps1`.
- [ ] Add shared IntelliJ run configurations "Jollibye" and "Checks".
- [ ] Add the IntelliJ JAR artifact `jollibye.jar` with `Main-Class: jollibye.Launcher` and resources included.

### Verification

- [ ] `.\scripts\check.ps1` prints the boundary and size checks as passed and exits 0.
- [ ] Break one rule on purpose in a scratch file, confirm `check.ps1` exits non-zero and names it, then delete the scratch file; record the output.
- [ ] `.\scripts\smoke.ps1` exits 0.
- [ ] Pending Len: `.\scripts\run.ps1` opens a full-screen window showing the logo; screenshot.
- [ ] Results go in `docs/evidence/PHASE-01.md`.

### Review and checkpoint

- [ ] Review correctness, scope, dependencies, and unrelated changes.
- [ ] Update plan, evidence, and `HANDOFF.md`.
- [ ] Stage only reviewed phase-related paths and verify the staged diff.
- [ ] Commit and verify Git reports success.

Checkpoint message: `chore: set up JavaFX project skeleton and check runner`

## Phase 2: Hand-written search and sort algorithms

Requirements: REQ-001 to REQ-005.
State: Approved, not started

- REQ-001: `LinearSearch.findAll(List<T>, Predicate<T>)` returns every match in list order, and `findFirst` returns the first index or -1.
- REQ-002: `BinarySearch.indexOf(List<T>, key, Comparator)` works on a list sorted by that comparator and returns the index or -1; it is iterative, and a recursive variant may be added for the presentation.
- REQ-003: `MergeSort.sort(List<T>, Comparator)` is recursive, stable, and returns a new sorted list without changing the input.
- REQ-004: `InsertionSort.sort(List<T>, Comparator)` is stable and returns a new sorted list without changing the input.
- REQ-005: No algorithm calls `Collections.sort`, `List.sort`, `Arrays.sort`, `Collections.binarySearch`, or streams `sorted()`; the boundary check scans `jollibye.algorithms` for these names and fails if found.

### Tasks

- [ ] Write `jollibye.algorithms.LinearSearch`, `BinarySearch`, `MergeSort`, `InsertionSort`, and a `SortAlgorithm` enum (MERGE, INSERTION) that picks one.
- [ ] Each file has a short header comment explaining the algorithm and its time complexity, ready for the presentation.
- [ ] Write `AlgorithmChecks` covering empty lists, one item, duplicates (stability), already sorted, reverse sorted, descending comparators, found and not-found keys, and first and last positions.
- [ ] Add the banned-call scan from REQ-005 to the boundary check.

### Verification

- [ ] `.\scripts\check.ps1` passes every algorithm check and exits 0.
- [ ] Results go in `docs/evidence/PHASE-02.md`.

### Review and checkpoint

- [ ] Review, update plan, evidence, and handoff, stage only phase paths, commit, and verify.

Checkpoint message: `feat: add hand-written search and sort algorithms`

## Phase 3: Domain model and validation

Requirements: REQ-010 to REQ-016.
State: Approved, not started

- REQ-010: `Money` stores whole centavos as a `long`, adds and multiplies without floating point, and formats as `₱185,000.00`.
- REQ-011: `Section`, `Plot`, `Booking`, `WaitlistEntry`, and `ActivityEntry` hold the fields in DATA_MODEL r4.
- REQ-012: `PlotStatus` is Available, Reserved, or Occupied; `BookingStatus` is Pending, Approved, Occupied, or Cancelled.
- REQ-013: Booking status changes follow Pending to Approved or Cancelled, Approved to Occupied or Cancelled, and nothing leaves Cancelled or Occupied; an invalid change throws.
- REQ-014: `Catalog` holds the headstones and add-ons from D-06 and D-07 and computes a booking total from section base price, headstone, add-ons, and the D-10 discount.
- REQ-015: `Validator` rejects blank required fields, negative numbers, `|`, line breaks, the unit separator, other control characters, epitaphs over 120 characters, and phone numbers that break D-21; each failure throws `ValidationException` naming the field.
- REQ-016: `FamilyBundle` builds the chain tree from D-11 and returns `totalPrice()` and `plotCount()` by recursion, with no loops in those two methods.

### Tasks

- [ ] Write the domain classes in `jollibye.domain`, one type per file.
- [ ] Write `FamilyBundle` and `BundleNode` with the recursive methods and a header comment explaining the base case and the recursive step.
- [ ] Write `DomainChecks`, `ValidatorChecks`, and `FamilyBundleChecks` (one plot, three plots with discount, six plots).

### Verification

- [ ] `.\scripts\check.ps1` passes all checks and exits 0.
- [ ] Results go in `docs/evidence/PHASE-03.md`.

### Review and checkpoint

- [ ] Review, update plan, evidence, and handoff, stage only phase paths, commit, and verify.

Checkpoint message: `feat: add domain model, catalog, validation, and family bundle recursion`

## Phase 4: In-memory state and text-file persistence

Requirements: FEAT-010, REQ-020 to REQ-027.
State: Approved, not started

- REQ-020: `CemeteryState` holds `ArrayList`s of sections, plots, bookings, and waitlist entries; one `LinkedList<Plot>` per row; one `Queue<WaitlistEntry>` per section; the pending `Queue<Booking>`; and the activity `Deque<ActivityEntry>` used only as a stack.
- REQ-021: Each of the five files starts with a format line such as `#jollibye-bookings v1` and stores one record per line with `|` separators and money in centavos.
- REQ-022: Saving writes each file to a temporary file and moves it over the old one, data files first and `activity.txt` last.
- REQ-023: Loading rebuilds row linked lists by section, row, and position, and rebuilds the pending queue from Pending bookings in `createdAt` order, using merge sort.
- REQ-024: A missing file loads seed data for that file only; an existing file is never replaced by seed data.
- REQ-025: A malformed line, or a booking pointing to a missing plot, is skipped and listed in a `LoadReport`; the rest still loads.
- REQ-026: A plot whose status disagrees with its active booking is kept as saved and listed in the `LoadReport`.
- REQ-027: New IDs continue from the highest ID loaded.

### Tasks

- [ ] Write `jollibye.store.CemeteryState`, `DataStore`, and `LoadReport`.
- [ ] Write `jollibye.persistence.TextFileDataStore` and one codec per record type: `SectionCodec`, `PlotCodec`, `BookingCodec`, `WaitlistCodec`, `ActivityCodec`.
- [ ] Write `SeedData`: the five sections from D-05, all 176 plots, Sunrise Lawn fully Reserved or Occupied, about 20 bookings across statuses including `B-0042` Ana Dela Cruz on `HILL-R2-07`, 3 Pending bookings, 2 waitlist entries for `SUNR`, and an empty activity log; all names and numbers fictional.
- [ ] Write `InMemoryDataStore` in `src/test/java` for service checks.
- [ ] Write `PersistenceChecks`: save then reload every file and compare, a malformed line, a missing file, an orphaned booking, and the plot mismatch report, using a temporary folder.

### Verification

- [ ] `.\scripts\check.ps1` passes and exits 0.
- [ ] Results go in `docs/evidence/PHASE-04.md`.

### Review and checkpoint

- [ ] Review, update plan, evidence, and handoff, stage only phase paths, commit, and verify.

Checkpoint message: `feat: add in-memory state and text-file persistence`

## Phase 5: Feature services

Requirements: FEAT-002, FEAT-004 to FEAT-009 service logic, REQ-030 to REQ-040.
State: Approved, not started

- REQ-030: `BookingService.placeOrder` validates, computes the total, creates a Pending booking, sets the plot Reserved, adds it to the pending queue, pushes an activity entry, saves, and returns the booking.
- REQ-031: `BookingService.placeFamilyDeal` checks D-10, then places one booking per plot sharing the lead's `bundleId`, and returns the `FamilyBundle`.
- REQ-032: `ApprovalService.approveNext` polls the oldest Pending booking, approves it, pushes an activity entry, and saves; `cancelNext` does the same but cancels and frees the plot.
  This is ARCHITECTURE r5 flow 2, split out of `BookingService` as its modularity section suggests.
- REQ-033: `RecordsService` adds, updates, deletes, and cancels bookings, and edits plot status, keeping plot status in step per DATA_MODEL r4 and refusing to set a booked plot to Available.
- REQ-034: `RecordsService.search(text)` uses linear search over ID, buyer, occupant, contact, and plot ID, case-insensitive.
- REQ-035: `RecordsService.findById(id)` sorts a copy by ID with merge sort and uses binary search.
- REQ-036: `RecordsService.sort(field, direction, algorithm)` sorts bookings by buyer name, occupant name, total, date, status, or ID with the chosen algorithm; plots sort by ID, section, or status.
- REQ-037: `WaitlistService.join` adds an entry to the section's queue only when the section is sold out (D-16); `offerNext` polls the front entry for D-15; freeing a plot reports whether that section's waitlist has anyone.
- REQ-038: `ActivityService.undoLast` peeks the newest entry, refuses with a clear error if the record no longer matches `after`, otherwise restores `before` (and plot status per D-14), pops the entry, rebuilds queues, and saves.
- REQ-039: `AnalyticsService` computes, on demand, revenue from Approved and Occupied bookings, occupancy by section, sales by section, add-on popularity, pending count, waitlist count, and the joke metrics.
- REQ-040: `AuthService.login` compares a SHA-256 hash of the entered password with the stored hash and returns a `StaffSession`; logout ends it.

### Tasks

- [ ] Write the services in their feature packages from ARCHITECTURE r5, each taking `CemeteryState`, `DataStore`, and `Clock`.
- [ ] Choose the demo credentials (D-19) and tell Len in chat.
- [ ] Write one check class per service, using `InMemoryDataStore` and a fixed `Clock`, covering each REQ above, including undo of add, update, delete, approve, cancel, and waitlist join, and undo refused after a later change.
- [ ] Write a restart check: act, save, reload into a new state, then undo still works.

### Verification

- [ ] `.\scripts\check.ps1` passes and exits 0.
- [ ] Results go in `docs/evidence/PHASE-05.md`.

### Review and checkpoint

- [ ] Review, update plan, evidence, and handoff, stage only phase paths, commit, and verify.

Checkpoint message: `feat: add booking, approval, records, waitlist, activity, analytics, and auth services`

## Phase 6: UI foundation, kiosk shell, and staff access

Requirements: FEAT-001, FEAT-002, screens S01, S02, S11, S12, S14, S22, S23, S24, S27, REQ-050 to REQ-056.
State: Approved, not started

- REQ-050: The stage is full screen, the full-screen exit key is disabled, and the window close request is consumed.
- REQ-051: A `Navigator` swaps the scene root, and every screen has Back or Home.
- REQ-052: A `Notifier` shows success banners (D-04), error dialogs, and Yes or Cancel confirmations, using the mockup styles.
- REQ-053: The idle timer (D-02) is a `PauseTransition` restarted by a scene-wide input filter.
- REQ-054: The Staff Login link and the secret trigger (D-03) open the same login screen; staff screens refuse to open without a `StaffSession`.
- REQ-055: The staff side menu has Dashboard, Bookings, Plots, Pending Approvals, Waitlists, Activity Log, Logout, and Exit System; Logout and Exit confirm first, and Exit saves before closing.
- REQ-056: The About screen states the student-parody disclaimer, and the attract screen shows it in small text.

### Tasks

- [ ] Write `jollibye.ui.common`: `Navigator`, `Notifier`, `IdleTimer`, `Images`, `Copy` (all pun text in one place), and shared buttons, fields, and banners styled by `jollibye.css`.
- [ ] Write `App` as the composition root: load the store, show the `LoadReport` to staff if it is not empty, and build services.
- [ ] Build S01 Attract, S02 Home, S11 About, S12 Staff Login, and the S14 staff shell with its side menu.
- [ ] Use `byebee-wave.png`, `byebee-celebrate.png`, and `byebee-sorry.png` for welcome, success, and error or empty states.

### Verification

- [ ] `.\scripts\check.ps1` passes and exits 0.
- [ ] `.\scripts\smoke.ps1` exits 0 with the attract screen showing.
- [ ] Pending Len: attract, tap to home, About, Back, Staff Login with a wrong password (error), correct login, logout (confirm), secret trigger, idle return to attract, close button does nothing; screenshot each screen.
- [ ] Results go in `docs/evidence/PHASE-06.md`.

### Review and checkpoint

- [ ] Review, update plan, evidence, and handoff, stage only phase paths, commit, and verify.

Checkpoint message: `feat: add kiosk shell, navigation, notifications, and staff login`

## Phase 7: Kiosk ordering, waitlist, and Family Meal Deal

Requirements: FEAT-003, FEAT-004, FEAT-005 (customer side), FEAT-006, screens S03 to S10, REQ-060 to REQ-064.
State: Approved, not started

- REQ-060: The menu board shows each section's name, starting price, open plot count, and "Sold out" with a Join waitlist button when full.
- REQ-061: The plot map draws each row from its linked list in physical order, colored by status with a legend; only Available plots can be picked.
- REQ-062: The customize screen has every booking field, a live order summary and total, Clear Fields, Back, and Place Order, with field errors shown in place.
- REQ-063: Order confirmation reviews the order; the receipt shows the order number, "Order up!", and "Please pay at the front counter."
- REQ-064: The waitlist form joins the section's queue and shows the `W-` number and place in line; the Family Meal Deal builder picks adjacent plots per D-10 and shows the recursive total and plot count.

### Tasks

- [ ] Build S03 to S10 as small components per ARCHITECTURE r5 (for example `PlotSummaryPanel`, `CustomizationForm`, `PricePanel`).

### Verification

- [ ] `.\scripts\check.ps1` passes and exits 0.
- [ ] `.\scripts\smoke.ps1` exits 0.
- [ ] Pending Len: a full order to receipt; a blank-field error; a `|` in a name; Clear Fields; join the `SUNR` waitlist; a 4-plot Family Meal Deal; restart and confirm the orders are still there; screenshot each screen.
- [ ] Results go in `docs/evidence/PHASE-07.md`.

### Review and checkpoint

- [ ] Review, update plan, evidence, and handoff, stage only phase paths, commit, and verify.

Checkpoint message: `feat: add kiosk ordering, waitlist, and family meal deal screens`

## Phase 8: Staff back office

Requirements: FEAT-005 (staff side), FEAT-007, FEAT-008, FEAT-009, screens S13, S15 to S21, S25, S26, REQ-070 to REQ-075.
State: Approved, not started

- REQ-070: The dashboard shows the analytics from REQ-039 with built-in pie, bar, and line charts labeled per D-18.
- REQ-071: Bookings records show a `TableView` with header sorting turned off, a search bar, a sort control (field, direction, algorithm), a find-by-ID box using binary search, and Add, View, Update, Delete, and Clear Fields; the table shows a copy of the results.
- REQ-072: Plots records show plots by section, row, and position with search, sort, and status editing.
- REQ-073: Pending Approvals list the queue in arrival order with the next booking highlighted, and Approve Next and Cancel Next.
- REQ-074: Waitlists show each section's queue in arrival order with Offer freed plot per D-15.
- REQ-075: The Activity Log lists entries newest first with Undo Last Action, and shows the refusal from REQ-038 when undo is not allowed.

### Tasks

- [ ] Build S13, S15 to S21 as small components; reuse the booking form between Add and Update.
- [ ] Show the algorithm used and the time taken in the status line after each sort and search, to support the presentation.

### Verification

- [ ] `.\scripts\check.ps1` passes and exits 0.
- [ ] `.\scripts\smoke.ps1` exits 0.
- [ ] Pending Len: Add, View, Update, Delete (confirm), Search, Sort with both algorithms both directions, find by ID, approve next, cancel next, offer a freed plot, undo, undo refused, and field validation states; screenshot each screen.
- [ ] Results go in `docs/evidence/PHASE-08.md`.

### Review and checkpoint

- [ ] Review, update plan, evidence, and handoff, stage only phase paths, commit, and verify.

Checkpoint message: `feat: add staff dashboard, records, queues, and activity log`

## Phase 9: Release build and full walkthrough

Requirements: all brief requirements in OVERVIEW r5, evidence in CONSTRAINTS r8.
State: Approved, not started

### Tasks

- [ ] Add `scripts/package.ps1`, which compiles `src\main\java`, copies `src\main\resources`, and runs `jar --create --file out\jollibye.jar --main-class jollibye.Launcher` over the result.
- [ ] Copy `out\jollibye.jar` to a fresh temporary folder and run the smoke check against `java -jar jollibye.jar` there.
- [ ] Write `docs/evidence/WALKTHROUGH.md` with one row per course requirement in OVERVIEW r5: the screen or class that shows it, the automated check that covers it, and a "Pending Len" result column for the live walkthrough.
- [ ] List every screen and dialog S01 to S27 with the class that builds it and a screenshot column marked "Pending Len" for `docs/evidence/screenshots/` at 1920 by 1080.
- [ ] Point the close-and-reopen requirement at the phase 5 restart check, and add the UI close-and-reopen walk to the pending-Len list.
- [ ] Pending Len: build the IntelliJ artifact with Build > Build Artifacts, run the walkthrough, capture screenshots, and report visual defects for Gemini to fix; pixel issues count as defects.

### Verification

- [ ] `.\scripts\check.ps1` passes and exits 0.
- [ ] `.\scripts\package.ps1` exits 0, and the jar smoke run from a fresh folder exits 0 and creates no error output.
- [ ] `docs/evidence/WALKTHROUGH.md` lists every requirement and every screen, with automated results filled in and live results marked pending Len.

### Review and checkpoint

- [ ] Review, update plan, evidence, and handoff, stage only phase paths, commit, and verify.

Checkpoint message: `chore: build release jar and record full walkthrough evidence`

## Phase 10: Course deliverables and teammate guide

Requirements: CONSTRAINTS r8 course deliverables.
State: Approved, not started

### Tasks

- [ ] Write `docs/deliverables/DOCUMENTATION.md` with the nine required sections in CONSTRAINTS r8 order, citing real class and file paths, with a marked placeholder for each screenshot Len captures.
- [ ] Write `docs/deliverables/PRESENTATION.md`, one heading per slide with its talking points and the demo step it shows, covering every presentation item in CONSTRAINTS r8.
- [ ] Finish `docs/team/TEAM_GUIDE.md`: replace planned paths with real ones and leave names and speaking parts as placeholders for Len; describe parts neutrally.
- [ ] Write the demo data reset step: delete `data/` before the demo to start from seed data.
- [ ] Pending Len: export the documentation to PDF, build the PowerPoint from the slide outline, insert screenshots, and fill in names and speaking parts.

### Verification

- [ ] Each of the nine documentation sections exists in order, and every class or file path it names exists in the repository.
- [ ] Every presentation item from the brief maps to a slide heading and a demo step.
- [ ] `.\scripts\check.ps1` still passes and exits 0.

### Review and checkpoint

- [ ] Review, update plan and handoff, stage only phase paths, commit, and verify.

Checkpoint message: `docs: add project documentation, presentation, and team guide`

## Recovery

Follow project `AGENTS.md` for the three-attempt limit and immediate blockers.
Record unresolved work and attempt counts in `HANDOFF.md`.
Interrupted or failing work remains uncommitted and the phase remains incomplete.
