# Jollibye code walkthrough in IntelliJ

Created: 2026-12-08T21:30:00+08:00
Revision: 3
Updated: 2026-12-08T21:42:00+08:00
Status: Draft for Len's review

- When: after the pitch slides, before or after the live demo (Len decides)
- Who: Len
- Time: about 1 minute for the architecture (Part A), then about 4 minutes 15 seconds for the code (stops 0 to 10); the stops marked "extra" add about 1 minute
- Goal: show how the program flows underneath, and where each data structure and algorithm lives
- Line numbers: taken from the code on 2026-12-08; if a file changes, use Ctrl+F on the quoted text instead

## Before you start

- Open the project in IntelliJ and close every other tab.
- Turn on View, then Appearance, then Enter Presentation Mode, so the code is big enough for the room.
- Collapse the Project panel; open files with the keyboard only.

| Shortcut | What it does |
| --- | --- |
| Ctrl+N | Open a class by name |
| Ctrl+G | Go to a line number |
| Ctrl+B | Jump to the method under the cursor |
| Ctrl+Alt+Left | Jump back |
| Ctrl+F | Find text in the open file |

## The flow in one sentence

The program starts at `main` in `Launcher.java`, which starts `App`; `App` loads the text files into `CemeteryState`, and every screen calls a service; each service changes the lists, queues, and stack in `CemeteryState`, then saves to the text files.

```
Launcher.main  ->  App.start  ->  TextFileDataStore.load  ->  CemeteryState
                                                                 ^
   screens (ui/kiosk, ui/staff)  ->  services (BookingService, ApprovalService, ...)
                                                                 |
                                                     TextFileDataStore.save
```

## Part A: The architecture first, about 1 minute

Show the big picture before any code, so the room knows where each class fits.
Use the diagrams that already exist in `docs/deliverables/FLOWCHARTS.md`; do not draw new ones.

**SETUP:** The diagrams are Mermaid. In IntelliJ, open Settings, then Languages & Frameworks, then Markdown, and turn on Mermaid under Markdown Extensions. Open `FLOWCHARTS.md` and switch to the Preview view. If the preview fails on the day, open the same diagrams on the flowchart page: https://claude.ai/artifact/2oUGnMZb3TLb4geJjYdEF7

---

### Stop A1: The layers

**Who:** Len | **Time:** 0:30

**FILE:** `docs/deliverables/FLOWCHARTS.md`, section 1, "Layered architecture"

**POINT AT:** each box, from the UI down to the text files

> **SAY:** Before the code, here is how Jollibye is built. It has layers. On top is the UI, the kiosk and staff screens in JavaFX. The screens never touch data directly; they call services, one service per job, like booking, approvals, waitlist, records, and undo. The services work on the domain, our plots, bookings, and money, and on our own search and sort algorithms. At the bottom, the persistence layer saves everything to five text files, which are the real storage. It also writes an SQL export, `backend/jollibye_data.sql`, a copy of the same data as INSERT statements, which our instructor allowed.

> **SAY:** The arrows only point one way, inward. So we can change a screen without breaking the data, and our check runner fails the build if a layer reaches where it shouldn't.

---

### Stop A2: The layers in the project tree

**Who:** Len | **Time:** 0:20

**OPEN:** the Project panel (Alt+1), then expand `src/main/java/jollibye`

**POINT AT:** the folders, top to bottom

> **SAY:** And here are the same layers as folders. `ui` has the screens. `booking`, `waitlist`, `records`, `activity`, `analytics`, and `auth` are the services. `domain` is the data model, `algorithms` has our searches and sorts, `store` holds all the data in memory, and `persistence` reads and writes the text files and the SQL export. Launcher and App wire it all together, so that's where we start.

**DO:** Close the Project panel again (Alt+1).

**EXTRA (0:20):** In `FLOWCHARTS.md`, section 6, "Placing an order across the layers", shows one order going from the kiosk screen to the service, the state, and the files. Use it if you want a preview of Stop 4.

---

## Part B: The code, from main

---

### Stop 0: The main method, where Java starts

**Who:** Len | **Time:** 0:15

**FILE:** `src/main/java/jollibye/Launcher.java`

**OPEN:** Ctrl+N `Launcher`

**GO TO:** lines 9 to 11

**POINT AT:** `Application.launch(App.class, args)` on line 10

> **SAY:** Every Java program starts at main, and ours is here in Launcher. It has one job: line 10 tells JavaFX to launch our App class. Let's follow it. (Press Ctrl+B on `App` to jump there.)

