# Redesign Phase 1 evidence: Shared controls, CSS tokens, new image assets, and S02 Home

Created: 2026-12-06T12:45:00+08:00
Updated: 2026-12-06T12:45:00+08:00
Spec: docs/design/KIOSK_REDESIGN.md r1

## Commands and actual results

| Timestamp (+08:00) | Command | Result | Summary |
| --- | --- | --- | --- |
| 2026-12-06T12:44:06+08:00 | `.\scripts\check.ps1` | Pass (exit 0) | All 16 check suites passed with zero file-size warnings. |
| 2026-12-06T12:44:19+08:00 | `.\scripts\responsive-test.ps1` | Pass (exit 0) | All Kiosk (S01-S11) and Staff (S12-S21) screens passed at 1280x720, 1366x768, and 1920x1080 with zero clipping or white-text issues. |

## Visual verification

- `docs/evidence/redesign/S02-Home-1280x720.png`: Verified against `docs/design/mockups/home-1366x768.png` and `home-1920x1080.png`; 96px top bar without Back button, ~60% hero banner without NOW SERVING badge, SVGPath arrow on Start My Order, three tiles in one row with untruncated headings, and Staff Login link bottom right.

## Diff review

- Added the eight new image assets under `src/main/resources/jollibye/images/` and wired only the four chosen constants (`ORDER_RAIL`, `ORDER_TICKET_BLANK`, `RIBBON_SASH_WHITE`, `RIBBON_SASH_RED`) in `Images.java` with scaled loading (`new Image(url, width, height, true, true)`) and safe missing-image fallback.
- Updated `jollibye.css` and `UiControls.java` with 96px kiosk header, >= 64px kiosk buttons/chips/plot cells (staff sizes unchanged), flat numbered-circle stepper with SVGPath checks, explicit dashed sand disabled style for primary buttons, and shared SVGPath arrows.
- Redesigned `HomeScreen.java` to match the approved hero-plus-three-tiles layout.
