# Jollibye presentation script

Created: 2026-12-06T02:20:00+08:00
Updated: 2026-12-08T20:45:00+08:00
Revision: 6
Status: Draft for Len's review; revision 4 rebuilds the 2-minute pitch on the beats of the reference ad Len sent on 2026-12-06; revision 5 matches the rebuilt deck and splits the work across all five members; revision 6 adds Ana's persona and a story intro, as Len asked on 2026-12-08T20:38:27+08:00

- Event: CC 104 final project presentation and live demonstration
- Audience: the CC 104 instructor, who grades, and classmates
- Time rule: the instructor gives each group a minimum of 5 minutes to present and demonstrate the system
- Plan: about 2 minutes of slides, about 3 minutes of live demo, and a 10-second close, so about 5 minutes 10 seconds in total
- Style: a fast-food commercial, not a serious pitch
- Persona: Ana Dela Cruz, a fictional customer; see the persona section below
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
| Presenter A [add: name] | Ana's story (slide 1), what Jollibye is (slide 4), and the close (slides 10 and 11) | about 1 min 5 s |
| Presenter B [add: name] | The cousin who swoops in (slide 2), then slides 5 to 8 and the hand-off on slide 9 | about 1 min |
| Presenter C [add: name] | Demo part 1: the kiosk, the Family Meal Deal, and staff login | about 1 min 25 s |
| Presenter D [add: name] | Demo part 2: dashboard, approvals queue, search, and sort | about 1 min |
| Presenter E [add: name] | Demo part 3: add, view, update, delete, undo, and exit | about 35 s |
| All five | The tagline on slides 3 and 9 | about 10 s |

Before presenting, delete the `data/` folder so the app starts with fresh seed data, open the app on the welcome screen, and keep the staff login ready (credentials are shared privately, never on a slide).
Rehearse with a timer at least twice; if the demo runs long, skip the lines marked "skip if short on time".

## Persona: Ana Dela Cruz

Ana is fictional, and her booking is in the seed data, so the demo can find her.

- Who she is: 34 years old, the panganay (eldest child), with a full-time office job.
- Her role in the family: she is the one everyone calls when something needs fixing.
- What happened: Lolo Juan passed away last week.
- Lolo's one wish: a spot on the hillside, with the whole family close by.
- Who else cares: Lola, who wants the plot next to Lolo, and Tita Baby, an OFW in Dubai who keeps messaging "Side by side ha!"
- In the app: booking `B-0042`, plot `HILL-R2-07` on Premium Hillside, occupant Juan Dela Cruz.

### Ana's pains and what Jollibye does about them

| Ana's pain | What Jollibye does | Where the audience sees it |
| --- | --- | --- |
| She filed a leave and waited from eight to noon | A self-service kiosk with no line and no account | Slides 2 and 4, demo step 1 |
| The clerk's old logbook cannot say which plots are free | A plot map that shows every plot's status | Slide 5, demo step 1 |
| "Come back tomorrow": the section she wants may be full | A sold-out section offers a waitlist ticket instead | Slide 5 |
| The family must be side by side, and the cost adds up | The Family Meal Deal books 2 to 6 plots in a row, 10% off for 3 or more | Slide 6, demo step 3 |
| Paper records get lost and mistakes are hard to fix | Staff search, sort, edit, and undo every booking, and everything is saved | Slide 7, demo steps 7 to 11 |

### Story arc

1. Meet Ana (slow and quiet): who she is and what Lolo wanted.
2. The pain: the line, the logbook, "come back tomorrow," and Tita's messages.
3. The swoop: her cousin bursts in, and Jollibye arrives with the jingle.
4. The fix: each "Pinaka" line answers one of Ana's pains.
5. The payoff, in the close: Lolo gets his hillside, and Ana gets her weekend back.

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

### Slide 1 (Presenter A, 0:40) - meet Ana, and her pain

**SLIDE:** Five clean story slides from `story-slides.pptx`: "Meet Ana.", "Lolo's one wish: the hillside.", "12:00 Still in line.", "Come back tomorrow?", and Tita Baby's message. Click to the next one on each new sentence.

**ACT:** Say it slowly. At "twelve noon," rest your chin on your hand and look up at the clock, like the opening shot of the ad.

**SAY:** Meet Ana Dela Cruz. Thirty-four, the panganay, the family fixer. Last week, Lolo Juan passed away. His one wish? The hillside, with the whole family close by. So Ana filed a leave and lined up at the memorial park office at eight in the morning. Now it's twelve noon. The clerk is still flipping through an old logbook: "Ma'am, the hillside might be full. Come back tomorrow?" And her phone keeps buzzing. Tita Baby, from Dubai: "Ana, side by side ha!"

### Slide 2 (Presenter B as the cousin, 0:10) - the swoop

**SLIDE:** Story slide 6, surprised Ana: "There's Jollibye now!"

**ACT:** Presenter B rushes in from the side, holding up a phone, like the friend with the tray in the ad.

**SAY:** (Presenter B) Ana! Why are you still in line? There's Jollibye now! No line, no logbook, no account!

### Slide 3 (all five, 0:05) - brand card

**SLIDE:** Logo, Bye-Bee, and "A service to die for."

**SAY:** (all, like a jingle) Jollibye! A service to die for!

### Slide 4 (Presenter A, 0:15) - what it is

