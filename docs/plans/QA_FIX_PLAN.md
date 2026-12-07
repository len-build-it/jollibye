# Implementation Plan: Final QA fixes

Created: 2026-12-07T08:40:00+08:00
Updated: 2026-12-07T08:58:42+08:00
Revision: 1
Status: Approved
Source of findings: [../reviews/QA_FINAL_USER_TEST.md](../reviews/QA_FINAL_USER_TEST.md), with screenshots in `docs/reviews/qa-final-2026-12-07/`.
Approved baseline and architecture revisions: OVERVIEW r6, CONSTRAINTS r9, DATA_MODEL r4, ARCHITECTURE r6, IMPLEMENTATION_PLAN r2, KIOSK_REDESIGN r1.
Len's chat approval: Len asked in the project thread on 2026-12-07T08:27:43+08:00 for a Gemini handoff "to fix the issues" in the QA report.
That message approves fixing the in-scope findings below; the out-of-scope items stay as they are unless Len approves them separately.
Target branch: `claude/project-thread-ll0hn5`, created from `claude/project-thread-8ijody` at `818bdaa`.

## Scope

The finding numbers below match `QA_FINAL_USER_TEST.md`.
In scope: findings 1 to 21, 23, 24, and 25.
Out of scope, do not implement:

- Finding 22 (idle "Still there?" warning), because D-02 in IMPLEMENTATION_PLAN r2 approved a silent 60-second return and a warning is new behavior.
- Finding 26 (instructor README and plain-JDK JAR note), because it is already on Len's pending list.
- Finding 27 (Attract photo banding), because new art comes from Len.

Keep the recursion sentence on the Family Meal Deal receipt, because it is the visible evidence for the graded recursion requirement.
Do not add dependencies, change the data files' formats, or change prices, discounts, or validation rules.
Preserve the existing uncommitted edits to `META-INF/MANIFEST.MF` and `backend/jollibye_data.sql`; never stage them.
Launching the app rewrites `backend/jollibye_data.sql`, so run the app only from a temporary copy folder, as `.\scripts\smoke.ps1 -JarPath <copy>` does.

## Phase 1: Edit Order keeps the order, and Review fits the screen

Findings: 1, 2, 23.
State: Complete

### Tasks

- [x] Make Back and Edit Order return to the same live screen instead of rebuilding it.
  Today `Navigator.back()` pops a `Supplier<Parent>` and calls `get()`, so `CustomizeOrderScreen` and `FamilyDealScreen` come back empty.
  Preferred fix: keep the previous screen's `Parent` in `Navigator`'s history (for example a `Deque<Parent>` alongside or instead of the factories) and show it again on `back()`.
  Before changing it, check every `push` caller (About, Plot Menu, Plot Map, Customize, Family Deal, Waitlist, Staff Login, Order Confirm) and confirm that restoring the old node is correct for each; `showRoot` must still clear history.
- [x] Confirm that Edit Order from S08 returns to the step the customer left (Guest Details or Family Details) with headstone, epitaph, ribbon, add-ons, plots, and typed fields intact.
- [x] Confirm that Back from Build Combo to the Plot Map keeps the selected plot (finding 23).
- [x] Rework the S08 `OrderConfirmScreen` layout so the Grand Total, Edit Order, and Confirm & Place Order stay visible without scrolling at 1280x720 and 1366x768, with all seven add-ons selected.
  Acceptable approaches: a fixed footer bar holding the total and both buttons below the scrolling details, or a two-column layout at heights of 800px or less.
- [x] Extend `ResponsiveLayoutTest` so S08 with seven add-ons fails if the Confirm button's bounds fall outside the viewport at any of the three sizes.

### Verification

- [x] `.\scripts\check.ps1` passes all 16 checks with zero warnings.
- [x] `.\scripts\responsive-test.ps1` passes at 1280x720, 1366x768, and 1920x1080, including the new S08 check.
- [x] Reproduce findings 1 and 23 in the running app from a temporary copy folder and record that the state now survives.
- [x] Evidence in `docs/evidence/QA-FIX-01.md` with commands, results, PH-time timestamps, and screenshots.

### Review and checkpoint

- [x] Review correctness, scope, and unrelated changes against the "Diff review checklist" in IMPLEMENTATION_PLAN r2.
- [x] Update this plan, the evidence file, and `HANDOFF.md`.
- [x] Stage only this phase's paths by name and inspect `git diff --cached --stat`.
- [x] Commit and confirm the hash with `git log -1 --format=%H`.

Checkpoint message: `fix: keep kiosk order state on back and keep the review button on screen`

## Phase 2: Kiosk ordering fixes

Findings: 3, 4, 5, 6, 8, 10, 11, 12, 13, 16, 17, 20, 24, 25.
State: Complete

### Tasks

- [x] Finding 3: in `FamilyDealScreen.parseOccupants`, refuse more names than chosen plots with an inline field error ("You entered 4 names for 3 plots.") instead of dropping the extras.
- [x] Finding 4: when no adjacent run exists, the Order Tray shows no plot price, discount, or total; show "No plots selected" and a zero or blank total.
- [x] Finding 5: make the S04 button fit at 1366x768 without an ellipsis, for example the shorter label "Build Combo" or a smaller arrow gap; apply the same rule to every kiosk primary button.
- [x] Finding 6: stop banners covering content.
  In `Notifier`, place banners so they do not hide the stepper, the receipt or ticket card, or staff toolbars (for example below the kiosk top bar with the page content pushed down, or bottom-center), and dismiss the success banner when the screen changes.
