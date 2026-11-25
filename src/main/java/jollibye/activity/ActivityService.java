package jollibye.activity;

import jollibye.domain.ActivityEntry;
import jollibye.domain.Booking;
import jollibye.domain.Plot;
import jollibye.domain.PlotStatus;
import jollibye.domain.ValidationException;
import jollibye.domain.WaitlistEntry;
import jollibye.store.CemeteryState;
import jollibye.store.DataStore;
import jollibye.store.RecordSnapshot;

import java.time.Clock;
import java.util.List;
import java.util.Objects;

public final class ActivityService {
    private final CemeteryState state;
    private final DataStore store;
    private final Clock clock;

    public ActivityService(CemeteryState state, DataStore store, Clock clock) {
        this.state = Objects.requireNonNull(state, "state must not be null");
        this.store = Objects.requireNonNull(store, "store must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public List<ActivityEntry> entriesNewestFirst() {
        return state.activityNewestFirst();
    }

    public ActivityEntry peekLast() {
        return state.peekActivity();
    }

    public boolean hasEntries() {
        return state.hasActivity();
    }

    public ActivityEntry undoLast() {
        ActivityEntry entry = state.peekActivity();
        if (entry == null) {
            throw new ValidationException("undo", "There is no action in the activity log to undo.");
        }

        switch (entry.recordType()) {
            case BOOKING -> undoBooking(entry);
            case PLOT -> undoPlot(entry);
            case WAITLIST -> undoWaitlist(entry);
        }

        state.popActivity();
        state.rebuildDerivedStructures();
        store.save(state);
        return entry;
    }

    private void undoBooking(ActivityEntry entry) {
        boolean hasBefore = !entry.beforeSnapshot().isEmpty();
        boolean hasAfter = !entry.afterSnapshot().isEmpty();

        if (!hasBefore && hasAfter) {
            // Undo ADD
            Booking expectedAfter = RecordSnapshot.decodeBooking(entry.afterSnapshot(), RecordSnapshot.SNAP_SEP);
            Booking live = state.findBooking(expectedAfter.id());
            if (live == null || !live.equals(expectedAfter)) {
                throw new ValidationException("undo", "Cannot undo: booking " + expectedAfter.id() + " has changed since this action.");
            }
            state.removeBookingById(expectedAfter.id());
            syncPlotStatus(expectedAfter.plotId(), PlotStatus.AVAILABLE);
            return;
        }

        if (hasBefore && hasAfter) {
            // Undo UPDATE, APPROVE, or CANCEL
            Booking expectedAfter = RecordSnapshot.decodeBooking(entry.afterSnapshot(), RecordSnapshot.SNAP_SEP);
            Booking before = RecordSnapshot.decodeBooking(entry.beforeSnapshot(), RecordSnapshot.SNAP_SEP);
            Booking live = state.findBooking(expectedAfter.id());
            if (live == null || !live.equals(expectedAfter)) {
                throw new ValidationException("undo", "Cannot undo: booking " + expectedAfter.id() + " has changed since this action.");
            }
            if (before.status().isActive()) {
                Booking conflicting = state.findActiveBookingForPlot(before.plotId());
                if (conflicting != null && !conflicting.id().equals(before.id())) {
                    throw new ValidationException("undo", "Cannot undo: plot " + before.plotId() + " now has another active booking.");
                }
            }
            state.replaceBooking(before);
            syncPlotStatus(before.plotId(), before.status().correspondingPlotStatus());
            return;
        }

        if (hasBefore) {
            // Undo DELETE
            Booking before = RecordSnapshot.decodeBooking(entry.beforeSnapshot(), RecordSnapshot.SNAP_SEP);
            if (state.findBooking(before.id()) != null) {
                throw new ValidationException("undo", "Cannot undo: booking " + before.id() + " already exists.");
            }
            if (before.status().isActive() && state.findActiveBookingForPlot(before.plotId()) != null) {
                throw new ValidationException("undo", "Cannot undo: plot " + before.plotId() + " is already booked by another record.");
            }
            state.bookings().add(before);
            syncPlotStatus(before.plotId(), before.status().correspondingPlotStatus());
        }
    }

    private void undoPlot(ActivityEntry entry) {
        Plot expectedAfter = RecordSnapshot.decodePlot(entry.afterSnapshot(), RecordSnapshot.SNAP_SEP);
        Plot before = RecordSnapshot.decodePlot(entry.beforeSnapshot(), RecordSnapshot.SNAP_SEP);
        Plot live = state.findPlot(expectedAfter.id());
        if (live == null || !live.equals(expectedAfter)) {
            throw new ValidationException("undo", "Cannot undo: plot " + expectedAfter.id() + " has changed since this action.");
        }
        if (before.status() == PlotStatus.AVAILABLE && state.findActiveBookingForPlot(before.id()) != null) {
            throw new ValidationException("undo", "Cannot undo: plot " + before.id() + " now has an active booking.");
        }
        live.setStatus(before.status());
    }

    private void undoWaitlist(ActivityEntry entry) {
        boolean hasBefore = !entry.beforeSnapshot().isEmpty();
        boolean hasAfter = !entry.afterSnapshot().isEmpty();

        if (!hasBefore && hasAfter) {
            // Undo WAITLIST_JOIN
            WaitlistEntry expectedAfter = RecordSnapshot.decodeWaitlist(entry.afterSnapshot(), RecordSnapshot.SNAP_SEP);
            int idx = findWaitlistIndex(expectedAfter.id());
            if (idx < 0 || !state.waitlistEntries().get(idx).equals(expectedAfter)) {
                throw new ValidationException("undo", "Cannot undo: waitlist entry " + expectedAfter.id() + " has changed since this action.");
            }
            state.waitlistEntries().remove(idx);
            return;
        }

        if (hasBefore && !hasAfter) {
            // Undo WAITLIST_OFFER: put back at the front of the section's waitlist
            WaitlistEntry before = RecordSnapshot.decodeWaitlist(entry.beforeSnapshot(), RecordSnapshot.SNAP_SEP);
            if (findWaitlistIndex(before.id()) >= 0) {
                throw new ValidationException("undo", "Cannot undo: waitlist entry " + before.id() + " is already in the waitlist.");
            }
            state.waitlistEntries().add(0, before);
        }
    }

    private int findWaitlistIndex(String id) {
        for (int i = 0; i < state.waitlistEntries().size(); i++) {
            if (state.waitlistEntries().get(i).id().equals(id)) {
                return i;
            }
        }
        return -1;
    }

    private void syncPlotStatus(String plotId, PlotStatus status) {
        Plot plot = state.findPlot(plotId);
        if (plot != null) {
            plot.setStatus(status);
        }
    }

    public Clock clock() {
        return clock;
    }
}
