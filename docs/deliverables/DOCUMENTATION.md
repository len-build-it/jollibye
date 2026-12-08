# Jollibye - CC 104 Final Project Documentation

Created: 2026-11-25T11:02:30+08:00
Updated: 2026-12-08T21:40:00+08:00
Revision: 4
Status: Draft for Len to review; the Word and PDF files are built from this file with the college capstone template layout and 1.5 line spacing
Writing standard: ASD-STE100 Simplified Technical English (short sentences, active voice, one topic for each sentence)

## 1. Cover page

The cover page follows the college capstone template (`Nov2026Capstone-Template-1.docx`).
Each line below is one centered, bold line on the cover.

- Jollibye: A Fast-Food Parody Cemetery Kiosk for Plot Reservation and Record Management, in Java and JavaFX
- A Final Project by
- Lenard Angelo Olajay
- Jan Aris Andrade
- Charles Francis Dela Ostia
- Rutherford Balandra
- Kenji Alvarez Neuvo
- Submitted to the College of Computer Studies
- Aklan State University - Kalibo
- In Partial Fulfillment
- of the Requirements for the Course
- CC 104 - Data Structures and Algorithms
- December 2026

## 2. Project title

**Jollibye: A Fast-Food Parody Cemetery Kiosk for Plot Reservation and Record Management, in Java and JavaFX**

The tagline of the kiosk is "A service to die for."

Student parody notice: Jollibye is an original student project for CC 104.
It is not affiliated with, sponsored by, or endorsed by a real company.
All customer names, records, and telephone numbers in this document are fictional.

The project team has five members.

| Member | Role |
| --- | --- |
| Lenard Angelo Olajay | Team Lead |
| Jan Aris Andrade | Contributor |
| Charles Francis Dela Ostia | Contributor |
| Rutherford Balandra | Design |
| Kenji Alvarez Neuvo | Contributor |

## 3. Introduction and background

Many small cemeteries keep plot records in paper logbooks or in spreadsheets that are not connected.
With these methods, it is difficult to find an available plot in a specified row.
It is also difficult to reserve adjacent plots for one family, and to track the payments that customers must make at the counter.
When a section is full, the staff must also keep a list of the persons who wait for a plot.
Errors in these records are frequent, and it is difficult to correct them.

Jollibye solves these problems with one standalone desktop application.
The application uses Java 21 and JavaFX, from the BellSoft Liberica Full JDK 21.
It shows the cemetery as a cheerful fast-food self-service kiosk.
This parody makes the classroom demonstration easy to remember.
The mascot is Bye-Bee, a cheerful bee with a striped diner cap, a red bow tie, and white gloves.

The application has two types of users:

- **Customers** use the public kiosk screens. They do not need an account. They can look at the plot sections, select a plot on a map, select a headstone and add-ons, and place an order. They can also reserve 2 to 6 adjacent plots as a Family Meal Deal, or join a waitlist for a full section.
- **Staff** log in to the back office. They can approve counter payments in the sequence of arrival, add and change records, search and sort the records, offer free plots to persons on the waitlist, undo recent changes, and look at the business analytics.

## 4. Project objectives

1. Make a full-screen JavaFX desktop kiosk that keeps the public customer screens separate from the staff back office.
2. Use all the data structures that the course requires (ArrayList, Linked List, Stack, and Queue) in real tasks that the user can see.
3. Write our own search algorithms (Linear Search and Binary Search) and sort algorithms (Merge Sort and Insertion Sort). Do not use the Java built-in sort and search methods.
4. Use recursion in a real calculation: the total price and the plot count of a Family Meal Deal. Merge Sort and one Binary Search variant also use recursion.
5. Keep all the records in Java data structures in memory, and save them in local UTF-8 text files.
6. Export the records as an SQL script for the instructor to examine. The instructor approved this SQL export.
7. Make sure that the code is correct with an automated check suite that we wrote ourselves.

## 5. System features and functionalities

### 5.1 Features

