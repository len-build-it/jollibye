# Jollibye team guide

Created: 2026-11-25T09:55:00+08:00
Updated: 2026-12-06T21:25:00+08:00
Revision: 4
Status: Finalized with real repository paths; presenter names and speaking assignments left for Len

## Why you are reading this

This guide explains how Jollibye works, where every course requirement lives in the real codebase, and how to answer instructor questions during the CC 104 final presentation.
Read it once fully, then focus on the speaking part assigned to you.

## What Jollibye is, in one minute

Jollibye is a Java 21 + JavaFX desktop kiosk for a fictional cemetery.
It is a student parody of a fast-food self-service kiosk: choosing a grave feels like ordering a combo meal.
Plots are shown on a menu board, extras are upsells, family bundles are Family Meal Deals, and booking numbers are order numbers.
The mascot is Bye-Bee, a bee in a striped diner cap and red bow tie, the slogan is "Bida ang himlay.", and the tagline is "A service to die for."
The About screen states clearly that this is a student parody not affiliated with any real company.

There are two kinds of users.
Customers use the public kiosk screens with no account: they browse plots, order a plot, join a waitlist for a sold-out section, or build a 2 to 6 plot Family Meal Deal.
Staff log in to review the analytics dashboard, manage bookings and plots, approve pending orders, manage waitlists, undo recent actions, and safely exit the kiosk.

## How to run and reset demo data

1. Install BellSoft Liberica Full JDK 21, which includes JavaFX (`javafx.controls`).
2. **Reset demo data before presenting**: delete the `data/` folder next to `jollibye.jar` (or in the project root) so the app loads fresh seed data (5 sections, 176 plots, sold-out `SUNR`, booking `B-0042` Ana Dela Cruz on `HILL-R2-07`, 3 pending bookings, 2 `SUNR` waitlist entries, and an empty activity log).
3. Run `java -jar out\jollibye.jar`, or run `.\scripts\run.ps1`, or open the project in IntelliJ IDEA and run the `Jollibye` configuration.
4. To run all 16 automated check suites in front of the instructor, run `.\scripts\check.ps1` or the IntelliJ `Checks` configuration.
5. Staff Login is reachable from the small "Staff Login" link at the bottom corner, by clicking the Jollibye logo five times within 3 seconds, or by pressing `Ctrl+Shift+A`.
6. The demo staff credentials are shared privately by Len in group chat and are never written in documents.
7. Only logged-in staff can close the kiosk, using Exit System in the staff side menu (which confirms and saves before closing).

## How the brief maps to the real codebase

| Brief requirement | Screen / class |
| --- | --- |
| Login Page | `src/main/java/jollibye/ui/staff/StaffLoginScreen.java` (S12) |
| Dashboard | `src/main/java/jollibye/ui/staff/DashboardView.java` (S13) and `src/main/java/jollibye/ui/kiosk/HomeScreen.java` (S02) |
| Navigation Menu | `HomeScreen.java` kiosk tiles and `src/main/java/jollibye/ui/staff/StaffShell.java` side menu (S14) |
| Input Forms | `src/main/java/jollibye/ui/kiosk/CustomizationForm.java`, `WaitlistScreen.java`, `src/main/java/jollibye/ui/staff/StaffBookingForm.java` |
| Data Table | `BookingsView.java`, `PlotsView.java`, `PendingApprovalsView.java`, `WaitlistsView.java`, `ActivityLogView.java` (column header sorting disabled via `StaffTables.java`) |
| Search Bar | `src/main/java/jollibye/ui/staff/BookingsView.java` and `PlotsView.java` |
| Sorting Option | `BookingsView.java`, `PlotsView.java`, and `src/main/java/jollibye/ui/staff/StaffTables.java` |
| Add, View, Update, Delete | `BookingsView.java`, `StaffBookingForm.java`, and `src/main/java/jollibye/records/RecordsService.java` |
| Clear Fields | `CustomizeOrderScreen.java`, `FamilyDealScreen.java`, `WaitlistScreen.java`, `StaffBookingForm.java`, `BookingsView.java`, `PlotsView.java` |
| Exit System | `StaffShell.java` (confirmed staff-only exit; window close button consumed in `App.java`) |
| Notifications | `src/main/java/jollibye/ui/common/Notifier.java` (4-second green success banners, error dialogs, Yes/Cancel confirmations) |

