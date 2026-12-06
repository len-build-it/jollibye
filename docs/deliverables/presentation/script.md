# Jollibye presentation script

Created: 2026-12-06T02:20:00+08:00
Updated: 2026-12-06T20:05:00+08:00
Revision: 3
Status: Draft for Len's review; revision 3 fits the instructor's time rule, with a 2-minute slide pitch and a 3-minute live demo, as Len asked on 2026-12-06T19:56:09+08:00

- Event: CC 104 final project presentation and live demonstration
- Audience: the CC 104 instructor, who grades, and classmates
- Time rule: the instructor gives each group a minimum of 5 minutes to present and demonstrate the system
- Plan: about 2 minutes of slides, about 3 minutes of live demo, and a 10-second close, so about 5 minutes 10 seconds in total
- Style: a fast-food commercial, not a serious pitch
- Persona: Ana Dela Cruz, a fictional customer (her booking `B-0042` is in the seed data)
- Deck: `Jollibye-presentation.pptx` in this folder; the 11 shown slides carry their SAY lines in the speaker notes

## Instructor checklist

| Instructor's point | Where it is covered |
| --- | --- |
| Purpose and main features | Pitch slides 2 to 4 (problem, purpose, kiosk and back office) and the menu, deal, and recipe slides |
| How the system works | The 3-minute live demo |
| Data structures and algorithms | Slide 7 names all four structures; the demo shows each one working and says its complexity |
| All important points in time | Timed lines below; slides 12 to 25 are hidden fallbacks |

## Who presents what

| Presenter | Part | Time |
| --- | --- | --- |
| Presenter A [add: name] | Pitch opening (slides 1 to 4) and the close (slides 10 and 11) | about 1 min 5 s |
| Presenter B [add: name] | Pitch second half (slides 5 to 9) | about 1 min 5 s |
| Presenter C [add: name] | Demo part 1: the kiosk, the Family Meal Deal, and staff login | about 1 min 25 s |
| Presenter D [add: name] | Demo part 2: the back office | about 1 min 35 s |

Before presenting, delete the `data/` folder so the app starts with fresh seed data, open the app on the welcome screen, and keep the staff login ready (credentials are shared privately, never on a slide).
Rehearse with a timer at least twice; if the demo runs long, skip the lines marked "skip if short on time".

## Part 1: pitch, about 2 minutes (slides)

### Slide 1 (Presenter A, 0:15)
[SLIDE] Park photo: "Every family has a favorite spot."
[SAY] Ana's family has always done everything together: Sunday lunch, birthdays, every Christmas at the same long table. And Lolo always wanted the hillside, with everyone close by.

### Slide 2 (Presenter A, 0:15)
[SLIDE] Plot photo: "No long lines. No lost logbooks."
[SAY] So when the day came, Ana didn't line up at an office while a clerk searched an old logbook. She walked up to a kiosk, and her family got their spots, side by side.

### Slide 3 (Presenter A, 0:05)
[SLIDE] Logo, Bye-Bee, and "Bida ang himlay!"
[SAY] Introducing Jollibye! Bida ang himlay! (Say it like a jingle; the group can say it together.)

### Slide 4 (Presenter A, 0:20)
[SLIDE] "Order up front. Crew in the back.": the kiosk and the staff back office.
[SAY] Jollibye is a Java 21 and JavaFX booking system for a memorial park, built like a fast-food kiosk. Up front, customers order a plot with no account. In the back, staff log in to manage, search, and sort every booking. Here's Presenter B with today's menu.

### Slide 5 (Presenter B, 0:15)
[SLIDE] "Today's menu": five sections with prices; Sunrise Lawn is sold out.
[SAY] Five neighborhoods, all freshly mowed. Garden of Rest is our best seller, and Sunrise Lawn is so popular it's sold out.

### Slide 6 (Presenter B, 0:15)
[SLIDE] Family Meal Deal poster with "10% OFF, 3+ plots".
[SAY] Bring the whole family with the Family Meal Deal: book two to six plots side by side, and get ten percent off when you take three or more.

### Slide 7 (Presenter B, 0:20)
[SLIDE] "Our secret recipe": ArrayList, Linked List, Stack, and Queue, each with its job.
[SAY] And here's our secret recipe: four data structures, an ArrayList, a Linked List, a Stack, and a Queue, plus searches and sorts we wrote ourselves. You'll see every one of them working in the demo.

### Slide 8 (Presenter B, 0:10)
[SLIDE] "What our residents say": five-star joke reviews over the dashboard numbers.
[SAY] Don't just take our word for it: one hundred percent customer retention. Nobody has ever left!