| ID | Feature | What it does | Main source files |
| --- | --- | --- | --- |
| FEAT-001 | Kiosk shell and navigation | Shows one full-screen window. After 60 seconds with no input, it goes back to the attract screen and logs out the staff user. Customers cannot close the window. | `App.java`, `ui/common/Navigator.java`, `ui/common/IdleTimer.java`, `ui/common/Notifier.java` |
| FEAT-002 | Staff access | Opens the Staff Login screen from a corner link, from 5 clicks on the logo in 3 seconds, or from the keys Ctrl+Shift+A. Compares a SHA-256 hash of the password. | `ui/staff/StaffLoginScreen.java`, `ui/common/SecretClickTracker.java`, `auth/AuthService.java` |
| FEAT-003 | Plot catalog and map | Shows 5 sections with a total of 176 plots. The Sunrise Lawn section starts sold out. The map shows each row of plots in physical sequence. | `ui/kiosk/PlotMenuScreen.java`, `ui/kiosk/PlotMapScreen.java` |
| FEAT-004 | Order and customization | Lets the customer select a headstone and add-ons, write an epitaph, and type the buyer details. It shows a live headstone preview and calculates the total. It then shows a review screen and a receipt. | `ui/kiosk/CustomizeOrderScreen.java`, `ui/kiosk/ComboBuilderPane.java`, `ui/kiosk/HeadstonePreview.java`, `ui/kiosk/OrderConfirmScreen.java`, `ui/kiosk/ReceiptScreen.java` |
| FEAT-005 | Waitlist and pending approvals | Lets a customer join the waitlist of a full section. Staff approve kiosk orders in the sequence of arrival, and offer free plots to the first person on a waitlist. | `ui/kiosk/WaitlistScreen.java`, `ui/staff/PendingApprovalsView.java`, `ui/staff/WaitlistsView.java` |
| FEAT-006 | Family Meal Deal | Reserves 2 to 6 adjacent plots in one row. For 3 plots or more, the base price of each plot decreases by 10%. | `ui/kiosk/FamilyDealScreen.java`, `domain/FamilyBundle.java` |
| FEAT-007 | Records management | Lets staff add, view, update, cancel, and delete bookings, and change the status of plots. Staff can search and sort the records. | `ui/staff/BookingsView.java`, `ui/staff/StaffBookingForm.java`, `ui/staff/PlotsView.java`, `records/RecordsService.java` |
| FEAT-008 | Activity log and undo | Keeps each change on a stack. Staff can undo the last change. Before the undo, the system makes sure that the record did not change after that action. | `activity/ActivityService.java`, `ui/staff/ActivityLogView.java` |
| FEAT-009 | Analytics dashboard | Shows confirmed revenue, occupancy, sales for each section, popular add-ons, and daily revenue in pie, bar, and line charts. | `analytics/AnalyticsService.java`, `ui/staff/DashboardView.java` |
| FEAT-010 | Text-file storage and SQL export | Saves the records in 5 text files in the `data/` folder. Writes an SQL script of the same records to `backend/jollibye_data.sql`. | `persistence/TextFileDataStore.java`, `persistence/SqlExporter.java` |

All source paths in this document start from `src/main/java/jollibye/`, unless the path shows a different folder.

### 5.2 Catalog and prices

| Section | ID | Plots | Base price |
| --- | --- | --- | --- |
| Premium Hillside | HILL | 40 (4 rows of 10) | PHP 185,000.00 |
| Garden of Rest | GRDN | 60 (6 rows of 10) | PHP 95,000.00 |
| Sunrise Lawn (sold out) | SUNR | 36 (4 rows of 9) | PHP 120,000.00 |
| Family Terrace | FAMT | 16 (2 rows of 8) | PHP 140,000.00 |
| Quiet Corner | QUIE | 24 (3 rows of 8) | PHP 65,000.00 |

| Headstone | Price |
| --- | --- |
| Granite | PHP 18,000.00 |
| Marble | PHP 25,000.00 |
| Bronze plaque | PHP 12,000.00 |

| Add-on (menu name) | Real item | Price |
| --- | --- | --- |
| Jolly Spook-ghetti | Flowers | PHP 3,500.00 |
| Rest in Peach Mango Pie | Candle set | PHP 1,200.00 |
| Burial Steak | Lifetime lawn care | PHP 15,000.00 |
| Tomb-burger | Photo plate | PHP 4,800.00 |
| Coffinjoy Bucket | Family visit bench | PHP 8,000.00 |

