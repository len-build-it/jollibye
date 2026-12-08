# Jollibye presentation script

Created: 2026-12-06T02:20:00+08:00
Updated: 2026-12-08T20:05:00+08:00
Revision: 5
Status: Draft for Len's review; revision 4 rebuilds the 2-minute pitch on the beats of the reference ad Len sent on 2026-12-06; revision 5 matches the rebuilt deck and splits the work across all five members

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
| Presenter A [add: name] | Pitch opening (slides 1, 2, and 4) and the close (slides 10 and 11) | about 55 s |
| Presenter B [add: name] | Pitch second half (slides 5 to 8, and the hand-off on slide 9) | about 1 min |
| Presenter C [add: name] | Demo part 1: the kiosk, the Family Meal Deal, and staff login | about 1 min 25 s |
| Presenter D [add: name] | Demo part 2: dashboard, approvals queue, search, and sort | about 1 min |
| Presenter E [add: name] | Demo part 3: add, view, update, delete, undo, and exit | about 35 s |
| All five | The jingle on slide 3 and the tagline on slide 9 | about 10 s |

Before presenting, delete the `data/` folder so the app starts with fresh seed data, open the app on the welcome screen, and keep the staff login ready (credentials are shared privately, never on a slide).
Rehearse with a timer at least twice; if the demo runs long, skip the lines marked "skip if short on time".

## Part 1: pitch, about 2 minutes (slides)

### Reference ad and how the pitch follows it

Len sent a 15-second fast-food chicken ad on 2026-12-06 as the reference for the pitch.
The analysis covers its frames, cuts, and loudness; the spoken words were not transcribed, because no transcription tool is installed.
The ad has seven beats, and the pitch keeps the same order:

| Ad beat | Ad time | Pitch slide |
| --- | --- | --- |
| 1. A relatable problem: a bored worker looks at a clock that reads 12:00 | 0 to 1 s | Slide 1 |
| 2. A friend walks in with the answer on a tray | 1 to 2 s | Slide 2 |
| 3. Brand card: logo, product name, and tagline | 2 to 4.5 s | Slide 3 |
| 4. Fast camera push through the store | 4.5 to 7 s | Slide 4 |
| 5. Two quick "Pinaka" supers, one benefit each, with close-up food shots | 7 to 10 s | Slides 5 to 7 |
| 6. The joy moment: people eat and smile | 10 to 12 s | Slide 8 |
| 7. End card: everyone dances, the tagline, and a price badge | 12 to 15 s | Slide 9 |

The ad starts slow and quiet, gets faster after the brand card, and is loudest at the end card.
Say slides 1 and 2 slowly, speed up from slide 3, and say slide 9 loud, all together.

### Slide 1 (Presenter A, 0:15) - the problem
[SLIDE] Park photo.
[ACT] Rest your chin on your hand and look up at the clock, like the opening shot of the ad.
[SAY] Twelve noon. Ana has been waiting at the memorial park office since eight. The clerk is still flipping through an old logbook, looking for Lolo's hillside spot. Sound familiar?

### Slide 2 (Presenter A, 0:10) - the answer walks in
[SLIDE] Plot photo: "No long lines. No lost logbooks."
[SAY] Then her cousin walks in with good news: "Ana! There's a kiosk now. No line, no logbook, no account!"

### Slide 3 (all five, 0:05) - brand card
[SLIDE] Logo, Bye-Bee, and "A service to die for."
[SAY] (all, like a jingle) Jollibye! A service to die for!

### Slide 4 (Presenter A, 0:20) - what it is
[SLIDE] "Order up front. Crew in the back.": the kiosk and the staff back office.
[SAY] Jollibye is a Java 21 and JavaFX booking system for a memorial park, built like a fast-food kiosk. Up front, customers order a plot with no account. In the back, staff log in to manage, search, and sort every booking. Presenter B, what's on the menu?

### Slide 5 (Presenter B, 0:15) - first "Pinaka" super
[SLIDE] "Today's menu": five sections with prices; Sunrise Lawn is sold out.
[SUPER] Pinaka-presko!
[SAY] Pinaka-presko! Five neighborhoods, all freshly mowed, from sixty-five thousand pesos at Quiet Corner. Garden of Rest is our best seller, and Sunrise Lawn is so popular it's sold out.

### Slide 6 (Presenter B, 0:15) - second "Pinaka" super
[SLIDE] Family Meal Deal poster with "10% OFF, 3+ plots".
[SUPER] Pinaka-sulit!
[SAY] Pinaka-sulit! Book two to six plots side by side with the Family Meal Deal, and get ten percent off when you take three or more.

