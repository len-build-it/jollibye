# Jollibye - CC 104 Final Project Documentation

Created: 2026-11-25T11:02:30+08:00
Updated: 2026-11-25T11:02:30+08:00
Status: Draft ready for Len to insert screenshots, fill team names, and export to PDF

## 1. Cover page

- Institution: [Insert University / College Name]
- Department: [Insert Department / Program]
- Course: CC 104 - Data Structures and Algorithms
- Project Title: Jollibye: Cemetery Plot Reservation and Management Kiosk
- Tagline: "A service to die for." / "Bida ang himlay."
- Submitted by: [Insert Group Members Here]
- Submitted to: [Insert Instructor Name Here]
- Date: [Insert Submission Date Here]

## 2. Project title

**Jollibye: A Fast-Food Parody Cemetery Point-of-Sale and Plot Management Kiosk in JavaFX**

Student parody notice: Jollibye is an original student project created solely for CC 104 and is not affiliated with, sponsored by, or endorsed by any real company.

## 3. Introduction and background

Cemetery plot reservation and record management are traditionally handled through paper logbooks or disconnected spreadsheets.
Searching for available plots in a specific row, reserving adjacent family plots, tracking pending counter payments, managing waitlists for full sections, and correcting clerical errors quickly become error-prone without structured data management.

Jollibye addresses these operational problems inside a single standalone Java 21 desktop application built with JavaFX from BellSoft Liberica Full JDK 21.
To make the classroom demonstration engaging and memorable, Jollibye presents cemetery booking through a cheerful fast-food self-service kiosk parody featuring an original haloed bee mascot named Bye-Bee.
Customers browse cemetery sections like a menu board, pick available plots from a live row map, customize headstones and add-on upsells, build multi-plot Family Meal Deals, or join waitlists for sold-out sections.
Staff members authenticate into a back-office console to approve counter payments in arrival order, manage booking and plot records with hand-written search and sort algorithms, offer freed plots to waitlisted families, undo recent changes safely, and review live business analytics.

## 4. Project objectives

1. Build a responsive, full-screen JavaFX desktop kiosk that separates public customer ordering from authenticated staff back-office administration.
2. Apply all required Java data structures (`ArrayList`, `LinkedList`, `Stack` via `ArrayDeque`, and `Queue` via `LinkedList`) in genuine, observable product workflows.
3. Implement hand-written searching (`LinearSearch`, `BinarySearch`) and sorting (`MergeSort`, `InsertionSort`) algorithms without calling Java's built-in sorting or binary-search utilities.
4. Demonstrate recursion through both the `FamilyBundle` tree calculation (`totalPrice` and `plotCount`) and recursive `MergeSort`.
5. Persist all records, plot statuses, waitlist queues, and undoable activity history in local UTF-8 plain-text files with atomic replacement and no external database or third-party dependencies.
6. Keep the codebase clean, modular, and verifiable through a hand-written automated check suite (`CheckRunner`) and architecture boundary checks (`ArchitectureChecks`).

## 5. System features and functionalities

