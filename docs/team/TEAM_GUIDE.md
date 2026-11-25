# Jollibye team guide

Created: 2026-11-25T09:55:00+08:00
Updated: 2026-11-25T09:55:00+08:00
Revision: 1
Status: Draft, written before the code; file paths are planned and are confirmed in phase 10

## Why you are reading this

Len built Jollibye so the group has a working system for the CC 104 final.
The course brief says every member must take part in the presentation, so this guide gives you what you need to present your part and answer the instructor's questions.
Read it once fully, then focus on your speaking part.

## What Jollibye is, in one minute

Jollibye is a Java desktop kiosk for a fictional cemetery.
It is a student parody of a fast-food kiosk: choosing a grave feels like ordering a combo meal.
Plots are a menu board, extras are upsells, a family bundle is a Family Meal Deal, and a booking number is an order number.
The mascot is Bye-Bee, a bee with a halo, and the tagline is "A service to die for."
The app says on screen that it is a student parody and not connected to any real company.

There are two kinds of users.
Customers use the kiosk screens with no account: they browse plots, book one, join a waitlist, or order a Family Meal Deal.
Staff log in to manage records, approve bookings, handle waitlists, undo mistakes, and read the dashboard.

## How to run it

1. Install BellSoft Liberica Full JDK 21, which includes JavaFX.
2. Run `java -jar jollibye.jar`, or open the project in IntelliJ IDEA and run "Jollibye".
3. The app opens full screen; tap to start.
4. Staff Login is the small link at the bottom of the home screen, or click the logo five times, or press `Ctrl+Shift+A`.
5. The demo staff login is shared by Len in the group chat, never in documents.
6. Only staff can exit, from the staff side menu.
7. Delete the `data` folder next to the JAR to start again from the sample data.

## How the brief maps to the app

| Brief requirement | Where to show it |
| --- | --- |
| Login Page | Staff Login screen |
| Dashboard | Staff dashboard, and the kiosk home screen for customers |
| Navigation Menu | Kiosk home tiles and the staff side menu |
| Input Forms | Customize your order, the waitlist form, and the staff booking form |
| Data Table | Bookings and Plots records |
| Search Bar | Bookings and Plots records |
| Sorting Option | The sort control on the records screens |
| Add, View, Update, Delete | Bookings records buttons |
| Clear Fields | Customize your order and the staff booking form |
| Exit System | Staff side menu, with a confirmation |
| Notifications | Green success banners, error dialogs, and Yes or Cancel confirmations |

## Data structures, in plain words

| Structure | Where | What to say |
| --- | --- | --- |
| ArrayList | `CemeteryState` | The master lists of sections, plots, bookings, and waitlist entries; fast to read by position. |
| Linked List | One `LinkedList<Plot>` per row | Plots in a row are linked in physical order, so the plot map and the Family Meal Deal walk from one plot to the next. |
| Stack | The activity log, an `ArrayDeque` used only with push, pop, and peek | Every staff action is pushed on top; Undo pops the newest one, so the last thing done is the first undone (last in, first out). |
| Queue | The pending-approval queue and one waitlist queue per section, `LinkedList` used only with offer, poll, and peek | Customers are served in the order they arrived; Approve Next always takes the oldest booking (first in, first out). |

## Algorithms, in plain words

All searching and sorting is written by hand in the `jollibye.algorithms` package; the app never calls Java's built-in sort.

- Linear search checks every booking one by one for the typed text; it works on any list but takes longer as the list grows.
- Binary search finds a booking by ID in a list sorted by ID; it checks the middle, throws away the half that cannot hold the ID, and repeats, so it is much faster on big lists.
- Merge sort splits the list in half, sorts each half by calling itself, then merges the two sorted halves; it is always fast (n log n) and keeps equal items in order.
- Insertion sort takes each item and slides it left into its place, like sorting cards in your hand; it is simple and fast on small or nearly sorted lists.
- The staff can pick either algorithm in the sort control, and the app shows which one ran and how long it took.

## The recursive operation

The Family Meal Deal books 2 to 6 plots next to each other for one family.
The plots form a chain: the first booking leads, and each next plot hangs off the one before it.
The total price is computed recursively: the total of a plot is its own price plus the total of the rest of the chain.
The base case is the last plot, which has nothing after it, so its total is just its own price.
The plot count works the same way: one plus the count of the rest.
Merge sort is a second example of recursion, because it calls itself on each half.

## Code map

The code is split into layers, and each file has one job.

| Package | What it holds |
| --- | --- |
| `jollibye.domain` | The records (Section, Plot, Booking, WaitlistEntry, ActivityEntry), money, validation, catalog, and the Family Meal Deal recursion. |
| `jollibye.algorithms` | Linear search, binary search, merge sort, and insertion sort. |
| `jollibye.store` | `CemeteryState`, where all records live while the app runs. |
| `jollibye.persistence` | Saving to and loading from text files in the `data` folder. |
| `jollibye.booking`, `waitlist`, `records`, `activity`, `analytics`, `auth` | One service per feature, such as placing orders or undoing an action. |
| `jollibye.ui.kiosk`, `jollibye.ui.staff`, `jollibye.ui.common` | The JavaFX screens and shared pieces like banners and buttons. |
| `src/test/java/jollibye/checks` | The check runner that tests the algorithms and services. |

## Demo script

The full demo takes about 12 minutes; each part names who presents it.
Speaking parts are filled in during phase 10 once the group confirms who is presenting.

| Part | Presenter | Steps | Time |
| --- | --- | --- | --- |
| 1. Introduction and problem | To be assigned | Who we are, the parody idea, the problem of booking a plot | 1 min |
| 2. Kiosk tour | To be assigned | Attract, home, menu board, plot map, customize, receipt, waitlist | 3 min |
| 3. Staff CRUD | To be assigned | Login, add, view, update, delete, clear fields | 2 min |
| 4. Search and sort | To be assigned | Linear search, find by ID with binary search, sort with both algorithms | 2 min |
| 5. Stack and Queue | To be assigned | Approve next from the queue, waitlist, undo from the stack | 2 min |
| 6. Recursion and wrap-up | To be assigned | Family Meal Deal total, dashboard, exit | 2 min |

## Questions the instructor may ask

- Why not use `Collections.sort()`? The brief requires our own sorting, so we wrote merge sort and insertion sort and use them everywhere.
- What is the time complexity of each? Linear search O(n), binary search O(log n), merge sort O(n log n), insertion sort O(n squared) in the worst case and O(n) when nearly sorted.
- Why does binary search need sorted data? It decides which half to throw away by comparing with the middle, which only works when the list is in order.
- Where is the data saved if there is no database? In plain text files in the `data` folder, one record per line, loaded into Java data structures at start.
- What happens if you undo something that was changed later? Undo is refused with a message, so newer data is never overwritten.
- Why a Stack for the activity log and a Queue for approvals? The newest action is the one you undo first, while customers should be served in the order they arrived.
- What is the base case of your recursion? The last plot in the Family Meal Deal chain, which has no next plot.

## Glossary

- Booking: an order for a plot; statuses are Pending, Approved, Occupied, and Cancelled.
- Plot status: Available, Reserved, or Occupied.
- Pending queue: new kiosk orders waiting for staff approval, which stands for payment at the counter.
- Waitlist: customers waiting for a sold-out section, served first come, first served.
- Activity log: every action, newest first, with undo for the latest one.
