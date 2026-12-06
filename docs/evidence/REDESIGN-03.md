# Redesign Phase 3 evidence: S05 Build Combo, Wreath Ribbons, Headstone Preview, and Order Tray

Created: 2026-12-06T12:54:00+08:00
Updated: 2026-12-06T12:54:00+08:00
Spec: docs/design/KIOSK_REDESIGN.md r1

## Commands and actual results

| Timestamp (+08:00) | Command | Result | Summary |
| --- | --- | --- | --- |
| 2026-12-06T12:52:52+08:00 | `.\scripts\check.ps1` | Pass (exit 0) | All 16 check suites passed with zero file-size warnings. |
| 2026-12-06T12:53:07+08:00 | `.\scripts\responsive-test.ps1` | Pass (exit 0) | All Kiosk and Staff screens passed at 1280x720, 1366x768, and 1920x1080 with zero issues. |

## Visual verification

- `docs/evidence/redesign/S05-Customize-1920x1080.png` and `S05-Customize-1366x768.png`: Verified against `combo-1920x1080.png`, `combo-1366x768.png`, and `row-and-epitaph-variants.png` (Direction A); three-column layout fits without page scrolling, headstone engraving stays centered on the stone face, wreath ribbons use viewport-cropped `ribbon-sash-white.png` / `ribbon-sash-red.png` with Georgia serif text inside the gold trim, the five add-ons render as tappable rows with checkboxes, and Order Tray prices align in a right-aligned column.

## Diff review

- Added `WreathRibbonBar.java` (Direction A wreath ribbons with red active state and missing-image fallback) and `AddOnListPane.java` (five tappable add-on rows with custom SVGPath check indicators).
- Updated `ComboBuilderPane.java`, `CustomizeOrderScreen.java`, `HeadstonePreview.java`, `PricePanel.java`, and `OrderConfirmScreen.java` (replacing ASCII `<-` with shared SVGPath back arrows and updating the Family Deal stepper to 4 steps).
- Every file remains under 300 lines with zero `ArchitectureChecks` warnings.
