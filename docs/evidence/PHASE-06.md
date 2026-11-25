# Phase 6 evidence: UI foundation, kiosk shell, and staff access

Created: 2026-11-25T10:51:45+08:00
Updated: 2026-11-25T10:51:45+08:00
Phase: 6
Plan: docs/plans/IMPLEMENTATION_PLAN.md r2

## Commands and actual results

| Timestamp (+08:00) | Command | Result | Summary |
| --- | --- | --- | --- |
| 2026-11-25T10:51:15+08:00 | `.\scripts\check.ps1` | Pass (exit 0) | All 15 checks passed including `ArchitectureChecks` and `UiCommonChecks`, zero warnings. |
| 2026-11-25T10:51:32+08:00 | `.\scripts\smoke.ps1` | Pass (exit 0) | Full-screen `App` launched on S01 Attract screen and stayed running 10 seconds with zero stderr exceptions. |

## Requirement coverage

| Requirement | Implementation | Verification | Status |
| --- | --- | --- | --- |
| REQ-050 (full-screen stage, exit key disabled, close request consumed) | `src/main/java/jollibye/App.java` | `.\scripts\smoke.ps1` + Pending Len live check | Pass (smoke) / Pending Len |
| REQ-051 (`Navigator` swaps scene root; Back/Home on every screen) | `Navigator.java`, `UiControls.kioskTopBar` | `ArchitectureChecks` + Pending Len live walk | Pass (static) / Pending Len |
| REQ-052 (`Notifier` 4s success banner, error dialog, Yes/Cancel confirm) | `src/main/java/jollibye/ui/common/Notifier.java` | Pending Len live walk | Not run - pending Len |
| REQ-053 (`IdleTimer` 60s `PauseTransition` on scene-wide `InputEvent.ANY`) | `src/main/java/jollibye/ui/common/IdleTimer.java`, `App.java` | Pending Len live walk | Not run - pending Len |
| REQ-054 (Staff Login link + D-03 secret trigger + `StaffSession` gate) | `SecretClickTracker.java`, `Navigator.java`, `StaffLoginScreen.java` | `UiCommonChecks` + `AuthServiceChecks` + Pending Len live walk | Pass (unit) / Pending Len |
| REQ-055 (staff side menu, confirmed Logout & Exit saving before close) | `src/main/java/jollibye/ui/staff/StaffShell.java` | Pending Len live walk | Not run - pending Len |
| REQ-056 (student-parody disclaimer on About and Attract screens) | `Copy.java`, `AttractScreen.java`, `AboutScreen.java` | `UiCommonChecks` + `.\scripts\smoke.ps1` | Pass (unit + smoke) |

## Visual choices noted

- Used `jollibye.css` classes (`.kiosk`, `.staff`, `.card`, `.kiosk-bar`, `.side-menu`, `.banner-success`, `.btn-primary`, `.btn-accent`, `.btn-secondary`, `.btn-ghost`) with `byebee-wave.png`, `byebee-celebrate.png`, and `byebee-sorry.png`.
- All parody copy lives solely in `jollibye.ui.common.Copy`.

## Diff review

- All changes trace to phase 6 tasks and REQ-050 to REQ-056.
- `jollibye.ui.*` has zero imports from `java.io`, `java.nio.file`, `jollibye.persistence`, `jollibye.App`, or `jollibye.Launcher`.
- Every `.java` file is under 300 lines.

## Pending Len checks

- Not run - pending Len: walk through S01 Attract, tap to S02 Home, S11 About, Back, S12 Staff Login with a wrong password (error dialog) and valid login, S14 Staff side menu, Logout (confirm), secret 5-click logo trigger and `Ctrl+Shift+A`, 60-second idle return to attract, verify window close button does nothing, and screenshot each screen.