## Data structures, in plain words

| Structure | Real path | What to say |
| --- | --- | --- |
| ArrayList | `src/main/java/jollibye/store/CemeteryState.java` | Holds the master lists of sections, plots, bookings, and waitlist entries for fast indexed access. |
| Linked List | `CemeteryState.java` (`rowsBySection`), `PlotMapScreen.java`, `BookingService.java` | Each cemetery row is a `LinkedList<Plot>` in physical order, walked by the plot map and by the Family Meal Deal adjacent-plot finder. |
| Stack | `CemeteryState.java` (`activityStack`), `src/main/java/jollibye/activity/ActivityService.java` | An `ArrayDeque<ActivityEntry>` used strictly via `push`, `pop`, and `peek`; newest actions sit on top so Undo reverses the most recent action first (LIFO). |
| Queue | `CemeteryState.java` (`pendingQueue`, `waitlistQueues`), `ApprovalService.java`, `WaitlistService.java` | `LinkedList` queues used strictly via `offer`, `poll`, and `peek`; pending approvals and sold-out waitlists are served in arrival order (FIFO). |

## Algorithms, in plain words

All searching and sorting is hand-written in `src/main/java/jollibye/algorithms/`; `src/test/java/jollibye/checks/ArchitectureChecks.java` automatically fails if any product file calls built-in Java sort or binary search methods.

- `LinearSearch.java` (O(n)): checks every record one by one against a predicate; powers free-text search in `BookingsView` and `PlotsView`.
- `BinarySearch.java` (O(log n)): searches an ID-sorted copy (sorted first by `MergeSort`) by halving the range each step; includes both iterative `indexOf` and recursive `indexOfRecursive`.
- `MergeSort.java` (O(n log n)): recursive divide-and-conquer sort that is stable and returns a new sorted list without mutating the input.
- `InsertionSort.java` (O(n^2) worst case, O(n) nearly sorted): stable sort that inserts each element into its proper position in the sorted prefix.
- `SortAlgorithm.java`: enum letting staff switch between Merge Sort and Insertion Sort while the UI status bar displays the algorithm name and elapsed time (`TimedResult.java`).

## The recursive operation

In `src/main/java/jollibye/domain/FamilyBundle.java` and `src/main/java/jollibye/domain/BundleNode.java`, a Family Meal Deal books 2 to 6 adjacent plots (10% off section base price for 3 or more).
The lead booking is the root node and each subsequent plot in row order is linked as `next`.
`totalPrice()` and `plotCount()` contain no loops:
- **Base case**: when `node.next() == null` (the final plot), return `node.booking().total()` (for price) or `1` (for count).
- **Recursive step**: add the current node's price (or `1`) to the recursive call on `node.next()`.
`MergeSort.java` provides a second recursive operation by recursively sorting the left and right halves of a list.

## Code map (verified paths)

