# Final QA user test - Jollibye kiosk

Tested: 2026-12-07T07:55+08:00 to 2026-12-07T08:20+08:00
Build: `out/windows/Jollibye-Windows.zip` (Jollibye.exe) and `out/jollibye.jar`, built 2026-12-06 21:11, resources identical to `src/main/resources` at commit `818bdaa`.
Tester: Claude Code, at Len's request.
Status: Report only.
No code was changed.

## How it was tested

The zip was unpacked into a scratch folder and `Jollibye.exe` was launched there; it started full screen and stayed running.
The flows were then driven inside the real app (the same `jollibye.App` from the release JAR) by a scratch test driver that clicks buttons, types into fields, and takes scene screenshots.
Each run used its own copy of `data/` and `backend/`, so the repository's `data/` and `backend/jollibye_data.sql` were not touched.
Sizes covered: 1920x1080, 1366x768, and 1536x864 (what this laptop shows at 125% Windows scaling).
Limits: touch input, real fullscreen switching, and printing were not tested; clicks were synthetic events, not a physical mouse.
Screenshots are in [qa-final-2026-12-07/](qa-final-2026-12-07/).

## What passed

- Attract, Home, Plot Menu filters, Plot Map selection and re-selection, Build Combo, Guest Details, Review, and Receipt completed a single-plot order (B-0054, total checked by hand: correct).
- Family Meal Deal 4-step flow placed a 3-plot QUIE bundle with the 10% discount and per-plot headstone and add-ons (total checked by hand: correct).
- Reserved and occupied plots on the Plot Map cannot be selected.
- Validation messages appear for blank fields, a bad phone number, and `|` in the epitaph.
- Waitlist join, staff login (blank, wrong, valid), Ctrl+Shift+A, logout confirm, Approve Next (FIFO), Undo Last Action, linear search, and Find by ID all worked.
- The 60-second idle timeout returned to the Attract screen.

## Findings, most severe first

### High

1. **Edit Order on the Review screen throws the whole order away.**
   In the single-plot flow it returns to Build Combo with Granite, no epitaph, no add-ons, and empty guest fields.
   In the Family Meal Deal it resets to Family Terrace, 4 plots.
   Screenshot: `1920-08b-edit-order-reset.png`.
2. **At 1366x768 the Grand Total and Confirm & Place Order are below the fold on the single-plot Review screen.**
   The customer has to scroll to find the main button; with several add-ons it is fully hidden.
   Screenshot: `1366-08-review.png`.

### Medium

3. Family Meal Deal silently drops extra occupant names: 4 names for 3 plots keeps the first 3 with no warning (`1920-07g-too-many-names.png`).
4. Family Meal Deal with a sold-out section (Sunrise Lawn) still shows an Order Tray estimate of ₱648,000.00 for plots that cannot be bought (`1920-07c-sunr.png`).
5. The Plot Map button reads "Build Your Com..." at 1366x768 (`1366-04-plotmap.png`).
6. Toasts cover content: the stepper during validation errors, the top of the Receipt and Waitlist ticket cards, and the staff search and sort controls after login (`1920-05c-pipe.png`, `1920-09-receipt.png`, `1366-15-bookings.png`).
7. A wrong staff password shows the error three times: two inline messages plus a modal "Login Failed" dialog (`1920-12b-login-wrong.png`).
8. Review has no price breakdown; on the Family Meal Deal it shows Granite ₱18,000.00 and Burial Steak +₱15,000.00 without "x3", so ₱274,500.00 cannot be checked by the customer (`1920-07g-too-many-names.png`).
9. Dashboard KPI cards do not span the row: at 1920 they stop about 185px short of the charts' right edge, and at 1366 they wrap 4 + 2 with a large empty gap (`1920-13-dashboard.png`, `1366-13-dashboard.png`).
10. "Occupant Name" is not labeled required, but leaving it blank gives "Occupant name is required." (`1366-06-guest-errors.png`).
11. The "To be determined" button is 44px tall, below the 64px kiosk touch size set in KIOSK_REDESIGN r1 (`1920-06-guest.png`).

### Low and polish

12. Plot Menu at 1920: Garden of Rest and Quiet Corner photos are 18px taller, so their titles and prices sit lower than the other three cards (`1920-03-plotmenu.png`).
13. The Plot Map legend's "Reserved" badge is 31px tall while the others are 27px; the Family Meal Deal rail calls the same status "ON HOLD".
14. Staff sort toggles change height when selected (35px to 41px), and the active sidebar button shifts by 1px.
15. Search hints are cut off in Bookings ("...phone") and Plots ("HILL-R2-0") (`1920-15-bookings.png`).
16. Guest Details at 1920 uses 1380px-wide inputs and leaves the lower half of the card empty (`1920-06-guest.png`).
17. The Receipt lists only plot, buyer, and headstone (no add-ons or occupant), and the family receipt shows developer wording: "Calculated recursively over the 3-node bundle tree."
18. Timing captions show "us" instead of "µs" (for example "441.3 us").
19. "Offer Freed Plot to Next Guest" is enabled when no plot is free and answers with a dialog; the dialog's red X icon looks like a close button but is not one (`1920-20b-alert.png`).
20. Review shows Epitaph "(None)" but Add-Ons "None"; waitlist ticket W-0004 says "#3 in line", which can read as a mismatch (`1920-10b-waitlist-ticket.png`).
21. The Home card promises "CC 104 credits", but About lists no team members and leaves most of the screen empty (`1920-11-about.png`).
22. The idle timeout drops an order in progress with no "Still there?" warning.
23. Back from Build Combo to the Plot Map loses the selected plot.
24. When the epitaph error appears, the text box shrinks and the help text moves up by 8px.
25. The phone field accepts letters until submit.
26. Packaging: the zip has no README for the instructor, and `java -jar jollibye.jar` only works on a JDK that bundles JavaFX (such as Liberica Full); the exe does not have this problem.
27. The Attract background photo shows color banding in the sky and grass (`exe-attract-125pct.png`).

## Suggested fix order

Fix 1 and 2 first, then 3 to 11 in one pass, and treat 12 to 27 as optional polish before the demo.