The system calculates each total in centavos.
The user cannot type the total.

### 5.3 How the system satisfies the required GUI features

| Required component | Where it is in Jollibye | Screenshot |
| --- | --- | --- |
| Login Page | Staff Login screen | S12 |
| Dashboard | Staff analytics dashboard, and the kiosk home screen for customers | S13, S02 |
| Navigation Menu | Staff side menu, and the kiosk home cards and step bar | S14, S02 |
| Input Forms | Customize order form, waitlist form, and staff booking form | S05, S10, S17 |
| Data Table | Bookings, Plots, Pending Approvals, Waitlists, and Activity Log tables | S15, S18 to S21 |
| Search Bar | Linear search box and "Find by ID" box on the Bookings and Plots screens | S15, S18 |
| Sorting Option | Sort field, direction, and algorithm controls | S16 |
| Buttons | Add, View, Update, Cancel Booking, Delete, Clear Fields, Approve Next, Undo Last Action, Exit System | S15, S19, S21 |
| Notifications | Success banner, error dialog, and confirmation dialog | S22, S23, S24 |

### 5.4 How the system satisfies the required functionalities

| Required function | How to do it in Jollibye |
| --- | --- |
| Add Record | Click **Add** on the Bookings screen, or place an order at the kiosk. |
| View Records | Open Bookings or Plots. Select a row and click **View** to see all the details. |
| Update Record | Select a booking and click **Update**. On the Plots screen, select a plot and click **Update Selected Plot Status**. |
| Delete Record | Select a booking and click **Delete**. The system asks for confirmation first. |
| Search Record | Type text in the search box and click **Search** (Linear Search). Type an exact ID and click **Find by ID** (Binary Search). |
| Sort Records | Select a field, a direction, and an algorithm. Then click **Apply Sort**. |
| Clear Fields | Click **Clear Fields** on a form or on a records screen. |
| Exit System | Log in as staff and click **Exit System**. The system asks for confirmation, saves the data, and closes. |

## 6. GUI design and screenshots

### 6.1 Design

The style sheet is `src/main/resources/jollibye/jollibye.css`.
The kiosk screens use cream backgrounds, red primary buttons, and yellow accent buttons.
The kiosk buttons are large, so that a customer can use a touch screen.
The kiosk order flow uses a step bar with 5 steps: Choose Neighborhood, Pick Plot, Build Combo, Guest Details, and Review.
The staff screens use a dark side menu and dense tables, like a back-office dashboard.
The column headers in the tables do not sort the data.
The staff use the sort controls, which call our own sort algorithms.

The logo, the Bye-Bee mascot, and the product photos are in `src/main/resources/jollibye/images/`.
The team made these images with an AI image generator.
They do not copy a real logo, mascot, or photo.
The live headstone preview draws the customer's epitaph on the photo of the selected headstone.

### 6.2 Screenshots

We captured these screenshots from the real JavaFX screens at 1920 by 1080 pixels on 2026-12-08.
A capture tool drove the real screens with the seed data in a temporary data folder, so the real records did not change.
The data in the screenshots is fictional.

#### Customer kiosk

![S01 Attract screen](../evidence/screenshots/S01-attract.png)

**S01 Attract screen.** The kiosk shows this screen when nobody uses it. A photo of the memorial park fills the screen. A card in the center shows the logo with Bye-Bee, the tagline ribbon, and the "Dying to see you! Tap to start." button. A tap opens the home screen. The "Staff Login" link is in the bottom-right corner.

![S02 Home screen](../evidence/screenshots/S02-home.png)

**S02 Home screen.** This is the customer dashboard and navigation menu. The large photo banner at the top has the "Start My Order" button, which opens the plot menu board. The three cards below it open the Family Meal Deal, the waitlist ("Join Queue"), and the About screen. The "Staff Login" link is in the bottom-right corner.

![S03 Plot menu board](../evidence/screenshots/S03-plot-menu.png)

**S03 Plot menu board.** Each section shows as a menu card with its photo, starting price, and number of open plots. Sunrise Lawn shows "Sold out" and a Join Waitlist button.

