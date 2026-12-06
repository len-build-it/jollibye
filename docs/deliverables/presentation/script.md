# Jollibye presentation script

Created: 2026-12-06T02:20:00+08:00
Updated: 2026-12-06T09:30:00+08:00
Revision: 2
Status: Draft for Len's review; revision 2 recasts the deck as a fast-food advertisement, as Len asked on 2026-12-06T09:00:05+08:00

- Event: CC 104 final project presentation and live demonstration
- Audience: the CC 104 instructor, who grades, and classmates
- Time limit: not stated in the brief; planned for about 15 minutes plus Q&A
- Estimated spoken time: about 6 minutes of talk plus about 9 minutes of live demo
- Style: a fast-food commercial, not a serious pitch
- Persona: Ana Dela Cruz, a fictional customer (her booking `B-0042` is in the seed data), whose family wants to rest side by side
- Deck: `Jollibye-presentation.pptx` in this folder; each beat below is one slide, and its SAY line is in that slide's speaker notes

## How the ad is built

Fast-food ads usually follow the same pattern: the food is shown big, then a bold price or deal, then a short reason it's good, then an "order now" cue.
TV spots add a short family story with a happy ending, the logo and jingle early and often, and legal fine print at the end.
This deck follows that pattern, and every course requirement still appears in the live demo.

| Ad part | Slides | Course requirement it covers |
| --- | --- | --- |
| Cold open | 1 to 3 | Introduce the system and the problem it solves |
| Introducing Jollibye | 4 to 6 | What the system is; the brief's checklist |
| The menu | 7 to 10 | GUI and navigation, input forms, Clear Fields, Linked List |
| Behind the counter | 11 to 12 | Login, Add, View, Update, Delete |
| Why it's so good | 13 to 15 | Search, sort, all four data structures |
| Promos | 16 to 19 | Recursion, Queue, Stack |
| Reviews and quality | 20 to 22 | Dashboard, Exit System and saving, automated checks |
| Order now, crew, sign-off | 23 to 25 | Questions, team, close |

## Who presents what

The brief says every member must present.

| Presenter | Ad parts | Team guide parts | Time |
| --- | --- | --- | --- |
| Presenter A [add: name] | Cold open, Introducing Jollibye, Order now, Crew, Sign-off | Part 1 | about 3.5 min |
| Presenter B [add: name] | The menu (live) | Part 2 | about 3 min |
| Presenter C [add: name] | Behind the counter and Why it's so good (live) | Parts 3 and 4 | about 4 min |
| Presenter D [add: name] | Promos, Reviews and quality (live) | Parts 5 and 6 | about 4.5 min |

Before presenting, delete the `data/` folder so the app starts with fresh seed data, and keep the staff login ready (credentials are shared privately, never on a slide).
Ad voice: say lines like a commercial voice-over, upbeat, with short pauses after each claim.

## 1. COLD OPEN (Presenter A)

### Beat 1
[SLIDE] Park photo with the super "Every family has a favorite spot."
[SAY] Ana's family has always done everything together: Sunday lunch, birthdays, and every Christmas at the same long table.

### Beat 2
[SLIDE] Hillside photo with the super "Lolo picked his long ago."
[SAY] Her Lolo always said he wanted the hillside, with the best view in town, and the whole family close by, someday.

### Beat 3
[SLIDE] Plot photo with the super "No long lines. No lost logbooks."
[SAY] So when the day came, Ana didn't queue at an office or wait while a clerk searched an old logbook; she walked up to a kiosk, and her whole family got their spot, side by side.

## 2. INTRODUCING JOLLIBYE (Presenter A)

### Beat 4
[SLIDE] Logo, Bye-Bee, and "Bida ang himlay!" on red.
[SAY] Introducing Jollibye! Bida ang himlay! (Say the tagline like a jingle; the group can say it together.)