---

### Stop 1: App starts and loads the data

**Who:** Len | **Time:** 0:25

**OPEN:** Ctrl+B on `App` from Launcher, or Ctrl+N `App` (`src/main/java/jollibye/App.java`)

**GO TO:** lines 47 to 67

**POINT AT:** `store.load(state)` on line 52, then the `new Services(...)` block

> **SAY:** This is where Jollibye starts. Line 52 loads our five text files into one object, the CemeteryState. Then we create one service for each job: booking, approvals, records, waitlist, undo, and the dashboard. Every screen talks to these services, never to the files directly.

**EXTRA (0:10):** Lines 101 to 106 are the hidden Ctrl+Shift+A staff login, and line 116 stops the window from closing without Exit System.

---

### Stop 2: All four data structures in one place

**Who:** Len | **Time:** 0:25

**OPEN:** Ctrl+N `CemeteryState` (`src/main/java/jollibye/store/CemeteryState.java`)

**GO TO:** lines 29 to 37

**POINT AT:** each line, top to bottom

> **SAY:** Here is our whole kitchen. Lines 29 to 32 are ArrayLists, the master lists of sections, plots, bookings, and waitlist entries. Line 34 keeps one Linked List of plots for every row. Line 36 is the Queue of pending approvals, and line 37 is the Stack of staff actions for undo.

---

### Stop 3: Linked List, the rows of the plot map

**Who:** Len | **Time:** 0:20

**GO TO:** `CemeteryState` (same file) lines 75 to 86

**POINT AT:** `MergeSort.sort(plots, plotOrder)` on line 80, then `rowList.add(plot)` on line 84

> **SAY:** When the data loads, we sort every plot by section, row, and position with our own Merge Sort, then add each plot to the end of its row's Linked List. So each row is a chain of plots in their real order, and each plot knows its neighbors.

**EXTRA (0:10):** Ctrl+N `PlotMapScreen` (`src/main/java/jollibye/ui/kiosk/PlotMapScreen.java`), line 145: `for (Plot plot : rowPlots)` walks the Linked List to draw one row of the map.

---

### Stop 4: Placing an order touches three structures

**Who:** Len | **Time:** 0:30

**OPEN:** Ctrl+N `BookingService` (`src/main/java/jollibye/booking/BookingService.java`)

**GO TO:** lines 39 to 83 (`placeOrder`)

**POINT AT:** lines 69 to 72, then line 81

> **SAY:** This runs when Ana presses order. Line 70 adds her booking to the ArrayList. Line 71 puts it at the back of the pending Queue. Line 72 pushes the action on the undo Stack. And line 81 saves everything to the text files right away.

---

### Stop 5: Recursion, the Family Meal Deal total

**Who:** Len | **Time:** 0:30

**GO TO:** `BookingService` (same file) lines 132 and 134

> **SAY:** For the Family Meal Deal, line 132 checks for three or more plots, and line 134 takes ten percent off each plot's base price.

**OPEN:** Ctrl+N `FamilyBundle` (`src/main/java/jollibye/domain/FamilyBundle.java`)

**GO TO:** lines 45 to 50 (`sumPrice`)

**POINT AT:** line 46, then line 49

> **SAY:** The bookings are linked node to node, and the total is recursive. Line 46 is the base case: the last plot, with no next plot, returns only its own price. Line 49 is the recursive case: this plot's price plus the total of the rest of the chain.

---

### Stop 6: Queue, approvals are first in, first out

**Who:** Len | **Time:** 0:20

**OPEN:** Ctrl+N `ApprovalService` (`src/main/java/jollibye/booking/ApprovalService.java`)

**GO TO:** lines 39 to 67 (`approveNext`)

**POINT AT:** `poll()` on line 40

> **SAY:** Approve Next calls poll on line 40. It takes the booking at the front of the Queue, so the first family to order is always approved first. Line 50 changes the status to Approved, and line 57 pushes the action on the undo Stack.

**EXTRA (0:10):** Ctrl+N `WaitlistService` (`src/main/java/jollibye/waitlist/WaitlistService.java`): line 50 `queue.offer(entry)` joins the back of a sold-out section's waitlist, and line 68 `queue.poll()` offers a freed plot to the person at the front.

---

### Stop 7: Linear Search and Binary Search

**Who:** Len | **Time:** 0:35

