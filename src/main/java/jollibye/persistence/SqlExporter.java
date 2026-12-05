package jollibye.persistence;

import jollibye.domain.ActivityEntry;
import jollibye.domain.AddOn;
import jollibye.domain.Booking;
import jollibye.domain.Plot;
import jollibye.domain.Section;
import jollibye.domain.WaitlistEntry;
import jollibye.store.CemeteryState;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Exports the current CemeteryState as a runnable SQL script (INSERT statements)
 * matching the schema in backend/schema.sql.
 *
 * Uses only java.nio.file and java.io — no JDBC driver required.
 * Called from the composition root (App) at startup, on exit, and from the staff
 * dashboard button. The output has no timestamp, so unchanged data gives an
 * unchanged file.
 */
public final class SqlExporter {

    private static final DateTimeFormatter SQL_TS =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Path outFile;

    public SqlExporter(Path outFile) {
        this.outFile = outFile;
    }

    /** Returns the absolute path of the SQL output file (shown in the Staff Dashboard). */
    public Path outFile() {
        return outFile.toAbsolutePath();
    }

    /**
     * Writes a complete, re-runnable SQL INSERT script for all current records.
     * Silently returns on any I/O error so a failed export never crashes the app.
     */
    public void export(CemeteryState state) {
        try {
            Files.createDirectories(outFile.getParent());
            List<String> lines = buildScript(state);
            Path tmp = outFile.resolveSibling(outFile.getFileName() + ".tmp");
            Files.write(tmp, lines, StandardCharsets.UTF_8);
            try {
                Files.move(tmp, outFile,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(tmp, outFile, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            // Non-fatal: log to stderr and continue
            System.err.println("[SqlExporter] Export failed: " + ex.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // Script builder
    // -------------------------------------------------------------------------

    private List<String> buildScript(CemeteryState state) {
        List<String> lines = new ArrayList<>();

        lines.add("-- =========================================================");
        lines.add("-- Jollibye Live Data Export");
        lines.add("-- Schema:    backend/schema.sql");
        lines.add("-- Currency:  centavos (PHP 1.00 = 100 centavos)");
        lines.add("-- =========================================================");
        lines.add("");

        // Drop & re-insert order respects FK constraints
        lines.add("-- Clean previous data");
        lines.add("DELETE FROM activity_log;");
        lines.add("DELETE FROM waitlist_entries;");
        lines.add("DELETE FROM booking_add_ons;");
        lines.add("DELETE FROM bookings;");
        lines.add("DELETE FROM plots;");
        lines.add("DELETE FROM sections;");
        lines.add("");

        // 1. Sections
        lines.add("-- 1. Sections");
        for (Section s : state.sections()) {
            lines.add("INSERT INTO sections (id, name, base_price_centavos) VALUES ("
                    + sq(s.id()) + ", "
                    + sq(s.name()) + ", "
                    + s.basePrice().centavos()
                    + ");");
        }
        lines.add("");

        // 2. Plots
        lines.add("-- 2. Plots");
        for (Plot p : state.plots()) {
            lines.add("INSERT INTO plots (id, section_id, row_no, position_number, status) VALUES ("
                    + sq(p.id()) + ", "
                    + sq(p.sectionId()) + ", "
                    + p.row() + ", "
                    + p.position() + ", "
                    + sq(p.status().name())
                    + ");");
        }
        lines.add("");

        // 3. Bookings + 4. booking_add_ons
        lines.add("-- 3. Bookings");
        for (Booking b : state.bookings()) {
            String epitaph = b.epitaph() == null ? "" : b.epitaph();
            String bundleId = b.bundleId() == null || b.bundleId().isBlank() ? "NULL" : sq(b.bundleId());
            lines.add("INSERT INTO bookings "
                    + "(id, plot_id, buyer_name, contact_number, occupant_name, "
                    + "headstone_code, epitaph, total_centavos, status, created_at, bundle_id) VALUES ("
                    + sq(b.id()) + ", "
                    + sq(b.plotId()) + ", "
                    + sq(b.buyerName()) + ", "
                    + sq(b.contactNumber()) + ", "
                    + sq(b.occupantName()) + ", "
                    + sq(b.headstone().name()) + ", "
                    + sq(epitaph) + ", "
                    + b.total().centavos() + ", "
                    + sq(b.status().name()) + ", "
                    + sq(b.createdAt().format(SQL_TS)) + ", "
                    + bundleId
                    + ");");
        }
        lines.add("");

        lines.add("-- 4. Booking add-ons");
        for (Booking b : state.bookings()) {
            for (AddOn addOn : b.addOns()) {
                lines.add("INSERT INTO booking_add_ons (booking_id, add_on_code, price_centavos) VALUES ("
                        + sq(b.id()) + ", "
                        + sq(addOn.name()) + ", "
                        + addOn.price().centavos()
                        + ");");
            }
        }
        lines.add("");

        // 5. Waitlist
        lines.add("-- 5. Waitlist entries");
        for (WaitlistEntry w : state.waitlistEntries()) {
            lines.add("INSERT INTO waitlist_entries "
                    + "(id, section_id, customer_name, contact_number, joined_at) VALUES ("
                    + sq(w.id()) + ", "
                    + sq(w.sectionId()) + ", "
                    + sq(w.customerName()) + ", "
                    + sq(w.contactNumber()) + ", "
                    + sq(w.joinedAt().format(SQL_TS))
                    + ");");
        }
        lines.add("");

        // 6. Activity log (undo stack), oldest first so ids read in order
        lines.add("-- 6. Activity log");
        List<ActivityEntry> newestFirst = state.activityNewestFirst();
        for (int i = newestFirst.size() - 1; i >= 0; i--) {
            ActivityEntry a = newestFirst.get(i);
            lines.add("INSERT INTO activity_log "
                    + "(id, action, description, timestamp, record_type, before_state, after_state) VALUES ("
                    + sq(a.id()) + ", "
                    + sq(a.action().name()) + ", "
                    + sq(a.description()) + ", "
                    + sq(a.timestamp().format(SQL_TS)) + ", "
                    + sq(a.recordType().name()) + ", "
                    + sq(a.beforeSnapshot()) + ", "
                    + sq(a.afterSnapshot())
                    + ");");
        }
        lines.add("");

        lines.add("-- End of export");
        return lines;
    }

    /** Wraps a string in single quotes and escapes inner single quotes. */
    private static String sq(String value) {
        if (value == null) {
            return "NULL";
        }
        return "'" + value.replace("'", "''") + "'";
    }
}