### Slide 7 (Presenter B, 0:20) - the secret recipe
[SLIDE] "Our secret recipe": ArrayList, Linked List, Stack, and Queue, each with its job.
[SUPER] Pinaka-solid!
[SAY] Pinaka-solid! Our secret recipe is four data structures, an ArrayList, a Linked List, a Stack, and a Queue, plus searches and sorts we wrote ourselves. You'll see every one of them working in the demo.

### Slide 8 (Presenter B, 0:10) - the joy moment
[SLIDE] "What our residents say": five-star joke reviews over the dashboard numbers.
[SAY] And our residents love it: one hundred percent customer retention. Nobody has ever left!

### Slide 9 (all five, 0:10) - end card
[SLIDE] "Try it live. Order now!"
[SUPER] Plots from P65,000
[SAY] (all, loud) Jollibye! Pinaka-payapa na, pinasulit pa!
[SAY] (Presenter B) So let's order! Presenter C, take it away.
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

### Presenter D, about 1 min

5. (0:10) The Dashboard opens.
   [SAY] The dashboard sums revenue, occupancy, and the queues from the same records.
6. (0:15) Open Pending Approvals and press Approve Next.
   [SAY] Approvals are a Queue: first in, first out, so the first family to order is approved first.
7. (0:20) Open Bookings, search "Dela Cruz", then Find by ID "B-0042".
   [SAY] A name uses Linear Search, checking every record, O of n. An ID uses Binary Search on the list sorted by ID, halving it every step, O of log n.
8. (0:15) Sort by Total Price with Merge Sort descending, then Insertion Sort ascending.
   [SAY] Both sorts are our own code, Merge Sort at O of n log n and Insertion Sort at O of n squared, and the timer shows how long each took. No built-in sort anywhere.
### Presenter E, about 35 s

9. (0:15) Open Add to show the form and close it, update Ana's headstone, then Delete a record: Cancel once, then Yes.
   [SAY] (Presenter D) Over to Presenter E. (Presenter E) Add, view, update, and delete all work on this one table, and nothing is deleted without an "Are you sure?"
10. (0:10) Press Undo Last Action and show the deleted record is back.
    [SAY] Every change is pushed on a Stack, so Undo pops the newest one first, and it refuses if someone edited that record since.
11. (0:10) Press Exit System and confirm.
    [SAY] Exit saves everything to five text files, plus an SQL export our instructor allowed. Back to Presenter A. (Relaunching to show the data is still there is skip-if-short-on-time.)

## Part 3: close, about 10 seconds (slides)

### Slide 10 (Presenter A, 0:05)
[SLIDE] "Meet the crew": five name tags.
[SAY] That's our crew: Lenard Angelo Olajay, Jan Aris Andrade, Charles Francis Dela Ostia, Rutherford Balandra, and Kenji Alvarez Neuvo.

### Slide 11 (Presenter A, 0:05)
[SLIDE] Hillside photo: "Together again, side by side."
[SAY] Ana's family is together again, side by side. Jollibye: a service to die for. We're happy to take your questions.

## Hidden fallback slides

Slides 12 to 25 are hidden, so the slideshow skips them.
Slides 12 to 22 follow the demo order (plot map, combo, order number, recursion, login, staff records, search, sort, queue, undo, saving); if the app fails, unhide them or jump to them and say the same demo lines.
Slide 23 maps every brief feature to the presenter who demos it, slide 24 shows the 16 automated check suites, and slide 25 is the old "Lolo picked his long ago" photo.

## Placeholders
- [add: name] for Presenters A to E; Len decides who takes which part. The crew slide already shows all five names.

## Likely instructor questions
- Why not `Collections.sort()`? The brief requires hand-written sorts, so `MergeSort` and `InsertionSort` live in `jollibye/algorithms/`, table header sorting is off, and `ArchitectureChecks` fails the build if product code calls a built-in sort.
- Complexities? Linear search O(n), binary search O(log n), merge sort O(n log n), insertion sort O(n^2) worst case and O(n) on nearly sorted input.
- Why must binary search have sorted data? Each step throws away half the range based on order, which only works on data sorted by the same key.
- Where is the data saved? Five UTF-8 text files in `data/`, written by safe temporary-file replacement; an SQL INSERT script is also exported to `backend/jollibye_data.sql`, which the instructor allowed.
- What stops Undo from overwriting newer edits? `ActivityService` compares the live record with the saved after-copy and refuses if they differ.
- Why a Stack for undo and a Queue for approvals? Undo must reverse the newest action first (LIFO), while customers must be served in arrival order (FIFO).
- What is the base case? In `FamilyBundle.java` it is `node.next() == null`; in `MergeSort.java` it is a list of size 0 or 1.