**OPEN:** Ctrl+N `RecordQueryHelper` (`src/main/java/jollibye/records/RecordQueryHelper.java`)

**GO TO:** lines 27 to 38 (`searchBookings`)

> **SAY:** Typing a name uses Linear Search. It checks every booking, one by one, for the text in the ID, buyer, occupant, contact, or plot. That's O of n.

**GO TO:** lines 41 to 55 (`findBookingById`)

**POINT AT:** line 48, then line 52

> **SAY:** Find by ID uses Binary Search, but Binary Search only works on sorted data. So line 48 sorts the list by ID with our Merge Sort first, and line 52 runs the Binary Search.

**OPEN:** Ctrl+B on `indexOf` to jump to `BinarySearch` (`src/main/java/jollibye/algorithms/BinarySearch.java`), lines 21 to 35

> **SAY:** Low and high mark the range. Line 24 finds the middle. If the middle ID is too small, line 30 moves low up; if it's too big, line 32 moves high down. Every step throws away half the list, so it's O of log n.

---

### Stop 8: Our two sorts, written by hand

**Who:** Len | **Time:** 0:40

**OPEN:** Ctrl+N `MergeSort` (`src/main/java/jollibye/algorithms/MergeSort.java`)

**GO TO:** lines 19 to 28

**POINT AT:** line 22, then lines 26 to 28

> **SAY:** Merge Sort is recursive too. Line 22 is the base case: a list of zero or one item is already sorted. Otherwise, lines 26 and 27 split the list in half and sort each half, and line 28 merges them back in order. That's O of n log n.

**OPEN:** Ctrl+N `InsertionSort` (`src/main/java/jollibye/algorithms/InsertionSort.java`)

**GO TO:** lines 23 to 31

> **SAY:** Insertion Sort takes one item at a time, and the while loop on line 26 shifts bigger items to the right until the item fits. It's O of n squared at worst, but fast when the list is nearly sorted.

**OPEN:** Ctrl+N `SortAlgorithm` (`src/main/java/jollibye/algorithms/SortAlgorithm.java`), lines 24 to 28

> **SAY:** The staff screen just picks one of these two. And the timer you saw in the demo is System.nanoTime, taken before and after the sort in RecordQueryHelper.

---

### Stop 9: Stack, undo the newest action first

**Who:** Len | **Time:** 0:30

**OPEN:** Ctrl+N `CemeteryState` (`src/main/java/jollibye/store/CemeteryState.java`)

**GO TO:** lines 185 to 194

> **SAY:** Every change is pushed on the Stack, and peek and pop always take the newest one.

**OPEN:** Ctrl+N `ActivityService` (`src/main/java/jollibye/activity/ActivityService.java`)

**GO TO:** lines 33 to 49 (`undoLast`), then lines 71 to 74

> **SAY:** Undo peeks at the newest action, puts the record back the way it was, and only then pops it, on line 45. Lines 71 to 74 are our safety check: if someone edited that record after the action, undo refuses, so it never overwrites newer work.

---

### Stop 10: Saving, so nothing is lost

**Who:** Len | **Time:** 0:25

**OPEN:** Ctrl+N `TextFileDataStore` (`src/main/java/jollibye/persistence/TextFileDataStore.java`)

**GO TO:** lines 77 to 89 (`save`), then lines 136 to 149

> **SAY:** Save writes five text files, one per record type. Each file is first written to a temporary file on line 144, then moved over the real file on line 146. So if the app crashes halfway, the old file is still whole.

**EXTRA (0:10):** Ctrl+N `StaffShell` (`src/main/java/jollibye/ui/staff/StaffShell.java`), lines 118 to 128: Exit System asks "Are you sure?", saves, and only then calls `Platform.exit()` on line 126.

---

## If the instructor asks to see something else

| Question | Where to go |
| --- | --- |
| Where do you check the form inputs? | `Validator`: `requireText`, `normalizePhone` (11 digits starting with 09), `validateEpitaph` (120 characters at most) |
| Is there a recursive Binary Search? | `BinarySearch.indexOfRecursive`, lines 38 to 57; Find Plot by ID uses it (`RecordQueryHelper`, line 97) |
| How does the deal find plots side by side? | `BookingService.findAdjacentAvailableRuns`, lines 85 to 109, walks each row's Linked List |
| Do you use a built-in sort? | No; `ArchitectureChecks` fails the build if product code calls one |
| Where is the SQL export? | `SqlExporter`, called in `App` on line 53 and again on save |
