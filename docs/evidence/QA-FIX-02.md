# QA Fix Phase 2 evidence: Kiosk validation, Order Tray, Review, Receipt, and Banners

Created: 2026-12-07T08:54:21+08:00
Updated: 2026-12-07T08:54:21+08:00
Plan: [../plans/QA_FIX_PLAN.md](../plans/QA_FIX_PLAN.md) r1, Phase 2
Findings fixed: 3, 4, 5, 6, 8, 10, 11, 12, 13, 16, 17, 20, 24, 25 (from [../reviews/QA_FINAL_USER_TEST.md](../reviews/QA_FINAL_USER_TEST.md))

## Commands and actual results

| Timestamp (+08:00) | Command | Result | Summary |
| --- | --- | --- | --- |
| 2026-12-07T08:52:48+08:00 | `.\scripts\check.ps1` | Pass (exit 0) | All 16 check suites passed with zero `[WARN]` file-size lines. |
| 2026-12-07T08:53:21+08:00 | `.\scripts\responsive-test.ps1` | Pass (exit 0) | All Kiosk and Staff screens passed at 1280x720, 1366x768, and 1920x1080, including kiosk primary-button no-ellipsis checks. |
| 2026-12-07T08:54:03+08:00 | Temporary copy `Phase2Verify` (`%TEMP%\jollibye-qa-p2`) | Pass (exit 0) | Verified all 14 Phase 2 fixes across one full single-plot order (1920x1080 and 1366x768) and one 3-plot Family Meal Deal order (1366x768). |

## Finding-to-verification mapping

| Finding | Fix summary | Verification |
| --- | --- | --- |
| 3 | `FamilyDealScreen.parseOccupants` throws `ValidationException` ("You entered N names for M plots.") instead of silently dropping extra names; `CustomizationForm.setOccupantError` highlights the field inline. | `Phase2Verify` (`P2-S07-Step3-TooManyNames-1366x768.png`). |
| 4 | `PricePanel.update` renders `"No plots selected"` and `₱0.00` when `plotCount <= 0`; `FamilyDealScreen` passes `plotCount = 0` when no adjacent run exists. | `Phase2Verify` SUNR selection (`P2-S07-Step1-SUNR-1366x768.png`). |
| 5 | `PlotMapScreen` button renamed to `"Build Combo"` with compact padding at heights `<= 800px` and tighter `8px` arrow gap in `UiControls`; `ResponsiveLayoutTest` asserts no kiosk `.btn-primary` overflows `prefWidth`. | `ResponsiveLayoutTest` and `Phase2Verify` (`P2-S04-PlotMap-1366x768.png`). |
| 6 | `App` puts `bannerHost` above `contentHost` in a `VBox` so banners push content down instead of covering the stepper, receipt card, or staff toolbars; `Navigator` clears banners on screen changes, `StaffShell` clears success banners on section/sub-view switches, and callers trigger `showSuccess` after navigation. | `Phase2Verify` (`P2-S05-EpitaphError-1366x768.png`, `P2-S09-SingleReceipt-1920x1080.png`, `P2-S09-FamilyReceipt-1366x768.png`). |
| 8 | `OrderConfirmScreen` adds an itemized `Price Breakdown` block matching `PricePanel`, with `" xN"` multipliers on Family Meal Deal headstone, add-ons, and visual summary chips. | `Phase2Verify` (`P2-S08-SingleReview-1920x1080.png`, `P2-S08-FamilyReview-1366x768.png`). |
| 10 | `CustomizationForm` labels the single-plot field `"Occupant Name (required)"`. | `Phase2Verify` Guest Details check. |
| 11 | `CustomizationForm` removes `btn-compact` from `"To be determined"` so it uses the 64px kiosk button height. | `Phase2Verify` verified button height `>= 64px` (`P2-S07-Step3-TooManyNames-1366x768.png`). |
| 12 | `PlotMenuScreen` binds every section card's photo container to a shared responsive `DoubleProperty` height so titles, prices, and bottom buttons align across all 5 cards. | `Phase2Verify` verified identical button Y coordinates (`P2-S03-PlotMenu-1920x1080.png`). |
| 13 | `jollibye.css` `.badge-reserved` sets `-fx-padding: 3px 10px;` so all Plot Map legend badges share the same 27px height; `OrderRailStrip` changes `"ON HOLD"` stamp to `"RESERVED"`. | `Phase2Verify` (`P2-S04-PlotMap-1366x768.png`, `P2-S07-Step1-HILL-1366x768.png`). |
| 16 | `CustomizationForm` caps card `maxWidth` at `760px` and `CustomizeOrderScreen` / `FamilyDealScreen` center the form wrapper. | `Phase2Verify` verified field width `<= 760px` at 1920x1080. |
| 17 | `ReceiptScreen` lists buyer, occupant(s), headstone, and add-ons on both single-plot and Family Meal Deal receipts while keeping the recursion sentence verbatim. | `Phase2Verify` (`P2-S09-SingleReceipt-1920x1080.png`, `P2-S09-FamilyReceipt-1366x768.png`). |
| 20 | `OrderConfirmScreen` displays `"None"` for both empty epitaph and empty add-ons. | `Phase2Verify` (`P2-S08-SingleReview-1920x1080.png`). |
| 24 | `ComboBuilderPane` keeps `epitaphErr` managed with a fixed 40px height and locks `epitaphArea` min/pref/max height per breakpoint so showing the error does not shrink the box or shift the help label. | `Phase2Verify` (`P2-S05-EpitaphError-1366x768.png`). |
| 25 | `UiControls.applyPhoneFormatter` restricts contact number fields on `CustomizationForm`, `WaitlistScreen`, and `StaffBookingForm` to `[0-9 ]*` while keeping `Validator.normalizePhone` unchanged. | `Phase2Verify` typed mixed letters/digits and confirmed letters were rejected. |

## Screenshots captured

- `docs/evidence/qa-fix/P2-S03-PlotMenu-1920x1080.png`
- `docs/evidence/qa-fix/P2-S04-PlotMap-1366x768.png`
- `docs/evidence/qa-fix/P2-S05-EpitaphError-1366x768.png`
- `docs/evidence/qa-fix/P2-S07-Step1-SUNR-1366x768.png`
- `docs/evidence/qa-fix/P2-S07-Step1-HILL-1366x768.png`
- `docs/evidence/qa-fix/P2-S07-Step1-QUIE-1366x768.png`
- `docs/evidence/qa-fix/P2-S07-Step3-TooManyNames-1366x768.png`
- `docs/evidence/qa-fix/P2-S08-SingleReview-1920x1080.png`
- `docs/evidence/qa-fix/P2-S08-FamilyReview-1366x768.png`
- `docs/evidence/qa-fix/P2-S09-SingleReceipt-1920x1080.png`
- `docs/evidence/qa-fix/P2-S09-FamilyReceipt-1366x768.png`

## Diff review

- Zero new dependencies, zero `List.sort` calls, zero changes to prices, discounts, validation rules, or data file formats.
- Family Meal Deal receipt preserves `"Calculated recursively over the " + bundle.plotCount() + "-node bundle tree."` verbatim.
- All Java files remain under 300 lines with zero warnings from `ArchitectureChecks`.
- Pending Len: spot-check the kiosk ordering flows and banners by hand on the rebuilt executable after Phase 4.
