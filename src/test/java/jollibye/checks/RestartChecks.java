package jollibye.checks;

import jollibye.activity.ActivityService;
import jollibye.booking.BookingService;
import jollibye.domain.AddOn;
import jollibye.domain.Booking;
import jollibye.domain.Headstone;
import jollibye.domain.PlotStatus;
import jollibye.persistence.TextFileDataStore;
import jollibye.store.CemeteryState;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

/**
 * Verifies close-and-reopen persistence: act, save to text files, reload into a brand-new
 * CemeteryState, confirm records and plot status survived, then undo still works after restart.
 */
public final class RestartChecks implements Check {
    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-11-25T03:00:00Z"), ZoneOffset.ofHours(8));

    @Override
    public String name() {
        return "RestartChecks";
    }

    @Override
    public void run() throws Exception {
        Path dir = Files.createTempDirectory("jollibye-restart-");
        try {
            // Session 1: load seed, place order (auto-saves), simulate app close
            TextFileDataStore store1 = new TextFileDataStore(dir);
            CemeteryState state1 = new CemeteryState();
            store1.load(state1);
            BookingService bookingService1 = new BookingService(state1, store1, FIXED_CLOCK);
            Booking created = bookingService1.placeOrder(
                    "HILL-R4-09", "Restart Buyer", "09171239999", "Restart Occupant",
                    Headstone.MARBLE, "Survives restarts", List.of(AddOn.BURIAL_STEAK)
            );
            Assert.assertEquals(PlotStatus.RESERVED, state1.findPlot("HILL-R4-09").status(), "Session 1 plot Reserved");

            // Session 2: brand-new state & store reading same directory
            TextFileDataStore store2 = new TextFileDataStore(dir);
            CemeteryState state2 = new CemeteryState();
            var report2 = store2.load(state2);
            Assert.assertFalse(report2.hasWarnings(), "Clean reload in session 2: " + report2.summary());
            Assert.assertNotNull(state2.findBooking(created.id()), "Booking persisted across restart");
            Assert.assertEquals(PlotStatus.RESERVED, state2.findPlot("HILL-R4-09").status(), "Plot status persisted");
            Assert.assertTrue(state2.hasActivity(), "Activity stack persisted");

            // Undo in session 2 works and saves!
            ActivityService activity2 = new ActivityService(state2, store2, FIXED_CLOCK);
            activity2.undoLast();
            Assert.assertNull(state2.findBooking(created.id()), "Booking undone after restart");
            Assert.assertEquals(PlotStatus.AVAILABLE, state2.findPlot("HILL-R4-09").status(), "Plot freed by undo after restart");

            // Session 3: reload again to confirm the undo itself persisted
            CemeteryState state3 = new CemeteryState();
            store2.load(state3);
            Assert.assertNull(state3.findBooking(created.id()), "Undo survived second restart");
            Assert.assertEquals(PlotStatus.AVAILABLE, state3.findPlot("HILL-R4-09").status(), "Freed plot survived second restart");
        } finally {
            deleteRecursively(dir);
        }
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