| Package | Path | Responsibility |
| --- | --- | --- |
| Entry point | `src/main/java/jollibye/Launcher.java`, `App.java` | Launches JavaFX, loads persistence, wires all services, configures full-screen stage and idle timer. |
| Algorithms | `src/main/java/jollibye/algorithms/` | `LinearSearch`, `BinarySearch`, `MergeSort`, `InsertionSort`, `SortAlgorithm`. |
| Domain | `src/main/java/jollibye/domain/` | `Money`, `Section`, `Plot`, `PlotStatus`, `Booking`, `BookingStatus`, `Headstone`, `AddOn`, `Catalog`, `WaitlistEntry`, `ActivityAction`, `RecordType`, `ActivityEntry`, `Validator`, `ValidationException`, `BundleNode`, `FamilyBundle`. |
| Store | `src/main/java/jollibye/store/` | `CemeteryState`, `DataStore`, `LoadReport`, `PersistenceException`, `RecordSnapshot`. |
| Persistence | `src/main/java/jollibye/persistence/` | `TextFileDataStore`, `SeedData`, `SectionCodec`, `PlotCodec`, `BookingCodec`, `WaitlistCodec`, `ActivityCodec`. |
| Feature services | `src/main/java/jollibye/{booking,records,waitlist,activity,analytics,auth}/` | `BookingService`, `ApprovalService`, `RecordsService`, `RecordQueryHelper`, `WaitlistService`, `ActivityService`, `AnalyticsService`, `AuthService`. |
| User interface | `src/main/java/jollibye/ui/{common,kiosk,staff}/` | Shared `Copy`, `Notifier`, `Navigator`, `IdleTimer`, `UiControls`, customer kiosk screens S01 to S11, staff screens S12 to S21. |
| Automated checks | `src/test/java/jollibye/checks/` | `CheckRunner` and 16 check classes including `ArchitectureChecks`, `AlgorithmChecks`, `PersistenceChecks`, and `RestartChecks`. |

## Demo script (placeholders for Len)

The full live demonstration takes about 12 minutes; outline slides are in `docs/deliverables/PRESENTATION.md`.

| Part | Presenter | Steps | Time |
| --- | --- | --- | --- |
| 1. Introduction and problem | [Assign presenter] | Group intro, parody disclaimer, cemetery booking problem, S01 Attract and S11 About | 1 min |
| 2. Customer kiosk tour | [Assign presenter] | S02 Home, S03 Menu Board, S04 Plot Map, S05/S06 Customize + validation + Clear Fields, S09 Receipt, S10 Waitlist | 3 min |
| 3. Staff login and CRUD | [Assign presenter] | S12 Staff Login (link or secret trigger), S15 Bookings Add, View, Update, Delete (confirm) | 2 min |
| 4. Hand-written search and sort | [Assign presenter] | Linear Search, Binary Search by ID (`B-0042`), Merge Sort vs Insertion Sort with timing line | 2 min |
| 5. Queue and Stack | [Assign presenter] | S19 Pending Approvals (Approve Next), S20 Waitlists (Offer Freed Plot), S21 Activity Log (Undo Last Action) | 2 min |
| 6. Recursion, analytics, and exit | [Assign presenter] | S07 Family Meal Deal recursive total, S13 Dashboard charts, confirmed Exit + reopen persistence | 2 min |

## Questions the instructor may ask

- Why not use `Collections.sort()` or `TableView` header sorting? The course brief requires hand-written sorting, so we wrote `MergeSort` and `InsertionSort`, disabled `TableColumn` sorting (`setSortable(false)`), and enforce this rule automatically in `ArchitectureChecks.java`.
- What is the time complexity of each algorithm? Linear search is O(n), binary search is O(log n), merge sort is O(n log n), and insertion sort is O(n^2) worst case (O(n) on nearly sorted input).
- Why does binary search require sorted data? Each comparison eliminates half of the remaining range based on ordering, which is only valid when the list is sorted by the same comparator.
- Where is the data saved without a database? Five UTF-8 pipe-delimited files (`sections.txt`, `plots.txt`, `bookings.txt`, `waitlist.txt`, `activity.txt`) in `data/`, written via atomic temporary-file replacement.
- What prevents Undo from overwriting newer edits? `ActivityService.undoLast()` compares the live record against the entry's saved `afterSnapshot` and refuses undo with an error if the record changed later.
- Why use a Stack for the activity log and a Queue for approvals and waitlists? Undo reverses the most recent action first (LIFO), while customer approvals and waitlists must be handled fairly in arrival order (FIFO).
- What is the base case of the recursive operation? In `FamilyBundle.java`, the base case is `node.next() == null` (the last plot in the bundle chain); in `MergeSort.java`, the base case is `items.size() <= 1`.
