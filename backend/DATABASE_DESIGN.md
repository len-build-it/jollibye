# Jollibye Relational Database Design

Created: 2026-11-26T08:58:30+08:00
Status: Draft Reference
Source Reference: [docs/product/DATA_MODEL.md](../docs/product/DATA_MODEL.md) r4

## Overview

This document specifies the relational database schema corresponding to the **Jollibye Memorial Park Management & Kiosk System** domain model.
The actual runtime implementation of Jollibye uses in-memory Java collections (`ArrayList`, `LinkedList`, `Stack`, `Queue`) and delimited text file persistence to strictly comply with CC-104 course constraints.
This relational schema serves as a standalone reference specification and course deliverable for relational database modeling, future SQL migrations, or portfolio documentation.

---

## Entity Relationship Overview

```text
  [sections] 1 ───────< N [plots] 1 ─────── 0..1 [bookings] 1 ───────< N [booking_add_ons]
     │                                                │                                 │
     │ 1                                              │ N                               │ N
     ▼                                                ▼                                 ▼
[waitlist_entries]                        [catalog_headstones]                  [catalog_add_ons]

[activity_log] (Independent audit trail & undo stack)
```

---

## Relational Tables & Normalization

### 1. `catalog_headstones` and `catalog_add_ons` (Reference Catalogs)
- Stores product catalog options with display names and fixed pricing.
- Prevents price drifting or typos in transaction tables.
- **Normalization:** 3NF.

### 2. `sections`
- **Primary Key:** `id` (e.g. `HILL`, `GRDN`, `SUNR`, `FAMT`, `QUIE`).
- **Fields:** `name`, `base_price_centavos` (stored in whole integer centavos to avoid floating-point inaccuracies).

### 3. `plots`
- **Primary Key:** `id` (e.g. `HILL-R1-01`).
- **Foreign Key:** `section_id` references `sections(id)`.
- **Unique Constraint:** `(section_id, row_number, position_number)` ensures no duplicate physical plots.
- **Status Domain:** `AVAILABLE`, `RESERVED`, `OCCUPIED`.

### 4. `bookings`
- **Primary Key:** `id` (e.g. `B-0042`).
- **Foreign Key:** `plot_id` references `plots(id)`.
- **Foreign Key:** `headstone_code` references `catalog_headstones(code)`.
- **Self-referencing Bundle Link:** `bundle_id` groups multi-plot orders (e.g. Family Meal Deal).
- **Status Domain:** `PENDING`, `APPROVED`, `OCCUPIED`, `CANCELLED`.

### 5. `booking_add_ons` (Junction Table)
- Eliminates repeating groups and comma-separated lists from `bookings`.
- **Composite Primary Key:** `(booking_id, add_on_code)`.
- **Foreign Keys:** `booking_id` references `bookings(id)` ON DELETE CASCADE; `add_on_code` references `catalog_add_ons(code)`.

### 6. `waitlist_entries` (FIFO Queue)
- **Primary Key:** `id` (e.g. `W-0001`).
- **Foreign Key:** `section_id` references `sections(id)`.
- First-In, First-Out (FIFO) queue order is preserved via `joined_at ASC`.

### 7. `activity_log` (LIFO Undo Stack)
- **Primary Key:** `id` (e.g. `A-0001`).
- Stores historical actions with serialized `before_state` and `after_state` snapshots.
- Last-In, First-Out (LIFO) undo order is preserved via `timestamp DESC`.

---

## Key SQL Queries

### FIFO Next Customer on Waitlist for a Sold-Out Section
```sql
SELECT id, customer_name, contact_number, joined_at
FROM waitlist_entries
WHERE section_id = 'SUNR'
ORDER BY joined_at ASC
LIMIT 1;
```

### Dequeue Oldest Pending Booking for Staff Approval
```sql
SELECT b.id, b.buyer_name, b.occupant_name, b.plot_id, b.total_centavos / 100.0 AS total_php
FROM bookings b
WHERE b.status = 'PENDING'
ORDER BY b.created_at ASC
LIMIT 1;
```

### Full Booking Breakdown with Headstone & Add-ons
```sql
SELECT 
    b.id AS booking_id,
    b.buyer_name,
    b.occupant_name,
    p.id AS plot_id,
    s.name AS section_name,
    h.display_name AS headstone,
    COALESCE(GROUP_CONCAT(a.display_name, ', '), 'None') AS add_ons,
    b.total_centavos / 100.0 AS total_php,
    b.status
FROM bookings b
JOIN plots p ON b.plot_id = p.id
JOIN sections s ON p.section_id = s.id
JOIN catalog_headstones h ON b.headstone_code = h.code
LEFT JOIN booking_add_ons ba ON b.id = ba.booking_id
LEFT JOIN catalog_add_ons a ON ba.add_on_code = a.code
GROUP BY b.id, b.buyer_name, b.occupant_name, p.id, s.name, h.display_name, b.total_centavos, b.status;
```
