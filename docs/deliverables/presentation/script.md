# Jollibye presentation script

Created: 2026-12-06T02:20:00+08:00
Status: Draft for Len's review; built with the pitch-deck flow while Len was away

- Event: CC 104 final project presentation and live demonstration
- Audience: the CC 104 instructor, who grades, and classmates
- Time limit: not stated in the brief; this script is planned for about 15 minutes plus Q&A
- Estimated spoken time: about 6 minutes of talk plus about 9 minutes of live demo
- Language: English
- Persona: Ana Dela Cruz, a fictional customer (she is booking `B-0042` in the seed data), who wants her family to rest side by side
- Deck: `Jollibye-presentation.pptx` in this folder; each beat below is one slide, and its SAY line is in that slide's speaker notes

## Who presents what

The brief says every member must present.
The team guide's six demo parts are grouped so four members each take a turn.

| Presenter | Stages | Team guide parts | Time |
| --- | --- | --- | --- |
| Presenter A [add: name] | Hook, Problem, Statistics, Solution, Ask, Team, Closing | Part 1 | about 3.5 min |
| Presenter B [add: name] | Customer kiosk tour (live) | Part 2 | about 3 min |
| Presenter C [add: name] | Staff login, CRUD, search, and sort (live) | Parts 3 and 4 | about 4 min |
| Presenter D [add: name] | Data structures, Queue, Stack, recursion, dashboard, exit (live), and limits | Parts 5 and 6 | about 4.5 min |

Before presenting, delete the `data/` folder so the app starts with fresh seed data, and keep the staff login ready (credentials are shared privately, never on a slide).

## 1. HOOK (Presenter A)

### Beat 1.1
[SLIDE] Dark slide, persona photo, "Meet Ana."
[SAY] Meet Ana Dela Cruz. Her father wants to rest on a quiet hillside, and one day the whole family wants to rest right beside him.
[TONE] neutral

### Beat 1.2
[SLIDE] Photo of a paper logbook, "One logbook. One pen."
[SAY] So Ana goes to the cemetery office, and the clerk finds a plot in a paper logbook and writes her name in pen.
[TONE] neutral

### Beat 1.3
[SLIDE] Pause slide: "Sold. Twice." with "Twice." in red.
[SAY] Three months later, another family walks in with a receipt for the very same plot.
[TONE] tension

## 2. PROBLEM STATEMENT (Presenter A)

### Beat 2.1
[SLIDE] Four problems in four cards: "Double bookings", "Scattered family plots", "Lost waitlist order", "Mistakes you can't undo".
[SAY] Paper records can't show which plot is free right now, can't find four plots side by side for one family, and when a section is full, the waiting list lives on a scrap of paper that nobody can fix.
[TONE] tension

### Beat 2.2
[SLIDE] Pause slide: "A wrong record costs a family twice." with "twice" in red.
[SAY] When the record is wrong, the family pays twice: once in money, and once in grief.
[TONE] tension

## 3. REAL WORLD STATISTICS (Presenter A)

### Beat 3.1
[SLIDE] Big "800" with "sacks of remains exhumed after a five-year rental period, Marikina, 2024".
[SAY] Space is so tight that one public cemetery in Marikina, with room for about 5,000 graves, rents its plots for only five years.
[SOURCE] Philippine Daily Inquirer, "800 sacks of human remains exhumed at Marikina public cemetery", 30 October 2024, https://newsinfo.inquirer.net/1999481/800-sacks-of-human-remains-exhumed-in-marikina-public-cemetery
[TONE] tension

### Beat 3.2
[SLIDE] Big "6" with "cemeteries in Cebu City reported full, 2021".
[SAY] It isn't one city, and when every plot is scarce, every plot record has to be right.
[SOURCE] The Freeman (Philstar), "At least six cemeteries in Cebu City full", 28 July 2021, https://www.philstar.com/the-freeman/cebu-news/2021/07/28/2115790/least-six-cemeteries-cebu-city-full
[TONE] tension

## 4. SOLUTION (Presenter A)

### Beat 4.1
[SLIDE] Solution cover: Jollibye logo, Bye-Bee, "Bida ang himlay.", "A service to die for."
[SAY] That's where Jollibye comes in.
[TONE] brand

