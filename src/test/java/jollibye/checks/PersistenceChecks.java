package jollibye.checks;

import jollibye.domain.ActivityAction;
import jollibye.domain.ActivityEntry;
import jollibye.domain.Booking;
import jollibye.domain.BookingStatus;
import jollibye.domain.Plot;
import jollibye.domain.PlotStatus;
import jollibye.domain.RecordType;
import jollibye.persistence.BookingCodec;
import jollibye.persistence.SeedData;
import jollibye.persistence.TextFileDataStore;
import jollibye.store.CemeteryState;
import jollibye.store.LoadReport;
import jollibye.store.RecordSnapshot;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.List;

public final class PersistenceChecks implements Check {
    @Override
    public String name() {
        return "PersistenceChecks";
    }

    @Override
    public void run() throws Exception {
        Path tempDir = Files.createTempDirectory("jollibye-persistence-");
        try {
            checkSeedAndRoundTrip(tempDir.resolve("roundtrip"));
            checkMalformedLine(tempDir.resolve("malformed"));
            checkSingleMissingFile(tempDir.resolve("missing"));
            checkOrphanAndPlotMismatch(tempDir.resolve("integrity"));
        } finally {
            deleteRecursively(tempDir);
        }
    }

    private static void checkSeedAndRoundTrip(Path dir) {
        TextFileDataStore store = new TextFileDataStore(dir);
        CemeteryState state = new CemeteryState();
        LoadReport seedReport = store.load(state);

        Assert.assertFalse(seedReport.hasWarnings(), "Seed load must have no warnings: " + seedReport.summary());
        Assert.assertEquals(5, state.sections().size(), "5 sections seeded");
        Assert.assertEquals(176, state.plots().size(), "176 plots seeded");
        Assert.assertTrue(state.isSectionSoldOut("SUNR"), "SUNR must be seeded sold out");
        Assert.assertEquals(3, state.pendingQueue().size(), "3 pending bookings seeded");
        Assert.assertEquals(2, state.waitlistQueue("SUNR").size(), "2 SUNR waitlist entries seeded");
        Assert.assertFalse(state.hasActivity(), "Activity log starts empty");

        Booking ana = state.findBooking("B-0042");
        Assert.assertNotNull(ana, "Seeded booking B-0042 must exist");
        Assert.assertEquals("Ana Dela Cruz", ana.buyerName(), "B-0042 buyer");
        Assert.assertEquals("HILL-R2-07", ana.plotId(), "B-0042 plot");

        // Verify row LinkedList physical order
        LinkedList<Plot> hillRow2 = state.rowsForSection("HILL").get(2);
        Assert.assertEquals(10, hillRow2.size(), "HILL row 2 has 10 plots");
        Assert.assertEquals("HILL-R2-01", hillRow2.getFirst().id(), "First plot in row");
        Assert.assertEquals("HILL-R2-10", hillRow2.getLast().id(), "Last plot in row");

        // Verify pending queue FIFO order by createdAt
        Booking oldestPending = state.pendingQueue().peek();
        Assert.assertEquals("B-0043", oldestPending.id(), "Oldest pending booking is first");

        // Push two activity entries to verify LIFO stack persistence
        String snap = RecordSnapshot.encodeBooking(ana, RecordSnapshot.SNAP_SEP);
        state.pushActivity(new ActivityEntry("A-0001", ActivityAction.ADD, "First action",
                LocalDateTime.of(2026, 11, 25, 10, 0), RecordType.BOOKING, "", snap));
        state.pushActivity(new ActivityEntry("A-0002", ActivityAction.UPDATE, "Second action",
                LocalDateTime.of(2026, 11, 25, 10, 5), RecordType.BOOKING, snap, snap));

        store.save(state);
        Assert.assertTrue(Files.exists(dir.resolve("sections.txt")), "sections.txt created");
        Assert.assertTrue(Files.exists(dir.resolve("plots.txt")), "plots.txt created");
        Assert.assertTrue(Files.exists(dir.resolve("bookings.txt")), "bookings.txt created");
        Assert.assertTrue(Files.exists(dir.resolve("waitlist.txt")), "waitlist.txt created");
        Assert.assertTrue(Files.exists(dir.resolve("activity.txt")), "activity.txt created");

        CemeteryState reloaded = new CemeteryState();
        LoadReport reloadReport = store.load(reloaded);
        Assert.assertFalse(reloadReport.hasWarnings(), "Clean reload must have no warnings: " + reloadReport.summary());
        Assert.assertEquals(state.sections(), reloaded.sections(), "Sections round-trip");
        Assert.assertEquals(state.plots(), reloaded.plots(), "Plots round-trip");
        Assert.assertEquals(state.bookings(), reloaded.bookings(), "Bookings round-trip");
        Assert.assertEquals(state.waitlistEntries(), reloaded.waitlistEntries(), "Waitlist round-trip");
        Assert.assertEquals(state.activityNewestFirst(), reloaded.activityNewestFirst(), "Activity stack round-trip");
        Assert.assertEquals("A-0002", reloaded.peekActivity().id(), "Newest activity remains on top");

        // REQ-027: IDs continue from highest loaded ID
        Assert.assertEquals("B-0046", reloaded.nextBookingId(), "Booking ID continues above B-0045");
        Assert.assertEquals("W-0003", reloaded.nextWaitlistId(), "Waitlist ID continues above W-0002");
        Assert.assertEquals("A-0003", reloaded.nextActivityId(), "Activity ID continues above A-0002");
    }