### Beat 5
[SLIDE] "Order up front. Crew in the back." with the kiosk (S02) and staff back office (S13).
[SAY] It's a Java 21 and JavaFX kiosk where you order a cemetery plot like a combo meal, while the crew manages every record behind the counter.

### Beat 6
[SLIDE] "The full menu": the brief's 9 GUI features and 8 functionalities, all ticked.
[SAY] Everything the brief ordered is on the menu, and you'll see every item served live; here's Presenter B to take your order.

## 3. THE MENU (Presenter B, live)

### Beat 7
[SLIDE] Menu board: five sections with photos, badges, and "Starts at" prices; Sunrise Lawn stamped "SOLD OUT".
[SAY] Five neighborhoods, all freshly mowed: Garden of Rest is our best seller, and Sunrise Lawn is so popular it's sold out.
[LIVE] Tap the welcome screen, tap Start My Order, and show the menu board.

### Beat 8
[SLIDE] Plot map (S04) with a burst "Rows kept in order, a Linked List!"
[SAY] Pick your exact spot: every row is walked in order from a Linked List of plots, so you always know who your neighbors are.
[LIVE] Pick Premium Hillside, then an Available plot, then Build Your Combo.

### Beat 9
[SLIDE] "Make it a combo!": three headstones and five sides with their menu names and prices.
[SAY] Every plot comes as a combo: pick a headstone, then add sides like Jolly Spook-ghetti flowers or a Rest in Peach Mango Pie candle set.
[LIVE] Choose a headstone and one or two add-ons.

### Beat 10
[SLIDE] Receipt (S09) with a burst "Order up!" and the line "Wrong input? We tell you. Clear Fields in one tap."
[SAY] Leave a field blank and the form tells you right away; fill it in, and Ana gets an order number, just like a burger meal.
[LIVE] Show one validation error, press Clear Fields, fill the form, place the order, and show the receipt; then on Home open the sold-out section and show the waitlist form.

## 4. BEHIND THE COUNTER (Presenter C, live)

### Beat 11
[SLIDE] Staff login (S12): "Crew only."
[SAY] Behind the counter, crew sign in through a small corner link, five quick taps on the logo, or Control Shift A.
[LIVE] Log in.

### Beat 12
[SLIDE] Bookings table (S15): "Add. View. Update. Delete."
[SAY] Every order lands in one table, where the crew can add, view, update, and delete, and nothing gets deleted without a "Are you sure?"
[LIVE] Add, View, Update the headstone, then Delete with the Yes or Cancel dialog.

## 5. WHY IT'S SO GOOD (Presenter C, live, then Presenter D)

### Beat 13
[SLIDE] "Found in a flash.": Linear Search O(n) and Binary Search O(log n).
[SAY] Looking for someone? Type a name and we check every record one by one, or type an ID and we sort first, then cut the list in half every step.
[LIVE] Search "Dela Cruz", then Find by ID "B-0042", and read the timing line.

### Beat 14
[SLIDE] Sort control (S16) with a burst "0 built-in sorts".
[SAY] Freshly sorted, by hand: Merge Sort and Insertion Sort are both our own recipe, and the timer shows exactly how long each one took.
[LIVE] Sort by Total Price with Merge Sort, then Insertion Sort, ascending and descending.

### Beat 15 (Presenter D)
[SLIDE] "Our secret recipe": four ingredients, ArrayList, Linked List, Stack, and Queue, each with its job.
[SAY] And here's our secret recipe: four data structures, each with a job you can see on screen.

## 6. PROMOS (Presenter D, live)

### Beat 16
[SLIDE] Family Meal Deal poster: park photo, a "10% OFF" burst, "2 to 6 side-by-side plots".
[SAY] Bring the whole family: book two to six plots side by side, and get ten percent off when you take three or more.
[LIVE] On the kiosk, open Family Meal Deal and choose 4 plots in Family Terrace.

