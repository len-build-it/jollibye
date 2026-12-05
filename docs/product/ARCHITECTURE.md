# Architecture: Jollibye

Created: 2026-11-21T16:30:37+08:00
Updated: 2026-12-05T17:05:00+08:00
Revision: 6
Status: Approved

## Observed facts and assumptions

### Observed facts

- The course brief `CC-104-FINAL-PROJECT.docx` requires Java, a Swing or JavaFX GUI, a desktop application, and no external database; the instructor later allowed SQL use, so the app also writes a plain SQL export script.
- The brief requires ArrayList, Linked List, Stack, Queue, Linear Search, Binary Search, two sorting algorithms, and one recursive operation.
- The brief requires the team to write its own searching and sorting algorithms.
- The grading weights data structures and algorithms at 40% combined and code organization at 10%.
- The product baseline is `OVERVIEW.md`, `CONSTRAINTS.md`, and `DATA_MODEL.md`, all still Draft.
- The development machine has Oracle JDK 24, which has no JavaFX modules, and no Maven on the shell path, checked 2026-11-21T16:30:37+08:00.
- The repository contains no source code yet.

### Decisions Len gave in chat on 2026-11-21

- The team uses IntelliJ IDEA, so the build is whatever suits IntelliJ best.
- Checks use a hand-written check runner, because nothing outside Java may be used.
- The GUI is JavaFX, for a modern look.
- JavaFX comes from a JDK that bundles it, not from a downloaded library.
- The instructor allows saving to text files.
- The shared JDK is BellSoft Liberica Full JDK 21, and the code targets Java 21.
- Linked lists, stacks, and queues use Java's built-in collections.
- Plot status is saved with each plot.
- The activity log and undo history are saved, so all data, including activity, persists across restarts without a database.
- The project focuses on modularization, and each Java file stays under 300 lines as much as possible.

These are chat decisions only; formal approval of this document is still pending.

### Assumptions, not yet confirmed

- Data volume stays small: tens of sections, a few hundred plots, and a few hundred bookings.
- One person uses the kiosk at a time, so there are no concurrent writers.

## Components, boundaries, and flows

### Layers and dependency direction

Source dependencies point inward only.

```text
ui (JavaFX)  ──►  features (use cases)  ──►  domain + algorithms
                       │
                       ▼
                 DataStore port  ◄──  persistence (text files)

Launcher and App (composition root) build and wire everything.
```

| Layer | Package | Owns | Must not import |
| --- | --- | --- | --- |
| Domain | `jollibye.domain` | Entities, statuses, money, invariants, and validation rules. | JavaFX, file I/O, any other layer. |
| Algorithms | `jollibye.algorithms` | Hand-written linear search, binary search, merge sort, and insertion sort. | Domain, JavaFX, file I/O. |
| Features | `jollibye.booking`, `jollibye.waitlist`, `jollibye.records`, `jollibye.activity`, `jollibye.analytics`, `jollibye.auth` | One service per business capability that orchestrates domain changes, records activity, and asks the store to save. | JavaFX, file I/O. |
| Store port | `jollibye.store` | `CemeteryState`, the single in-memory holder of all records, and the `DataStore` interface that features depend on. | JavaFX, file I/O. |
| Persistence | `jollibye.persistence` | `TextFileDataStore`, which implements `DataStore`, and the line codecs. | JavaFX, features. |
| UI | `jollibye.ui.kiosk`, `jollibye.ui.staff`, `jollibye.ui.common` | Screens, navigation, notifications, CSS theme, pun copy, and the idle timer. | Persistence. |
| Composition root | `jollibye.Launcher` and `jollibye.App` | Building the store, services, and main stage. | Nothing is forbidden; nothing else imports them. |

Algorithms stay generic and take a `Comparator` or predicate, so they can be shown and tested alone during the presentation.

### Modularity

