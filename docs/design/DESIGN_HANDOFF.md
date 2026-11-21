# Design handoff: Jollibye kiosk mockups

Created: 2026-11-21T17:14:57+08:00
Updated: 2026-11-21T17:14:57+08:00
Revision: 1
Status: Approved

## How to use this handoff

This brief is for Claude in the Claude desktop client, to generate mockup designs with Claude Design.
Paste or attach this whole file; it is self-contained and does not need access to the repository.
It summarizes the approved product baseline: `OVERVIEW.md` r5, `CONSTRAINTS.md` r8, `DATA_MODEL.md` r4, and `ARCHITECTURE.md` r5, approved by Len on 2026-11-21T17:11:32+08:00.
The mockups are exploration for later feature specs; they do not approve new behavior or features.
If a design idea needs a feature not listed here, show it as a clearly labeled suggestion instead of building it into the main screens.

## The product in one minute

Jollibye is a Java desktop kiosk for a fictional cemetery, built as a CC 104 school final project.
Choosing a grave feels like ordering a combo meal at a fast-food self-service kiosk.
Plots are shown like a menu board, extras are upsells, family bundles are meal deals, and booking numbers are order numbers.
The brand is a recognizable parody of Jollibee, the most popular fast-food chain in the Philippines.
The mascot is Bye-Bee, an original cheerful bee with a halo and angel wings.
The tagline is "A service to die for."
The joke is how cheerfully and casually the kiosk sells something so serious.

## Brand and content rules

These rules are firm.

- All logos, mascot art, and screen art must be original; never use or closely trace a real Jollibee logo, mascot image, photo, or exact slogan.
- The parody works through punned names, a cheerful mascot, family-meal culture, and Filipino slogan wordplay.
- Never suggest that a real company endorses, operates, or is connected to the cemetery.
- Include an About or Credits screen stating that this is a student parody not affiliated with any real company.
- No real people, real tragedies, gore, skulls with blood, or slurs; keep it cute, warm, and classroom-appropriate.
- All names, phone numbers, and records in mockups are fictional.

### Voice

- A cheerful fast-food counter crew that loves death puns.
- Uses ordering words: menu, combo, meal deal, upsize, order number, and "Order up!"
- Example lines: "Dying to see you! Tap to start.", "Would you like to upsize your plot?", and "Family Meal Deal: 4 plots, 1 low price."
- Every message must still state the real result clearly, for example "Order up! Booking B-0042 is waiting for approval."

### Proposed names, not final

Use these as placeholder copy and mark them as samples:

- Menu items: Coffinjoy Bucket, Tomb-burger, Burial Steak, Jolly Spook-ghetti, and Rest in Peach Mango Pie.
- Slogan: "Bida ang himlay."
- Sections: for example "Premium Hillside" with ID `HILL`.
- Prices are in Philippine pesos and are placeholders until the catalog is decided.

## Visual direction

- Mood: bright, friendly, modern fast-food kiosk with a soft heavenly twist.
- Suggested palette: a warm cheerful red, a sunny yellow, cream or off-white backgrounds, and one gentle "afterlife" accent such as pale sky blue or soft lavender for halos and highlights.
- Claude Design may propose a different palette, but it must pass WCAG AA contrast for text.
- Flat, modern look: rounded cards and buttons, soft drop shadows, generous spacing, and bold, friendly headings.
- Bye-Bee appears on the attract screen, home screen, empty states, and success moments, not on every staff table.
- Staff screens keep the brand colors but are calmer and denser, like a back-office dashboard.

## Target platform limits

The design must be buildable in JavaFX with plain CSS, so please respect these limits.

- Window: one full-screen landscape window; design at 1920 by 1080 and keep it usable at 1366 by 768.
- Input: mouse or touchscreen; kiosk buttons are large, with touch targets of at least 64 pixels tall.
- Styling that works: solid colors, linear and radial gradients, rounded corners, borders, drop shadows, inner shadows, opacity, and simple fades or slides.
- Avoid: blur and glass effects, complex CSS animations, video backgrounds, web-only layouts, and hover-only interactions.
- Fonts: prefer Segoe UI, which ships with Windows; a free open-license font may be suggested, and it would be bundled with the app only if Len approves.
- Images: mascot and decorations as PNG or simple vector shapes that can be exported to PNG.
- Charts on the staff dashboard use standard pie, bar, and line charts.
- Tables use a standard data table with rows, columns, and a selected-row highlight.
- Column headers in tables are not clickable for sorting; sorting is chosen with a separate sort control.

## Users

| User | What they do | Access |
| --- | --- | --- |
| Customer | Walks up to the kiosk, browses plots, books one for themselves in advance or for someone else, or joins a waitlist. | No account; public kiosk screens only. |
| Staff | Manages records, approves bookings, handles waitlists, undoes mistakes, and reviews analytics. | Username and password on the Staff Login screen. |

## Screens to design

### Customer kiosk

