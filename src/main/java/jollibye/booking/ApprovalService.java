package jollibye.booking;

import jollibye.domain.ActivityAction;
import jollibye.domain.ActivityEntry;
import jollibye.domain.Booking;
import jollibye.domain.BookingStatus;
import jollibye.domain.Plot;
import jollibye.domain.PlotStatus;
import jollibye.domain.RecordType;
import jollibye.domain.ValidationException;
import jollibye.store.CemeteryState;
import jollibye.store.DataStore;
import jollibye.store.RecordSnapshot;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public final class ApprovalService {
    private final CemeteryState state;
    private final DataStore store;
    private final Clock clock;

    public ApprovalService(CemeteryState state, DataStore store, Clock clock) {
        this.state = Objects.requireNonNull(state, "state must not be null");
        this.store = Objects.requireNonNull(store, "store must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public Booking peekNext() {
        return state.pendingQueue().peek();
    }

    public List<Booking> pendingBookings() {
        return List.copyOf(state.pendingQueue());
    }

    public Booking approveNext() {
        Booking head = state.pendingQueue().poll();
        if (head == null) {
            throw new ValidationException("pending", "There are no pending bookings to approve.");
        }
        Booking current = state.findBooking(head.id());
        if (current == null || current.status() != BookingStatus.PENDING) {
            state.rebuildPendingQueue();
            throw new ValidationException("pending", "Pending booking " + head.id() + " is no longer pending.");
        }

        Booking approved = current.transitionTo(BookingStatus.APPROVED);
        state.replaceBooking(approved);
        Plot plot = state.findPlot(approved.plotId());
        if (plot != null) {
            plot.setStatus(PlotStatus.RESERVED);
        }

        state.pushActivity(new ActivityEntry(
                state.nextActivityId(),
                ActivityAction.APPROVE,
                "Approved booking " + approved.id() + " for plot " + approved.plotId(),
                LocalDateTime.now(clock),
                RecordType.BOOKING,
                RecordSnapshot.encodeBooking(current, RecordSnapshot.SNAP_SEP),
                RecordSnapshot.encodeBooking(approved, RecordSnapshot.SNAP_SEP)
        ));
        store.save(state);
        return approved;
    }

    public CancellationResult cancelNext() {
        Booking head = state.pendingQueue().poll();
        if (head == null) {
            throw new ValidationException("pending", "There are no pending bookings to cancel.");
        }
        Booking current = state.findBooking(head.id());
        if (current == null || current.status() != BookingStatus.PENDING) {
            state.rebuildPendingQueue();
            throw new ValidationException("pending", "Pending booking " + head.id() + " is no longer pending.");
        }

        Booking cancelled = current.transitionTo(BookingStatus.CANCELLED);
        state.replaceBooking(cancelled);
        Plot plot = state.findPlot(cancelled.plotId());
        String sectionId = "";
        if (plot != null) {
            plot.setStatus(PlotStatus.AVAILABLE);
            sectionId = plot.sectionId();
        }

        state.pushActivity(new ActivityEntry(
                state.nextActivityId(),
                ActivityAction.CANCEL,
                "Cancelled pending booking " + cancelled.id() + " for plot " + cancelled.plotId(),
                LocalDateTime.now(clock),
                RecordType.BOOKING,
                RecordSnapshot.encodeBooking(current, RecordSnapshot.SNAP_SEP),
                RecordSnapshot.encodeBooking(cancelled, RecordSnapshot.SNAP_SEP)
        ));
        store.save(state);
        boolean waiting = !sectionId.isEmpty() && !state.waitlistQueue(sectionId).isEmpty();
        return new CancellationResult(cancelled, sectionId, cancelled.plotId(), waiting);
    }
}