![S04 Plot map](../evidence/screenshots/S04-plot-map.png)

**S04 Plot map.** The map shows each row of plots in physical sequence. The color of each plot shows its status: Available, Reserved, or Occupied. Here the customer selected plot R1-03. The panel on the right shows the selected plot and the Build Combo button.

![S05 Customize order](../evidence/screenshots/S05-customize.png)

**S05 Customize order.** The screen has three columns. In the left column, the customer selects a headstone and writes an optional epitaph. The ribbons below the preview give epitaph ideas. In the middle column, the customer adds optional add-ons. The Order Tray in the right column shows the running total.

![S06 Live order summary](../evidence/screenshots/S06-order-summary.png)

**S06 Live order summary.** When the customer selects Marble and two add-ons, the check boxes, the tray, and the total change immediately. The headstone preview shows the epitaph on the marble headstone.

![S07 Family Meal Deal builder](../evidence/screenshots/S07-family-deal.png)

**S07 Family Meal Deal builder.** The family order has 4 steps: Pick Plots, Build Combo, Family Details, and Review. The customer selects a section and a number of plots. The system walks the Linked List of each row and shows only runs of adjacent available plots. The row strip shows the row from head to tail: "YOURS" marks the selected plots, "ON HOLD" marks reserved plots, and "OPEN" marks available plots. For 4 plots, the 10% discount applies.

![S08 Order confirmation](../evidence/screenshots/S08-order-confirm.png)

**S08 Order confirmation.** The customer examines all the details and the grand total before the system saves the order.

![S09 Receipt](../evidence/screenshots/S09-receipt.png)

**S09 Receipt.** The receipt shows the order number in large text and tells the customer to pay at the front counter. The new booking has the status Pending.

![S10 Waitlist ticket](../evidence/screenshots/S10-waitlist.png)

**S10 Waitlist ticket.** After a customer joins the Sunrise Lawn waitlist, the screen shows the ticket number and the position in the queue.

![S11 About and parody disclaimer](../evidence/screenshots/S11-about.png)

**S11 About screen.** This screen shows the student parody disclaimer and the credits.

#### Staff back office

![S12 Staff login](../evidence/screenshots/S12-staff-login.png)

**S12 Staff Login.** Staff type a username and password to open the back office.

![S13 Dashboard](../evidence/screenshots/S13-dashboard.png)

**S13 Analytics dashboard.** The dashboard shows confirmed revenue, occupancy, pending approvals, waitlist size, sales for each section, popular add-ons, and the daily revenue trend. It also has the button that exports the SQL script again.

![S14 Staff navigation menu](../evidence/screenshots/S14-staff-menu.png)

**S14 Staff side menu.** The side menu opens each staff module. It also has Logout and Exit System. The Pending Approvals item shows the number of orders in the queue.

![S15 Bookings records](../evidence/screenshots/S15-bookings.png)

**S15 Bookings records.** The table shows all bookings. The search boxes, the sort controls, and the Add, View, Update, Cancel Booking, and Delete buttons are on this screen.

![S16 Sort control](../evidence/screenshots/S16-sort-control.png)

**S16 Sort control.** Here the staff sorted the bookings by Total Price, in descending sequence, with Merge Sort. The line above the table shows the algorithm and the time that it used, in microseconds.

![S17 Staff booking form](../evidence/screenshots/S17-booking-form.png)

**S17 Staff booking form.** Staff use this form to add or change a booking. The system calculates the total from the plot, headstone, and add-ons.

![S18 Plots records](../evidence/screenshots/S18-plots.png)

**S18 Plots records.** The table shows all 176 plots. Staff can search, sort, and change the status of the selected plot.

![S19 Pending approvals](../evidence/screenshots/S19-pending.png)

**S19 Pending approvals.** The queue shows kiosk orders in the sequence of arrival. The card at the top shows the next order. Staff click Approve Next when the customer pays at the counter.

![S20 Waitlists](../evidence/screenshots/S20-waitlists.png)

**S20 Waitlists.** Each full section has its own queue. Staff can offer a free plot to the first person in the queue.

![S21 Activity log](../evidence/screenshots/S21-activity-log.png)

**S21 Activity log.** The newest action is at the top of the stack. Undo Last Action undoes only the top action.

