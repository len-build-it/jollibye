# QA Fix Phase 3 evidence: Staff back-office fixes and About credits

Created: 2026-12-07T08:58:42+08:00
Updated: 2026-12-07T08:58:42+08:00
Plan: [../plans/QA_FIX_PLAN.md](../plans/QA_FIX_PLAN.md) r1, Phase 3
Findings fixed: 7, 9, 14, 15, 18, 19, 21 (from [../reviews/QA_FINAL_USER_TEST.md](../reviews/QA_FINAL_USER_TEST.md))

## Commands and actual results

| Timestamp (+08:00) | Command | Result | Summary |
| --- | --- | --- | --- |
| 2026-12-07T08:57:50+08:00 | `.\scripts\check.ps1` | Pass (exit 0) | All 16 check suites passed with zero `[WARN]` file-size lines, including the new `µs` formatting check in `RecordsServiceChecks`. |
| 2026-12-07T08:58:13+08:00 | `.\scripts\responsive-test.ps1` | Pass (exit 0) | All Kiosk and Staff screens passed at 1280x720, 1366x768, and 1920x1080. |
| 2026-12-07T08:58:42+08:00 | Temporary copy `Phase3Verify` (`%TEMP%\jollibye-qa-p3`) | Pass (exit 0) | Verified wrong-password and valid staff login, Dashboard 1920x1080 and 1366x768 KPI grids, Bookings and Plots hints/toggles/`µs`, Waitlists disabled offer button, and About team credits. |

## Finding-to-verification mapping

| Finding | Fix summary | Verification |
| --- | --- | --- |
| 7 | `StaffLoginScreen` shows only the single inline error under the password field on invalid credentials, removing the extra modal alert and duplicate username error. | `Phase3Verify` confirmed 1 inline error label and zero modal dialogs (`P3-S12-StaffLoginWrong-1920x1080.png`). |
| 9 | `DashboardView` replaces `FlowPane` with a responsive `GridPane` of 6 growing columns at content width `>= 1300px` and 3 equal columns (2 even rows) below `1300px`. | `Phase3Verify` verified 6 columns at 1920x1080 and 3 columns at 1366x768 (`P3-S13-Dashboard-1920x1080.png`, `P3-S13-Dashboard-1366x768.png`). |
| 14 | `jollibye.css` locks `.segmented .toggle-button` height to 34px (replacing the selected dropshadow with a crisp border inset) and sets `-fx-background-insets: 0` and fixed 42px height on `.side-menu .button`. | `Phase3Verify` verified toggle and sidebar button heights remained constant across selection changes (`P3-S15-Bookings-1366x768.png`). |
| 15 | `BookingsView` and `PlotsView` shorten search/find hints and widen fields (`340px`/`185px` and `310px`/`235px`) so hints do not truncate at 1366x768. | `Phase3Verify` (`P3-S15-Bookings-1366x768.png`, `P3-S18-Plots-1366x768.png`). |
| 18 | `TimedResult.formattedDuration` formats sub-millisecond durations with `µs` (`\u00B5s`); `RecordsServiceChecks` asserts `"441.3 µs"`. | `RecordsServiceChecks` and `Phase3Verify` (`P3-S15-Bookings-1366x768.png`, `P3-S18-Plots-1366x768.png`). |
| 19 | `WaitlistsView` disables `"Offer Freed Plot to Next Guest"` when `openPlots.isEmpty()`, `jollibye.css` fixes `.staff .button.btn-primary:disabled` colors so it renders in muted sand, and `Notifier.configureAlert` sets `setGraphic(null)` on `ERROR` alerts. | `Phase3Verify` (`P3-S20-Waitlists-1366x768.png`). |
| 21 | `AboutScreen` adds a `"Team"` section below a separator listing all 5 members and neutral roles from `docs/deliverables/DOCUMENTATION.md`. | `Phase3Verify` (`P3-S11-About-1920x1080.png`). |

## Screenshots captured

- `docs/evidence/qa-fix/P3-S11-About-1920x1080.png`
- `docs/evidence/qa-fix/P3-S12-StaffLoginWrong-1920x1080.png`
- `docs/evidence/qa-fix/P3-S13-Dashboard-1920x1080.png`
- `docs/evidence/qa-fix/P3-S13-Dashboard-1366x768.png`
- `docs/evidence/qa-fix/P3-S15-Bookings-1366x768.png`
- `docs/evidence/qa-fix/P3-S18-Plots-1366x768.png`
- `docs/evidence/qa-fix/P3-S20-Waitlists-1366x768.png`

## Diff review

- Zero new dependencies, zero `List.sort` calls, zero credentials or hashes recorded in code or evidence.
- All Java files remain under 300 lines with zero warnings from `ArchitectureChecks`.
- Pending Len: spot-check staff login, dashboard KPI row, Bookings/Plots toolbars, Waitlists button disablement, and About credits by hand on the rebuilt executable after Phase 4.
