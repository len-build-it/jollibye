# Phase 1 evidence: Project skeleton runs and checks run

Created: 2026-11-25T10:33:00+08:00
Updated: 2026-11-25T10:33:00+08:00
Phase: 1
Plan: docs/plans/IMPLEMENTATION_PLAN.md r2

## Environment

- JDK: BellSoft Liberica Full JDK 21 (`openjdk version "21.0.13.1" 2026-11-17 LTS`), installed at `C:\Program Files\BellSoft\LibericaJDK-21-Full`.
- JavaFX modules confirmed via `java --list-modules | findstr javafx`: `javafx.base`, `javafx.controls`, `javafx.fxml`, `javafx.graphics`, `javafx.media`, `javafx.swing`, `javafx.web` (`21.0.13.1`).
- IntelliJ SDK name configured in `.idea/misc.xml`: `liberica-21` with language level `JDK_21`.
- Planning checkpoint confirmed in Git before phase 1: `41b922a docs: approve implementation plan r2 and add Gemini handoff`.

## Commands and actual results

| Timestamp (+08:00) | Command | Result | Summary |
| --- | --- | --- | --- |
| 2026-11-25T10:30:05+08:00 | `java -version; javac -version; java --list-modules \| findstr javafx` | Pass (exit 0) | Confirmed Liberica Full JDK 21.0.13.1 and `javafx.controls@21.0.13.1`. |
| 2026-11-25T10:32:10+08:00 | Scratch violation test (`BadScratch.java` importing `javafx.scene.Node` in `jollibye.domain`) + `.\scripts\check.ps1` | Expected fail (exit 1) | Reported `src\main\java\jollibye\domain\BadScratch.java:2: domain must not import javafx or file I/O (javafx.scene.Node)` and exited 1; scratch file deleted afterward. |
| 2026-11-25T10:32:25+08:00 | `.\scripts\smoke.ps1` | Pass (exit 0) | `jollibye.Launcher` stayed running for 10 seconds with zero stderr exceptions. |
| 2026-11-25T10:33:15+08:00 | `.\scripts\check.ps1` (after splitting `SourceScanner.java` out of `ArchitectureChecks.java`) | Pass (exit 0) | `ArchitectureChecks` passed with zero file-size warnings (all files under 300 lines). |

## Requirement coverage

| Requirement | Verification | Status |
| --- | --- | --- |
| Project setup from ARCHITECTURE r5 (`jollibye.iml`, `.idea/`, run configs, JAR artifact, `.gitignore`) | Inspected files + `.\scripts\check.ps1` | Pass |
| Architecture guardrails and self-check | `ArchitectureChecks` + `SourceScanner` + scratch violation test | Pass |
| File-size warning (>300 lines) | Verified `[WARN]` printed when `ArchitectureChecks.java` was 314 lines, then split to keep all files under 300 lines | Pass |
| FEAT-001 (window only) | `.\scripts\smoke.ps1` exits 0 with `jollibye.App` loading `/jollibye/images/logo.png` and `/jollibye/jollibye.css` | Pass (automated smoke) |

## Diff review

- All changes trace to phase 1 tasks in `IMPLEMENTATION_PLAN.md` r2.
- No external dependency, build tool, test framework, FXML, font, or network call added.
- Superseded untracked `.idea/cc104-final.iml` replaced by root `jollibye.iml`; `.idea/workspace.xml` remains ignored and untouched.
- Every `.java` file is under 300 lines.

## Pending Len checks

- Not run - pending Len: open the project in IntelliJ IDEA and confirm the SDK `liberica-21` resolves.
- Not run - pending Len: run `.\scripts\run.ps1` and verify the full-screen window displays the logo cleanly; capture screenshot.