- **FEAT-001 Kiosk shell and navigation**: Full-screen landscape stage (`src/main/java/jollibye/App.java`), single-scene `Navigator` (`src/main/java/jollibye/ui/common/Navigator.java`), 60-second `IdleTimer` (`src/main/java/jollibye/ui/common/IdleTimer.java`), `Notifier` banners/dialogs (`src/main/java/jollibye/ui/common/Notifier.java`), and staff-only confirmed Exit System.
- **FEAT-002 Staff access**: Visible Staff Login corner link plus secret triggers (5 logo clicks within 3 seconds tracked by `src/main/java/jollibye/ui/common/SecretClickTracker.java`, or `Ctrl+Shift+A`) opening `src/main/java/jollibye/ui/staff/StaffLoginScreen.java`, authenticated by `src/main/java/jollibye/auth/AuthService.java` using SHA-256 hashing.
- **FEAT-003 Plot catalog and map**: Five sections totaling 176 plots (`HILL`, `GRDN`, `SUNR`, `FAMT`, `QUIE`) rendered on `src/main/java/jollibye/ui/kiosk/PlotMenuScreen.java` and `src/main/java/jollibye/ui/kiosk/PlotMapScreen.java`, with `SUNR` seeded sold out.
- **FEAT-004 Booking and customization**: `src/main/java/jollibye/ui/kiosk/CustomizeOrderScreen.java`, `src/main/java/jollibye/ui/kiosk/CustomizationForm.java`, and `src/main/java/jollibye/ui/kiosk/PricePanel.java` validate fields via `src/main/java/jollibye/domain/Validator.java`, compute centavo-accurate totals via `src/main/java/jollibye/domain/Catalog.java`, review on `src/main/java/jollibye/ui/kiosk/OrderConfirmScreen.java`, and print an on-screen receipt on `src/main/java/jollibye/ui/kiosk/ReceiptScreen.java`.
- **FEAT-005 Waitlist and pending approvals**: Customer waitlist joining on `src/main/java/jollibye/ui/kiosk/WaitlistScreen.java`, staff FIFO approval queue on `src/main/java/jollibye/ui/staff/PendingApprovalsView.java`, and staff waitlist offering on `src/main/java/jollibye/ui/staff/WaitlistsView.java`.
- **FEAT-006 Family Meal Deal**: `src/main/java/jollibye/ui/kiosk/FamilyDealScreen.java` reserves 2 to 6 adjacent plots in a row (10% base-price discount for 3 or more) linked into a `src/main/java/jollibye/domain/FamilyBundle.java` chain tree.
- **FEAT-007 Records management**: `src/main/java/jollibye/ui/staff/BookingsView.java`, `src/main/java/jollibye/ui/staff/StaffBookingForm.java`, and `src/main/java/jollibye/ui/staff/PlotsView.java` provide Add, View, Update, Cancel, Delete, Clear Fields, Linear Search, Binary Search by ID, and selectable Merge Sort / Insertion Sort with execution timing.
- **FEAT-008 Activity log and undo**: `src/main/java/jollibye/activity/ActivityService.java` and `src/main/java/jollibye/ui/staff/ActivityLogView.java` maintain a persistent LIFO stack with safe after-state verification before undoing.
- **FEAT-009 Business analytics dashboard**: `src/main/java/jollibye/analytics/AnalyticsService.java` and `src/main/java/jollibye/ui/staff/DashboardView.java` compute confirmed revenue, occupancy, sales by section, add-on popularity, daily revenue trends, and parody metrics on demand using JavaFX pie, bar, and line charts.
- **FEAT-010 Text-file persistence**: `src/main/java/jollibye/persistence/TextFileDataStore.java` saves and loads `sections.txt`, `plots.txt`, `bookings.txt`, `waitlist.txt`, and `activity.txt` in `data/` using pipe-delimited UTF-8 lines, atomic temp-file replacement, and skip-and-report error recovery.

## 6. GUI design and screenshots

The visual theme lives in `src/main/resources/jollibye/jollibye.css`, paired with original mascot and logo artwork in `src/main/resources/jollibye/images/logo.png`, `src/main/resources/jollibye/images/byebee-wave.png`, `src/main/resources/jollibye/images/byebee-celebrate.png`, and `src/main/resources/jollibye/images/byebee-sorry.png`.
Kiosk screens use warm cream surfaces, crimson primary actions, honey accents, and 72 px touch buttons; staff screens use a calmer back-office ground with a dark side menu and non-sortable `TableView` tables (`src/main/java/jollibye/ui/staff/StaffTables.java`).

Insert Len's 1920 by 1080 screenshots captured during the Phase 9 live walkthrough into the placeholders below:

