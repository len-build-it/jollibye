package jollibye.checks;

import jollibye.booking.BookingService;
import jollibye.domain.AddOn;
import jollibye.domain.Booking;
import jollibye.domain.BookingStatus;
import jollibye.domain.FamilyBundle;
import jollibye.domain.Headstone;
import jollibye.domain.Money;
import jollibye.domain.PlotStatus;
import jollibye.domain.ValidationException;
import jollibye.store.CemeteryState;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

public final class BookingServiceChecks implements Check {
    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-11-25T02:00:00Z"), ZoneOffset.ofHours(8));

    @Override
    public String name() {
        return "BookingServiceChecks";
    }

    @Override
    public void run() {
        InMemoryDataStore store = new InMemoryDataStore();
        CemeteryState state = new CemeteryState();
        store.load(state);
        BookingService service = new BookingService(state, store, FIXED_CLOCK);

        // REQ-030: single order
        int pendingBefore = state.pendingQueue().size();
        Booking placed = service.placeOrder(
                "HILL-R4-01", "Mario Cruz", "0917 000 1122", "To be determined",
                Headstone.GRANITE, "Always ready", List.of(AddOn.JOLLY_SPOOK_GHETTI)
        );
        Assert.assertEquals("B-0046", placed.id(), "Booking ID continues sequence");
        Assert.assertEquals(BookingStatus.PENDING, placed.status(), "New booking is Pending");
        Assert.assertEquals("09170001122", placed.contactNumber(), "Phone normalized");
        Assert.assertEquals(Money.ofPesos(206_500), placed.total(), "185k + 18k + 3.5k");
        Assert.assertEquals(PlotStatus.RESERVED, state.findPlot("HILL-R4-01").status(), "Plot becomes Reserved");
        Assert.assertEquals(pendingBefore + 1, state.pendingQueue().size(), "Added to pending queue");
        Assert.assertNotNull(state.peekActivity(), "Activity pushed");
        Assert.assertEquals(1, store.saveCount(), "Saved once");

        // Double-booking same plot fails
        Assert.assertThrows(ValidationException.class, () -> service.placeOrder(
                "HILL-R4-01", "Other", "09170001133", "Other", Headstone.GRANITE, "", List.of()
        ), "Reserved plot cannot be booked again");

        // REQ-031: Family Meal Deal (4 adjacent plots in FAMT row 2 -> 10% discount on 140k = 126k + 12k Bronze = 138k each)
        var runs = service.findAdjacentAvailableRuns("FAMT", 4);
        Assert.assertFalse(runs.isEmpty(), "FAMT has adjacent 4-plot runs");

        FamilyBundle deal = service.placeFamilyDeal(
                "FAMT", 2, 1, 4, "Reyes Family", "0918 222 3344",
                List.of("Lolo Jose", "Lola Maria", "Tito Boy", "To be determined"),
                Headstone.BRONZE_PLAQUE, "United forever", List.of()
        );
        Assert.assertEquals(4, deal.plotCount(), "Recursive plot count is 4");
        Assert.assertEquals(Money.ofPesos(552_000), deal.totalPrice(), "4 * 138k recursive total");
        String leadId = deal.bookings().get(0).id();
        Assert.assertEquals(leadId, deal.bundleId(), "Bundle ID equals lead booking ID");
        for (Booking b : deal.bookings()) {
            Assert.assertEquals(leadId, b.bundleId(), "Every plot shares bundleId");
            Assert.assertEquals(PlotStatus.RESERVED, state.findPlot(b.plotId()).status(), "Bundle plot reserved");
        }
        // D-13: 1 (single) + 4 (bundle) = 5 activity entries
        Assert.assertEquals(5, state.activityNewestFirst().size(), "One activity entry per booking");

        // Invalid bundle sizes rejected
        Assert.assertThrows(ValidationException.class, () -> service.placeFamilyDeal(
                "FAMT", 2, 5, 1, "Bad", "09182223344", List.of(), Headstone.GRANITE, "", List.of()
        ), "1 plot is below Family Meal Deal minimum");
        Assert.assertThrows(ValidationException.class, () -> service.placeFamilyDeal(
                "FAMT", 2, 5, 7, "Bad", "09182223344", List.of(), Headstone.GRANITE, "", List.of()
        ), "7 plots exceeds Family Meal Deal maximum");
    }
}
