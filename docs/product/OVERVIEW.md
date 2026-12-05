# Product overview: Jollibye

Created: 2026-11-21T15:17:42+08:00
Updated: 2026-12-05T17:05:00+08:00
Revision: 6
Status: Approved

## Purpose and users

This is the CC 104 final project: a Java desktop point-of-sale kiosk for a fictional cemetery.
It satisfies the course brief in `CC-104-FINAL-PROJECT.docx` while presenting the system as a parody.

Product name: Jollibye.
Mascot: Bye-Bee, an original cheerful bee with a halo and angel wings, drawn by the team.
Tagline: "A service to die for."

The tone mixes a fast-food ordering counter with an overly cheerful, pun-loving salesperson.
Choosing a grave feels like ordering a combo meal at a self-service kiosk.
Plots are shown like a menu board, extras are upsells, family bundles are meal deals, and booking numbers are order numbers.
The staff voice is relentlessly upbeat and full of death puns, and the joke is how casually the kiosk sells something so serious.
The brand is a parody of Jollibee, the most popular fast-food chain in the Philippines, so the audience recognizes the reference instantly.
The parody works through punned names, a cheerful mascot, family-meal culture, and Filipino slogan wordplay.
All logos, mascot art, and wording are original creations by the team; no real Jollibee logo, mascot image, or exact slogan is copied.
The application states that it is a student parody and is not affiliated with any real company.

### Users

| User | Description | Access |
| --- | --- | --- |
| Customer | A walk-up kiosk user booking a plot for themselves in advance or for someone else. | No account; uses the public kiosk screens only. |
| Staff (admin) | Staff who manage records, approve bookings, and review business analytics. | Username and password through the Staff Login screen. |

### Real scenarios

1. A customer taps the attract screen, browses the plot menu, picks an available plot, customizes the headstone, and receives an order number.
2. A customer wants a plot in a sold-out section and joins that section's waitlist.
3. A customer orders a family bundle of several connected plots and sees one combined price.
4. A staff member opens Staff Login, signs in, approves pending bookings in arrival order, and edits or deletes records.
5. A staff member searches and sorts bookings, then reviews the analytics dashboard.
6. A staff member undoes an accidental delete.
7. The application is closed and reopened, and all records are still present.

### Observable success

- Every function and GUI component required by the brief can be demonstrated in a single live session.
- Every required data structure and algorithm has a visible, explainable place in the product.
- Records survive closing and reopening the application.

## Planned capabilities and main flows

### Feature inventory

| ID | Feature | Summary |
| --- | --- | --- |
| FEAT-001 | Kiosk shell and navigation | Fullscreen attract screen, public kiosk screens, navigation menu, idle timeout, and restricted exit. |
| FEAT-002 | Staff access | A visible Staff Login link in a corner and a secret trigger, both opening the same login screen. |
| FEAT-003 | Plot catalog and map | Sections, rows, and plots with availability and prices, shown as a browsable map. |
| FEAT-004 | Booking and customization | Booking form with occupant details, headstone material, epitaph, add-ons, live price, clear fields, and an on-screen receipt. |
| FEAT-005 | Waitlist and pending approvals | First-in, first-out waitlist for sold-out sections and a first-in, first-out pending-approval queue for new bookings. |
| FEAT-006 | Family bundle | Booking a group of linked plots whose total price and plot count are calculated recursively. |
| FEAT-007 | Records management | Staff data table with Add, View, Update, Delete, Search, and Sort on bookings and plots. |
| FEAT-008 | Activity log and undo | Recent staff actions shown newest first, with undo of the latest action. |
| FEAT-009 | Business analytics dashboard | Staff dashboard with revenue, occupancy, sales by section, popular add-ons, and joke metrics such as a 100% customer retention rate. |
| FEAT-010 | Text-file persistence | All records loaded from and saved to local plain-text files. |

### Course requirement coverage

| Brief requirement | Covered by |
| --- | --- |
| Login Page | FEAT-002 |
| Dashboard | FEAT-009 for staff, and the kiosk home screen in FEAT-001 for customers |
| Navigation Menu | FEAT-001 |
| Input Forms | FEAT-004 and FEAT-007 |
| Data Table | FEAT-007 |
| Search Bar | FEAT-007 |
| Sorting Option | FEAT-007 |
| Buttons for Add, Update, Delete, and others | FEAT-004 and FEAT-007 |
| Notifications | Shared across all features, see `CONSTRAINTS.md` |
| Add, View, Update, Delete, Search, Sort | FEAT-007 |
| Clear Fields | FEAT-004 and FEAT-007 |
| Exit System | FEAT-001 |
| ArrayList | Master lists of bookings and plots |
| Linked List | Plots in each row, linked plot to plot (FEAT-003) |
| Stack | Activity log and undo (FEAT-008) |
| Queue | Waitlist and pending approvals (FEAT-005) |
| Linear Search | Searching bookings by name or text (FEAT-007) |
| Binary Search | Looking up a record by ID in an ID-sorted list (FEAT-007) |
| At least two sorting algorithms | Two hand-written algorithms in FEAT-007, for example merge sort and insertion sort |
| At least one recursive operation | Family bundle totals (FEAT-006), plus a recursive sorting algorithm |

### Main flows

1. Customer order: attract screen, then home, then plot menu and map, then customization, then order confirmation, then receipt with order number, then the booking enters the pending queue.
2. Sold-out section: the plot map shows the section as full, the customer joins its waitlist, and receives a waitlist number.
3. Staff session: Staff Login, then staff dashboard, then records, queues, activity log, and analytics, then logout or exit.
4. Freed plot: a staff member cancels or deletes a booking, the plot becomes available, and the staff member can offer it to the head of that section's waitlist.

### Booking lifecycle

A booking moves through these statuses: Pending, Approved, Occupied, or Cancelled.
New kiosk bookings start as Pending and enter the pending-approval queue.
Payment is simulated; the kiosk tells the customer to pay at the front counter, and approval represents confirmed payment.

## Scope and non-goals

### In scope

- One Java desktop application running on one machine in kiosk style.
- Fictional data only, including seeded sample records for the demo.
- On-screen receipts.

### Non-goals

- No Android, web, or multi-device version.
- No live database server, network, or cloud storage; a plain SQL export script is allowed.
- No real payments, real customer data, or printing hardware.
- No customer accounts or customer login.
- No third-party libraries unless Len authorizes them.

## Open questions and approval

Open:
- Final parody menu item names; Coffinjoy Bucket, Tomb-burger, Burial Steak, Jolly Spook-ghetti, and Rest in Peach Mango Pie are proposed.
- Final slogan; "Bida ang himlay" is proposed.
- Whether the instructor is comfortable with a parody of a real brand.
- Which two sorting algorithms to implement; merge sort and insertion sort are proposed.
- The secret staff trigger; clicking the logo five times or pressing `Ctrl+Shift+A` is proposed.
- Team task assignments are tracked outside these documents.

Approval: Len approved revision 5 in chat on 2026-11-21T17:11:32+08:00.
Revision 6 records the SQL export allowance; Len reported in chat on 2026-12-05T17:02:31+08:00 that the instructor allowed SQL use.
