# Redesign Phase 4 evidence: S07 Family Meal Deal four-step flow and Kitchen Order Rail strip

Created: 2026-12-06T12:59:00+08:00
Updated: 2026-12-06T12:59:00+08:00
Spec: docs/design/KIOSK_REDESIGN.md r1

## Commands and actual results

| Timestamp (+08:00) | Command | Result | Summary |
| --- | --- | --- | --- |
| 2026-12-06T12:58:21+08:00 | `.\scripts\check.ps1` | Pass (exit 0) | All 16 check suites passed with zero file-size warnings. |
| 2026-12-06T12:58:34+08:00 | `.\scripts\responsive-test.ps1` | Pass (exit 0) | All Kiosk and Staff screens passed at 1280x720, 1366x768, and 1920x1080 with zero issues. |

## Visual verification

- `docs/evidence/redesign/S07-FamilyDeal-1920x1080.png` and `S07-FamilyDeal-1366x768.png`: Verified against `family-1920x1080.png`, `family-1366x768.png`, and `row-and-epitaph-variants.png` (Direction B); four-step stepper (`Pick Plots`, `Build Combo`, `Family Details`, `Review`), `2 plots` to `6 plots` chips with `10% off for 3 or more` beside the label, verbatim `Available Adjacent Plots (Row LinkedList)` selector and `Found by walking each row's LinkedList in physical order.` help line, and the Kitchen order rail built directly from the row's `LinkedList<Plot>` with `HEAD`/`TAIL` tags, `order-rail.png`, `order-ticket-blank.png`, rotated stamps (`TAKEN`, `ON HOLD`, `OPEN`, `YOURS`), and lower-hanging red-topped selected tickets.
- Spot-checked `Staff-DASHBOARD.png` and `S08-Confirm.png` to confirm staff screen sizing stayed untouched and the flat stepper renders all completed steps cleanly.

## Diff review

- Added `OrderRailStrip.java` (Direction B kitchen order rail walking `LinkedList<Plot>` directly from head to tail) and `FamilyPlotPickerPane.java` (Step 1 Pick Plots pane).
- Updated `FamilyDealScreen.java` to four steps reusing `ComboBuilderPane`'s three-column S05 layout on Step 2 and `CustomizationForm` on Step 3, and removed the unused temporary `ComboBuilderPane.view()` helper.
- Verified zero ASCII `<-` or Unicode `→` arrow literals remain in `src/main/java/jollibye/ui/`.