### Beat 17
[SLIDE] "How the deal adds up": four linked plot nodes, the code line, and the base case.
[SAY] The total is recursive: this plot's price plus the total of the rest, until the last plot has nothing after it, which is our base case.
[LIVE] Read the deal's total and place the order.

### Beat 18
[SLIDE] "Sold out? Join the queue.": Sunrise Lawn photo with a SOLD OUT stamp, and a queue of orders.
[SAY] Sold out? No problem: join the queue, and the first family in line is always served first, for the waitlist and for every order waiting for approval.
[LIVE] In staff mode, open Pending Approvals and press Approve Next, then open Waitlists.

### Beat 19
[SLIDE] "Changed your mind? Undo.": a stack of recent actions and the activity log (S21), with fine print.
[SAY] Changed your mind? Every change goes on a Stack, so Undo takes back the newest one first, and it won't undo if someone changed that record after you.
[LIVE] Press Undo Last Action, then show the record is back.

## 7. REVIEWS AND QUALITY (Presenter D, live)

### Beat 20
[SLIDE] Dashboard (S13) with five-star review cards: "100% customer retention. Nobody has ever left!" and "0 resident complaints. Dead silent satisfaction."
[SAY] Don't just take our word for it: our dashboard tracks revenue, occupancy, and the busiest sections, and our reviews speak for themselves.
[LIVE] Open the Dashboard.

### Beat 21
[SLIDE] "Close it. Reopen it. Nothing lost.": five text files, the SQL export, and four steps.
[SAY] Only the crew can close up shop, and every order is saved to five text files, plus an SQL export that our instructor allowed.
[LIVE] Exit System, confirm, relaunch, and show the new orders are still there.

### Beat 22
[SLIDE] "Quality checked": 16 automated check suites, with honest fine print.
[SAY] Every batch is quality checked by sixteen automated check suites; the fine print: we haven't tried it on a real touch screen yet, it runs on one computer, and the SQL file is an export, not a live database.

## 8. ORDER NOW, CREW, SIGN-OFF (Presenter A)

### Beat 23
[SLIDE] "Try it live. Order now!" with "Any booking. Any sort. Any undo." and the parody fine print.
[SAY] So go ahead and order: give us any booking ID, any sort, or any record to delete and undo, and we'll serve it live, along with all sixteen check suites.

### Beat 24
[SLIDE] "Meet the crew": four member cards with neutral roles.
[SAY] Your crew today: four students, and every one of us is standing here.

### Beat 25
[SLIDE] Sign-off: logo, Bye-Bee, "Bida ang himlay!", "A service to die for.", fine print.
[SAY] Ana's family is together again, side by side. Jollibye: bida ang himlay!

## Placeholders
- [add: name] for Presenters A to D, here and on the crew slide.
- Time limit: the brief gives none; confirm with the instructor, and trim beats 20 and 21 first if time is short.

## Likely instructor questions
- Why not `Collections.sort()`? The brief requires hand-written sorts, so `MergeSort` and `InsertionSort` live in `jollibye/algorithms/`, table header sorting is off, and `ArchitectureChecks` fails the build if product code calls a built-in sort.
- Complexities? Linear search O(n), binary search O(log n), merge sort O(n log n), insertion sort O(n^2) worst case and O(n) on nearly sorted input.
- Why must binary search have sorted data? Each step throws away half the range based on order, which only works on data sorted by the same key.
- Where is the data saved? Five UTF-8 text files in `data/`, written by safe temporary-file replacement; an SQL INSERT script is also exported to `backend/jollibye_data.sql`, which the instructor allowed.
- What stops Undo from overwriting newer edits? `ActivityService` compares the live record with the saved after-copy and refuses if they differ.
- Why a Stack for undo and a Queue for approvals? Undo must reverse the newest action first (LIFO), while customers must be served in arrival order (FIFO).
- What is the base case? In `FamilyBundle.java` it is `node.next() == null`; in `MergeSort.java` it is a list of size 0 or 1.
