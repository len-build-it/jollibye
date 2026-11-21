# Shared constraints: Jollibye

Created: 2026-11-21T15:17:42+08:00
Updated: 2026-11-21T15:34:27+08:00
Revision: 4
Status: Draft

## Platform and environment

- The language is Java, as required by the course brief.
- The GUI framework is Java Swing, which is proposed because it needs no extra SDK setup.
- The application is a desktop application on one Windows machine, run in kiosk style.
- The IDE may be NetBeans, IntelliJ IDEA, or Eclipse.
- The deliverable must include the full source code and a runnable JAR.
- Only the Java standard library is used; no new dependency without Len's authorization.
- The system has no network, database, or SQL use.

## Quality and boundaries

### Course rules

- All records are managed at runtime in Java data structures.
- Searching and sorting algorithms are written by the team; built-in methods such as `Collections.sort()` or `Arrays.sort()` do not count toward the requirement.
- Every required GUI component and function in `OVERVIEW.md` must be demonstrable.

### Tone and content

- Copy is written as a cheerful fast-food counter crew that loves death puns.
- Kiosk wording borrows fast-food ordering language: menu, combo, meal deal, upsize, order number, and "Order up!"
- Example lines: "Dying to see you! Tap to start.", "Would you like to upsize your plot?", and "Family Meal Deal: 4 plots, 1 low price."
- The brand is a recognizable parody of Jollibee through punned names and wordplay.
- Logos, mascot art, and screen art are drawn by the team; real Jollibee logos, mascot images, photos, and exact slogans are never used.
- An About or Credits screen states that the application is a student parody not affiliated with any real company.
- The parody never claims a real company endorses, operates, or is connected to the cemetery.
- No real people, real tragedies, gore, or slurs.
- The content must remain appropriate for a classroom presentation.

### Notifications

- Every add, update, delete, approval, save, and undo shows a success message.
- Every invalid input, failed save, or failed load shows an error message that says what went wrong.
- Delete, exit, and logout ask for confirmation first.
- Messages may use the joke voice but must still state the actual result clearly.

### Input validation

- Required fields cannot be blank.
- Numeric fields such as price accept only valid non-negative numbers.
- Text fields reject the `|` character, which is reserved for storage.
- Invalid input is never saved and the user is told which field to fix.

### Usability

- Kiosk screens use large, clearly labeled buttons that work with a mouse or touchscreen.
- Every screen has a clear way back to the previous screen or home.
- Staff screens remain reachable only after a successful login.

### Security boundaries

- Staff credentials are demo credentials stored with the application and are not real secrets.
- Credentials are never written in specs, handoffs, or evidence.
- Customers cannot reach staff screens without logging in, even through the secret trigger.

### Reliability

- Records survive closing and reopening the application.
- A missing data file starts with seeded sample data rather than crashing.
- A malformed line in a data file is skipped and reported, and the rest of the file still loads.

## Evidence required

- A manual walkthrough of every brief requirement listed in `OVERVIEW.md`, with screenshots of every GUI page.
- Repeatable checks of the hand-written search and sort algorithms against known inputs.
- A close-and-reopen check showing records persist.
- Results are recorded in `docs/evidence/` with commands or steps, results, and timestamps.

## Open questions and approval

Open:
- Confirm Swing over JavaFX.
- Confirm the minimum Java version; Java 17 or newer is proposed.
- Exact idle-timeout length; 60 seconds is proposed.

Approval: not yet approved.
