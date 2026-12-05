# Shared constraints: Jollibye

Created: 2026-11-21T15:17:42+08:00
Updated: 2026-12-05T17:05:00+08:00
Revision: 9
Status: Approved

## Platform and environment

- The language is Java, as required by the course brief.
- The GUI framework is JavaFX, chosen by Len for a modern look.
- JavaFX comes from BellSoft Liberica Full JDK 21, which bundles it, and never from a downloaded library.
- Every development machine and the demo machine use BellSoft Liberica Full JDK 21.
- The code targets Java 21.
- The application is a desktop application on one Windows machine, run in kiosk style.
- The IDE is IntelliJ IDEA, and the project uses IntelliJ's own project format and JAR artifact.
- The deliverable must include the full source code and a runnable JAR.
- Only the JDK, including its bundled JavaFX, is used; no library, build tool, or test framework is added.
- Checks run through a hand-written check runner.
- The system has no network use and no live database connection.
- The app also writes `backend/jollibye_data.sql`, a plain SQL script of its records matching `backend/schema.sql`; the instructor allowed this SQL use.
- Records are saved to local text files, which the instructor allows.

## Quality and boundaries

### Course rules

- All records are managed at runtime in Java data structures.
- Searching and sorting algorithms are written by the team; built-in methods such as `Collections.sort()` or `Arrays.sort()` do not count toward the requirement.
- Every required GUI component and function in `OVERVIEW.md` must be demonstrable.

### Modularity and file size

- The code is organized into small, focused modules, each with one clear responsibility.
- Each Java file should stay under 300 lines, counting comments and blank lines.
- A file that would pass 300 lines is split by responsibility, for example into a separate form, table, or helper class.
- A file may pass 300 lines only when splitting it would make the code harder to follow, and the reason is noted in the phase evidence.
- The check runner lists every Java file over 300 lines as a warning.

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
- Text fields reject the `|` character, line breaks, and other control characters, which are reserved for storage.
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

- All records, including plot status and the activity log with its undo history, survive closing and reopening the application.
- A missing data file starts with seeded sample data rather than crashing.
- A malformed line in a data file is skipped and reported, and the rest of the file still loads.

## Course deliverables

These come from sections VII, VIII, and X of `CC-104-FINAL-PROJECT.docx`.

### Submission

- Complete Java source code.
- A runnable JAR file.
- Complete project documentation in PDF format.
- Screenshots of all GUI pages and functionalities.
- A PowerPoint presentation.
- The working system for a live demonstration.

### Project documentation contents

The PDF documentation contains these sections in order:

1. Cover page.
2. Project title.
3. Introduction and background.
4. Project objectives.
5. System features and functionalities.
6. GUI design and screenshots.
7. Data structures and algorithms used.
8. Explanation of the source code.
9. Conclusion and recommendations.

### Presentation and demonstration

The final presentation covers:

- The proposed system and the problem it addresses.
- The GUI and its navigation.
- Add, View, Update, Delete, Search, and Sort.
- The data structures used and where they appear.
- The searching and sorting algorithms.
- How the Stack and Queue work in the system.
- The recursive operation.
- Answers to the instructor's questions.

### Grading weights

| Criteria | Weight |
| --- | --- |
| GUI design and user experience | 15% |
| System functionality | 20% |
| Application of data structures | 20% |
| Implementation of algorithms | 20% |
| Code organization and quality | 10% |
| Project documentation | 5% |
| Presentation and demonstration | 10% |

## Evidence required

- A manual walkthrough of every brief requirement listed in `OVERVIEW.md`, with screenshots of every GUI page.
- Repeatable checks of the hand-written search and sort algorithms against known inputs.
- A close-and-reopen check showing records, plot status, and the activity log persist, and that undo still works after reopening.
- Results are recorded in `docs/evidence/` with commands or steps, results, and timestamps.

## Open questions and approval

Open:
- Exact idle-timeout length; 60 seconds is proposed.

Approval: Len approved revision 8 in chat on 2026-11-21T17:11:32+08:00.
Revision 9 records the SQL export allowance; Len reported in chat on 2026-12-05T17:02:31+08:00 that the instructor allowed SQL use.