### Beat 4.2
[SLIDE] Two halves: the customer kiosk (S02) and the staff back office (S13).
[SAY] It's a Java 21 and JavaFX kiosk that sells cemetery plots the way a fast-food counter sells combo meals: customers order at the screen with no account, and staff manage every record behind a login. It's a student parody, and our About screen says so.
[TONE] brand

### Beat 4.3
[SLIDE] The brief's checklist: 9 GUI features and 8 functionalities, all ticked.
[SAY] Everything the brief asked for is inside, and over the next ten minutes you'll see each one running live. Let me hand over to [Presenter B].
[TONE] brand

## 5. DETAILS ABOUT THE SOLUTION

### LIVE DEMO
- Time budget: about 9 minutes, protected.
- Each presenter narrates through Ana; the slide stays on its screenshot while the live app takes the screen.
- Fallback: if the app freezes or crashes, say "Here's the same screen from our test run" and step through the screenshot slides, which show the same screens; the backup recording is `out/video/Jollibye-explainer.mp4`.

### Beat 5.1 (Presenter B, part 2)
[SLIDE] S03 menu board: "Pick a neighborhood."
[SAY] This is Ana at the kiosk: five neighborhoods on a menu board, with Sunrise Lawn already sold out. Live: tap the welcome screen, open Start My Order, and pick Premium Hillside.
[TONE] brand

### Beat 5.2 (Presenter B)
[SLIDE] S04 plot map: "Every row is a Linked List."
[SAY] Each row on this map is walked in physical order from a Linked List of plots, which is exactly how we later find plots side by side. Live: pick an Available plot and tap Build Your Combo.
[TONE] brand

### Beat 5.3 (Presenter B)
[SLIDE] S25 validation: "Wrong input? It tells you."
[SAY] Leave a field blank and the form refuses, right next to the field, and Clear Fields wipes the form in one tap. Live: show one error, press Clear Fields, then fill the form correctly.
[TONE] brand

### Beat 5.4 (Presenter B)
[SLIDE] S09 receipt: "Order up!"
[SAY] Ana gets an order number like a burger meal, and her booking joins the staff's approval queue, which my groupmate will show you. Live: place the order; then on Home, open the sold-out section and show the waitlist form.
[TONE] brand

### Beat 5.5 (Presenter C, part 3)
[SLIDE] S12 staff login: "Staff only."
[SAY] Staff get in through a small corner link, a secret five-click on the logo, or Control Shift A, and the kiosk stays locked until they sign in. Live: log in.
[TONE] brand

### Beat 5.6 (Presenter C)
[SLIDE] S15 bookings table: "Add. View. Update. Delete."
[SAY] Here is every booking in one table: I can add one, view it, change its headstone, and delete it, and the app asks before it deletes anything. Live: Add, View, Update, then Delete with the Yes or Cancel dialog.
[TONE] brand

### Beat 5.7 (Presenter C, part 4)
[SLIDE] Linear Search versus Binary Search: O(n) versus O(log n).
[SAY] Typing a name checks every record one by one, while finding an ID sorts the list first and then halves it on every step. Live: search "Dela Cruz", then Find by ID "B-0042", and read the timing line.
[TONE] brand

### Beat 5.8 (Presenter C)
[SLIDE] S16 sort control: Merge Sort versus Insertion Sort.
[SAY] We wrote both sorts ourselves, and the table headers can't sort, so every sort you see goes through our code and shows how many microseconds it took. Live: sort by Total Price with Merge Sort, then with Insertion Sort, ascending and descending.
[TONE] brand

### Beat 5.9 (Presenter D, part 5)
[SLIDE] Four structures, four jobs: ArrayList, Linked List, Stack, Queue.
[SAY] Each structure the brief asked for does a job you can see: lists hold the records, rows are linked, the Stack remembers, and the Queues keep things fair.
[TONE] brand

### Beat 5.10 (Presenter D)
[SLIDE] Queue diagram: first in, first out; S19 pending approvals.
[SAY] Ana's order waits in line behind the people who ordered first, and Approve Next always serves the oldest one, just like the waitlist for a sold-out section. Live: Approve Next, then open Waitlists.
[TONE] brand

