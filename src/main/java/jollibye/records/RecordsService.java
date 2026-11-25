package jollibye.records;

import jollibye.algorithms.SortAlgorithm;
import jollibye.booking.CancellationResult;
import jollibye.domain.ActivityAction;
import jollibye.domain.ActivityEntry;
import jollibye.domain.AddOn;
import jollibye.domain.Booking;
import jollibye.domain.BookingStatus;
import jollibye.domain.Catalog;
import jollibye.domain.Headstone;
import jollibye.domain.Money;
import jollibye.domain.Plot;
import jollibye.domain.PlotStatus;
import jollibye.domain.RecordType;
import jollibye.domain.Section;
import jollibye.domain.ValidationException;
import jollibye.store.CemeteryState;
import jollibye.store.DataStore;
import jollibye.store.RecordSnapshot;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public final class RecordsService {
    private final CemeteryState state;
    private final DataStore store;
    private final Clock clock;

    public RecordsService(CemeteryState state, DataStore store, Clock clock) {
        this.state = Objects.requireNonNull(state, "state must not be null");
        this.store = Objects.requireNonNull(store, "store must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public List<Booking> allBookings() {
        return List.copyOf(state.bookings());
    }

    public List<Plot> allPlots() {
        return List.copyOf(state.plots());
    }

    public Booking addBooking(
            String plotId, String buyerName, String contactNumber, String occupantName,
            Headstone headstone, String epitaph, List<AddOn> addOns, BookingStatus initialStatus
    ) {
        Plot plot = state.findPlot(plotId);
        if (plot == null) {
            throw new ValidationException("plotId", "Plot " + plotId + " was not found.");
        }
        if (plot.status() != PlotStatus.AVAILABLE || state.findActiveBookingForPlot(plotId) != null) {
            throw new ValidationException("plotId", "Plot " + plotId + " is not available.");
        }
        Section section = state.findSection(plot.sectionId());
        if (section == null) {
            throw new ValidationException("sectionId", "Section " + plot.sectionId() + " was not found.");
        }
        BookingStatus status = initialStatus == null ? BookingStatus.PENDING : initialStatus;
        if (status == BookingStatus.CANCELLED) {
            throw new ValidationException("status", "A new booking cannot start as Cancelled.");
        }

        List<AddOn> safeAddOns = addOns == null ? List.of() : List.copyOf(addOns);
        Money total = Catalog.calculateBookingTotal(section.basePrice(), headstone, safeAddOns, false);
        LocalDateTime now = LocalDateTime.now(clock);
        Booking booking = new Booking(state.nextBookingId(), plot.id(), buyerName, contactNumber, occupantName,
                headstone, epitaph, safeAddOns, total, status, now, "");

        plot.setStatus(status.correspondingPlotStatus());
        state.bookings().add(booking);
        if (status == BookingStatus.PENDING) {
            state.pendingQueue().offer(booking);
        }
        state.pushActivity(new ActivityEntry(
                state.nextActivityId(), ActivityAction.ADD,
                "Staff added booking " + booking.id() + " for plot " + plot.id(),
                now, RecordType.BOOKING, "", RecordSnapshot.encodeBooking(booking, RecordSnapshot.SNAP_SEP)
        ));
        store.save(state);
        return booking;
    }

    public Booking updateBooking(
            String bookingId, String buyerName, String contactNumber, String occupantName,
            Headstone headstone, String epitaph, List<AddOn> addOns, BookingStatus newStatus
    ) {
        Booking existing = state.findBooking(bookingId);
        if (existing == null) {
            throw new ValidationException("bookingId", "Booking " + bookingId + " was not found.");
        }
        Plot plot = state.findPlot(existing.plotId());
        Section section = plot == null ? null : state.findSection(plot.sectionId());
        if (plot == null || section == null) {
            throw new ValidationException("plotId", "Plot " + existing.plotId() + " was not found.");
        }

        boolean familyDiscount = isDiscountedBundle(existing.bundleId());
        List<AddOn> safeAddOns = addOns == null ? List.of() : List.copyOf(addOns);
        Money total = Catalog.calculateBookingTotal(section.basePrice(), headstone, safeAddOns, familyDiscount);
        BookingStatus targetStatus = newStatus == null ? existing.status() : newStatus;
        Booking updated = existing.withDetails(buyerName, contactNumber, occupantName,
                headstone, epitaph, safeAddOns, total, targetStatus);

        state.replaceBooking(updated);
        plot.setStatus(updated.status().correspondingPlotStatus());
        state.rebuildPendingQueue();

        state.pushActivity(new ActivityEntry(
                state.nextActivityId(), ActivityAction.UPDATE,
                "Updated booking " + updated.id() + " (" + updated.status() + ")",
                LocalDateTime.now(clock), RecordType.BOOKING,
                RecordSnapshot.encodeBooking(existing, RecordSnapshot.SNAP_SEP),
                RecordSnapshot.encodeBooking(updated, RecordSnapshot.SNAP_SEP)
        ));
        store.save(state);
        return updated;
    }

    public CancellationResult cancelBooking(String bookingId) {
        Booking existing = state.findBooking(bookingId);
        if (existing == null) {
            throw new ValidationException("bookingId", "Booking " + bookingId + " was not found.");
        }
        Booking cancelled = existing.transitionTo(BookingStatus.CANCELLED);
        state.replaceBooking(cancelled);
        Plot plot = state.findPlot(cancelled.plotId());
        String sectionId = "";
        if (plot != null) {
            plot.setStatus(PlotStatus.AVAILABLE);
            sectionId = plot.sectionId();
        }
        state.rebuildPendingQueue();
        state.pushActivity(new ActivityEntry(
                state.nextActivityId(), ActivityAction.CANCEL,
                "Cancelled booking " + cancelled.id() + " for plot " + cancelled.plotId(),
                LocalDateTime.now(clock), RecordType.BOOKING,
                RecordSnapshot.encodeBooking(existing, RecordSnapshot.SNAP_SEP),
                RecordSnapshot.encodeBooking(cancelled, RecordSnapshot.SNAP_SEP)
        ));
        store.save(state);
        boolean waiting = !sectionId.isEmpty() && !state.waitlistQueue(sectionId).isEmpty();
        return new CancellationResult(cancelled, sectionId, cancelled.plotId(), waiting);
    }

    public CancellationResult deleteBooking(String bookingId) {
        Booking existing = state.findBooking(bookingId);
        if (existing == null) {
            throw new ValidationException("bookingId", "Booking " + bookingId + " was not found.");
        }
        state.removeBookingById(bookingId);
        Plot plot = state.findPlot(existing.plotId());
        String sectionId = "";
        boolean freed = false;
        if (plot != null) {
            sectionId = plot.sectionId();
            if (existing.status().isActive() && state.findActiveBookingForPlot(plot.id()) == null) {
                plot.setStatus(PlotStatus.AVAILABLE);
                freed = true;
            }
        }
        state.rebuildPendingQueue();
        state.pushActivity(new ActivityEntry(
                state.nextActivityId(), ActivityAction.DELETE,
                "Deleted booking " + existing.id() + " for plot " + existing.plotId(),
                LocalDateTime.now(clock), RecordType.BOOKING,
                RecordSnapshot.encodeBooking(existing, RecordSnapshot.SNAP_SEP), ""
        ));
        store.save(state);
        boolean waiting = freed && !sectionId.isEmpty() && !state.waitlistQueue(sectionId).isEmpty();
        return new CancellationResult(existing, sectionId, existing.plotId(), waiting);
    }

    public Plot updatePlotStatus(String plotId, PlotStatus newStatus) {
        Plot plot = state.findPlot(plotId);
        if (plot == null) {
            throw new ValidationException("plotId", "Plot " + plotId + " was not found.");
        }
        if (newStatus == null) {
            throw new ValidationException("status", "Plot status is required.");
        }
        if (newStatus == PlotStatus.AVAILABLE && state.findActiveBookingForPlot(plotId) != null) {
            throw new ValidationException("status", "Cannot set plot " + plotId + " to Available while it has an active booking.");
        }
        String before = RecordSnapshot.encodePlot(plot, RecordSnapshot.SNAP_SEP);
        plot.setStatus(newStatus);
        String after = RecordSnapshot.encodePlot(plot, RecordSnapshot.SNAP_SEP);

        state.pushActivity(new ActivityEntry(
                state.nextActivityId(), ActivityAction.PLOT_UPDATE,
                "Changed plot " + plot.id() + " status to " + newStatus,
                LocalDateTime.now(clock), RecordType.PLOT, before, after
        ));
        store.save(state);
        return plot;
    }

    public List<Booking> search(String text) {
        return searchTimed(text).value();
    }

    public TimedResult<List<Booking>> searchTimed(String text) {
        return RecordQueryHelper.searchBookings(state.bookings(), text);
    }

    public Booking findById(String id) {
        return findByIdTimed(id).value();
    }

    public TimedResult<Booking> findByIdTimed(String id) {
        return RecordQueryHelper.findBookingById(state.bookings(), id);
    }

    public List<Booking> sort(BookingSortField field, SortDirection direction, SortAlgorithm algorithm) {
        return sortTimed(state.bookings(), field, direction, algorithm).value();
    }

    public TimedResult<List<Booking>> sortTimed(
            List<Booking> input, BookingSortField field, SortDirection direction, SortAlgorithm algorithm
    ) {
        return RecordQueryHelper.sortBookings(input, field, direction, algorithm);
    }

    public TimedResult<List<Plot>> searchPlotsTimed(String text) {
        return RecordQueryHelper.searchPlots(state.plots(), text);
    }

    public TimedResult<Plot> findPlotByIdTimed(String plotId) {
        return RecordQueryHelper.findPlotById(state.plots(), plotId);
    }

    public TimedResult<List<Plot>> sortPlotsTimed(
            List<Plot> input, PlotSortField field, SortDirection direction, SortAlgorithm algorithm
    ) {
        return RecordQueryHelper.sortPlots(input, field, direction, algorithm);
    }

    private boolean isDiscountedBundle(String bundleId) {
        if (bundleId == null || bundleId.isEmpty()) {
            return false;
        }
        int count = 0;
        for (Booking b : state.bookings()) {
            if (bundleId.equals(b.bundleId())) {
                count++;
            }
        }
        return count >= Catalog.FAMILY_DISCOUNT_MIN_PLOTS;
    }
}
