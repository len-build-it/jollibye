package jollibye.checks;

import jollibye.activity.ActivityService;
import jollibye.booking.ApprovalService;
import jollibye.booking.BookingService;
import jollibye.domain.Booking;
import jollibye.domain.BookingStatus;
import jollibye.domain.Headstone;
import jollibye.domain.PlotStatus;
import jollibye.domain.ValidationException;
import jollibye.records.RecordsService;
import jollibye.store.CemeteryState;
import jollibye.waitlist.WaitlistJoinResult;
import jollibye.waitlist.WaitlistService;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

public final class ActivityServiceChecks implements Check {
    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-11-25T02:40:00Z"), ZoneOffset.ofHours(8));

    @Override
    public String name() {
        return "ActivityServiceChecks";
    }

    @Override
    public void run() {
        InMemoryDataStore store = new InMemoryDataStore();
        CemeteryState state = new CemeteryState();
        store.load(state);

        BookingService bookingService = new BookingService(state, store, FIXED_CLOCK);
        ApprovalService approvalService = new ApprovalService(state, store, FIXED_CLOCK);
        RecordsService recordsService = new RecordsService(state, store, FIXED_CLOCK);
        WaitlistService waitlistService = new WaitlistService(state, store, FIXED_CLOCK);
        ActivityService activityService = new ActivityService(state, store, FIXED_CLOCK);

        // 1. Undo ADD
        Booking added = bookingService.placeOrder("HILL-R4-02", "Test One", "09170001111", "Occ One",
                Headstone.GRANITE, "", List.of());
        Assert.assertEquals(PlotStatus.RESERVED, state.findPlot("HILL-R4-02").status(), "Plot reserved after add");
        activityService.undoLast();
        Assert.assertNull(state.findBooking(added.id()), "Booking removed by undo ADD");
        Assert.assertEquals(PlotStatus.AVAILABLE, state.findPlot("HILL-R4-02").status(), "Plot freed by undo ADD");

        // 2. Undo APPROVE
        Booking approved = approvalService.approveNext();
        Assert.assertEquals(BookingStatus.APPROVED, state.findBooking(approved.id()).status(), "Approved");
        activityService.undoLast();
        Assert.assertEquals(BookingStatus.PENDING, state.findBooking(approved.id()).status(), "Back to Pending");
        Assert.assertEquals(approved.id(), state.pendingQueue().peek().id(), "Back in pending queue");

        // 3. Undo CANCEL
        var cancelled = approvalService.cancelNext();
        Assert.assertEquals(PlotStatus.AVAILABLE, state.findPlot(cancelled.freedPlotId()).status(), "Plot freed");
        activityService.undoLast();
        Assert.assertEquals(BookingStatus.PENDING, state.findBooking(cancelled.booking().id()).status(), "Restored Pending");
        Assert.assertEquals(PlotStatus.RESERVED, state.findPlot(cancelled.freedPlotId()).status(), "Plot re-reserved");

        // 4. Undo UPDATE
        recordsService.updateBooking("B-0042", "Ana Updated", "09178880042", "Juan Dela Cruz",
                Headstone.GRANITE, "New epitaph", List.of(), BookingStatus.OCCUPIED);
        Assert.assertEquals(PlotStatus.OCCUPIED, state.findPlot("HILL-R2-07").status(), "Plot Occupied");
        activityService.undoLast();
        Assert.assertEquals("Ana Dela Cruz", state.findBooking("B-0042").buyerName(), "Buyer restored");
        Assert.assertEquals(PlotStatus.RESERVED, state.findPlot("HILL-R2-07").status(), "Plot back to Reserved");

        // 5. Undo DELETE
        recordsService.deleteBooking("B-0042");
        Assert.assertNull(state.findBooking("B-0042"), "Deleted");
        Assert.assertEquals(PlotStatus.AVAILABLE, state.findPlot("HILL-R2-07").status(), "Plot Available");
        activityService.undoLast();
        Assert.assertNotNull(state.findBooking("B-0042"), "Restored after undo DELETE");
        Assert.assertEquals(PlotStatus.RESERVED, state.findPlot("HILL-R2-07").status(), "Plot Reserved again");

        // 6. Undo WAITLIST_JOIN and WAITLIST_OFFER
        WaitlistJoinResult joined = waitlistService.join("SUNR", "Waiter Three", "09171112233");
        Assert.assertEquals(3, waitlistService.queueForSection("SUNR").size(), "3 waiting");
        activityService.undoLast();
        Assert.assertEquals(2, waitlistService.queueForSection("SUNR").size(), "Undo join restores 2");

        var offered = waitlistService.offerNext("SUNR");
        Assert.assertEquals("W-0001", offered.id(), "Offered W-0001");
        activityService.undoLast();
        Assert.assertEquals("W-0001", waitlistService.queueForSection("SUNR").get(0).id(), "Undo offer puts W-0001 back at front");

        // 7. Undo REFUSED after a later direct change to the record (REQ-038)
        Booking b = bookingService.placeOrder("HILL-R4-03", "Before Drift", "09170002222", "Occ",
                Headstone.BRONZE_PLAQUE, "", List.of());
        // Simulate external/later modification bypassing the top activity entry
        Booking modified = b.withDetails("Modified Later", b.contactNumber(), b.occupantName(),
                b.headstone(), b.epitaph(), b.addOns(), b.total(), b.status());
        state.replaceBooking(modified);
        Assert.assertThrows(ValidationException.class, activityService::undoLast, "Undo must refuse stale record");
        Assert.assertEquals("Modified Later", state.findBooking(b.id()).buyerName(), "Modified record untouched");
    }
}
