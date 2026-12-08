# Current handoff

Created: 2026-11-25T09:50:00+08:00
Updated: 2026-12-07T10:51:45+08:00
State: QA_FIX_PLAN r1 Phases 1 to 4 complete on branch claude/project-thread-ll0hn5; awaiting Len manual check and merge decision
Feature: FEAT-001 to FEAT-010, all features in one plan
Implementing agent: Gemini

## Read first

Read these in order, then inspect actual Git status before acting; prior chat memory is not authoritative.

1. [AGENTS.md](AGENTS.md) and [GEMINI.md](GEMINI.md) for the workflow rules.
2. [docs/SPEC_INDEX.md](docs/SPEC_INDEX.md) for every current document.
3. [docs/product/OVERVIEW.md](docs/product/OVERVIEW.md) r5, [CONSTRAINTS.md](docs/product/CONSTRAINTS.md) r8, [DATA_MODEL.md](docs/product/DATA_MODEL.md) r4, and [ARCHITECTURE.md](docs/product/ARCHITECTURE.md) r5.
4. [docs/plans/IMPLEMENTATION_PLAN.md](docs/plans/IMPLEMENTATION_PLAN.md) r2, the single plan for all features, especially "Execution by Gemini" and "Architecture guardrails".
5. [docs/plans/QA_FIX_PLAN.md](docs/plans/QA_FIX_PLAN.md) r1, the current work, and the findings it fixes in [docs/reviews/QA_FINAL_USER_TEST.md](docs/reviews/QA_FINAL_USER_TEST.md).
6. [docs/design/DESIGN_HANDOFF.md](docs/design/DESIGN_HANDOFF.md) for what each screen S01 to S27 shows, [docs/design/KIOSK_REDESIGN.md](docs/design/KIOSK_REDESIGN.md) r1 for the approved kiosk layout redesign and custom components, and `src/main/resources/jollibye/jollibye.css` for the style classes.

Useful skills in `.agents/skills/`: `implementation-plan`, `clean-code`, `clean-architecture`, `ponytail`, and `code-complete`.
They guide how to write code; they never override the approved documents or this handoff.

## Context

Len is building the project solo because the teammates are not responding.
No work is assigned to teammates; they receive `docs/team/TEAM_GUIDE.md` so they can present and answer questions.
Len agreed on 2026-11-25T09:35:52+08:00 to use one combined implementation plan instead of ten feature specs, and to build at full scope with no cuts.
On 2026-11-25 Len asked for Gemini to run every phase without a stop between phases as long as the checks pass; plan r2 writes that down as rules.

## Approval and allowed work

| Document | Approved revision or commit | Actual Len chat approval reference |
| --- | --- | --- |
| OVERVIEW | r5 | Chat, 2026-11-21T17:11:32+08:00 |
| CONSTRAINTS | r8 | Chat, 2026-11-21T17:11:32+08:00 |
| DATA_MODEL | r4 | Chat, 2026-11-21T17:11:32+08:00 |
| ARCHITECTURE | r5 | Chat, 2026-11-21T17:11:32+08:00 |
| IMPLEMENTATION_PLAN | r2, including D-01 to D-22 and the Gemini execution rules | Chat, 2026-11-25T10:00:27+08:00; outline earlier in chat, 2026-11-25T09:35:52+08:00 |
| KIOSK_REDESIGN | r1, covering five redesigned kiosk screens, kitchen order rail, wreath ribbons, and 4-step Family Meal Deal | Len approval recorded on 2026-12-06 in `docs/design/mockups/GEMINI_PROMPT.md` |
| QA_FIX_PLAN | r1, findings 1 to 21, 23, 24, and 25 of QA_FINAL_USER_TEST.md; findings 22, 26, and 27 excluded | Len in the project thread, 2026-12-07T08:27:43+08:00, asking for a Gemini handoff to fix the QA issues |

Allowed phases: 1 to 10 of IMPLEMENTATION_PLAN r2 (complete), then phases 1 to 4 of QA_FIX_PLAN r1, in order, with no routine stop between them.
A phase may start only after the previous phase's checkpoint commit is confirmed in Git.
Architecture and behavior changes return to Len; this handoff cannot override the linked specs.

## How Gemini works through the phases

For each phase, in order:

1. Reread the phase in the plan and reconcile it with `git status` and `git log --oneline -5`.
2. Implement only that phase's tasks, inside the package rules in "Architecture guardrails".
3. Run `.\scripts\check.ps1`, and from phase 6 on `.\scripts\smoke.ps1`, and fix failures within the three-attempt limit.
4. Review the diff against the plan's "Diff review checklist".
5. Write `docs/evidence/PHASE-NN.md` with the commands run, actual output summary, PH-time timestamps, REQ-to-check mapping, and pending-Len items.
6. Tick the phase's boxes in the plan, set its State to Complete, and update this handoff's progress, checks, and pending-Len list.
7. Stage only the phase's paths by name, inspect `git diff --cached --stat`, commit with the phase's checkpoint message, and confirm the hash with `git log -1 --format=%H`.
8. Start the next phase immediately.

Commit rules: never use `git add -A` or `git add .`, never push, reset, or discard edits, and add no agent co-author line.
Checks that need a person are written as "Not run - pending Len" and never reported as passed.
Stop only for the conditions in the plan's "Stop and report to Len" list, and record the stop here first.

## Progress and working tree

No Java source exists yet.
Planning checkpoint: the commit `docs: approve implementation plan r2 and add Gemini handoff` holds this handoff, the plan, the team guide draft, the index, `src/main/resources/jollibye/jollibye.css`, the PNG images under `src/main/resources/jollibye/images/`, and their SVG sources in `docs/design/art/`.
Confirm it with `git log --oneline -3` before phase 1; phase 1's "commit the planning files first" task is then already done.

The untracked `.idea/` folder is Len's IntelliJ setup; phase 1 reconciles it and must not delete it.

| Phase | State | Checkpoint commit |
| --- | --- | --- |
| 1 Project skeleton and checks | Complete | `chore: set up JavaFX project skeleton and check runner` (`cb5b962`) |
| 2 Search and sort algorithms | Complete | `feat: add hand-written search and sort algorithms` (`823ba49`) |
| 3 Domain model and validation | Complete | `feat: add domain model, catalog, validation, and family bundle recursion` (`77d2294`) |
| 4 State and persistence | Complete | `feat: add in-memory state and text-file persistence` (`6f67668`) |
| 5 Feature services | Complete | `feat: add booking, approval, records, waitlist, activity, analytics, and auth services` (`39b2d28`) |
| 6 UI foundation and staff access | Complete | `feat: add kiosk shell, navigation, notifications, and staff login` (`197b271`) |
| 7 Kiosk ordering | Complete | `feat: add kiosk ordering, waitlist, and family meal deal screens` (`4c193f8`) |
| 8 Staff back office | Complete | `feat: add staff dashboard, records, queues, and activity log` (`12d9afb`) |
| 9 Release build and walkthrough | Complete | `chore: build release jar and record full walkthrough evidence` (`d1dd4f9`) |
| 10 Course deliverables | Complete | `docs: add project documentation, presentation, and team guide` |

## Checks and evidence