### Slide 9 (Presenter B, 0:05)
[SLIDE] "Try it live. Order now!"
[SAY] So let's order! Presenter C, take it away.
[DO] Switch the screen to the running app.

## Part 2: live demo, about 3 minutes (app on screen)

Each step pairs what to click with one "under the hood" line.

### Presenter C, about 1 min 25 s

1. (0:20) Tap the welcome screen, Start My Order, then Premium Hillside, and open the plot map.
   [SAY] Each row on this map is a Linked List of plots, walked in order, so the kiosk always knows who your neighbors are.
2. (0:30) Pick an Available plot, Build Your Combo, choose a headstone and one add-on, leave a field blank and press order, then press Clear Fields, fill the form, and place the order.
   [SAY] Every field checks itself and says what's wrong, and Clear Fields resets the form; the new booking is added to our ArrayList of bookings and lands in the Pending Approvals Queue.
3. (0:25) Back on Home, open Family Meal Deal and choose 4 plots in Family Terrace, then read the total.
   [SAY] The deal total is recursive: this plot's price plus the total of the rest, and the base case is the last plot, with nothing after it. Three or more plots take ten percent off.
4. (0:10) Press Ctrl+Shift+A and log in.
   [SAY] Staff sign in through a hidden login. Over to Presenter D.

### Presenter D, about 1 min 35 s

5. (0:10) The Dashboard opens.
   [SAY] The dashboard sums revenue, occupancy, and the queues from the same records.
6. (0:15) Open Pending Approvals and press Approve Next.
   [SAY] Approvals are a Queue: first in, first out, so the first family to order is approved first.
7. (0:20) Open Bookings, search "Dela Cruz", then Find by ID "B-0042".
   [SAY] A name uses Linear Search, checking every record, O of n. An ID uses Binary Search on the list sorted by ID, halving it every step, O of log n.
8. (0:15) Sort by Total Price with Merge Sort descending, then Insertion Sort ascending.
   [SAY] Both sorts are our own code, Merge Sort at O of n log n and Insertion Sort at O of n squared, and the timer shows how long each took. No built-in sort anywhere.
9. (0:15) Open Add to show the form and close it, update Ana's headstone, then Delete a record: Cancel once, then Yes.
   [SAY] Add, view, update, and delete all work on this one table, and nothing is deleted without an "Are you sure?"
10. (0:10) Press Undo Last Action and show the deleted record is back.
    [SAY] Every change is pushed on a Stack, so Undo pops the newest one first, and it refuses if someone edited that record since.
11. (0:10) Press Exit System and confirm.
    [SAY] Exit saves everything to five text files, plus an SQL export our instructor allowed. Back to Presenter A. (Relaunching to show the data is still there is skip-if-short-on-time.)

## Part 3: close, about 10 seconds (slides)

### Slide 10 (Presenter A, 0:05)
[SLIDE] "Meet the crew": four name tags.
[SAY] That's our crew: [add: the four names].

### Slide 11 (Presenter A, 0:05)
[SLIDE] Hillside photo: "Together again, side by side."
[SAY] Ana's family is together again, side by side. Jollibye: bida ang himlay! We're happy to take your questions.

## Hidden fallback slides

Slides 12 to 25 are hidden, so the slideshow skips them.
Slides 12 to 22 follow the demo order (plot map, combo, order number, recursion, login, staff records, search, sort, queue, undo, saving); if the app fails, unhide them or jump to them and say the same demo lines.
Slide 23 maps every brief feature to the presenter who demos it, slide 24 shows the 16 automated check suites, and slide 25 is the old "Lolo picked his long ago" photo.

## Placeholders
- [add: name] for Presenters A to D, here and on the crew slide.

## Likely instructor questions
- Why not `Collections.sort()`? The brief requires hand-written sorts, so `MergeSort` and `InsertionSort` live in `jollibye/algorithms/`, table header sorting is off, and `ArchitectureChecks` fails the build if product code calls a built-in sort.
- Complexities? Linear search O(n), binary search O(log n), merge sort O(n log n), insertion sort O(n^2) worst case and O(n) on nearly sorted input.
- Why must binary search have sorted data? Each step throws away half the range based on order, which only works on data sorted by the same key.
- Where is the data saved? Five UTF-8 text files in `data/`, written by safe temporary-file replacement; an SQL INSERT script is also exported to `backend/jollibye_data.sql`, which the instructor allowed.
- What stops Undo from overwriting newer edits? `ActivityService` compares the live record with the saved after-copy and refuses if they differ.
- Why a Stack for undo and a Queue for approvals? Undo must reverse the newest action first (LIFO), while customers must be served in arrival order (FIFO).
- What is the base case? In `FamilyBundle.java` it is `node.next() == null`; in `MergeSort.java` it is a list of size 0 or 1.