- [x] Finding 8: add an itemized price breakdown to S08 that matches the Order Tray lines, including "x3" multipliers on Family Meal Deal headstone and add-ons.
- [x] Finding 10: label the single-plot field "Occupant Name (required)".
- [x] Finding 11: make the "To be determined" button at least 64px tall on kiosk screens, as KIOSK_REDESIGN r1 requires.
- [x] Finding 12: give every S03 card the same photo height so titles and prices line up at 1920x1080.
- [x] Finding 13: make the "Reserved" legend badge the same height as the others, and use one word for this status on the Plot Map and the order rail (keep the plot status value unchanged; only the shown label changes).
- [x] Finding 16: cap the Guest Details and Family Details input width (around 720px) so the form does not stretch across 1920px.
- [x] Finding 17: list add-ons and occupant names on the S09 receipt; keep the recursion sentence.
- [x] Finding 20: show "None" consistently for an empty epitaph and empty add-ons on S08.
- [x] Finding 24: reserve the epitaph error line's space so the field and help text do not move when the error appears.
- [x] Finding 25: restrict contact number fields to digits and spaces with a `TextFormatter`; keep the existing validator.

### Verification

- [x] `.\scripts\check.ps1` and `.\scripts\responsive-test.ps1` pass.
- [x] From a temporary copy folder, place one single-plot order and one 3-plot Family Meal Deal and check each fix by eye at 1366x768 and 1920x1080.
- [x] Evidence in `docs/evidence/QA-FIX-02.md` with screenshots of S04, S05, S07 steps 1 and 3, S08, and S09.

### Review and checkpoint

- [x] Same gates as Phase 1.

Checkpoint message: `fix: tidy kiosk validation, order tray, review, receipt, and banners from final QA`

## Phase 3: Staff back-office fixes and About credits

Findings: 7, 9, 14, 15, 18, 19, 21.
State: Complete

### Tasks

- [x] Finding 7: on a wrong staff password, show one message: keep the inline error under the password field and remove the extra modal dialog and duplicate username error.
- [x] Finding 9: make the six dashboard KPI cards fill the row evenly at 1920x1080 (for example a `GridPane` or `HBox` with equal growing columns) and wrap to two even rows of three at 1366x768 and below.
- [x] Finding 14: give the staff sort toggles one fixed height whether selected or not, and stop the active sidebar button shifting by 1px.
- [x] Finding 15: widen the Bookings and Plots search fields or shorten their hints so the hint text is not cut off at 1366x768.
- [x] Finding 18: change `TimedResult` to print "µs" instead of "us".
- [x] Finding 19: disable "Offer Freed Plot to Next Guest" when no freed plot is listed, and remove or replace the red X header graphic on alert dialogs so it does not look like a close button.
- [x] Finding 21: add a "Team" block to S11 About with the five member names and roles from the team table in `docs/deliverables/DOCUMENTATION.md`, described neutrally.

### Verification

- [x] `.\scripts\check.ps1` and `.\scripts\responsive-test.ps1` pass.
- [x] From a temporary copy folder, log in with a wrong then the right password, view the Dashboard, Bookings, Plots, and Waitlists at 1366x768 and 1920x1080, and record screenshots.
- [x] Evidence in `docs/evidence/QA-FIX-03.md`.

### Review and checkpoint

- [x] Same gates as Phase 1.

Checkpoint message: `fix: tidy staff login, dashboard, records toolbars, and about credits from final QA`

## Phase 4: Release build and final check

State: Approved

### Tasks

- [ ] Run `.\scripts\package.ps1` to rebuild `out\jollibye.jar`.
- [ ] Copy the new JAR to `out\windows\dist\Jollibye\app\jollibye.jar`, then rebuild `out\windows\Jollibye-Windows.zip` from `out\windows\dist\Jollibye` with an empty `backend` folder, as the current zip is laid out.
- [ ] Unzip into a temporary folder, start `Jollibye.exe`, confirm it stays running for 10 seconds with no errors, then stop it.
- [ ] Rerun `.\scripts\smoke.ps1 -JarPath <temporary copy of the JAR>`.

### Verification

- [ ] Evidence in `docs/evidence/QA-FIX-04.md` with commands, results, and the zip size and timestamp.
- [ ] `HANDOFF.md` lists what Len still needs to check by hand.

### Review and checkpoint

- [ ] Same gates as Phase 1; `out/` is git-ignored, so this commit holds only the evidence and handoff updates.

Checkpoint message: `chore: rebuild release jar and windows zip after final QA fixes`

## Recovery

Follow project `AGENTS.md` for the three-attempt limit and immediate blockers.
Record unresolved work and attempt counts in `HANDOFF.md`.
Interrupted or failing work remains uncommitted and the phase remains incomplete.
If a fix needs an architecture change beyond `Navigator` keeping live screens, stop and report to Len.
