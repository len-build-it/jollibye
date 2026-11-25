# Phase 7 evidence: Kiosk ordering, waitlist, and Family Meal Deal

Created: 2026-11-25T10:55:25+08:00
Updated: 2026-11-25T10:55:25+08:00
Phase: 7
Plan: docs/plans/IMPLEMENTATION_PLAN.md r2

## Commands and actual results

| Timestamp (+08:00) | Command | Result | Summary |
| --- | --- | --- | --- |
| 2026-11-25T10:55:00+08:00 | `.\scripts\check.ps1` | Pass (exit 0) | All 15 check suites passed with zero file-size warnings. |
| 2026-11-25T10:55:17+08:00 | `.\scripts\smoke.ps1` | Pass (exit 0) | Application launched cleanly and stayed running 10 seconds with zero stderr exceptions. |

## Requirement coverage

| Requirement | Implementation | Verification | Status |
| --- | --- | --- | --- |
| REQ-060 (S03 Plot Menu Board with price, open count, Sold out + Join Waitlist) | `src/main/java/jollibye/ui/kiosk/PlotMenuScreen.java` | `ArchitectureChecks` + `.\scripts\smoke.ps1` + Pending Len | Pass (static/smoke) / Pending Len |
| REQ-061 (S04 Plot Map drawing row `LinkedList<Plot>` in physical order with legend) | `src/main/java/jollibye/ui/kiosk/PlotMapScreen.java` | `PersistenceChecks` (row order) + Pending Len | Pass (data) / Pending Len |
| REQ-062 (S05/S06 Customize Order with live summary, Clear Fields, Back, inline errors) | `CustomizationForm.java`, `PricePanel.java`, `CustomizeOrderScreen.java` | `ValidatorChecks` + `DomainChecks` + Pending Len | Pass (logic) / Pending Len |
| REQ-063 (S08 Confirmation + S09 Receipt with order number, "Order up!", counter payment note) | `OrderConfirmScreen.java`, `ReceiptScreen.java`, `OrderDraft.java` | `BookingServiceChecks` + Pending Len | Pass (logic) / Pending Len |
| REQ-064 (S10 Waitlist join + S07 Family Meal Deal with recursive total and plot count) | `WaitlistScreen.java`, `FamilyDealScreen.java` | `WaitlistServiceChecks` + `FamilyBundleChecks` + `BookingServiceChecks` + Pending Len | Pass (logic) / Pending Len |

## Diff review

- All changes trace to phase 7 tasks, S03 to S10, and REQ-060 to REQ-064.
- Screens are split into focused components (`PlotMenuScreen`, `PlotMapScreen`, `CustomizationForm`, `PricePanel`, `CustomizeOrderScreen`, `FamilyDealScreen`, `OrderDraft`, `OrderConfirmScreen`, `ReceiptScreen`, `WaitlistScreen`), every file well under 300 lines.
- All parody copy lives in `Copy`; no persistence imports in `jollibye.ui.kiosk`.

## Pending Len checks

- Not run - pending Len: complete a full kiosk order to S09 Receipt; trigger a blank-field error and a `|` character error; test Clear Fields; join the `SUNR` waitlist to ticket confirmation; build and place a 4-plot Family Meal Deal; close and reopen the app to confirm the orders persisted; screenshot S03 to S10.
