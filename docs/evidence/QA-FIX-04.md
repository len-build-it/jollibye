# QA Fix Phase 4 evidence: Release build and final check

Created: 2026-12-07T09:01:50+08:00
Updated: 2026-12-07T09:01:50+08:00
Plan: [../plans/QA_FIX_PLAN.md](../plans/QA_FIX_PLAN.md) r1, Phase 4

## Build artifacts

| Artifact | Size (bytes) | Timestamp (+08:00) | Notes |
| --- | --- | --- | --- |
| `out\jollibye.jar` | 22,330,585 | 2026-12-07T09:00:15+08:00 | Rebuilt via `.\scripts\package.ps1` and copied to `out\windows\dist\Jollibye\app\jollibye.jar` and `out\windows\input\jollibye.jar`. |
| `out\windows\Jollibye-Windows.zip` | 65,089,240 | 2026-12-07T09:00:32+08:00 | Rebuilt from `out\windows\dist\Jollibye` with an empty `Jollibye\backend\` directory verified inside the archive. |

## Commands and actual results

| Timestamp (+08:00) | Command | Result | Summary |
| --- | --- | --- | --- |
| 2026-12-07T08:59:51+08:00 | `.\scripts\check.ps1` | Pass (exit 0) | All 16 check suites passed with zero `[WARN]` file-size lines. |
| 2026-12-07T09:00:13+08:00 | `.\scripts\responsive-test.ps1` | Pass (exit 0) | All Kiosk and Staff screens passed at 1280x720, 1366x768, and 1920x1080. |
| 2026-12-07T09:00:15+08:00 | `.\scripts\package.ps1` | Pass (exit 0) | Packaged `out\jollibye.jar` (22,330,585 bytes). |
| 2026-12-07T09:00:32+08:00 | Zip rebuild + entry check | Pass (exit 0) | Created `out\windows\Jollibye-Windows.zip` (65,089,240 bytes) with `Jollibye\backend\` empty (`0` bytes). |
| 2026-12-07T09:00:55+08:00 | Unzip + `Jollibye.exe` 10s run (`%TEMP%\jollibye-exe-verify`) | Pass (exit 0) | `Jollibye.exe` stayed running for 10 seconds with no errors and generated `backend\jollibye_data.sql` in the temporary folder. |
| 2026-12-07T09:01:09+08:00 | `.\scripts\smoke.ps1 -JarPath "%TEMP%\jollibye-jar-smoke\jollibye.jar" -WorkingDir "%TEMP%\jollibye-jar-smoke"` | Pass (exit 0) | `Jollibye` stayed running for 10 seconds with no stderr exceptions. |

## Repository hygiene

- Repository `data/`, `backend/jollibye_data.sql`, and `META-INF/MANIFEST.MF` were left untouched by all Phase 4 runs and were not staged.
- All temporary `%TEMP%\jollibye-*` verification directories were removed after testing.

## Pending Len checks

- Not run - pending Len: launch the rebuilt `out\windows\dist\Jollibye\Jollibye.exe` (or unzip `out\windows\Jollibye-Windows.zip`) once by hand to confirm live fullscreen display and mouse/touch behavior.
- Not run - pending Len: walk through Back from Build Combo to Plot Map, Edit Order from S08 Review in single-plot and Family Meal Deal flows, S08 footer and breakdown at your display scaling, S09 receipt details, wrong/valid Staff Login, Dashboard KPI cards, Bookings/Plots search hints and `µs` timings, Waitlists disabled Offer button on `SUNR`, and About team credits.
- Not run - pending Len: retake any changed documentation screenshots in `docs/deliverables/DOCUMENTATION.md` and decide whether to merge `claude/project-thread-ll0hn5` into `main`.