- `[INSERT SCREENSHOT: docs/evidence/screenshots/S01-attract.png - S01 Attract Screen]`
- `[INSERT SCREENSHOT: docs/evidence/screenshots/S02-home.png - S02 Kiosk Home Screen]`
- `[INSERT SCREENSHOT: docs/evidence/screenshots/S03-plot-menu.png - S03 Plot Menu Board]`
- `[INSERT SCREENSHOT: docs/evidence/screenshots/S04-plot-map.png - S04 Plot Map]`
- `[INSERT SCREENSHOT: docs/evidence/screenshots/S05-customize.png - S05 Customize Your Order]`
- `[INSERT SCREENSHOT: docs/evidence/screenshots/S06-order-summary.png - S06 Live Order Summary]`
- `[INSERT SCREENSHOT: docs/evidence/screenshots/S07-family-deal.png - S07 Family Meal Deal Builder]`
- `[INSERT SCREENSHOT: docs/evidence/screenshots/S08-order-confirm.png - S08 Order Confirmation]`
- `[INSERT SCREENSHOT: docs/evidence/screenshots/S09-receipt.png - S09 On-Screen Receipt]`
- `[INSERT SCREENSHOT: docs/evidence/screenshots/S10-waitlist.png - S10 Waitlist Join and Ticket]`
- `[INSERT SCREENSHOT: docs/evidence/screenshots/S11-about.png - S11 About and Parody Disclaimer]`
- `[INSERT SCREENSHOT: docs/evidence/screenshots/S12-staff-login.png - S12 Staff Login]`
- `[INSERT SCREENSHOT: docs/evidence/screenshots/S13-dashboard.png - S13 Staff Analytics Dashboard]`
- `[INSERT SCREENSHOT: docs/evidence/screenshots/S14-staff-menu.png - S14 Staff Navigation Side Menu]`
- `[INSERT SCREENSHOT: docs/evidence/screenshots/S15-bookings.png - S15 Bookings Records Table]`
- `[INSERT SCREENSHOT: docs/evidence/screenshots/S16-sort-control.png - S16 Sort Control and Timing Line]`
- `[INSERT SCREENSHOT: docs/evidence/screenshots/S17-booking-form.png - S17 Staff Booking Form]`
- `[INSERT SCREENSHOT: docs/evidence/screenshots/S18-plots.png - S18 Plots Records Table]`
- `[INSERT SCREENSHOT: docs/evidence/screenshots/S19-pending.png - S19 Pending Approvals Queue]`
- `[INSERT SCREENSHOT: docs/evidence/screenshots/S20-waitlists.png - S20 Section Waitlists Queue]`
- `[INSERT SCREENSHOT: docs/evidence/screenshots/S21-activity-log.png - S21 Activity Log Stack]`
- `[INSERT SCREENSHOT: docs/evidence/screenshots/S22-success-banner.png - S22 Success Banner]`
- `[INSERT SCREENSHOT: docs/evidence/screenshots/S23-error-dialog.png - S23 Error Dialog]`
- `[INSERT SCREENSHOT: docs/evidence/screenshots/S24-confirm-dialog.png - S24 Confirmation Dialog]`
- `[INSERT SCREENSHOT: docs/evidence/screenshots/S25-validation.png - S25 Field Validation States]`
- `[INSERT SCREENSHOT: docs/evidence/screenshots/S26-undo-refused.png - S26 Undo Refused Dialog]`
- `[INSERT SCREENSHOT: docs/evidence/screenshots/S27-empty-state.png - S27 Empty States with Bye-Bee]`

## 7. Data structures and algorithms used

### Data structures

| Data structure | Java implementation | Location | Role in Jollibye |
| --- | --- | --- | --- |
| ArrayList | `java.util.ArrayList` | `src/main/java/jollibye/store/CemeteryState.java` | Master lists of sections, plots, bookings, and waitlist entries. |
| Linked List | `java.util.LinkedList<Plot>` | `src/main/java/jollibye/store/CemeteryState.java` (`rowsBySection`) | Physical row order of plots, walked by `PlotMapScreen` and `BookingService.findAdjacentAvailableRuns`. |
| Stack (LIFO) | `java.util.ArrayDeque<ActivityEntry>` (`push`, `pop`, `peek`) | `src/main/java/jollibye/store/CemeteryState.java` (`activityStack`) | Stores actions newest-on-top for `ActivityService.undoLast` and `ActivityLogView`. |
| Queue (FIFO) | `java.util.LinkedList` (`offer`, `poll`, `peek`) | `src/main/java/jollibye/store/CemeteryState.java` (`pendingQueue`, `waitlistQueues`) | Serves pending counter approvals and per-section sold-out waitlists in arrival order. |
| Chain Tree | `BundleNode` / `FamilyBundle` | `src/main/java/jollibye/domain/BundleNode.java`, `src/main/java/jollibye/domain/FamilyBundle.java` | Links bookings in a Family Meal Deal for recursive total price and plot count calculation. |

### Algorithms and complexity

| Algorithm | Implementation | Time complexity | Where used |
| --- | --- | --- | --- |
| Linear Search | `src/main/java/jollibye/algorithms/LinearSearch.java` | O(n) | Free-text case-insensitive search across bookings and plots in `src/main/java/jollibye/records/RecordQueryHelper.java`. |
| Binary Search | `src/main/java/jollibye/algorithms/BinarySearch.java` | O(log n) | Exact booking or plot lookup by ID on an ID-sorted copy (`indexOf` iterative, plus `indexOfRecursive` for demonstration). |
| Merge Sort (recursive) | `src/main/java/jollibye/algorithms/MergeSort.java` | O(n log n) | Stable, non-mutating recursive sort selectable in staff records and used to rebuild sorted row lists and queues. |
| Insertion Sort | `src/main/java/jollibye/algorithms/InsertionSort.java` | O(n^2) worst / O(n) nearly sorted | Stable, non-mutating sort selectable side-by-side with Merge Sort in staff records. |
| Recursion | `src/main/java/jollibye/domain/FamilyBundle.java` | O(k) for k plots | `totalPrice()` and `plotCount()` walk the `BundleNode` chain with no loops (base case: `node.next() == null`). |