#### Notifications and dialogs

![S22 Success banner](../evidence/screenshots/S22-success-banner.png)

**S22 Success banner.** After an approval, a green banner shows the result for 4 seconds.

![S23 Error dialog](../evidence/screenshots/S23-error-dialog.png)

**S23 Error dialog.** When staff click Update and no booking is selected, the "No Selection" error dialog opens. The dialog stays open until the user closes it.

![S24 Confirmation dialog](../evidence/screenshots/S24-confirm-dialog.png)

**S24 Confirmation dialog.** Before a delete, the system asks for confirmation with Yes and Cancel buttons.

![S25 Field validation](../evidence/screenshots/S25-validation.png)

**S25 Field validation.** When the customer leaves required fields empty, the fields show a red border and an error message. A red banner tells the customer to correct the fields.

![S26 Undo refused](../evidence/screenshots/S26-undo-refused.png)

**S26 Undo refused.** If the record changed after the action, the system does not undo it. For this screenshot, the capture tool changed the occupant name of booking B-0043 directly in memory after the approval. This is the same as a change outside the activity log.

![S27 Empty state](../evidence/screenshots/S27-empty-state.png)

**S27 Empty state.** When the queue is empty, Bye-Bee shows a message instead of an empty table.

## 7. Data structures and algorithms used

### 7.1 Data structures

All the live records are in one class: `store/CemeteryState.java`.

| Data structure | Java type | Field in `CemeteryState` | How Jollibye uses it |
| --- | --- | --- | --- |
| ArrayList | `ArrayList<Section>`, `ArrayList<Plot>`, `ArrayList<Booking>`, `ArrayList<WaitlistEntry>` | `sections`, `plots`, `bookings`, `waitlistEntries` | Keeps the master list of each record type. The tables, the search, and the sort start from these lists. |
| Linked List | `LinkedList<Plot>` | `rowsBySection` | Keeps the plots of each row in physical sequence. The plot map and the Family Meal Deal walk each row from one plot to the next plot to find adjacent available plots. |
| Stack (LIFO) | `ArrayDeque<ActivityEntry>` with `push`, `pop`, and `peek` | `activityStack` | Keeps each change, with the newest change on top. Undo Last Action removes the top entry. |
| Queue (FIFO) | `LinkedList` used as `Queue`, with `offer`, `poll`, and `peek` | `pendingQueue`, `waitlistQueues` | Keeps pending kiosk orders, and one waitlist for each section, in the sequence of arrival. |
| Linked chain (recursive tree) | `BundleNode` and `FamilyBundle` | - | Links the bookings of one Family Meal Deal. The recursive methods calculate the total price and the plot count. |

### 7.2 Algorithms

All the algorithms are in the `algorithms` package.
This package does not use other project packages.
Each algorithm is generic and uses a `Comparator`, so one algorithm can sort or search bookings, plots, or other records.

| Algorithm | Source file | Time complexity | Where Jollibye uses it |
| --- | --- | --- | --- |
| Linear Search | `algorithms/LinearSearch.java` | O(n) | The search box on the Bookings and Plots screens. It examines each record and finds text in the ID, names, telephone number, or plot. |
| Binary Search | `algorithms/BinarySearch.java` | O(log n) | The "Find by ID" box. It searches a copy of the records that is sorted by ID. There is an iterative method and a recursive method. |
| Merge Sort | `algorithms/MergeSort.java` | O(n log n) | One of the two sort options. It is recursive and stable, and it does not change the input list. |
| Insertion Sort | `algorithms/InsertionSort.java` | O(n^2) worst case, O(n) when the list is almost sorted | The other sort option. It is stable, and it does not change the input list. |
| Recursion | `domain/FamilyBundle.java` | O(k) for k plots | `totalPrice()` and `plotCount()` walk the Family Meal Deal chain without a loop. |

### 7.3 How the algorithms work

**Linear Search** starts at the first record and compares each record with the search text.
It adds each record that matches to the result list.
It does not need sorted data.

**Binary Search** needs a list that is sorted by the search key.
It compares the key with the middle record.
If the key is smaller, it continues with the left half; if the key is larger, it continues with the right half.
It stops when it finds the key or when no records remain.