    private static void checkMalformedLine(Path dir) throws IOException {
        TextFileDataStore store = new TextFileDataStore(dir);
        CemeteryState state = new CemeteryState();
        store.load(state);
        store.save(state);

        Path bookingsFile = dir.resolve(TextFileDataStore.BOOKINGS_FILE);
        String original = Files.readString(bookingsFile, StandardCharsets.UTF_8);
        Files.writeString(bookingsFile, original + "CORRUPT|LINE|ONLY_THREE_FIELDS\n", StandardCharsets.UTF_8);

        CemeteryState loaded = new CemeteryState();
        LoadReport report = store.load(loaded);
        Assert.assertTrue(report.hasWarnings(), "Malformed line must produce warning");
        Assert.assertEquals(state.bookings().size(), loaded.bookings().size(), "Valid bookings still load");
    }

    private static void checkSingleMissingFile(Path dir) throws IOException {
        TextFileDataStore store = new TextFileDataStore(dir);
        CemeteryState state = new CemeteryState();
        store.load(state);
        // Modify one plot before saving so we can confirm plots.txt is NOT overwritten by seed data
        state.findPlot("HILL-R4-10").setStatus(PlotStatus.OCCUPIED);
        store.save(state);

        // Delete only waitlist.txt
        Files.delete(dir.resolve(TextFileDataStore.WAITLIST_FILE));

        CemeteryState reloaded = new CemeteryState();
        LoadReport report = store.load(reloaded);
        Assert.assertEquals(List.of(TextFileDataStore.WAITLIST_FILE), report.seededFiles(), "Only missing file seeded");
        Assert.assertEquals(PlotStatus.OCCUPIED, reloaded.findPlot("HILL-R4-10").status(), "Existing plots.txt preserved");
        Assert.assertEquals(SeedData.waitlistEntries().size(), reloaded.waitlistEntries().size(), "Waitlist seeded");
    }

    private static void checkOrphanAndPlotMismatch(Path dir) throws IOException {
        TextFileDataStore store = new TextFileDataStore(dir);
        CemeteryState state = new CemeteryState();
        store.load(state);

        // Intentionally mismatch HILL-R2-07 (has Approved booking B-0042) to AVAILABLE
        state.findPlot("HILL-R2-07").setStatus(PlotStatus.AVAILABLE);
        store.save(state);

        // Append an orphaned booking pointing to a non-existent plot
        Booking validSample = state.findBooking("B-0042");
        Booking orphan = new Booking("B-0099", "NOPE-R9-99", validSample.buyerName(), validSample.contactNumber(),
                validSample.occupantName(), validSample.headstone(), "", List.of(), validSample.total(),
                BookingStatus.PENDING, validSample.createdAt(), "");
        Path bookingsFile = dir.resolve(TextFileDataStore.BOOKINGS_FILE);
        String content = Files.readString(bookingsFile, StandardCharsets.UTF_8);
        Files.writeString(bookingsFile, content + BookingCodec.encode(orphan) + "\n", StandardCharsets.UTF_8);

        CemeteryState reloaded = new CemeteryState();
        LoadReport report = store.load(reloaded);
        Assert.assertTrue(report.hasWarnings(), "Orphan and mismatch must be reported");
        Assert.assertNull(reloaded.findBooking("B-0099"), "Orphaned booking must be skipped");
        Assert.assertEquals(PlotStatus.AVAILABLE, reloaded.findPlot("HILL-R2-07").status(), "Mismatched plot kept as saved");
        Assert.assertTrue(report.summary().contains("B-0099"), "Report mentions orphan booking");
        Assert.assertTrue(report.summary().contains("HILL-R2-07"), "Report mentions mismatched plot");
    }

    private static void deleteRecursively(Path path) throws IOException {
        if (!Files.exists(path)) {
            return;
        }
        try (var stream = Files.walk(path)) {
            List<Path> paths = stream.toList();
            for (int i = paths.size() - 1; i >= 0; i--) {
                Files.deleteIfExists(paths.get(i));
            }
        }
    }
}
