-- =============================================================================
-- Jollibye Memorial Park - Relational Database Schema (SQL)
-- Created: 2026-11-26T08:58:30+08:00
-- Target Dialect: ANSI SQL / SQLite / PostgreSQL / MySQL compatible
-- Currency Standard: Whole integer centavos (PHP 1.00 = 100 centavos)
-- =============================================================================

-- Clean drop for re-runs
DROP VIEW IF EXISTS v_section_occupancy;
DROP VIEW IF EXISTS v_pending_approvals;
DROP TABLE IF EXISTS activity_log;
DROP TABLE IF EXISTS waitlist_entries;
DROP TABLE IF EXISTS booking_add_ons;
DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS plots;
DROP TABLE IF EXISTS sections;
DROP TABLE IF EXISTS catalog_add_ons;
DROP TABLE IF EXISTS catalog_headstones;

-- -----------------------------------------------------------------------------
-- 1. CATALOG TABLES (Reference Data)
-- -----------------------------------------------------------------------------

CREATE TABLE catalog_headstones (
    code VARCHAR(32) PRIMARY KEY,
    display_name VARCHAR(64) NOT NULL,
    price_centavos BIGINT NOT NULL CHECK (price_centavos >= 0)
);

CREATE TABLE catalog_add_ons (
    code VARCHAR(32) PRIMARY KEY,
    display_name VARCHAR(64) NOT NULL,
    description VARCHAR(128) NOT NULL,
    price_centavos BIGINT NOT NULL CHECK (price_centavos >= 0)
);

-- Seed catalog reference items
INSERT INTO catalog_headstones (code, display_name, price_centavos) VALUES
    ('GRANITE', 'Granite', 1800000),
    ('MARBLE', 'Marble', 2500000),
    ('BRONZE_PLAQUE', 'Bronze plaque', 1200000);

INSERT INTO catalog_add_ons (code, display_name, description, price_centavos) VALUES
    ('JOLLY_SPOOK_GHETTI', 'Jolly Spook-ghetti', 'Flowers', 350000),
    ('REST_IN_PEACH_MANGO_PIE', 'Rest in Peach Mango Pie', 'Candle set', 120000),
    ('BURIAL_STEAK', 'Burial Steak', 'Lifetime lawn care', 1500000),
    ('TOMB_BURGER', 'Tomb-burger', 'Photo plate', 480000),
    ('COFFINJOY_BUCKET', 'Coffinjoy Bucket', 'Family visit bench', 800000);

-- -----------------------------------------------------------------------------
-- 2. SECTIONS & PLOTS
-- -----------------------------------------------------------------------------

CREATE TABLE sections (
    id VARCHAR(16) PRIMARY KEY,
    name VARCHAR(64) NOT NULL,
    base_price_centavos BIGINT NOT NULL CHECK (base_price_centavos >= 0)
);

CREATE TABLE plots (
    id VARCHAR(32) PRIMARY KEY, -- e.g. 'HILL-R1-01'
    section_id VARCHAR(16) NOT NULL REFERENCES sections(id) ON UPDATE CASCADE ON DELETE RESTRICT,
    row_number INT NOT NULL CHECK (row_number >= 1),
    position_number INT NOT NULL CHECK (position_number >= 1),
    status VARCHAR(16) NOT NULL CHECK (status IN ('AVAILABLE', 'RESERVED', 'OCCUPIED')),
    CONSTRAINT uq_plot_position UNIQUE (section_id, row_number, position_number)
);

-- -----------------------------------------------------------------------------
-- 3. BOOKINGS & CUSTOMIZATIONS
-- -----------------------------------------------------------------------------

CREATE TABLE bookings (
    id VARCHAR(32) PRIMARY KEY, -- e.g. 'B-0042'
    plot_id VARCHAR(32) NOT NULL REFERENCES plots(id) ON UPDATE CASCADE ON DELETE RESTRICT,
    buyer_name VARCHAR(128) NOT NULL CHECK (LENGTH(TRIM(buyer_name)) > 0),
    contact_number VARCHAR(32) NOT NULL CHECK (LENGTH(TRIM(contact_number)) > 0),
    occupant_name VARCHAR(128) NOT NULL CHECK (LENGTH(TRIM(occupant_name)) > 0),
    headstone_code VARCHAR(32) NOT NULL REFERENCES catalog_headstones(code),
    epitaph VARCHAR(255),
    total_centavos BIGINT NOT NULL CHECK (total_centavos >= 0),
    status VARCHAR(16) NOT NULL CHECK (status IN ('PENDING', 'APPROVED', 'OCCUPIED', 'CANCELLED')),
    created_at TIMESTAMP NOT NULL,
    bundle_id VARCHAR(32), -- Links sibling bookings in a Family Meal Deal bundle
    is_bundle_lead BOOLEAN DEFAULT FALSE
);