- Phase 1 (`docs/evidence/PHASE-01.md`): Liberica Full JDK 21.0.13.1 and `javafx.controls` verified, `.\scripts\check.ps1` passed (1 passed, 0 failed), intentional scratch boundary violation failed with exit 1 as expected, and `.\scripts\smoke.ps1` passed (exit 0).
- Phase 2 (`docs/evidence/PHASE-02.md`): `.\scripts\check.ps1` passed `ArchitectureChecks` and `AlgorithmChecks` (2 passed, 0 failed, zero warnings).
- Phase 3 (`docs/evidence/PHASE-03.md`): `.\scripts\check.ps1` passed 5 checks including `DomainChecks`, `ValidatorChecks`, and `FamilyBundleChecks` (0 failed, zero warnings).
- Phase 4 (`docs/evidence/PHASE-04.md`): `.\scripts\check.ps1` passed 6 checks including `PersistenceChecks` (0 failed, zero warnings).
- Phase 5 (`docs/evidence/PHASE-05.md`): `.\scripts\check.ps1` passed 14 checks covering all feature services and close-and-reopen undo persistence (`RestartChecks`) (0 failed, zero warnings).
- Phase 6 (`docs/evidence/PHASE-06.md`): `.\scripts\check.ps1` passed 15 checks and `.\scripts\smoke.ps1` exited 0 on S01 Attract screen.
- Phase 7 (`docs/evidence/PHASE-07.md`): `.\scripts\check.ps1` passed 15 checks (zero warnings) and `.\scripts\smoke.ps1` exited 0 with S03 to S10 wired.
- Phase 8 (`docs/evidence/PHASE-08.md`): `.\scripts\check.ps1` passed 15 checks (zero warnings) and `.\scripts\smoke.ps1` exited 0 with all staff back-office screens wired.
- Phase 9 (`docs/evidence/PHASE-09.md`, `docs/evidence/WALKTHROUGH.md`): `.\scripts\check.ps1` passed 15 checks, `.\scripts\package.ps1` built `out\jollibye.jar`, and fresh-folder `java -jar jollibye.jar` smoke check passed (exit 0).
- Phase 10 (`docs/evidence/PHASE-10.md`): Verified all 9 sections in `DOCUMENTATION.md`, all cited source paths exist, zero credential/hash leaks, `.\scripts\check.ps1` passed 15 checks, and `.\scripts\smoke.ps1` exited 0.
- Post-phase UI & POS Flow Overhaul (approved in chat on 2026-11-25T13:29:38+08:00): Fixed Modena transparent-ScrollPane white-text bug, scaled responsive CSS tokens for 1280x720 to 1920x1080, rebuilt Kiosk flow into a Jollibee-style guided stepper with visual product cards, pure-Java live `HeadstonePreview`, and non-truncating Order Tray, made all Staff screens responsive, and added `docs/design/PRODUCT_IMAGES.md` for AI product mockups. Verified on 2026-11-25T13:42:13+08:00: `.\scripts\check.ps1` passed 15 checks (0 warnings), `.\scripts\responsive-test.ps1` passed across 1280x720 / 1366x768 / 1920x1080 for all Kiosk and Staff screens, `.\scripts\smoke.ps1` passed (exit 0), and `.\scripts\package.ps1` rebuilt `out\jollibye.jar`.
The PNG art was rendered from the canvas SVGs with headless Chromium at 480 by 500 (Bye-Bee) and 1280 by 420 (logo) and checked by eye.
- 2026-12-05 follow-up on branch `claude/project-thread-8ijody` (Claude Code): restored the check suite after the SQL exporter merge (`3591b70`), polished staff tables, dashboard charts, and kiosk stepper (`2d7a48f`), completed the SQL export and recorded the instructor's SQL approval in CONSTRAINTS r9, OVERVIEW r6, and ARCHITECTURE r6 (`7f04a92`), and added the 15 product images (`268a821`). Verified on 2026-12-05: `.\scripts\check.ps1` passed 16 checks and `.\scriptsesponsive-test.ps1` passed at all three sizes; `schema.sql` plus `jollibye_data.sql` loaded into SQLite with foreign keys on. The release JAR was not rebuilt.
- 2026-12-06 unused-code cleanup (Claude Code, requested by Len in chat after the audit in `docs/reviews/CODEBASE_AUDIT.md`; uncommitted).
  Removed `ProductArtwork` and the image fallbacks that only ran when a bundled PNG was missing; `Images.coverFrame` and `Images.fitFrame` now return an empty frame in that case.
  Removed methods and members with no production caller: `ActivityService.hasEntries` and `clock`, `CemeteryState.hasActivity`, `SqlExporter.outFile`, `TextFileDataStore.dataDir`, `IdleTimer.stop`, `SecretClickTracker.reset`, `Images.exists`, `UiControls.plotStatusBadge` and `bookingStatusBadge`, `LoadReport.warnings`, `seededFiles`, and `addSeededFile`, `Validator.requireNonNegative`, `WaitlistService.hasWaiting`, `RecordsService.search`, `findById`, and `sort`, `FamilyBundle.root`, `PersistenceException(String)`, `Copy.DISCLAIMER_SHORT`, the unread `SectionMetric` and `DashboardMetrics.totalBookings` fields, the CSS classes `.h-display` and `.scrim`, and one unused import.
  Constructors now take only what they use: `ActivityService(state, store)`, `AnalyticsService(state)`, and `AuthService(clock)`.
  Checks that used removed members were moved to the remaining equivalents; `LinearSearch.findFirst` and `BinarySearch.indexOfRecursive` were kept as graded algorithm code.
  Verified on 2026-12-06: the check suite (compiled with Liberica `javac` and run with `jollibye.checks.CheckRunner`) passed 16 checks before and after, and `ResponsiveLayoutTest` passed at all three sizes with product photos and the dashboard confirmed by eye.
  Not run: `.\scripts\smoke.ps1` and `.\scripts\package.ps1`, because launching the app rewrites `backend/jollibye_data.sql`, which already had uncommitted changes; the release JAR was not rebuilt.
