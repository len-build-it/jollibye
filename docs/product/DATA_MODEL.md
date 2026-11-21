# Shared data model: Jollibye

Created: 2026-11-21T15:17:42+08:00
Updated: 2026-11-21T17:04:09+08:00
Revision: 4
Status: Approved

## Entities and ownership

### Section

| Field | Type | Notes |
| --- | --- | --- |
| id | text | For example `HILL`. |
| name | text | For example "Premium Hillside". |
| basePrice | number | Price of a plain plot in this section. |

A section owns its rows, and each row holds its plots in a `java.util.LinkedList` in physical order.

### Plot

| Field | Type | Notes |
| --- | --- | --- |
| id | text | For example `HILL-R2-07`; unique. |
| sectionId | text | The owning section. |
| row | whole number | Row within the section. |
| position | whole number | Position within the row. |
| status | choice | Available, Reserved, or Occupied; saved with the plot. |

### Booking

| Field | Type | Notes |
| --- | --- | --- |
| id | text | For example `B-0042`; unique and generated. |
| plotId | text | The booked plot; the lead plot for a family bundle. |
| buyerName | text | Required. |
| contactNumber | text | Required; fictional data only. |
| occupantName | text | Required; may be "To be determined" for advance bookings. |
| headstone | choice | Material option with its own price. |
| epitaph | text | Optional; limited length. |
| addOns | list of choices | Each add-on has its own price. |
| total | number | Calculated, never typed by the user. |
| status | choice | Pending, Approved, Occupied, or Cancelled. |
| createdAt | date and time | Set automatically. |
| bundleId | text | Optional; links bookings in a family bundle. |

### Family bundle

A family bundle is a tree of linked bookings with one lead booking.
Its total price and plot count are calculated recursively over the tree.

### Waitlist entry

| Field | Type | Notes |
| --- | --- | --- |
| id | text | For example `W-0007`. |
| sectionId | text | The sold-out section. |
| customerName | text | Required. |
| contactNumber | text | Required. |
| joinedAt | date and time | Order of arrival. |

Each section has its own first-in, first-out waitlist queue.

### Activity entry

| Field | Type | Notes |
| --- | --- | --- |
| id | text | For example `A-0123`; unique and generated. |
| action | choice | Add, Update, Delete, Approve, Cancel, and similar. |
| description | text | Human-readable summary. |
| timestamp | date and time | When it happened. |
| recordType | choice | Booking, Plot, or Waitlist entry. |
| before | internal | The affected record before the action; empty for an add. |
| after | internal | The affected record after the action; empty for a delete. |

Activity entries are kept in a stack, newest on top, and are saved so they survive restarts.
Undo is allowed only while the record still matches `after`, and then restores `before`.

### Staff account

A staff account has a username and a password.
Demo credentials are set by the application and are never written in documents.

### Catalog options

Headstone materials and add-ons are fixed lists with names and prices, defined by the application.

## Interfaces and validation

- Customers create bookings and waitlist entries only through the kiosk screens.
- Staff can add, update, delete, approve, and cancel bookings and edit plots.
- Validation follows `CONSTRAINTS.md`.
- A plot can have at most one active booking.
- Booking actions keep plot status in step: a new booking sets Reserved, marking it Occupied sets Occupied, and cancelling or deleting sets Available.
- Staff may edit plot status directly, except that a plot with an active booking cannot be set to Available.

## Storage and recovery

- Each entity type is saved in its own plain-text file, one record per line, with fields separated by `|`.
- Files: `sections.txt`, `plots.txt`, `bookings.txt`, `waitlist.txt`, and `activity.txt`.
- All records, including the activity log and undo history, persist across restarts; nothing resets on start.
- The pending-approval queue is rebuilt on start from Pending bookings in `createdAt` order.
- The storage rules in `ARCHITECTURE.md` define file format, atomic saving, and load checks.
- Files are read into Java data structures on startup and written back after every change and on exit.
- Missing files fall back to seeded sample data, and existing files are never replaced by seed data.
- Malformed lines are skipped and reported without stopping the load.

## Open questions and approval

Open:
- Final headstone and add-on lists and prices.

Approval: Len approved revision 4 in chat on 2026-11-21T17:11:32+08:00.
