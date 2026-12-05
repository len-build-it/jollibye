# Jollibye - CC 104 Presentation Slide Outline

Created: 2026-11-25T11:02:35+08:00
Updated: 2026-11-25T11:02:35+08:00
Status: Ready for Len to build PowerPoint slides and assign presenter names

## Pre-demo checklist (Demo Data Reset)

1. Delete the `data/` folder next to `jollibye.jar` (or in the project root) before starting the presentation so the app boots with fresh seed data (176 plots, sold-out `SUNR`, `B-0042` Ana Dela Cruz, 3 pending bookings, 2 `SUNR` waitlist entries).
2. Confirm BellSoft Liberica Full JDK 21 is active (`java -version`).
3. Launch with `java -jar jollibye.jar` (or IntelliJ run configuration `Jollibye`).

## Slide 1: Title and Parody Disclaimer

- **Talking points**: Introduce Jollibye ("Bida ang himlay." / "A service to die for."), a cemetery plot reservation and management kiosk built in Java 21 + JavaFX for CC 104.
  State clearly that Jollibye is an original student parody with original Bye-Bee artwork and fictional data, not affiliated with any real company.
- **Live demo step**: Show S01 Attract Screen (`AttractScreen.java`) running full screen with Bye-Bee waving and the disclaimer at the bottom.

## Slide 2: The Problem and Proposed System

- **Talking points**: Explain the problems with manual cemetery logbooks: double-booked plots, hard-to-find adjacent family plots, lost waitlist order, slow manual lookups, and irreversible clerical mistakes.
  Introduce Jollibye's two-mode solution: a touch-friendly public customer kiosk and a password-protected staff back office backed by atomic text-file storage.
- **Live demo step**: Tap S01 Attract to open S02 Kiosk Home Screen (`HomeScreen.java`) and briefly open S11 About (`AboutScreen.java`) to highlight the disclaimer and Back/Home navigation.

## Slide 3: GUI Design and Customer Kiosk Tour

- **Talking points**: Highlight the JavaFX CSS theme (`jollibye.css`), large touch targets, inline field validation, live running totals, and friendly counter-crew copy centralized in `Copy.java`.
- **Live demo step**: Open S03 Plot Menu Board (`PlotMenuScreen.java`), pick Premium Hillside (`HILL`) to show S04 Plot Map (`PlotMapScreen.java`), pick an Available plot, fill S05/S06 Customize Order (`CustomizeOrderScreen.java`), show an intentional validation error (e.g., blank field or `|` character) and Clear Fields, then complete S08 Confirmation to S09 Receipt (`ReceiptScreen.java`).

## Slide 4: Data Structures Overview

- **Talking points**: Map every required data structure to its exact class in `CemeteryState.java`:
  - `ArrayList` for master lists of sections, plots, bookings, and waitlist entries.
  - `LinkedList<Plot>` per row for physical plot order.
  - `ArrayDeque<ActivityEntry>` used strictly as a LIFO `Stack` (`push`, `pop`, `peek`) for the Activity Log and Undo.
  - `LinkedList` used strictly as FIFO `Queue`s (`offer`, `poll`, `peek`) for Pending Approvals and per-section Waitlists.
- **Live demo step**: Point back to S04 Plot Map (row `LinkedList`) and enter Staff Login (S12) via either the corner link, 5 clicks on the logo within 3 seconds, or `Ctrl+Shift+A`.

## Slide 5: Staff Back Office - CRUD Operations

- **Talking points**: Walk through the staff navigation side menu (`StaffShell.java`) and Bookings Records (`BookingsView.java`).
  Show how `StaffBookingForm.java` is reused for both Add and Update, how `BookingStatus` enforces valid lifecycle transitions, and how plot statuses stay automatically synchronized.
- **Live demo step**: In S15 Bookings, demonstrate Add, View, Update (changing status or headstone), and Delete with the Yes/Cancel confirmation dialog and green success banner.

## Slide 6: Hand-Written Searching Algorithms (Linear vs Binary Search)

- **Talking points**: Explain why Java's built-in search/sort utilities are banned and verified by `ArchitectureChecks.java`.
  Compare `LinearSearch` (O(n), works on unsorted lists, checks buyer/occupant/contact/plot/ID) with `BinarySearch` (O(log n), requires an ID-sorted list prepared by `MergeSort`, halves the search range each step).
- **Live demo step**: In S15 Bookings, type `"Dela Cruz"` in the search bar (Linear Search) and note the algorithm + microsecond timing in the status line; then type `"B-0042"` in Find by ID (Merge Sort + Binary Search) and point out the exact hit and timing.