- Each package is one module with one purpose, as listed in the layer table.
- Each Java file holds one top-level class, interface, record, or enum with one responsibility.
- Each Java file should stay under 300 lines, following the modularity rule in `CONSTRAINTS.md`.
- Feature services stay small by splitting a growing capability into focused classes, for example `BookingService` for placing and cancelling orders and `ApprovalService` for the pending queue.
- Screens are composed of small JavaFX components, for example a booking screen built from a plot summary panel, a customization form, and a price panel, each in its own file.
- Shared UI pieces such as buttons, form fields, and banners live once in `jollibye.ui.common` instead of being copied into each screen.
- Each text-file codec handles one record type, for example `BookingCodec` and `PlotCodec`.
- Each algorithm has its own file, so it can be shown and explained alone.

### Responsibilities

- Domain objects guard their own invariants, for example a booking cannot move from Cancelled to Approved.
- Feature services expose one method per user action, such as `placeOrder`, `approveNextPending`, `cancelBooking`, `joinWaitlist`, `searchBookings`, `sortBookings`, and `undoLast`.
- Feature services validate input and throw a `ValidationException` that names the field to fix.
- UI screens are humble: they read form fields, call one service method, and show the result or the error through a shared `Notifier`.
- The pun voice lives only in the UI; services return plain facts.
- Analytics are computed on demand from current records and are never stored.

### JavaFX user interface

- One `Stage` holds one `Scene`, and a `Navigator` swaps the scene's root between kiosk and staff screens.
- Screens are built in plain Java code, and one stylesheet, `jollibye.css`, gives the modern look with colors, rounded buttons, shadows, and large touch targets.
- Team-drawn art and the Bye-Bee mascot live under `src/main/resources/jollibye/images`.
- The stage runs full screen, the full-screen exit key is disabled, and the window close request is consumed, so every exit goes through the confirmed staff Exit action.
- The idle timeout is a `PauseTransition` restarted by a scene-wide input event filter.
- The `Notifier` shows confirmations and errors as `Alert` dialogs and successes as a short in-app banner.
- Data tables use `TableView` with column header sorting turned off, so all sorting goes through the team's own algorithms.
- Search and sort results are copied into the table's `ObservableList` for display only; `FilteredList` and `SortedList` are not used.
- The analytics dashboard may use the built-in JavaFX chart controls, which ship with JavaFX.

### Main flows across layers

1. Customer order: a kiosk screen calls `BookingService.placeOrder`, which validates, creates a Pending booking, adds it to the pending queue, pushes an activity entry, saves, and returns the order number for the receipt.
2. Staff approval: a staff screen calls `BookingService.approveNextPending`, which dequeues the oldest Pending booking, marks it Approved, pushes an activity entry, and saves.
3. Freed plot: cancelling or deleting a booking frees its plot, and the service reports whether that section's waitlist has someone waiting so the UI can offer the plot.
4. Undo: `ActivityService.undoLast` pops the newest entry and applies its inverse through the same domain rules, then saves.

### Data structure placement

| Requirement | Where it lives |
| --- | --- |
| ArrayList | `CemeteryState` holds master `ArrayList`s of sections, plots, bookings, and waitlist entries. |
| Linked List | Each row is a `java.util.LinkedList<Plot>` of the same `Plot` objects in physical order, used by the plot map. |
| Stack | The activity log is a `Deque<ActivityEntry>` backed by `java.util.ArrayDeque` and used only through `push`, `pop`, and `peek`, newest on top. |
| Queue | The pending-approval queue and one waitlist queue per section are `Queue` objects backed by `java.util.LinkedList`, used only through `offer`, `poll`, and `peek`. |
| Linear Search | Searching bookings by name or any text field. |
| Binary Search | Looking up a booking or plot by ID in a list sorted by ID. |
| Sorting | Merge sort, which is recursive, and insertion sort, both selectable in the records screen. |
| Recursion | Family bundle total price and plot count over the bundle tree, plus merge sort. |

### Source of truth and derived data