## 8. Explanation of the source code

The codebase enforces strict inward-only layer boundaries verified automatically by `src/test/java/jollibye/checks/ArchitectureChecks.java` and `src/test/java/jollibye/checks/SourceScanner.java`:

- **Entry point (`jollibye`)**: `src/main/java/jollibye/Launcher.java` delegates to `src/main/java/jollibye/App.java`, which loads `TextFileDataStore`, instantiates all services, wires `Navigator` and `IdleTimer`, and starts the full-screen stage.
- **Algorithms (`jollibye.algorithms`)**: Zero project dependencies; contains `LinearSearch.java`, `BinarySearch.java`, `MergeSort.java`, `InsertionSort.java`, and `SortAlgorithm.java`.
- **Domain (`jollibye.domain`)**: Pure business entities and invariants (`Money.java`, `Section.java`, `Plot.java`, `PlotStatus.java`, `Booking.java`, `BookingStatus.java`, `Headstone.java`, `AddOn.java`, `Catalog.java`, `WaitlistEntry.java`, `ActivityAction.java`, `RecordType.java`, `ActivityEntry.java`, `Validator.java`, `ValidationException.java`, `BundleNode.java`, `FamilyBundle.java`).
- **In-memory store (`jollibye.store`)**: `CemeteryState.java`, `DataStore.java`, `LoadReport.java`, `PersistenceException.java`, and `RecordSnapshot.java`.
- **Persistence (`jollibye.persistence`)**: `TextFileDataStore.java`, `SeedData.java`, `SectionCodec.java`, `PlotCodec.java`, `BookingCodec.java`, `WaitlistCodec.java`, and `ActivityCodec.java`.
- **Feature services**: `jollibye.booking` (`BookingService.java`, `ApprovalService.java`, `CancellationResult.java`), `jollibye.records` (`RecordsService.java`, `RecordQueryHelper.java`, `BookingSortField.java`, `PlotSortField.java`, `SortDirection.java`, `TimedResult.java`), `jollibye.waitlist` (`WaitlistService.java`, `WaitlistJoinResult.java`), `jollibye.activity` (`ActivityService.java`), `jollibye.analytics` (`AnalyticsService.java`, `DashboardMetrics.java`, `SectionMetric.java`, `AddOnMetric.java`), and `jollibye.auth` (`AuthService.java`, `StaffSession.java`).
- **User interface (`jollibye.ui.*`)**: Shared UI utilities in `jollibye.ui.common` (`Copy.java`, `Images.java`, `UiControls.java`, `Notifier.java`, `IdleTimer.java`, `Navigator.java`, `SecretClickTracker.java`, `Services.java`), kiosk screens in `jollibye.ui.kiosk`, and staff screens in `jollibye.ui.staff`.
- **Automated checks (`src/test/java/jollibye/checks`)**: `CheckRunner.java` executes 15 check suites covering architecture rules, algorithms, domain invariants, validation, recursion, persistence, every service, and close-and-reopen undo recovery (`RestartChecks.java`).

### Demo data reset procedure

Before any live demonstration, delete the `data/` folder located next to `jollibye.jar` (or in the project root when running from IntelliJ or `.\scripts\run.ps1`).
On the next launch, `TextFileDataStore` detects the missing files and reloads the clean `SeedData` baseline (5 sections, 176 plots, sold-out `SUNR`, `B-0042` Ana Dela Cruz on `HILL-R2-07`, 3 pending bookings, 2 `SUNR` waitlist entries, and an empty activity log).

## 9. Conclusion and recommendations

Jollibye demonstrates that classic data structures and hand-written algorithms fit naturally into a real desktop workflow when cleanly separated from the user interface and storage layer.
Every required structure (`ArrayList`, `LinkedList`, `Stack`, `Queue`), every hand-written algorithm (`LinearSearch`, `BinarySearch`, `MergeSort`, `InsertionSort`), and recursive evaluation (`FamilyBundle` and `MergeSort`) plays a visible role that can be inspected in both the live GUI and repeatable automated checks.

### Recommendations for future work

- Add optional receipt export to PDF or printable HTML once third-party libraries or printer hardware are in scope.
- Support multi-station concurrent staff access backed by a relational database if deployment grows beyond a single kiosk.
- Add role-based staff accounts and password rotation if deployed outside a classroom demo environment.