## Slide 7: Hand-Written Sorting Algorithms (Merge Sort vs Insertion Sort)

- **Talking points**: Explain that `TableView` header sorting is disabled (`setSortable(false)`) so every sort runs through `jollibye.algorithms`.
  Contrast recursive `MergeSort` (stable, guaranteed O(n log n) divide-and-conquer) with `InsertionSort` (stable, O(n^2) worst case, O(n) on nearly sorted data).
- **Live demo step**: In S15/S16 Bookings, sort by Total Price and Buyer Name using both Merge Sort and Insertion Sort in Ascending and Descending order, pointing out the status line showing which algorithm ran and how long it took.

## Slide 8: Queue in Action - Pending Approvals and Waitlists

- **Talking points**: Explain FIFO fairness in two real workflows:
  1. Pending Approvals (`ApprovalService.java`): kiosk orders queue by `createdAt`; Approve Next confirms payment for the oldest booking first.
  2. Section Waitlists (`WaitlistService.java`): sold-out `SUNR` queues families in arrival order; freeing a `SUNR` plot allows staff to click "Offer Freed Plot", dequeue the front guest, and prefill a Pending booking.
- **Live demo step**: Open S19 Pending Approvals (`PendingApprovalsView.java`) and click Approve Next on the highlighted FIFO head; then open S20 Waitlists (`WaitlistsView.java`) to show the `SUNR` queue (and demonstrate Offer Freed Plot if a `SUNR` booking was cancelled).

## Slide 9: Stack in Action - Activity Log and Safe Undo

- **Talking points**: Explain LIFO undo (`ActivityService.java`): every change pushes an `ActivityEntry` with `before` and `after` snapshots onto `activityStack`.
  Before undoing, Jollibye verifies the live record still matches `after` so newer edits are never overwritten; if valid, it restores `before`, syncs plot status, pops the stack, and saves.
- **Live demo step**: Open S21 Activity Log (`ActivityLogView.java`), show newest actions on top, click Undo Last Action to restore the deleted/modified booking, and verify in Bookings that it returned.

## Slide 10: Recursion - Family Meal Deal Tree and Merge Sort

- **Talking points**: Walk through `FamilyBundle.java` and `BundleNode.java`.
  A Family Meal Deal reserves 2 to 6 adjacent plots walked from a row's `LinkedList<Plot>` (10% off base price for 3+).
  The bookings form a linked chain tree; `totalPrice()` and `plotCount()` have no loops - base case is `node.next() == null`, recursive step adds the current booking to the recursive result of `node.next()`.
  Mention `MergeSort.java` as a second recursive operation.
- **Live demo step**: Return to Kiosk Home, open S07 Family Meal Deal (`FamilyDealScreen.java`), pick 4 adjacent plots in Family Terrace (`FAMT`), review the discounted total, place the order, and show S09 Receipt displaying the recursive plot count and total.

## Slide 11: Analytics Dashboard, Persistence, and Wrap-Up

- **Talking points**: Show live on-demand analytics (`DashboardView.java` + `AnalyticsService.java`): confirmed revenue, occupancy pie chart, section revenue bar chart, daily revenue line chart, add-on popularity, and joke metrics ("100% customer retention rate", "0 resident complaints").
  Highlight text-file persistence (`TextFileDataStore.java`), atomic saves, and confirmed Staff Exit.
- **Live demo step**: Show S13 Dashboard, click Exit System (confirm Yes), relaunch `jollibye.jar`, and confirm the newly created orders and activity stack survived restart.

## Slide 12: Q&A - Expected Instructor Questions

- **Talking points**: Be ready with concise answers (full cheat sheet in `docs/team/TEAM_GUIDE.md`):
  - Built-in sorts avoided and enforced automatically by `ArchitectureChecks.java`.
  - Complexities: Linear O(n), Binary O(log n), Merge O(n log n), Insertion O(n^2) / O(n).
  - Persistence without SQL: five UTF-8 pipe-delimited files in `data/` with atomic temp-file replacement.
  - Undo safety: after-state snapshot check prevents overwriting newer changes.
  - Base case of recursion: `node.next() == null` in `FamilyBundle.java` and `items.size() <= 1` in `MergeSort.java`.
- **Live demo step**: Keep IntelliJ or `CheckRunner` (`.\scripts\check.ps1`) ready to show all 16 automated check suites passing live if asked.
