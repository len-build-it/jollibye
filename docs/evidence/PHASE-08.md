# Phase 8 evidence: Staff back office

Created: 2026-11-25T10:59:25+08:00
Updated: 2026-11-25T10:59:25+08:00
Phase: 8
Plan: docs/plans/IMPLEMENTATION_PLAN.md r2

## Commands and actual results

| Timestamp (+08:00) | Command | Result | Summary |
| --- | --- | --- | --- |
| 2026-11-25T10:58:58+08:00 | `.\scripts\check.ps1` | Pass (exit 0) | All 15 checks passed with zero file-size warnings. |
| 2026-11-25T10:59:15+08:00 | `.\scripts\smoke.ps1` | Pass (exit 0) | Application launched cleanly and stayed running 10 seconds with zero stderr exceptions. |

## Requirement coverage

| Requirement | Implementation | Verification | Status |
| --- | --- | --- | --- |
| REQ-070 (S13 Dashboard with revenue, occupancy, sales by section, add-on popularity, joke metrics, labeled pie/bar/line charts per D-18) | `src/main/java/jollibye/ui/staff/DashboardView.java` | `AnalyticsServiceChecks` + `ArchitectureChecks` + Pending Len | Pass (logic/static) / Pending Len |
| REQ-071 (S15/S16 Bookings records: non-sortable `TableView`, linear search, sort control, binary find-by-ID, algorithm timing status line, Add/View/Update/Cancel/Delete/Clear Fields) | `BookingsView.java`, `StaffBookingForm.java`, `StaffTables.java` | `RecordsServiceChecks` + `AlgorithmChecks` + Pending Len | Pass (logic/static) / Pending Len |
| REQ-072 (S18 Plots records by section/row/position with search, sort, and guarded status editing) | `PlotsView.java`, `StaffTables.java` | `RecordsServiceChecks` + Pending Len | Pass (logic/static) / Pending Len |
| REQ-073 (S19 Pending Approvals FIFO queue with next-in-line card, Approve Next, Cancel Next) | `PendingApprovalsView.java` | `ApprovalServiceChecks` + Pending Len | Pass (logic/static) / Pending Len |
| REQ-074 (S20 Waitlists per section in FIFO order with Offer freed plot per D-15) | `WaitlistsView.java`, `StaffBookingForm.forWaitlistOffer` | `WaitlistServiceChecks` + Pending Len | Pass (logic/static) / Pending Len |
| REQ-075 (S21/S26 Activity Log newest first with Undo Last Action and stale-record refusal) | `ActivityLogView.java` | `ActivityServiceChecks` + `RestartChecks` + Pending Len | Pass (logic/static) / Pending Len |

## Diff review

- All changes trace to phase 8 tasks, S13, S15 to S21, S25, S26, and REQ-070 to REQ-075.
- Every `TableColumn` is constructed via `StaffTables.column(...)`, which calls `col.setSortable(false)` and `StaffTables.disableBuiltInSort(table)`.
- No `FilteredList` or `SortedList` used; tables display fresh `FXCollections.observableArrayList(...)` copies.
- `StaffBookingForm` is reused for Add, Update, and Waitlist Offer prefill.
- Every `.java` file is under 300 lines.

## Pending Len checks

- Not run - pending Len: test S13 Dashboard charts, S15/S16 Bookings Add/View/Update/Delete (confirm)/Search/Sort with both Merge Sort and Insertion Sort in both directions and Find by ID (binary search), S17/S25 field validation states, S18 Plots status edit and active-booking guard, S19 Approve Next and Cancel Next, S20 Offer freed plot to prefilled booking, S21/S26 Undo and Undo refused, and screenshot each screen.
