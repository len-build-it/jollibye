# Full walkthrough and requirement evidence: Jollibye

Created: 2026-11-25T11:01:00+08:00
Updated: 2026-11-25T11:01:00+08:00
Phase: 9
Plan: docs/plans/IMPLEMENTATION_PLAN.md r2
Baseline: OVERVIEW r5, CONSTRAINTS r8, DATA_MODEL r4, ARCHITECTURE r5

## Automated verification summary

| Timestamp (+08:00) | Command | Result |
| --- | --- | --- |
| 2026-11-25T11:00:25+08:00 | `.\scripts\check.ps1` | Pass (exit 0; 15/15 check suites passed, zero file-size warnings). |
| 2026-11-25T11:00:32+08:00 | `.\scripts\package.ps1` | Pass (exit 0; packaged `out\jollibye.jar` with `Main-Class: jollibye.Launcher`). |
| 2026-11-25T11:00:50+08:00 | `.\scripts\smoke.ps1 -JarPath <temp>\jollibye.jar -WorkingDir <temp>` | Pass (exit 0; JAR launched from fresh temp directory and stayed running 10 seconds with zero stderr exceptions). |

## Course requirement coverage (OVERVIEW r5)

| Brief requirement | Screen / class | Automated check | Live walkthrough result |
| --- | --- | --- | --- |
| Login Page | `jollibye.ui.staff.StaffLoginScreen` (S12), `jollibye.auth.AuthService` | `AuthServiceChecks`, `UiCommonChecks` | Not run - pending Len |
| Dashboard | `jollibye.ui.staff.DashboardView` (S13), `jollibye.ui.kiosk.HomeScreen` (S02) | `AnalyticsServiceChecks` | Not run - pending Len |
| Navigation Menu | `HomeScreen` (S02) kiosk tiles, `jollibye.ui.staff.StaffShell` (S14) side menu | `ArchitectureChecks` | Not run - pending Len |
| Input Forms | `CustomizationForm` (S05/S06), `WaitlistScreen` (S10), `StaffBookingForm` (S17) | `ValidatorChecks`, `BookingServiceChecks`, `RecordsServiceChecks` | Not run - pending Len |
| Data Table | `BookingsView` (S15), `PlotsView` (S18), `PendingApprovalsView` (S19), `WaitlistsView` (S20), `ActivityLogView` (S21) | `RecordsServiceChecks`, `StaffTables` (`setSortable(false)`) | Not run - pending Len |
| Search Bar | `BookingsView` (S15), `PlotsView` (S18) | `AlgorithmChecks`, `RecordsServiceChecks` | Not run - pending Len |
| Sorting Option | `BookingsView` (S16), `PlotsView` (S18), `StaffTables` segmented controls | `AlgorithmChecks`, `RecordsServiceChecks` | Not run - pending Len |
| Buttons for Add, Update, Delete, and others | `BookingsView`, `CustomizeOrderScreen`, `PendingApprovalsView`, `WaitlistsView`, `ActivityLogView` | `BookingServiceChecks`, `ApprovalServiceChecks`, `RecordsServiceChecks`, `ActivityServiceChecks` | Not run - pending Len |
| Notifications | `jollibye.ui.common.Notifier` (S22 success banner, S23 error dialog, S24 confirmation) | `ArchitectureChecks` | Not run - pending Len |
| Add, View, Update, Delete, Search, Sort | `jollibye.records.RecordsService`, `BookingsView`, `StaffBookingForm` | `RecordsServiceChecks` | Not run - pending Len |
| Clear Fields | `CustomizeOrderScreen`, `FamilyDealScreen`, `WaitlistScreen`, `StaffBookingForm`, `BookingsView`, `PlotsView` | `ArchitectureChecks` | Not run - pending Len |
| Exit System | `StaffShell.handleExit` (confirmed, staff-only, saves before exit; `App` consumes close button) | `ArchitectureChecks`, `smoke.ps1` | Not run - pending Len |
| ArrayList | `jollibye.store.CemeteryState` (`sections`, `plots`, `bookings`, `waitlistEntries`) | `PersistenceChecks` | Not run - pending Len |
| Linked List | `CemeteryState.rowsBySection` (`LinkedList<Plot>` per row), `PlotMapScreen`, `BookingService.findAdjacentAvailableRuns` | `PersistenceChecks`, `BookingServiceChecks` | Not run - pending Len |
| Stack | `CemeteryState.activityStack` (`ArrayDeque<ActivityEntry>` via push/pop/peek), `ActivityService`, `ActivityLogView` | `ActivityServiceChecks`, `RestartChecks` | Not run - pending Len |
| Queue | `CemeteryState.pendingQueue` and `waitlistQueues` (`LinkedList` via offer/poll/peek), `ApprovalService`, `WaitlistService` | `ApprovalServiceChecks`, `WaitlistServiceChecks` | Not run - pending Len |
| Linear Search | `jollibye.algorithms.LinearSearch`, `RecordQueryHelper.searchBookings`, `searchPlots` | `AlgorithmChecks`, `RecordsServiceChecks` | Not run - pending Len |
| Binary Search | `jollibye.algorithms.BinarySearch`, `RecordQueryHelper.findBookingById`, `findPlotById` | `AlgorithmChecks`, `RecordsServiceChecks` | Not run - pending Len |
| At least two sorting algorithms | `jollibye.algorithms.MergeSort`, `jollibye.algorithms.InsertionSort`, `SortAlgorithm` | `AlgorithmChecks`, `RecordsServiceChecks`, `ArchitectureChecks` | Not run - pending Len |
| At least one recursive operation | `jollibye.domain.FamilyBundle` (`totalPrice`, `plotCount`), plus recursive `MergeSort` | `FamilyBundleChecks`, `BookingServiceChecks`, `AlgorithmChecks` | Not run - pending Len |
| Close-and-reopen persistence + undo after restart | `jollibye.persistence.TextFileDataStore`, `ActivityService` | `RestartChecks` (Pass in Phase 5) | Not run - pending Len (UI close-and-reopen walk) |

