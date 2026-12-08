# Jollibye presentation script

Created: 2026-12-06T02:20:00+08:00
Updated: 2026-12-08T21:10:00+08:00
Revision: 8
Status: Draft for Len's review; revision 6 added Ana's persona and a story intro; revision 7 names the presenters, as Len asked on 2026-12-08T21:01:11+08:00 (Kenji takes the recipe slide, Len's pick at 21:02), and follows the 6 clean story slides; revision 8 adds bold labels, indented SAY lines, and dividers for easy reading

- Event: CC 104 final project presentation and live demonstration
- Audience: the CC 104 instructor, who grades, and classmates
- Time rule: the instructor gives each group a minimum of 5 minutes to present and demonstrate the system
- Plan: about 2 minutes of slides, about 3 minutes of live demo, and a 10-second close, so about 5 minutes 10 seconds in total
- Style: a fast-food commercial, not a serious pitch
- Persona: Ana Dela Cruz, a fictional customer; see the persona section below
- Deck: the 6 story slides from `story-slides.pptx`, then the main slides of `Jollibye-presentation.pptx`, starting at the logo slide
- Tagline: "A service to die for." is the only tagline

## Instructor checklist

| Instructor's point | Where it is covered |
| --- | --- |
| Purpose and main features | The story slides, the "Order up front" slide, and the menu, deal, and recipe slides |
| How the system works | The 3-minute live demo |
| Data structures and algorithms | The recipe slide names all four structures; the demo shows each one working and says its complexity |
| All important points in time | Timed lines below; the hidden slides are fallbacks |

## Who presents what

| Presenter | Part | Time |
| --- | --- | --- |
| Rutherford Balandra | Ana's story (story slides 1 to 5) and the close (crew and hillside slides) | about 50 s |
| Jan Aris Andrade | The cousin who swoops in (story slide 6) and the intro: what Jollibye is ("Order up front" slide) | about 25 s |
| Charles Francis Dela Ostia | Menu, Family Meal Deal, reviews, and the hand-off on the end card | about 35 s |
| Kenji Alvarez Neuvo | The secret recipe: the four data structures | about 20 s |
| Lenard Angelo Olajay | The full live demo | about 3 min |
| All five | The jingle on the logo slide and the end card | about 10 s |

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
| She filed a leave and waited from eight to noon | A self-service kiosk with no line and no account | Story slides 3 and 6, "Order up front" slide, demo step 1 |
| The clerk's old logbook cannot say which plots are free | A plot map that shows every plot's status | Menu slide, demo step 1 |
| "Come back tomorrow": the section she wants may be full | A sold-out section offers a waitlist ticket instead | Menu slide |
| The family must be side by side, and the cost adds up | The Family Meal Deal books 2 to 6 plots in a row, 10% off for 3 or more | Deal slide, demo step 3 |
| Paper records get lost and mistakes are hard to fix | Staff search, sort, edit, and undo every booking, and everything is saved | Recipe slide, demo steps 7 to 11 |

### Story arc

1. Meet Ana (slow and quiet): who she is and what Lolo wanted.
2. The pain: the line, the logbook, and Tita's messages.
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
| 1. A relatable problem: a bored worker looks at a clock that reads 12:00 | 0 to 1 s | Story slides 1 to 5 |
| 2. A friend walks in with the answer on a tray | 1 to 2 s | Story slide 6 |
| 3. Brand card: logo, product name, and tagline | 2 to 4.5 s | Logo slide |
| 4. Fast camera push through the store | 4.5 to 7 s | "Order up front" slide |
| 5. Two quick "Pinaka" supers, one benefit each, with close-up food shots | 7 to 10 s | Menu, deal, and recipe slides |
| 6. The joy moment: people eat and smile | 10 to 12 s | Reviews slide |
| 7. End card: everyone dances, the tagline, and a price badge | 12 to 15 s | End card |

The ad starts slow and quiet, gets faster after the brand card, and is loudest at the end card.
Say the story slides slowly, speed up from the logo slide, and say the end card loud, all together.

---

### Story slide 1: Meet Ana

**Who:** Rutherford | **Time:** 0:08

**SLIDE:** "Meet Ana."

**ACT:** _Say it slowly and quietly._

> **SAY:** Meet Ana Dela Cruz. Thirty-four, the panganay, the family fixer.

---

### Story slide 2: Lolo's wish

**Who:** Rutherford | **Time:** 0:08

**SLIDE:** "Lolo's one wish: the hillside."

> **SAY:** Last week, Lolo Juan passed away. His one wish? The hillside, with the whole family close by.

---

### Story slide 3: 8:00 to 12:00

**Who:** Rutherford | **Time:** 0:08

**SLIDE:** "8:00", then "12:00", "Still in line."

**ACT:** _At "twelve noon," rest your chin on your hand and look up at the clock, like the opening shot of the ad._

> **SAY:** So Ana filed a leave and lined up at eight in the morning. Now it's twelve noon. Still in line.

---

### Story slide 4: The logbook

**Who:** Rutherford | **Time:** 0:08

**SLIDE:** "Come back tomorrow?"

> **SAY:** The clerk flips through an old logbook. "Ma'am, the hillside might be full. Come back tomorrow?"

---

### Story slide 5: Tita's message

**Who:** Rutherford | **Time:** 0:06

**SLIDE:** Tita Baby's chat bubble: "Ana, side by side ha!"

> **SAY:** And her phone keeps buzzing. Tita Baby, from Dubai: "Ana, side by side ha!"

---

### Story slide 6: The swoop

**Who:** Aris as the cousin | **Time:** 0:10

**SLIDE:** Surprised Ana: "There's Jollibye now!"

**ACT:** _Aris rushes in from the side, holding up a phone, like the friend with the tray in the ad._

> **SAY (Aris):** Ana! Why are you still in line? There's Jollibye now! No line, no logbook, no account!

---

### Logo slide: Brand card

**Who:** all five | **Time:** 0:05

**SLIDE:** Logo, Bye-Bee, and "A service to die for."

> **SAY (All, like a jingle):** Jollibye! A service to die for!

---

### "Order up front" slide: The intro

**Who:** Aris | **Time:** 0:15

**SLIDE:** "Order up front. Crew in the back.": the kiosk and the staff back office.

**ACT:** _From here on, speed up._

> **SAY:** Jollibye is a Java 21 and JavaFX booking kiosk for a memorial park. Ana orders up front, with no account and no line. In the back, the crew manages, searches, and sorts every booking. Charles?

---

### Menu slide: First "Pinaka" super

**Who:** Charles | **Time:** 0:12

**SLIDE:** "Today's menu": five sections with prices; Sunrise Lawn is sold out.

**SUPER:** **Pinaka-presko!**

> **SAY:** Pinaka-presko! Every section, every price, and every open plot on one screen, from sixty-five thousand pesos. No more "come back tomorrow." Sold out? Join the waitlist.

---

### Deal slide: Second "Pinaka" super

**Who:** Charles | **Time:** 0:12

**SLIDE:** Family Meal Deal poster with "10% OFF, 3+ plots".

**SUPER:** **Pinaka-sulit!**

> **SAY:** Pinaka-sulit! Lolo, Lola, and someday Tita Baby, side by side. Book two to six plots in a row, and take ten percent off for three or more. Kenji?

---

### Recipe slide: The secret recipe

**Who:** Kenji | **Time:** 0:18

**SLIDE:** "Our secret recipe": ArrayList, Linked List, Stack, and Queue, each with its job.

**SUPER:** **Pinaka-solid!**

> **SAY:** Pinaka-solid! Our secret recipe is four data structures, an ArrayList, a Linked List, a Stack, and a Queue, plus searches and sorts we wrote ourselves. You'll see every one of them working in the demo. Charles?

---

### Reviews slide: The joy moment

**Who:** Charles | **Time:** 0:05

**SLIDE:** "What our residents say": five-star joke reviews over the dashboard numbers.

> **SAY:** Our residents? One hundred percent retention. Nobody has ever left!

---

### End card

**Who:** all five | **Time:** 0:05

**SLIDE:** "Let's try it live!"

**SUPER:** **Plots from P65,000**

> **SAY (All, loud):** Jollibye! A service to die for!

> **SAY (Charles):** So let's order! Len, take it away.

**DO:** Switch the screen to the running app.

---

## Part 2: live demo, about 3 minutes (Len, app on screen)

Each step pairs what to click with one "under the hood" line.

---

### Kiosk

**Who:** Len | **Time:** about 1 min 25 s

1. **(0:20)** Tap the welcome screen, Start My Order, then Premium Hillside, and open the plot map.

   > **SAY:** Let's be Ana. Each row on this map is a Linked List of plots, walked in order, so the kiosk always knows who your neighbors are.

2. **(0:30)** Pick an Available plot, Build Your Combo, choose a headstone and one add-on, leave a field blank and press order, then press Clear Fields, fill the form, and place the order.

   > **SAY:** Every field checks itself and says what's wrong, and Clear Fields resets the form; the new booking is added to our ArrayList of bookings and lands in the Pending Approvals Queue.

3. **(0:25)** Back on Home, open Family Meal Deal and choose 4 plots in Family Terrace, then read the total.

   > **SAY:** Now Ana books Lola and the family next to each other. The deal total is recursive: this plot's price plus the total of the rest, and the base case is the last plot, with nothing after it. Three or more plots take ten percent off.

4. **(0:10)** Press Ctrl+Shift+A and log in.

   > **SAY:** Staff sign in through a hidden login.

---

### Back office

**Who:** Len | **Time:** about 1 min

5. **(0:10)** The Dashboard opens.

   > **SAY:** The dashboard sums revenue, occupancy, and the queues from the same records.

6. **(0:15)** Open Pending Approvals and press Approve Next.

   > **SAY:** Approvals are a Queue: first in, first out, so the first family to order is approved first.

7. **(0:20)** Open Bookings, search "Dela Cruz", then Find by ID "B-0042".

   > **SAY:** There's Ana's order. A name uses Linear Search, checking every record, O of n. An ID uses Binary Search on the list sorted by ID, halving it every step, O of log n.

8. **(0:15)** Sort by Total Price with Merge Sort descending, then Insertion Sort ascending.

   > **SAY:** Both sorts are our own code, Merge Sort at O of n log n and Insertion Sort at O of n squared, and the timer shows how long each took. No built-in sort anywhere.

---

### Records, undo, and exit

**Who:** Len | **Time:** about 35 s

9. **(0:15)** Open Add to show the form and close it, update Ana's headstone, then Delete a record: Cancel once, then Yes.

   > **SAY:** Add, view, update, and delete all work on this one table, and nothing is deleted without an "Are you sure?"

10. **(0:10)** Press Undo Last Action and show the deleted record is back.

    > **SAY:** Every change is pushed on a Stack, so Undo pops the newest one first, and it refuses if someone edited that record since.

11. **(0:10)** Press Exit System and confirm.

    > **SAY:** Exit saves everything to five text files, plus an SQL export our instructor allowed. Rutherford? (Relaunching to show the data is still there is skip-if-short-on-time.)

**DO:** Switch the screen back to the slides, on the crew slide.

---

## Part 3: close, about 10 seconds (slides)

---

### Crew slide

**Who:** Rutherford | **Time:** 0:05

**SLIDE:** "Meet the crew": five name tags.

> **SAY:** That's our crew: Lenard Angelo Olajay, Jan Aris Andrade, Charles Francis Dela Ostia, Rutherford Balandra, and Kenji Alvarez Neuvo.

---

### Hillside slide

**Who:** Rutherford | **Time:** 0:05

**SLIDE:** Hillside photo: "Together again, side by side."

> **SAY:** Lolo got his hillside, the family is side by side, and Ana got her weekend back. Jollibye: a service to die for. We're happy to take your questions.

## Hidden fallback slides

The hidden slides come after the hillside slide, so the slideshow skips them.
They follow the demo order (plot map, combo, order number, recursion, login, staff records, search, sort, queue, undo, saving); if the app fails, Len unhides them or jumps to them and says the same demo lines.
After them come the feature map, the 16 automated check suites, and the old "Lolo picked his long ago" photo.

## Likely instructor questions
- Why not `Collections.sort()`? The brief requires hand-written sorts, so `MergeSort` and `InsertionSort` live in `jollibye/algorithms/`, table header sorting is off, and `ArchitectureChecks` fails the build if product code calls a built-in sort.
- Complexities? Linear search O(n), binary search O(log n), merge sort O(n log n), insertion sort O(n^2) worst case and O(n) on nearly sorted input.
- Why must binary search have sorted data? Each step throws away half the range based on order, which only works on data sorted by the same key.
- Where is the data saved? Five UTF-8 text files in `data/`, written by safe temporary-file replacement; an SQL INSERT script is also exported to `backend/jollibye_data.sql`, which the instructor allowed.
- What stops Undo from overwriting newer edits? `ActivityService` compares the live record with the saved after-copy and refuses if they differ.
- Why a Stack for undo and a Queue for approvals? Undo must reverse the newest action first (LIFO), while customers must be served in arrival order (FIFO).
- What is the base case? In `FamilyBundle.java` it is `node.next() == null`; in `MergeSort.java` it is a list of size 0 or 1.
