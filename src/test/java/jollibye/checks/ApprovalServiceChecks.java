package jollibye.checks;

import jollibye.booking.ApprovalService;
import jollibye.booking.CancellationResult;
import jollibye.domain.Booking;
import jollibye.domain.BookingStatus;
import jollibye.domain.PlotStatus;
import jollibye.domain.ValidationException;
import jollibye.store.CemeteryState;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

public final class ApprovalServiceChecks implements Check {
    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-11-25T02:10:00Z"), ZoneOffset.ofHours(8));

    @Override
    public String name() {
        return "ApprovalServiceChecks";
    }

    @Override
    public void run() {
        InMemoryDataStore store = new InMemoryDataStore();
        CemeteryState state = new CemeteryState();
        store.load(state);
        ApprovalService service = new ApprovalService(state, store, FIXED_CLOCK);

        // Seeded FIFO pending order: B-0043, B-0044, B-0045
        Assert.assertEquals("B-0043", service.peekNext().id(), "Oldest pending first");

        Booking approved = service.approveNext();
        Assert.assertEquals("B-0043", approved.id(), "Approved oldest pending");
        Assert.assertEquals(BookingStatus.APPROVED, approved.status(), "Status now Approved");
        Assert.assertEquals(PlotStatus.RESERVED, state.findPlot(approved.plotId()).status(), "Plot stays Reserved");
        Assert.assertEquals(2, service.pendingBookings().size(), "Two pending remain");

        CancellationResult cancelled = service.cancelNext();
        Assert.assertEquals("B-0044", cancelled.booking().id(), "Cancelled second oldest pending");
        Assert.assertEquals(BookingStatus.CANCELLED, cancelled.booking().status(), "Status now Cancelled");
        Assert.assertEquals(PlotStatus.AVAILABLE, state.findPlot(cancelled.freedPlotId()).status(), "Plot freed to Available");
        Assert.assertFalse(cancelled.waitlistWaiting(), "GRDN has no waitlist");

        // Approve last remaining pending
        Assert.assertEquals("B-0045", service.approveNext().id(), "Third pending approved");
        Assert.assertNull(service.peekNext(), "Pending queue now empty");
        Assert.assertThrows(ValidationException.class, service::approveNext, "Empty approveNext throws");
        Assert.assertThrows(ValidationException.class, service::cancelNext, "Empty cancelNext throws");
    }
}