-- Normalized junction table for booking add-ons (1:N relationship)
CREATE TABLE booking_add_ons (
    booking_id VARCHAR(32) NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
    add_on_code VARCHAR(32) NOT NULL REFERENCES catalog_add_ons(code),
    price_centavos BIGINT NOT NULL CHECK (price_centavos >= 0),
    PRIMARY KEY (booking_id, add_on_code)
);

-- -----------------------------------------------------------------------------
-- 4. WAITLIST (FIFO Queue per Section)
-- -----------------------------------------------------------------------------

CREATE TABLE waitlist_entries (
    id VARCHAR(32) PRIMARY KEY, -- e.g. 'W-0001'
    section_id VARCHAR(16) NOT NULL REFERENCES sections(id) ON UPDATE CASCADE ON DELETE RESTRICT,
    customer_name VARCHAR(128) NOT NULL CHECK (LENGTH(TRIM(customer_name)) > 0),
    contact_number VARCHAR(32) NOT NULL CHECK (LENGTH(TRIM(contact_number)) > 0),
    joined_at TIMESTAMP NOT NULL
);

-- -----------------------------------------------------------------------------
-- 5. AUDIT / ACTIVITY LOG (LIFO Undo Stack)
-- -----------------------------------------------------------------------------

CREATE TABLE activity_log (
    id VARCHAR(32) PRIMARY KEY, -- e.g. 'A-0001'
    action VARCHAR(32) NOT NULL, -- e.g. 'BOOKING_ADD', 'BOOKING_UPDATE', 'STATUS_CHANGE'
    description TEXT NOT NULL,
    timestamp TIMESTAMP NOT NULL,
    record_type VARCHAR(32) NOT NULL CHECK (record_type IN ('BOOKING', 'PLOT', 'WAITLIST')),
    before_state TEXT, -- Serialized before snapshot for LIFO undo restoration
    after_state TEXT   -- Serialized after snapshot for undo safety validation
);

-- -----------------------------------------------------------------------------
-- 6. INDEXES
-- -----------------------------------------------------------------------------

CREATE INDEX idx_plots_section ON plots(section_id);
CREATE INDEX idx_plots_status ON plots(status);
CREATE INDEX idx_bookings_plot ON bookings(plot_id);
CREATE INDEX idx_bookings_status ON bookings(status);
CREATE INDEX idx_bookings_bundle ON bookings(bundle_id);
CREATE INDEX idx_bookings_created ON bookings(created_at);
CREATE INDEX idx_waitlist_fifo ON waitlist_entries(section_id, joined_at ASC);
CREATE INDEX idx_activity_lifo ON activity_log(timestamp DESC);

-- -----------------------------------------------------------------------------
-- 7. ANALYTICAL VIEWS
-- -----------------------------------------------------------------------------

-- Section Occupancy & Utilization View
CREATE VIEW v_section_occupancy AS
SELECT
    s.id AS section_id,
    s.name AS section_name,
    s.base_price_centavos / 100.0 AS base_price_php,
    COUNT(p.id) AS total_plots,
    SUM(CASE WHEN p.status = 'AVAILABLE' THEN 1 ELSE 0 END) AS available_plots,
    SUM(CASE WHEN p.status = 'RESERVED' THEN 1 ELSE 0 END) AS reserved_plots,
    SUM(CASE WHEN p.status = 'OCCUPIED' THEN 1 ELSE 0 END) AS occupied_plots,
    ROUND(
        (SUM(CASE WHEN p.status IN ('RESERVED', 'OCCUPIED') THEN 1 ELSE 0 END) * 100.0) / NULLIF(COUNT(p.id), 0),
        2
    ) AS occupancy_rate_percent
FROM sections s
LEFT JOIN plots p ON s.id = p.section_id
GROUP BY s.id, s.name, s.base_price_centavos;