- While the app runs, `CemeteryState` is the only source of truth.
- The text files are the durable copy of that state.
- Plot status is primary data and is saved with each plot.
- Booking actions update the plot status in the same operation: a new Pending booking sets Reserved, marking a booking Occupied sets Occupied, and cancelling or deleting sets Available.
- Staff may edit a plot's status directly, for example to mark a plot Occupied by an older burial that has no booking.
- A plot with an active booking cannot be set to Available directly; the booking must be cancelled first.
- On load, a plot whose status disagrees with its active booking is kept as saved and reported to staff.
- The pending queue is derived at load from Pending bookings ordered by `createdAt`, so it has no file of its own.
- Row linked lists are rebuilt at load from the plots list ordered by section, row, and position.
- An ID-sorted copy for binary search is built when needed with the team's own sort, never kept in sync by hand.
- Waitlist queues are primary data and are saved in arrival order.
- Table rows in the UI are display copies and never written back directly.
- The activity stack and its undo data are primary data, saved after every change and restored on start in the same order.
- Each activity entry stores the affected record as it was before and after the action.
- Undo first checks that the record still matches the saved after-state; if anything changed since, undo is refused with an error, so a restored entry never overwrites newer data.
- A successful undo restores the before-state, removes the entry from the stack, and saves.

### Persistence

- Files are `sections.txt`, `plots.txt`, `bookings.txt`, `waitlist.txt`, and `activity.txt` in a `data/` folder next to the JAR.
- Each file starts with a format line such as `#jollibye-bookings v1`, so a future field change can be detected.
- Each record is one UTF-8 line with fields separated by `|`, and input validation rejects `|`, line breaks, and other control characters.
- Activity entries embed the before and after records with their fields separated by the ASCII unit separator character, which validation also rejects.
- Money is stored as whole centavos to avoid floating-point rounding.
- Every change saves all files, and each file is written to a temporary file and then moved over the old one, so a crash never leaves a half-written file.
- Data files are saved before `activity.txt`, so a crash between files can lose at most the newest activity entry, never data.
- If a save fails, the change stays in memory, the user sees an error saying it was not saved, and the next successful save writes everything.
- Seed data is used only when a data file is missing, and existing files are never overwritten by seed data.
- On load, a missing file falls back to seeded sample data, and a malformed line or a booking that points to a missing plot is skipped and reported.
- New IDs continue from the highest ID found at load, so deleted IDs are never reused.

### Trust boundaries

- The kiosk is public, and staff screens are reachable only through a `StaffSession` created by a successful login.
- The visible Staff Login link and the secret trigger both open the same login screen; neither bypasses it.
- Demo credentials are stored as a SHA-256 hash in code, using the standard library, and never appear in documents.
- Logout, exit, and the idle timeout end the staff session.
- Exit is staff-only, asks for confirmation, and saves before closing.

### Threading

- All logic runs on the JavaFX application thread, because the data is small and saves take milliseconds.
- No extra threads, executors, or locks are used.
- The clock is passed in as `java.time.Clock`, so checks can control `createdAt` and timeouts.

### Project, build, and checks

- The project is a native IntelliJ IDEA project with no Maven or Gradle: `jollibye.iml` and shared `.idea` settings are committed, and personal files such as `.idea/workspace.xml` are ignored.
- Source roots are `src/main/java`, `src/main/resources`, and `src/test/java`, and the project SDK is BellSoft Liberica Full JDK 21.
- The code uses the classpath without a `module-info.java`, which keeps setup simple.
- `jollibye.Launcher` holds `main` and starts `jollibye.App`, which extends `javafx.application.Application`; this avoids the "JavaFX runtime components are missing" launch error.
- An IntelliJ JAR artifact, Build > Build Artifacts, produces a runnable `jollibye.jar` with `Main-Class: jollibye.Launcher` and the resources included.
- The JAR runs with `java -jar jollibye.jar` on any machine that has the shared JavaFX-bundled JDK.
- A shared IntelliJ run configuration starts the app, and another runs the check runner.
- The check runner, `jollibye.checks.CheckRunner` in `src/test/java`, is a plain Java `main` that runs every check class, prints each pass or failure, and exits with a non-zero code on any failure.
- Checks cover domain, algorithms, services, the text codecs, and a save-then-reload round trip of every file without JavaFX, using an in-memory `DataStore` fake.
- A boundary check in the runner scans the source files and fails if `javafx` is imported outside `jollibye.ui`, `jollibye.App`, and `jollibye.Launcher`, or if `java.io` or `java.nio.file` is imported outside `jollibye.persistence` and the checks.
- The check runner also lists every Java file over 300 lines as a warning, so oversized files are visible before review.
- Agents can run the same checks from a terminal with that JDK's `javac` and `java`, without IntelliJ.

