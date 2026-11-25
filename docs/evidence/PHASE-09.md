# Phase 9 evidence: Release build and full walkthrough

Created: 2026-11-25T11:01:05+08:00
Updated: 2026-11-25T11:01:05+08:00
Phase: 9
Plan: docs/plans/IMPLEMENTATION_PLAN.md r2

## Commands and actual results

| Timestamp (+08:00) | Command | Result | Summary |
| --- | --- | --- | --- |
| 2026-11-25T11:00:25+08:00 | `.\scripts\check.ps1` | Pass (exit 0) | 15/15 check suites passed with zero file-size warnings. |
| 2026-11-25T11:00:32+08:00 | `.\scripts\package.ps1` | Pass (exit 0) | Built `out\jollibye.jar` with `Main-Class: jollibye.Launcher` and all CSS/PNG resources bundled. |
| 2026-11-25T11:00:50+08:00 | Fresh temp-folder JAR smoke (`.\scripts\smoke.ps1 -JarPath <temp>\jollibye.jar -WorkingDir <temp>`) | Pass (exit 0) | `java -jar jollibye.jar` launched from a fresh temp folder and stayed running 10 seconds with zero stderr exceptions. |

## Artifacts produced

- `scripts/package.ps1` (packaging script using JDK `javac` and `jar`).
- `docs/evidence/WALKTHROUGH.md` (every course requirement from OVERVIEW r5 and every screen/dialog S01 to S27 mapped to implementing classes, automated checks, and pending-Len slots).

## Diff review

- All changes trace to phase 9 tasks.
- `out/jollibye.jar` stays ignored by `.gitignore` (`out/`), so no build artifact binary is committed to Git.
- Every automated check result is recorded accurately; all live visual checks are explicitly marked `Not run - pending Len`.

## Pending Len checks

- Not run - pending Len: build the IntelliJ artifact via Build > Build Artifacts and confirm `jollibye.jar` launches.
- Not run - pending Len: run the full live walkthrough in `docs/evidence/WALKTHROUGH.md`, including the UI close-and-reopen persistence walk, capture screenshots for S01 to S27 at 1920 by 1080 into `docs/evidence/screenshots/`, and report any visual defects.