1. Attract screen: full-screen idle screen with Bye-Bee, the logo, the tagline, and "Dying to see you! Tap to start."
2. Home screen: the customer dashboard and navigation menu, with big tiles for Browse Plots, Family Meal Deal, Join Waitlist, and About.
3. Plot menu board: sections shown like fast-food menu cards, with name, starting price, availability, and a "Sold out" badge when full.
4. Plot map: a section's rows and plots in physical order, each plot colored by status: Available, Reserved, or Occupied, with a legend.
5. Customize your order: the booking form with buyer name, contact number, occupant name, or "To be determined" for advance bookings, headstone material, an epitaph with a character counter, and add-on upsells.
6. The customize screen also shows a live order summary with the running total, plus Clear Fields, Back, and Place Order buttons.
7. Family Meal Deal builder: picking several connected plots for one family, with a combined price and plot count.
8. Order confirmation: a review of the order before it is placed.
9. Receipt: an on-screen receipt with a big order number such as `B-0042`, "Order up!", and "Please pay at the front counter."
10. Sold-out waitlist: a form to join a section's waitlist and a confirmation showing the waitlist number such as `W-0007` and place in line.
11. About and Credits: the student-parody disclaimer and credits.

### Staff back office

12. Staff Login: username, password, Log In, and Back; reached from a small "Staff Login" link in a kiosk corner or a hidden trigger such as clicking the logo five times.
13. Staff dashboard: the system overview with revenue, occupancy, sales by section, popular add-ons, pending count, and joke metrics such as "100% customer retention rate."
14. Staff navigation menu: a side menu with Dashboard, Bookings, Plots, Pending Approvals, Waitlists, Activity Log, Logout, and Exit System.
15. Bookings records: a data table of bookings with a search bar, a sort control, and Add, View, Update, Delete, and Clear Fields buttons.
16. The sort control chooses a field, such as buyer name, total, or date, an ascending or descending direction, and the algorithm used, merge sort or insertion sort.
17. Booking form: the add and edit form used by staff, with the same fields and validation messages as the kiosk form.
18. Plots records: a table of plots by section, row, and position with status editing.
19. Pending Approvals: the approval queue in arrival order, highlighting the next booking in line, with Approve Next and Cancel.
20. Waitlists: each sold-out section's queue in arrival order, and an "Offer freed plot" action for the person at the front.
21. Activity Log: recent staff actions newest first, with an Undo Last Action button.

### Notifications and dialogs

22. Success banner: a short, cheerful in-app banner, for example after an add, update, delete, approval, save, or undo.
23. Error message: a clear message naming what went wrong and which field to fix, for example "Contact number is required."
24. Confirmation dialog: for delete, exit, and logout, with clear Yes and Cancel buttons.
25. Field validation states: a required field left blank, a negative price, and a forbidden character.
26. Undo refused: an error explaining that the record changed since the action, so it cannot be undone.
27. Empty states: no search results, an empty waitlist, and no pending approvals, using Bye-Bee.

## Course requirements the mockups must visibly show

The grader checks that each of these exists in the GUI.

| Required component | Where it appears |
| --- | --- |
| Login Page | Staff Login. |
| Dashboard | Staff dashboard, plus the kiosk home screen for customers. |
| Navigation Menu | Kiosk home tiles and the staff side menu. |
| Input Forms | Customize your order, the waitlist form, and the staff booking form. |
| Data Table | Bookings and Plots records. |
| Search Bar | Bookings and Plots records. |
| Sorting Option | The sort control on the records screens. |
| Buttons | Add, View, Update, Delete, Clear Fields, Approve, Undo, and Exit. |
| Notifications | Success banner, error message, and confirmation dialog. |

## Behavior notes for the designer

- Every screen has a clear way back to the previous screen or home.
- Staff screens are reachable only after logging in.
- Exit System is staff-only and always asks for confirmation; customers cannot close the kiosk.
- After a period of no input, the kiosk returns to the attract screen and logs staff out; the exact time is not decided yet, with 60 seconds proposed.
- A new kiosk booking is Pending until staff approve it, and approval stands for payment confirmed at the counter.
- Booking statuses are Pending, Approved, Occupied, and Cancelled; plot statuses are Available, Reserved, and Occupied.
- The total price is always calculated and never typed by the user.

## Expected outputs from Claude Design

- A small design system: colors with hex values, type scale, spacing scale, corner radii, shadows, and button, input, card, table, banner, and dialog styles.
- The design tokens written so they can be copied into one JavaFX CSS stylesheet.
- High-fidelity mockups for every screen listed above, at 1920 by 1080.
- A Bye-Bee mascot concept with a few poses: waving, celebrating an order, and a sad or sorry pose for errors and empty states.
- A logo concept for Jollibye that is clearly original.
- A short note listing any assumption made or any listed rule that could not be followed.

## Out of scope for these mockups

- Mobile, tablet, or web versions.
- Printed receipts, real payments, or customer accounts.
- Any feature not listed in this handoff, unless clearly labeled as a suggestion.

## Open questions and approval

Open:
- Final menu names, slogan, catalog items, and prices.
- The idle timeout length and the hidden staff trigger.
- Whether the instructor is comfortable with a parody of a real brand.

Approval: Len approved revision 1 in chat on 2026-11-21T18:14:35+08:00.