## Decisions and trade-offs

### Council review

The decision was reviewed from four perspectives on 2026-11-21T16:30:37+08:00 and again for JavaFX on 2026-11-21T16:48:32+08:00.

- Devil's advocate: storing plot status and booking status separately lets them disagree after a crash or a manual edit, so booking actions update both in one operation, direct edits cannot free a booked plot, and mismatches found at load are reported.
- Devil's advocate: a saved undo history can act on data that changed later, so every undo checks the recorded after-state first.
- Devil's advocate: `TableView` column clicks and `SortedList` would sort with built-in code and could make graders doubt the hand-written sorts, so both are turned off.
- Devil's advocate: the JAR depends on every team member and the demo machine using the same JavaFX-bundled JDK, so that JDK is a shared setup requirement.
- Simplicity: one service class per capability replaces one class per use case, and the only port is `DataStore`, because nothing else is likely to be swapped.
- Simplicity: no build tool, test framework, FXML, or library is added; JavaFX comes from the JDK itself.
- Security and reliability: atomic file replacement, a format line, centavo money, and skip-and-report loading protect records from partial writes and bad lines.
- Security and reliability: a save across several files can still be interrupted between files, which is accepted because data files are written first, load-time checks skip orphaned records and report them, and undo checks guard against a mismatched activity entry.
- Simplicity: the 300-line limit is a warning rather than a failure, because a forced split can make some code harder to follow.
- Architecture: a separate `algorithms` package makes the hand-written graded work easy to find, explain, and test, and the feature packages show where each data structure is used.

### Alternatives considered

| Option | Decision | Reason |
| --- | --- | --- |
| Swing | Rejected by Len. | A modern look takes much more hand work. |
| OpenJFX through Maven | Rejected by Len. | Adds an outside dependency. |
| FXML with Scene Builder | Rejected for now. | Plain Java screens avoid a second file format and a separate tool. |
| Hand-written linked list, stack, and queue | Rejected by Len. | The brief requires hand-written searching and sorting only, so Java's built-in collections are used. |
| `java.util.Stack` | Rejected. | `ArrayDeque` is the stack Java recommends; it is used only through stack operations. |
| Deriving plot status from bookings | Rejected by Len. | Plot status is saved, which also allows plots occupied without a booking. |
| One class per use case with request and response models | Rejected. | Too much ceremony for ten small features; services with plain domain objects stay readable. |
| One combined data file | Rejected for now. | Saving would be fully atomic, but separate files are easier to inspect during the demo. |
| Resetting the activity log on each start | Rejected by Len. | All data, including activity, must persist; undo checks protect against stale entries. |
| Maven or Gradle | Rejected. | IntelliJ's own project format and JAR artifact cover the build without them. |
| JUnit | Rejected by Len. | Nothing outside Java may be used. |

### Conditions to revisit

- The demo machine cannot run the shared JavaFX-bundled JDK.
- Data grows past a few thousand records or saves become noticeably slow.

## Open questions and approval

Open:
- None blocking architecture approval.

Approval: Len approved revision 5 in chat on 2026-11-21T17:11:32+08:00.
Revision 6 records the SQL export allowance; Len reported in chat on 2026-12-05T17:02:31+08:00 that the instructor allowed SQL use.
