package jollibye.checks;

import jollibye.domain.ValidationException;
import jollibye.domain.WaitlistEntry;
import jollibye.store.CemeteryState;
import jollibye.waitlist.WaitlistJoinResult;
import jollibye.waitlist.WaitlistService;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

public final class WaitlistServiceChecks implements Check {
    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-11-25T02:30:00Z"), ZoneOffset.ofHours(8));

    @Override
    public String name() {
        return "WaitlistServiceChecks";
    }

    @Override
    public void run() {
        InMemoryDataStore store = new InMemoryDataStore();
        CemeteryState state = new CemeteryState();
        store.load(state);
        WaitlistService service = new WaitlistService(state, store, FIXED_CLOCK);

        // Joining an available section is rejected (D-16)
        Assert.assertThrows(ValidationException.class,
                () -> service.join("HILL", "Test Buyer", "09171234567"),
                "Cannot join waitlist for section with available plots");

        // Joining sold-out SUNR succeeds (2 already seeded -> position 3)
        WaitlistJoinResult joined = service.join("SUNR", "Bong Navarro", "0917 987 6543");
        Assert.assertEquals("W-0003", joined.entry().id(), "Generated W-0003");
        Assert.assertEquals(3, joined.positionInLine(), "Third in line");
        Assert.assertTrue(!service.queueForSection("SUNR").isEmpty(), "SUNR has waiting customers");
        Assert.assertEquals(1, state.activityNewestFirst().size(), "Waitlist join logged per D-12");

        // offerNext polls FIFO head (W-0001 Camille Reyes)
        WaitlistEntry first = service.offerNext("SUNR");
        Assert.assertEquals("W-0001", first.id(), "FIFO front entry polled");
        Assert.assertEquals("Camille Reyes", first.customerName(), "Correct person polled");
        Assert.assertEquals(2, service.queueForSection("SUNR").size(), "Two left in SUNR queue");

        Assert.assertThrows(ValidationException.class,
                () -> service.offerNext("HILL"),
                "Empty waitlist offerNext throws");
    }
}