## Screen and dialog checklist (S01 to S27)

Screenshots are to be captured by Len at 1920 by 1080 into `docs/evidence/screenshots/`.

| ID | Screen / dialog | Implementing class | Screenshot path | Status |
| --- | --- | --- | --- | --- |
| S01 | Attract screen | `jollibye.ui.kiosk.AttractScreen` | `docs/evidence/screenshots/S01-attract.png` | Not run - pending Len |
| S02 | Home screen (customer dashboard) | `jollibye.ui.kiosk.HomeScreen` | `docs/evidence/screenshots/S02-home.png` | Not run - pending Len |
| S03 | Plot menu board | `jollibye.ui.kiosk.PlotMenuScreen` | `docs/evidence/screenshots/S03-plot-menu.png` | Not run - pending Len |
| S04 | Plot map | `jollibye.ui.kiosk.PlotMapScreen` | `docs/evidence/screenshots/S04-plot-map.png` | Not run - pending Len |
| S05 | Customize your order (form) | `jollibye.ui.kiosk.CustomizeOrderScreen` + `CustomizationForm` | `docs/evidence/screenshots/S05-customize.png` | Not run - pending Len |
| S06 | Customize your order (live summary) | `jollibye.ui.kiosk.PricePanel` (inside `CustomizeOrderScreen`) | `docs/evidence/screenshots/S06-order-summary.png` | Not run - pending Len |
| S07 | Family Meal Deal builder | `jollibye.ui.kiosk.FamilyDealScreen` | `docs/evidence/screenshots/S07-family-deal.png` | Not run - pending Len |
| S08 | Order confirmation | `jollibye.ui.kiosk.OrderConfirmScreen` | `docs/evidence/screenshots/S08-order-confirm.png` | Not run - pending Len |
| S09 | Receipt | `jollibye.ui.kiosk.ReceiptScreen` | `docs/evidence/screenshots/S09-receipt.png` | Not run - pending Len |
| S10 | Sold-out waitlist join & ticket | `jollibye.ui.kiosk.WaitlistScreen` | `docs/evidence/screenshots/S10-waitlist.png` | Not run - pending Len |
| S11 | About and Credits | `jollibye.ui.kiosk.AboutScreen` | `docs/evidence/screenshots/S11-about.png` | Not run - pending Len |
| S12 | Staff Login | `jollibye.ui.staff.StaffLoginScreen` | `docs/evidence/screenshots/S12-staff-login.png` | Not run - pending Len |
| S13 | Staff Dashboard | `jollibye.ui.staff.DashboardView` | `docs/evidence/screenshots/S13-dashboard.png` | Not run - pending Len |
| S14 | Staff Navigation Menu | `jollibye.ui.staff.StaffShell` | `docs/evidence/screenshots/S14-staff-menu.png` | Not run - pending Len |
| S15 | Bookings Records table | `jollibye.ui.staff.BookingsView` | `docs/evidence/screenshots/S15-bookings.png` | Not run - pending Len |
| S16 | Sort control (field, direction, algorithm) | `jollibye.ui.staff.BookingsView` + `StaffTables` | `docs/evidence/screenshots/S16-sort-control.png` | Not run - pending Len |
| S17 | Staff Booking Form (Add / Update) | `jollibye.ui.staff.StaffBookingForm` | `docs/evidence/screenshots/S17-booking-form.png` | Not run - pending Len |
| S18 | Plots Records table | `jollibye.ui.staff.PlotsView` | `docs/evidence/screenshots/S18-plots.png` | Not run - pending Len |
| S19 | Pending Approvals queue | `jollibye.ui.staff.PendingApprovalsView` | `docs/evidence/screenshots/S19-pending.png` | Not run - pending Len |
| S20 | Waitlists queue + Offer freed plot | `jollibye.ui.staff.WaitlistsView` | `docs/evidence/screenshots/S20-waitlists.png` | Not run - pending Len |
| S21 | Activity Log stack + Undo | `jollibye.ui.staff.ActivityLogView` | `docs/evidence/screenshots/S21-activity-log.png` | Not run - pending Len |
| S22 | Success banner (4s auto-hide) | `jollibye.ui.common.Notifier.showSuccess` | `docs/evidence/screenshots/S22-success-banner.png` | Not run - pending Len |
| S23 | Error message dialog | `jollibye.ui.common.Notifier.showError` | `docs/evidence/screenshots/S23-error-dialog.png` | Not run - pending Len |
| S24 | Confirmation dialog (Yes / Cancel) | `jollibye.ui.common.Notifier.confirm` | `docs/evidence/screenshots/S24-confirm-dialog.png` | Not run - pending Len |
| S25 | Field validation states | `CustomizationForm`, `StaffBookingForm`, `UiControls.setFieldError` | `docs/evidence/screenshots/S25-validation.png` | Not run - pending Len |
| S26 | Undo refused error | `ActivityLogView` + `ActivityService.undoLast` | `docs/evidence/screenshots/S26-undo-refused.png` | Not run - pending Len |
| S27 | Empty states (Bye-Bee sorry pose) | `UiControls.emptyState` across `BookingsView`, `PendingApprovalsView`, `WaitlistsView`, `ActivityLogView` | `docs/evidence/screenshots/S27-empty-state.png` | Not run - pending Len |