-- Pending Approvals Queue View (FIFO)
CREATE VIEW v_pending_approvals AS
SELECT
    b.id AS booking_id,
    b.plot_id,
    p.section_id,
    b.buyer_name,
    b.contact_number,
    b.occupant_name,
    h.display_name AS headstone,
    b.total_centavos / 100.0 AS total_price_php,
    b.created_at
FROM bookings b
JOIN plots p ON b.plot_id = p.id
JOIN catalog_headstones h ON b.headstone_code = h.code
WHERE b.status = 'PENDING'
ORDER BY b.created_at ASC;

-- -----------------------------------------------------------------------------
-- 8. SAMPLE SEED DATA (from Jollibye Catalog & Initial State)
-- -----------------------------------------------------------------------------

INSERT INTO sections (id, name, base_price_centavos) VALUES
    ('HILL', 'Premium Hillside', 18500000),
    ('GRDN', 'Garden of Rest', 9500000),
    ('SUNR', 'Sunrise Lawn', 12000000),
    ('FAMT', 'Family Terrace', 14000000),
    ('QUIE', 'Quiet Corner', 6500000);

-- Sample Plots
INSERT INTO plots (id, section_id, row_number, position_number, status) VALUES
    ('HILL-R1-01', 'HILL', 1, 1, 'OCCUPIED'),
    ('HILL-R1-02', 'HILL', 1, 2, 'OCCUPIED'),
    ('HILL-R1-05', 'HILL', 1, 5, 'RESERVED'),
    ('HILL-R2-07', 'HILL', 2, 7, 'RESERVED'),
    ('HILL-R3-02', 'HILL', 3, 2, 'RESERVED'),
    ('GRDN-R1-01', 'GRDN', 1, 1, 'OCCUPIED'),
    ('GRDN-R1-02', 'GRDN', 1, 2, 'OCCUPIED'),
    ('GRDN-R4-05', 'GRDN', 4, 5, 'RESERVED'),
    ('SUNR-R1-01', 'SUNR', 1, 1, 'OCCUPIED'),
    ('FAMT-R1-01', 'FAMT', 1, 1, 'RESERVED'),
    ('FAMT-R1-02', 'FAMT', 1, 2, 'RESERVED'),
    ('FAMT-R1-03', 'FAMT', 1, 3, 'RESERVED'),
    ('QUIE-R1-01', 'QUIE', 1, 1, 'OCCUPIED'),
    ('QUIE-R1-06', 'QUIE', 1, 6, 'RESERVED'),
    ('QUIE-R2-03', 'QUIE', 2, 3, 'AVAILABLE');

-- Sample Bookings
INSERT INTO bookings (id, plot_id, buyer_name, contact_number, occupant_name, headstone_code, epitaph, total_centavos, status, created_at, bundle_id, is_bundle_lead) VALUES
    ('B-0021', 'HILL-R1-01', 'Roberto Santos', '09171110001', 'Lola Remedios Santos', 'MARBLE', 'Forever smiling', 22850000, 'OCCUPIED', '2026-11-11 09:00:00', NULL, FALSE),
    ('B-0042', 'HILL-R2-07', 'Ana Dela Cruz', '09178880042', 'Juan Dela Cruz', 'MARBLE', 'Bida ang himlay, forever loved', 22850000, 'APPROVED', '2026-11-23 09:00:00', NULL, FALSE),
    ('B-0043', 'HILL-R3-02', 'Marco Pascual', '09189990043', 'To be determined', 'GRANITE', 'Planning ahead', 20780000, 'PENDING', '2026-11-24 10:00:00', NULL, FALSE);

INSERT INTO booking_add_ons (booking_id, add_on_code, price_centavos) VALUES
    ('B-0021', 'BURIAL_STEAK', 1500000),
    ('B-0021', 'JOLLY_SPOOK_GHETTI', 350000),
    ('B-0042', 'JOLLY_SPOOK_GHETTI', 350000),
    ('B-0042', 'BURIAL_STEAK', 1500000),
    ('B-0043', 'TOMB_BURGER', 480000);

-- Sample Waitlist Entry
INSERT INTO waitlist_entries (id, section_id, customer_name, contact_number, joined_at) VALUES
    ('W-0001', 'SUNR', 'Danilo Santos', '09179998877', '2026-11-24 14:30:00');