**Merge Sort** divides the list into two halves.
It calls itself to sort each half.
It then merges the two sorted halves into one sorted list.
The base case is a list with one record or zero records.

**Insertion Sort** makes a copy of the list.
It takes each record in sequence and moves larger records one position to the right.
It then puts the record into the empty position.

**Recursion in the Family Meal Deal:**
Each booking in the deal is a node, and each node links to the next node.
The base case is the last node: its total is the total of its booking, and its count is 1.
The recursive step adds the total of the current booking to the total of the remaining chain.

```java
private static Money sumPrice(BundleNode node) {
    if (node.next() == null) {
        return node.booking().total();          // base case: last plot
    }
    return node.booking().total().add(sumPrice(node.next()));   // recursive step
}
```

## 8. Explanation of the source code

### 8.1 Layers

The code has layers.
Each layer uses only the layers below it.
The automated check `ArchitectureChecks` makes the build fail if a layer uses a layer that it must not use.

| Layer | Package | Contents |
| --- | --- | --- |
| Entry point | `jollibye` | `Launcher.java` starts `App.java`. `App` loads the data, makes all the services, and opens the full-screen window. |
| User interface | `jollibye.ui.common`, `jollibye.ui.kiosk`, `jollibye.ui.staff` | All JavaFX code. The kiosk screens, the staff screens, and shared parts such as `Navigator`, `Notifier`, and `IdleTimer`. |
| Feature services | `jollibye.booking`, `jollibye.records`, `jollibye.waitlist`, `jollibye.activity`, `jollibye.analytics`, `jollibye.auth` | One service for each capability. The services do not use JavaFX or files directly. |
| Domain | `jollibye.domain` | The records (`Section`, `Plot`, `Booking`, `WaitlistEntry`, `ActivityEntry`), `Money`, `Catalog`, `Validator`, and `FamilyBundle`. |
| Algorithms | `jollibye.algorithms` | `LinearSearch`, `BinarySearch`, `MergeSort`, `InsertionSort`, and `SortAlgorithm`. |
| Store | `jollibye.store` | `CemeteryState` (all live data) and the `DataStore` interface. |
| Persistence | `jollibye.persistence` | `TextFileDataStore`, one codec for each record type, `SeedData`, and `SqlExporter`. |

### 8.2 What happens when a customer places an order

1. `OrderConfirmScreen` calls `BookingService.placeOrder` with the order details.
2. `BookingService` uses `Validator` to examine the names, telephone number, and epitaph.
3. `Catalog` calculates the total from the section price, the headstone, and the add-ons.
4. The service adds the new booking to the `bookings` ArrayList and to the end of the `pendingQueue`.
5. The service changes the plot status to Reserved.
6. The service pushes an `ActivityEntry` onto the `activityStack`.
7. `TextFileDataStore` saves all the data. It writes a temporary file first, and then replaces the old file.
8. The screen shows the receipt and a success banner.

### 8.3 Data storage

`TextFileDataStore` saves the data in 5 files in the `data/` folder: `sections.txt`, `plots.txt`, `bookings.txt`, `waitlist.txt`, and `activity.txt`.
Each line is one record, and the `|` character separates the fields.
For this reason, the forms do not accept the `|` character.
If a line is damaged, the system skips that line and reports it to the staff after login.
If the `data/` folder does not exist, the system loads the seed data from `SeedData`.

`SqlExporter` writes the same records as SQL INSERT statements to `backend/jollibye_data.sql`.
The tables match `backend/schema.sql`.
The export occurs when the application starts, when the staff exit, and when the staff click the export button on the dashboard.
The application does not read from a database.
The Java data structures in memory are always the source of the data.

### 8.4 Security and validation

- The system keeps only a SHA-256 hash of the staff password, not the password.
- Only a logged-in staff user can open the staff screens or close the application.
- The validator rejects empty required fields, telephone numbers that are not 11 digits that start with 09, epitaphs longer than 120 characters, and the `|` character.

### 8.5 Automated checks

