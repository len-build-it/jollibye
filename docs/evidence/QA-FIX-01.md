# QA Fix Phase 1 evidence: Live Back / Edit Order state and S08 Review footer layout

Created: 2026-12-07T08:40:38+08:00
Updated: 2026-12-07T08:40:38+08:00
Plan: [../plans/QA_FIX_PLAN.md](../plans/QA_FIX_PLAN.md) r1, Phase 1
Findings fixed: 1, 2, 23 (from [../reviews/QA_FINAL_USER_TEST.md](../reviews/QA_FINAL_USER_TEST.md))

## Commands and actual results

| Timestamp (+08:00) | Command | Result | Summary |
| --- | --- | --- | --- |
| 2026-12-07T08:38:56+08:00 | `.\scripts\check.ps1` | Pass (exit 0) | All 16 check suites passed with zero `[WARN]` file-size lines. |
| 2026-12-07T08:39:27+08:00 | `.\scripts\responsive-test.ps1` | Pass (exit 0) | All Kiosk and Staff screens passed at 1280x720, 1366x768, and 1920x1080, including S08 Confirm button bounds with all 5 add-ons selected. |
| 2026-12-07T08:40:15+08:00 | Temporary copy `Phase1Verify` (`%TEMP%\jollibye-qa-p1`) | Pass (exit 0) | Reproduced Finding 23 (Back from Build Combo preserves Plot Map selection `HILL-R2-01`) and Finding 1 (Edit Order on S08 returns to Guest Details / Family Details with headstone, add-ons, epitaph, plots, and typed fields intact). |

## Finding-to-verification mapping

| Finding | Fix summary | Verification |
| --- | --- | --- |
| 1 | `Navigator` stores live `Parent` nodes in `Deque<Parent> history` instead of rebuilding from factories on `back()`; `showRoot` clears history. | `Phase1Verify` single-plot and 3-plot Family Meal Deal flows (`P1-F01-Single-EditOrder-1366x768.png`, `P1-F01-Family-EditOrder-1366x768.png`). |
| 2 | `OrderConfirmScreen` moves `Edit Order`, `Grand Total`, and `Confirm & Place Order` into a fixed `BorderPane` bottom footer bar outside the `ScrollPane`. | `ResponsiveLayoutTest` S08 Confirm bounds check at 1280x720, 1366x768, and 1920x1080 with all 5 add-ons (`P1-S08-Confirm-1280x720.png`, `P1-S08-Confirm-1366x768.png`, `P1-S08-Confirm-1920x1080.png`). |
| 23 | `Navigator` restores the live `PlotMapScreen` node when clicking Back from S05 Build Combo. | `Phase1Verify` Plot Map back navigation (`P1-F23-PlotMap-Back-1366x768.png`). |

## Screenshots captured

- `docs/evidence/qa-fix/P1-S08-Confirm-1280x720.png`
- `docs/evidence/qa-fix/P1-S08-Confirm-1366x768.png`
- `docs/evidence/qa-fix/P1-S08-Confirm-1920x1080.png`
- `docs/evidence/qa-fix/P1-F23-PlotMap-Back-1366x768.png`
- `docs/evidence/qa-fix/P1-F01-Single-EditOrder-1366x768.png`
- `docs/evidence/qa-fix/P1-F01-Family-EditOrder-1366x768.png`

## Diff review

- Audited every `Navigator.push` caller (About, Plot Menu, Plot Map, Customize, Family Deal, Waitlist, Staff Login, Order Confirm); `showRoot` still clears `history` for Attract, Home, Receipt, and StaffShell.
- Zero new dependencies, zero `List.sort` calls, all files under 300 lines, zero changes to `data/` or `backend/jollibye_data.sql` from verification.
- Pending Len: confirm live kiosk Back / Edit Order and S08 Review footer layout by hand on the rebuilt release executable after Phase 4.