### Beat 5.11 (Presenter D)
[SLIDE] Stack diagram: last in, first out; S21 activity log.
[SAY] Every change is pushed on a Stack with a before and after copy, so Undo takes back the newest change first, and it refuses if someone edited that record later. Live: Undo Last Action, then show the booking is back.
[TONE] brand

### Beat 5.12 (Presenter D, part 6)
[SLIDE] Recursion chain: four Family Meal Deal plots linked as nodes, with the base case highlighted.
[SAY] Remember Ana's family? A Family Meal Deal links 2 to 6 side-by-side plots, and the total adds this plot to the total of the rest, until the last plot has nothing after it. Live: build a 4-plot deal in Family Terrace and read the total.
[TONE] brand

### Beat 5.13 (Presenter D)
[SLIDE] S13 dashboard.
[SAY] Staff see revenue, occupancy, and the busiest sections at a glance, and yes, the retention rate really is one hundred percent. Live: open the Dashboard.
[TONE] brand

### Beat 5.14 (Presenter D)
[SLIDE] "Close it. Reopen it. Nothing lost." Five text files and an SQL export.
[SAY] Only staff can close the kiosk, and every record is saved to five text files, plus an SQL export script that our instructor allowed. Live: Exit System, confirm, relaunch, and show the new orders are still there.
[TONE] brand

### Beat 5.15 (Presenter D)
[SLIDE] "16 automated check suites" and three honest limits.
[SAY] Sixteen check suites test every algorithm and service, but we haven't tried it on a real touch screen, it runs on one computer, and the SQL file is an export, not a live database.
[TONE] brand

## 6. THE ASK (Presenter A)

### Beat 6.1
[SLIDE] "Test us live." with "Any booking. Any sort. Any undo."
[SAY] So here's our ask: give us any booking ID, any sort order, or any record to delete and undo, and we'll run it live right now, along with all sixteen check suites.
[TONE] brand

## 7. THE TEAM (Presenter A)

### Beat 7.1
[SLIDE] Four member cards: names and roles (Development, Development, Documentation and Presentation, Visual Design).
[SAY] We're four students, and every one of us is standing here today: the code, the documents, and Bye-Bee all came from this group.
[TONE] brand

## 8. CLOSING (Presenter A)

### Beat 8.1
[SLIDE] Solution cover slide, repeated exactly.
[SAY] Ana's family will rest side by side, on one record that can never be sold twice. Jollibye: bida ang himlay.
[TONE] brand

## Alternates
- Question hook: show the S03 menu board and ask "Would you order a grave like a burger?", then answer "We did."
- Mascot hook: open on Bye-Bee waving, "This is Bye-Bee, and Bye-Bee sells graves."

## Placeholders
- [add: name] for Presenters A to D, on this page and on the Team slide.
- [add: persona photo] on beat 1.1, and [add: logbook photo] on beat 1.2: license-free real photos (see `shot-list.md`).
- Time limit: the brief gives none; confirm with the instructor and trim beats 5.13 and 5.14 first if time is short.

## Likely instructor questions
- Why not `Collections.sort()`? The brief requires hand-written sorts, so `MergeSort` and `InsertionSort` live in `jollibye/algorithms/`, table header sorting is off, and `ArchitectureChecks` fails the build if product code calls a built-in sort.
- Complexities? Linear search O(n), binary search O(log n), merge sort O(n log n), insertion sort O(n^2) worst case and O(n) on nearly sorted input.
- Why must binary search have sorted data? Each step throws away half the range based on order, which only works on data sorted by the same key.
- Where is the data saved? Five UTF-8 text files in `data/`, written by safe temporary-file replacement; an SQL INSERT script is also exported to `backend/jollibye_data.sql`, which the instructor allowed.
- What stops Undo from overwriting newer edits? `ActivityService` compares the live record with the saved after-copy and refuses if they differ.
- Why a Stack for undo and a Queue for approvals? Undo must reverse the newest action first (LIFO), while customers must be served in arrival order (FIFO).
- What is the base case? In `FamilyBundle.java` it is `node.next() == null`; in `MergeSort.java` it is a list of size 0 or 1.