**SLIDE:** "Order up front. Crew in the back.": the kiosk and the staff back office.

**ACT:** From here on, speed up.

**SAY:** Jollibye is a Java 21 and JavaFX booking kiosk for a memorial park. Ana orders up front, with no account and no line. In the back, the crew manages, searches, and sorts every booking. Presenter B?

### Slide 5 (Presenter B, 0:12) - first "Pinaka" super

**SLIDE:** "Today's menu": five sections with prices; Sunrise Lawn is sold out.

**SUPER:** Pinaka-presko!

**SAY:** Pinaka-presko! Every section, every price, and every open plot on one screen, from sixty-five thousand pesos. No more "come back tomorrow." Sold out? Join the waitlist.

### Slide 6 (Presenter B, 0:12) - second "Pinaka" super

**SLIDE:** Family Meal Deal poster with "10% OFF, 3+ plots".

**SUPER:** Pinaka-sulit!

**SAY:** Pinaka-sulit! Lolo, Lola, and someday Tita Baby, side by side. Book two to six plots in a row, and take ten percent off for three or more.

### Slide 7 (Presenter B, 0:18) - the secret recipe

**SLIDE:** "Our secret recipe": ArrayList, Linked List, Stack, and Queue, each with its job.

**SUPER:** Pinaka-solid!

**SAY:** Pinaka-solid! Our secret recipe is four data structures, an ArrayList, a Linked List, a Stack, and a Queue, plus searches and sorts we wrote ourselves. You'll see every one of them working in the demo.

### Slide 8 (Presenter B, 0:05) - the joy moment

**SLIDE:** "What our residents say": five-star joke reviews over the dashboard numbers.

**SAY:** Our residents? One hundred percent retention. Nobody has ever left!

### Slide 9 (all five, 0:05) - end card

**SLIDE:** "Try it live. Order now!"

**SUPER:** Plots from P65,000

**SAY:** (all, loud) Jollibye! A service to die for!

**SAY:** (Presenter B) So let's order! Presenter C, take it away.

**DO:** Switch the screen to the running app.

## Part 2: live demo, about 3 minutes (app on screen)

Each step pairs what to click with one "under the hood" line.

### Presenter C, about 1 min 25 s

1. (0:20) Tap the welcome screen, Start My Order, then Premium Hillside, and open the plot map.

   **SAY:** Let's be Ana. Each row on this map is a Linked List of plots, walked in order, so the kiosk always knows who your neighbors are.

2. (0:30) Pick an Available plot, Build Your Combo, choose a headstone and one add-on, leave a field blank and press order, then press Clear Fields, fill the form, and place the order.

   **SAY:** Every field checks itself and says what's wrong, and Clear Fields resets the form; the new booking is added to our ArrayList of bookings and lands in the Pending Approvals Queue.

3. (0:25) Back on Home, open Family Meal Deal and choose 4 plots in Family Terrace, then read the total.

   **SAY:** Now Ana books Lola and the family next to each other. The deal total is recursive: this plot's price plus the total of the rest, and the base case is the last plot, with nothing after it. Three or more plots take ten percent off.

4. (0:10) Press Ctrl+Shift+A and log in.

   **SAY:** Staff sign in through a hidden login. Over to Presenter D.

### Presenter D, about 1 min

5. (0:10) The Dashboard opens.

   **SAY:** The dashboard sums revenue, occupancy, and the queues from the same records.

6. (0:15) Open Pending Approvals and press Approve Next.

   **SAY:** Approvals are a Queue: first in, first out, so the first family to order is approved first.

7. (0:20) Open Bookings, search "Dela Cruz", then Find by ID "B-0042".

   **SAY:** There's Ana's order. A name uses Linear Search, checking every record, O of n. An ID uses Binary Search on the list sorted by ID, halving it every step, O of log n.

8. (0:15) Sort by Total Price with Merge Sort descending, then Insertion Sort ascending.

   **SAY:** Both sorts are our own code, Merge Sort at O of n log n and Insertion Sort at O of n squared, and the timer shows how long each took. No built-in sort anywhere.

### Presenter E, about 35 s

9. (0:15) Open Add to show the form and close it, update Ana's headstone, then Delete a record: Cancel once, then Yes.

   **SAY:** (Presenter D) Over to Presenter E. (Presenter E) Add, view, update, and delete all work on this one table, and nothing is deleted without an "Are you sure?"

10. (0:10) Press Undo Last Action and show the deleted record is back.

    **SAY:** Every change is pushed on a Stack, so Undo pops the newest one first, and it refuses if someone edited that record since.

11. (0:10) Press Exit System and confirm.

    **SAY:** Exit saves everything to five text files, plus an SQL export our instructor allowed. Back to Presenter A. (Relaunching to show the data is still there is skip-if-short-on-time.)

## Part 3: close, about 10 seconds (slides)

### Slide 10 (Presenter A, 0:05)

**SLIDE:** "Meet the crew": five name tags.

**SAY:** That's our crew: Lenard Angelo Olajay, Jan Aris Andrade, Charles Francis Dela Ostia, Rutherford Balandra, and Kenji Alvarez Neuvo.

### Slide 11 (Presenter A, 0:05)

**SLIDE:** Hillside photo: "Together again, side by side."

**SAY:** Lolo got his hillside, the family is side by side, and Ana got her weekend back. Jollibye: a service to die for. We're happy to take your questions.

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
