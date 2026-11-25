# Current handoff

Created: 2026-11-25T09:50:00+08:00
Updated: 2026-11-25T10:00:27+08:00
State: Approved, ready for phase 1 once the JDK is installed
Feature: FEAT-001 to FEAT-010, all features in one plan
Implementing agent: Gemini

## Read first

Read these in order, then inspect actual Git status before acting; prior chat memory is not authoritative.

1. [AGENTS.md](AGENTS.md) and [GEMINI.md](GEMINI.md) for the workflow rules.
2. [docs/SPEC_INDEX.md](docs/SPEC_INDEX.md) for every current document.
3. [docs/product/OVERVIEW.md](docs/product/OVERVIEW.md) r5, [CONSTRAINTS.md](docs/product/CONSTRAINTS.md) r8, [DATA_MODEL.md](docs/product/DATA_MODEL.md) r4, and [ARCHITECTURE.md](docs/product/ARCHITECTURE.md) r5.
4. [docs/plans/IMPLEMENTATION_PLAN.md](docs/plans/IMPLEMENTATION_PLAN.md) r2, the single plan for all features, especially "Execution by Gemini" and "Architecture guardrails".
5. [docs/design/DESIGN_HANDOFF.md](docs/design/DESIGN_HANDOFF.md) for what each screen S01 to S27 shows, and `src/main/resources/jollibye/jollibye.css` for the style classes.

Useful skills in `.agents/skills/`: `implementation-plan`, `clean-code`, `clean-architecture`, `ponytail`, and `code-complete`.
They guide how to write code; they never override the approved documents or this handoff.

## Context

Len is building the project solo because the teammates are not responding.
No work is assigned to teammates; they receive `docs/team/TEAM_GUIDE.md` so they can present and answer questions.
Len agreed on 2026-11-25T09:35:52+08:00 to use one combined implementation plan instead of ten feature specs, and to build at full scope with no cuts.
On 2026-11-25 Len asked for Gemini to run every phase without a stop between phases as long as the checks pass; plan r2 writes that down as rules.

## Approval and allowed work

| Document | Approved revision or commit | Actual Len chat approval reference |
| --- | --- | --- |
| OVERVIEW | r5 | Chat, 2026-11-21T17:11:32+08:00 |
| CONSTRAINTS | r8 | Chat, 2026-11-21T17:11:32+08:00 |
| DATA_MODEL | r4 | Chat, 2026-11-21T17:11:32+08:00 |
| ARCHITECTURE | r5 | Chat, 2026-11-21T17:11:32+08:00 |
| IMPLEMENTATION_PLAN | r2, including D-01 to D-22 and the Gemini execution rules | Chat, 2026-11-25T10:00:27+08:00; outline earlier in chat, 2026-11-25T09:35:52+08:00 |

Allowed phases: 1 to 10 of IMPLEMENTATION_PLAN r2, in order, with no routine stop between them.
A phase may start only after the previous phase's checkpoint commit is confirmed in Git.
Architecture and behavior changes return to Len; this handoff cannot override the linked specs.

## How Gemini works through the phases

For each phase, in order:

1. Reread the phase in the plan and reconcile it with `git status` and `git log --oneline -5`.
2. Implement only that phase's tasks, inside the package rules in "Architecture guardrails".
3. Run `.\scripts\check.ps1`, and from phase 6 on `.\scripts\smoke.ps1`, and fix failures within the three-attempt limit.
4. Review the diff against the plan's "Diff review checklist".
5. Write `docs/evidence/PHASE-NN.md` with the commands run, actual output summary, PH-time timestamps, REQ-to-check mapping, and pending-Len items.
6. Tick the phase's boxes in the plan, set its State to Complete, and update this handoff's progress, checks, and pending-Len list.
7. Stage only the phase's paths by name, inspect `git diff --cached --stat`, commit with the phase's checkpoint message, and confirm the hash with `git log -1 --format=%H`.
8. Start the next phase immediately.

Commit rules: never use `git add -A` or `git add .`, never push, reset, or discard edits, and add no agent co-author line.
Checks that need a person are written as "Not run - pending Len" and never reported as passed.
Stop only for the conditions in the plan's "Stop and report to Len" list, and record the stop here first.

## Progress and working tree

No Java source exists yet.
Planning checkpoint: the commit `docs: approve implementation plan r2 and add Gemini handoff` holds this handoff, the plan, the team guide draft, the index, `src/main/resources/jollibye/jollibye.css`, the PNG images under `src/main/resources/jollibye/images/`, and their SVG sources in `docs/design/art/`.
Confirm it with `git log --oneline -3` before phase 1; phase 1's "commit the planning files first" task is then already done.

The untracked `.idea/` folder is Len's IntelliJ setup; phase 1 reconciles it and must not delete it.

| Phase | State | Checkpoint commit |
| --- | --- | --- |
| 1 Project skeleton and checks | Not started | - |
| 2 Search and sort algorithms | Not started | - |
| 3 Domain model and validation | Not started | - |
| 4 State and persistence | Not started | - |
| 5 Feature services | Not started | - |
| 6 UI foundation and staff access | Not started | - |
| 7 Kiosk ordering | Not started | - |
| 8 Staff back office | Not started | - |
| 9 Release build and walkthrough | Not started | - |
| 10 Course deliverables | Not started | - |

## Checks and evidence

No checks have run; there is no code yet.
The PNG art was rendered from the canvas SVGs with headless Chromium at 480 by 500 (Bye-Bee) and 1280 by 420 (logo) and checked by eye.
Environment observed on 2026-11-25T09:48:22+08:00: `java -version` reports Oracle JDK 24.0.2, and Liberica Full JDK 21 is not installed.

## Pending Len checks

Gemini adds each check that needs a person here, with its phase and evidence file.

- None yet.

## Blockers and attempts

| Problem | Fix-and-check attempts used (maximum 3) | Changes tried and observed result | Required decision or access |
| --- | --- | --- | --- |
| Liberica Full JDK 21 not installed | 0 | Not a code problem; observed with `java -version` | Len installs it, for example with `winget install BellSoft.LibericaJDK.21.Full`, and puts it first on `PATH` |

Do not reset a count on a new session or silently reinterpret a failed check as passing.

## Next action

Len installs Liberica Full JDK 21; then Gemini starts phase 1 by running `java -version` and `java --list-modules | findstr javafx`.
If either still shows no Liberica 21 or no `javafx.controls`, Gemini stops and reports without writing code.
