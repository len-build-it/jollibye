# Redesign Phase 2 evidence: S03 Plot Menu and S04 Plot Map

Created: 2026-12-06T12:48:00+08:00
Updated: 2026-12-06T12:48:00+08:00
Spec: docs/design/KIOSK_REDESIGN.md r1

## Commands and actual results

| Timestamp (+08:00) | Command | Result | Summary |
| --- | --- | --- | --- |
| 2026-12-06T12:46:49+08:00 | `.\scripts\check.ps1` | Pass (exit 0) | All 16 check suites passed with zero file-size warnings. |
| 2026-12-06T12:47:09+08:00 | `.\scripts\responsive-test.ps1` | Pass (exit 0) | All Kiosk (including S04 selected state) and Staff screens passed at 1280x720, 1366x768, and 1920x1080 with zero issues. |

## Visual verification

- `docs/evidence/redesign/S03-PlotMenu-1920x1080.png` and `S03-PlotMenu-1366x768.png`: Verified against `menu-1920x1080.png` and `menu-1366x768.png`; all five neighborhoods sit in one row without scrolling, photos grow to fill card height, badges sit top-left / bottom-left / bottom-right, `Starts at` appears above price, Family Meal Deal sits as a honey tile on the right of the filter row, and descriptions plus bullets hide cleanly at 1366x768 and 1280x720.
- `docs/evidence/redesign/S04-PlotMap-1366x768.png` and `S04-PlotMap-Selected-1920x1080.png`: Verified against `map-1366x768.png` and `map-selected-1920x1080.png`; 10x6 grid stretches to fill its card with >= 64px cells, reserved cells show dashed honey borders, selected cell shows red fill with white and red rings, and the side panel switches cleanly between `No plot selected yet` + disabled `Pick a plot first` and `Plot GRDN-R4-06 selected` + enabled `Build Your Combo`.

## Diff review

- Rewrote `PlotMenuScreen.java` and `PlotMapScreen.java` strictly within approved layout and styling scope; all navigation targets, filtering, and row `LinkedList<Plot>` reads remain unchanged.
- Extended `ResponsiveLayoutTest.java` to verify the S04 selected state and save 1366x768 and 1920x1080 snapshots for the five redesigned screens.