`src/test/java/jollibye/checks/CheckRunner.java` runs 16 check suites with the command `.\scripts\check.ps1`.
The checks examine the layer rules, each algorithm, the domain rules, validation, recursion, file storage, each service, the SQL export, and undo after a restart.
`.\scripts\responsive-test.ps1` opens each screen at 1280 by 720, 1366 by 768, and 1920 by 1080, and makes sure that no button is outside the window.

### 8.6 How to run the application

1. Install the BellSoft Liberica Full JDK 21. This JDK includes JavaFX.
2. Run `java -jar jollibye.jar`, or run `.\scripts\run.ps1` from the project folder.
3. To start again with clean demonstration data, delete the `data/` folder before you start the application.

### 8.7 System flowcharts

These flowcharts show the structure of the code, the flow of the data, and the flow of the users.
The Mermaid source of each chart is in `docs/deliverables/FLOWCHARTS.md`.
The charts do not show the SQL export, which section 8.3 describes.

![F01 Layered architecture](charts/F01-architecture.png)

**F01 Layered architecture.** The source code dependencies point only inward. The UI calls the feature services. The services use the domain, the algorithms, and the store. The persistence layer reads and writes the files in the `data/` folder.

![F02 Data structures inside CemeteryState](charts/F02-data-structures.png)

**F02 Data structures in `CemeteryState`.** This chart shows each data structure and the screen that uses it. The ArrayLists are the master lists. The system makes the Linked Lists and the Queues from the master lists when it loads the data. The Stack comes from the `activity.txt` file.

![F03 Startup, load, and save](charts/F03-startup-save.png)

**F03 Startup, load, and save.** At startup, the system reads each file. If a file is missing, it uses the seed data. It skips damaged lines and reports them. Each save writes a temporary file first and then replaces the old file.

![F04 Customer kiosk flow](charts/F04-kiosk-flow.png)

**F04 Customer kiosk flow.** This chart shows the 5 order steps, the waitlist path for a full section, the Family Meal Deal path, and the About screen. After 60 seconds with no input, the kiosk goes back to the attract screen.

![F05 Staff login, menu, and exit](charts/F05-staff-access.png)

**F05 Staff login, side menu, and exit.** Staff must log in before they can open a staff screen. Logout and Exit System ask for confirmation. Exit System saves all the files before the application closes.

![F06 Staff screens](charts/F06-staff-screens.png)

**F06 Staff screens.** This chart shows the tasks on each staff screen: Bookings, Plots, Pending Approvals, Waitlists, and Activity Log.

![F07 Placing an order across the layers](charts/F07-order-trace.png)

**F07 Order across the layers.** This chart follows one kiosk order from the UI, through `BookingService`, to the text files and the receipt. Section 8.2 gives the same steps as a list.

![F08 Booking and plot status lifecycle](charts/F08-status-lifecycle.png)

**F08 Booking status.** A new booking is Pending. Staff can change it to Approved, Occupied, or Cancelled. Each change also sets the status of the plot.

![F09 Undo last action](charts/F09-undo.png)

**F09 Undo Last Action.** The system looks at the top of the stack. If the record does not match its saved after-state, the system refuses the undo. If it matches, the system restores the before-state, removes the entry from the stack, and saves all the files.

## 9. Conclusion and recommendations

### 9.1 Conclusion

Jollibye shows that the standard data structures and our own algorithms can operate in a real desktop application.
Each required structure has a task that the user can see: ArrayLists keep the records, Linked Lists keep the rows of plots, a Stack keeps the activity log, and Queues keep the pending orders and the waitlists.
Our own Linear Search, Binary Search, Merge Sort, and Insertion Sort operate on the staff records screens, and the screens show the time that each sort used.
Recursion calculates the price and the plot count of each Family Meal Deal.
The layers keep the user interface, the logic, and the storage separate, and the automated checks make sure that each part operates correctly.
The parody theme makes the system easy to remember, and the system still shows each result clearly.

### 9.2 Recommendations

- Add a printed receipt or a PDF receipt when a printer is available.
- Use a live database server if more than one kiosk or staff computer must use the same data at the same time.
- Add more staff accounts with different permissions, and let staff change their passwords.
- Let the system send an SMS or e-mail to the next person on a waitlist when a plot becomes free.
- Test the kiosk on a real touch screen with real users.