- 2026-12-06 Kiosk UI Redesign (`docs/design/KIOSK_REDESIGN.md` r1, approved by Len on 2026-12-06):
  - Docs & mockup sources (`af28a2a`): Recorded approval in `docs/design/KIOSK_REDESIGN.md` r1, added it to `docs/SPEC_INDEX.md`, pointed `HANDOFF.md` at it, and committed `docs/design/mockups/`.
  - Phase 1 (`d0af97a`, `docs/evidence/REDESIGN-01.md`): Added the eight new images under `src/main/resources/jollibye/images/` (wiring only the four chosen constants in `Images.java` with scaled loading), updated `jollibye.css` and `UiControls.java` (96px kiosk header, >= 64px kiosk buttons/chips/cells, staff sizes unchanged, flat numbered-circle stepper with SVGPath checks, dashed sand primary disabled style, unified SVGPath arrows), and redesigned S02 Home (`HomeScreen.java`).
  - Phase 2 (`63ae8be`, `docs/evidence/REDESIGN-02.md`): Redesigned S03 Plot Menu (`PlotMenuScreen.java`, five neighborhoods in one row, growing photos, top-left/bottom-left/bottom-right badges, honey Family Meal Deal tile, responsive detail hiding at height <= 800px) and S04 Plot Map (`PlotMapScreen.java`, stretched 10x6 grid, dashed honey reserved cells, red-ringed selected cell, unselected/selected side panel states); extended `ResponsiveLayoutTest` to verify S04 selected state and save 1366x768 and 1920x1080 previews.
  - Phase 3 (`308d930`, `docs/evidence/REDESIGN-03.md`): Redesigned S05 Build Combo into three non-scrolling columns (`ComboBuilderPane.java`, `AddOnListPane.java`, `WreathRibbonBar.java`, `HeadstonePreview.java`, `PricePanel.java`, `CustomizeOrderScreen.java`, `OrderConfirmScreen.java`) with Direction A wreath ribbons (`ribbon-sash-white.png` / `ribbon-sash-red.png`), five tappable add-on rows with checkboxes, right-aligned Order Tray price column, and zero remaining ASCII `<-` arrows.
  - Phase 4 (`ac19ec8`, `docs/evidence/REDESIGN-04.md`): Redesigned S07 Family Meal Deal (`FamilyDealScreen.java`, `FamilyPlotPickerPane.java`, `OrderRailStrip.java`) into four steps (`Pick Plots`, `Build Combo`, `Family Details`, `Review`) with Direction B Kitchen order rail (`order-rail.png`, `order-ticket-blank.png`, `HEAD`/`TAIL` tags, rotated `TAKEN`/`ON HOLD`/`OPEN`/`YOURS` stamps) built directly from each row's `LinkedList<Plot>` walk.
  - Release build verification on 2026-12-06T13:00:59+08:00: `.\scripts\check.ps1` passed 16 checks (zero warnings), `.\scripts\responsive-test.ps1` passed across 1280x720, 1366x768, and 1920x1080, `.\scripts\package.ps1` rebuilt `out\jollibye.jar` (local, git-ignored), and `.\scripts\smoke.ps1` confirmed `java -jar jollibye.jar` ran 10 seconds with zero stderr exceptions from a temporary copy folder without modifying `data\` or `backend\jollibye_data.sql`.

- 2026-12-07 final QA user test (Claude Code, `docs/reviews/QA_FINAL_USER_TEST.md`): every customer and staff flow completed at 1920x1080, 1366x768, and 1536x864 with correct totals; 27 findings ranked, 2 High (Edit Order wipes the order; S08 Confirm below the fold at 1366x768).
  Tested against the release JAR and Windows zip from scratch copies of `data/` and `backend/`; the repository's data files were not touched.
- 2026-12-07T08:40:38+08:00 QA Fix Phase 1 (`docs/evidence/QA-FIX-01.md`): `Navigator` now stores live `Parent` nodes in history for `back()` (Findings 1, 23) and `OrderConfirmScreen` places `Edit Order`, `Grand Total`, and `Confirm & Place Order` in a fixed footer bar outside the `ScrollPane` (Finding 2). `.\scripts\check.ps1` passed 16 checks with zero warnings, `.\scripts\responsive-test.ps1` passed across 1280x720, 1366x768, and 1920x1080 including the S08 Confirm bounds check with all 5 add-ons, and temporary-copy verification confirmed single-plot and Family Meal Deal state survives Back and Edit Order.
- 2026-12-07T08:54:21+08:00 QA Fix Phase 2 (`docs/evidence/QA-FIX-02.md`): fixed Findings 3, 4, 5, 6, 8, 10, 11, 12, 13, 16, 17, 20, 24, and 25 across kiosk forms, banners, Plot Menu, Plot Map, Order Tray, Order Rail, Review, and Receipt while keeping the recursion note verbatim. `.\scripts\check.ps1` passed 16 checks with zero warnings, `.\scripts\responsive-test.ps1` passed across all 3 viewports including kiosk primary-button no-ellipsis checks, and temporary-copy verification (`Phase2Verify`) passed at 1366x768 and 1920x1080.
- 2026-12-07T08:58:42+08:00 QA Fix Phase 3 (`docs/evidence/QA-FIX-03.md`): fixed Findings 7, 9, 14, 15, 18, 19, and 21 across Staff Login, Dashboard KPI grid, segmented toggles and sidebar CSS, Bookings/Plots search hints, `µs` timing labels, Waitlists disabled offer button, error alert header graphic, and About team credits. `.\scripts\check.ps1` passed 16 checks with zero warnings, `.\scripts\responsive-test.ps1` passed across all 3 viewports, and temporary-copy verification (`Phase3Verify`) passed at 1366x768 and 1920x1080.
- 2026-12-07T09:01:50+08:00 QA Fix Phase 4 (`docs/evidence/QA-FIX-04.md`): ran `.\scripts\check.ps1` (16 passed, 0 failed, zero warnings), `.\scripts\responsive-test.ps1` (passed across 1280x720, 1366x768, and 1920x1080), `.\scripts\package.ps1` (`out\jollibye.jar`, 22,330,585 bytes), copied the JAR into `out\windows\dist\Jollibye\app\jollibye.jar` and rebuilt `out\windows\Jollibye-Windows.zip` (65,089,240 bytes) with an empty `Jollibye\backend\` directory, confirmed unzipped `Jollibye.exe` ran 10 seconds cleanly in a temp directory, and confirmed `.\scripts\smoke.ps1` passed 10 seconds on a temp JAR copy.

- 2026-12-08T21:50:00+08:00 Data folder fix (`docs/evidence/DATA-HOME-FIX.md`): `data` and `backend` now resolve next to the JAR or `Jollibye.exe` (fallback `%USERPROFILE%\Jollibye`), not the working directory, and are seeded on first start. `.\scripts\check.ps1` passed 17 checks; JAR and Windows zip rebuilt and copied to `Jollibye-Submission`; launches from System32 and another folder verified.
## QA fix progress

| QA_FIX_PLAN phase | State | Checkpoint commit |
| --- | --- | --- |
| 1 Edit Order keeps the order, Review fits the screen | Complete | `fix: keep kiosk order state on back and keep the review button on screen` (`71627fc`) |
| 2 Kiosk ordering fixes | Complete | `fix: tidy kiosk validation, order tray, review, receipt, and banners from final QA` (`abfbf8d`) |
| 3 Staff back-office fixes and About credits | Complete | `fix: tidy staff login, dashboard, records toolbars, and about credits from final QA` (`cb4acad`) |
| 4 Release build and final check | Complete | `chore: rebuild release jar and windows zip after final QA fixes` |

## Pending Len checks

Gemini adds each check that needs a person here, with its phase and evidence file.

- Phase 1 (`docs/evidence/PHASE-01.md`): Open the project in IntelliJ IDEA and confirm SDK `liberica-21` resolves.
- Phase 1 (`docs/evidence/PHASE-01.md`): Run `.\scripts\run.ps1`, confirm the full-screen window shows the logo cleanly, and take a screenshot.
- Phase 6 (`docs/evidence/PHASE-06.md`): Walk through S01 Attract, S02 Home, S11 About, Back, S12 Staff Login (wrong password + valid login), S14 Staff menu, Logout confirm, secret triggers (5 logo clicks / `Ctrl+Shift+A`), 60s idle return, verify window close button does nothing, and screenshot each screen.
- Phase 7 (`docs/evidence/PHASE-07.md`): Complete a full kiosk order to receipt, test blank-field and `|` validation errors, test Clear Fields, join `SUNR` waitlist, place a 4-plot Family Meal Deal, restart to confirm persistence, and screenshot S03 to S10.
- Phase 8 (`docs/evidence/PHASE-08.md`): Exercise staff S13 Dashboard, S15/S16 Bookings CRUD + search + Merge/Insertion Sort + binary Find by ID, S17/S25 form validation, S18 Plots status edit, S19 Pending Approvals, S20 Waitlists Offer freed plot, S21/S26 Activity Log Undo and Undo refused, and screenshot each screen.
- Phase 9 (`docs/evidence/PHASE-09.md`, `docs/evidence/WALKTHROUGH.md`): Build the IntelliJ JAR artifact (`Build > Build Artifacts`), run the full live walkthrough including the UI close-and-reopen check, capture S01 to S27 screenshots at 1920 by 1080 into `docs/evidence/screenshots/`, and note any visual defects.
- Phase 10 (`docs/evidence/PHASE-10.md`): Insert screenshots and team names into `docs/deliverables/DOCUMENTATION.md` and export to PDF; build the PowerPoint from `docs/deliverables/PRESENTATION.md`; fill presenter assignments in `docs/team/TEAM_GUIDE.md`.
- Redesign walkthrough (`docs/evidence/REDESIGN-01.md` to `REDESIGN-04.md`): Run `java -jar out\jollibye.jar` live and test clicking through S02 Home, S03 Plot Menu filters and Family Meal Deal tile, S04 Plot Map selection/re-selection, S05 wreath ribbon picks (red sash transition) and add-on row toggles, and S07 four-step Family Meal Deal with the Kitchen order rail.
- Final QA fixes (`docs/evidence/QA-FIX-01.md` to `QA-FIX-04.md`): Run the rebuilt `Jollibye.exe` once from `out\windows\dist\Jollibye\Jollibye.exe` (or unzip `out\windows\Jollibye-Windows.zip` into a scratch folder), verify Back from Build Combo keeps the Plot Map pick, Edit Order on S08 keeps single-plot and Family Deal state, S08 Review footer and breakdown stay visible without scrolling at your display resolution, S09 receipt shows occupants, add-ons, and the recursion sentence, banners push content down without covering controls and dismiss on navigation, wrong Staff Login shows a single inline password error, Dashboard KPI cards fill the row/grid evenly, Bookings/Plots search hints and `µs` timings read cleanly, Waitlists disables Offer Freed Plot when `SUNR` has no freed plots, and About shows the Team block; then retake any changed documentation screenshots and decide whether to merge `claude/project-thread-ll0hn5` into `main`.

## Blockers and attempts

| Problem | Fix-and-check attempts used (maximum 3) | Changes tried and observed result | Required decision or access |
| --- | --- | --- | --- |
| None currently active | 0 | Liberica Full JDK 21 installed and verified on 2026-11-25T10:30:05+08:00 | None |

Do not reset a count on a new session or silently reinterpret a failed check as passing.

## Next action

The `chore: track Impeccable tooling and configuration` checkpoint records the existing Impeccable setup on this branch.
PowerShell parsed all four JSON configuration files, and `bash -n` passed for both POSIX launchers.
The staged whitespace check reported existing whitespace in three vendored reference documents in each copy, and the vendored content was preserved.
The build-generated manifest and local SQL export remain uncommitted.

QA_FIX_PLAN r1 Phases 1 to 4 are complete on branch `claude/project-thread-ll0hn5`, with `out\jollibye.jar` and `out\windows\Jollibye-Windows.zip` rebuilt and verified.
Len runs the rebuilt `Jollibye.exe` once by hand, retakes any documentation screenshots that changed, and decides whether to merge into `main` (and remember pending items 26/27 from `QA_FINAL_USER_TEST.md` remain intentionally out of scope of `QA_FIX_PLAN` r1).
