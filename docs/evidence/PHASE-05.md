# Phase 5 evidence: Feature services

Created: 2026-11-25T10:48:00+08:00
Updated: 2026-11-25T10:48:00+08:00
Phase: 5
Plan: docs/plans/IMPLEMENTATION_PLAN.md r2

## Commands and actual results

| Timestamp (+08:00) | Command | Result | Summary |
| --- | --- | --- | --- |
| 2026-11-25T10:48:10+08:00 | `.\scripts\check.ps1` | Pass (exit 0) | All 14 check suites passed (zero failures, zero file-size warnings after extracting `RecordQueryHelper.java`). |

## Requirement coverage

| Requirement | Implementation | Verification | Status |
| --- | --- | --- | --- |
| REQ-030 (`BookingService.placeOrder`) | `src/main/java/jollibye/booking/BookingService.java` | `BookingServiceChecks` | Pass |
| REQ-031 (`BookingService.placeFamilyDeal` per D-10, D-11, D-13) | `src/main/java/jollibye/booking/BookingService.java` | `BookingServiceChecks` | Pass |
| REQ-032 (`ApprovalService.approveNext` and `cancelNext`) | `src/main/java/jollibye/booking/ApprovalService.java` | `ApprovalServiceChecks` | Pass |
| REQ-033 (`RecordsService` CRUD and plot-status guard) | `src/main/java/jollibye/records/RecordsService.java` | `RecordsServiceChecks` | Pass |
| REQ-034 (`RecordsService.search` via `LinearSearch`) | `RecordQueryHelper.searchBookings` | `RecordsServiceChecks` | Pass |
| REQ-035 (`RecordsService.findById` via `MergeSort` + `BinarySearch`) | `RecordQueryHelper.findBookingById` | `RecordsServiceChecks` | Pass |
| REQ-036 (`RecordsService.sort` and `sortPlotsTimed`) | `RecordQueryHelper.sortBookings`, `sortPlots` | `RecordsServiceChecks` | Pass |
| REQ-037 (`WaitlistService.join` sold-out guard, `offerNext`, `hasWaiting`) | `src/main/java/jollibye/waitlist/WaitlistService.java` | `WaitlistServiceChecks` | Pass |
| REQ-038 (`ActivityService.undoLast` + stale-record refusal + D-14 plot sync) | `src/main/java/jollibye/activity/ActivityService.java` | `ActivityServiceChecks` + `RestartChecks` | Pass |
| REQ-039 (`AnalyticsService` on-demand metrics and joke metrics) | `src/main/java/jollibye/analytics/AnalyticsService.java` | `AnalyticsServiceChecks` | Pass |
| REQ-040 (`AuthService` SHA-256 login, `StaffSession`, logout) | `src/main/java/jollibye/auth/AuthService.java` | `AuthServiceChecks` | Pass |
| Close-and-reopen undo persistence check | `TextFileDataStore` + `BookingService` + `ActivityService` | `RestartChecks` | Pass |

## Diff review

- All changes trace to phase 5 tasks and REQ-030 to REQ-040.
- Services return plain facts and plain `ValidationException` messages with no pun copy.
- Demo staff credentials are stored only as a SHA-256 hash in `AuthService.java`; neither credentials nor hash values appear in documents, evidence, or commit messages (D-19).
- Every `.java` file is under 300 lines.

## Pending Len checks

- None for phase 5 (demo credentials are shared with Len in chat).
