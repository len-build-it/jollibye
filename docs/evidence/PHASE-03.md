# Phase 3 evidence: Domain model and validation

Created: 2026-11-25T10:38:20+08:00
Updated: 2026-11-25T10:38:20+08:00
Phase: 3
Plan: docs/plans/IMPLEMENTATION_PLAN.md r2

## Commands and actual results

| Timestamp (+08:00) | Command | Result | Summary |
| --- | --- | --- | --- |
| 2026-11-25T10:38:10+08:00 | `.\scripts\check.ps1` | Pass (exit 0) | `ArchitectureChecks`, `AlgorithmChecks`, `DomainChecks`, `ValidatorChecks`, and `FamilyBundleChecks` passed (5 passed, 0 failed, zero file-size warnings). |

## Requirement coverage

| Requirement | Implementation | Verification | Status |
| --- | --- | --- | --- |
| REQ-010 (`Money` centavos arithmetic and peso format) | `src/main/java/jollibye/domain/Money.java` | `DomainChecks.checkMoney` (`₱185,000.00`, add, multiply, 10% discount, negative rejection) | Pass |
| REQ-011 (`Section`, `Plot`, `Booking`, `WaitlistEntry`, `ActivityEntry`) | `src/main/java/jollibye/domain/*.java` | `DomainChecks.checkEntities` | Pass |
| REQ-012 (`PlotStatus` and `BookingStatus`) | `PlotStatus.java`, `BookingStatus.java` | `DomainChecks.checkStatusesAndTransitions` | Pass |
| REQ-013 (booking status transitions throw on invalid move) | `BookingStatus.canTransitionTo`, `Booking.transitionTo` | `DomainChecks.checkStatusesAndTransitions` | Pass |
| REQ-014 (`Catalog` headstones, add-ons, booking total with D-10 discount) | `Headstone.java`, `AddOn.java`, `Catalog.java` | `DomainChecks.checkCatalog` | Pass |
| REQ-015 (`Validator` and `ValidationException` naming field) | `Validator.java`, `ValidationException.java` | `ValidatorChecks` (blank, `|`, newline, unit separator, control char, epitaph > 120, phone D-21, negative numbers) | Pass |
| REQ-016 (`FamilyBundle` and `BundleNode` recursive `totalPrice` and `plotCount`) | `BundleNode.java`, `FamilyBundle.java` | `FamilyBundleChecks` (1 plot, 3 plots with 10% discount, 6 plots, empty rejection) | Pass |

## Diff review

- All changes trace to phase 3 tasks, REQ-010 to REQ-016, DATA_MODEL r4, and D-05 to D-11, D-21, D-22.
- Every file in `jollibye.domain` declares one top-level type, stays well under 300 lines, and imports only `jollibye.domain` and standard Java types.
- `FamilyBundle.totalPrice()` and `FamilyBundle.plotCount()` use recursion with no loops and document base case and recursive step.

## Pending Len checks

- None for phase 3.
