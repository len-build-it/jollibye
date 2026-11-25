package jollibye.booking;

import jollibye.domain.ActivityAction;
import jollibye.domain.ActivityEntry;
import jollibye.domain.AddOn;
import jollibye.domain.Booking;
import jollibye.domain.BookingStatus;
import jollibye.domain.Catalog;
import jollibye.domain.FamilyBundle;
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
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

public final class BookingService {
    private final CemeteryState state;
    private final DataStore store;
    private final Clock clock;

    public BookingService(CemeteryState state, DataStore store, Clock clock) {
        this.state = Objects.requireNonNull(state, "state must not be null");
        this.store = Objects.requireNonNull(store, "store must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public Booking placeOrder(
            String plotId,
            String buyerName,
            String contactNumber,
            String occupantName,
            Headstone headstone,
            String epitaph,
            List<AddOn> addOns
    ) {
        Plot plot = requireAvailablePlot(plotId);
        Section section = requireSection(plot.sectionId());
        List<AddOn> safeAddOns = addOns == null ? List.of() : List.copyOf(addOns);
        Money total = Catalog.calculateBookingTotal(section.basePrice(), headstone, safeAddOns, false);

        LocalDateTime now = LocalDateTime.now(clock);
        Booking booking = new Booking(
                state.nextBookingId(),
                plot.id(),
                buyerName,
                contactNumber,
                occupantName,
                headstone,
                epitaph,
                safeAddOns,
                total,
                BookingStatus.PENDING,
                now,
                ""
        );

        plot.setStatus(PlotStatus.RESERVED);
        state.bookings().add(booking);
        state.pendingQueue().offer(booking);
        state.pushActivity(new ActivityEntry(
                state.nextActivityId(),
                ActivityAction.ADD,
                "Placed kiosk booking " + booking.id() + " for plot " + plot.id(),
                now,
                RecordType.BOOKING,
                "",
                RecordSnapshot.encodeBooking(booking, RecordSnapshot.SNAP_SEP)
        ));
        store.save(state);
        return booking;
    }

    public List<List<Plot>> findAdjacentAvailableRuns(String sectionId, int count) {
        if (count < Catalog.FAMILY_DEAL_MIN_PLOTS || count > Catalog.FAMILY_DEAL_MAX_PLOTS) {
            return List.of();
        }
        List<List<Plot>> runs = new ArrayList<>();
        for (int rowNum : state.sortedRowNumbers(sectionId)) {
            LinkedList<Plot> row = state.rowsForSection(sectionId).get(rowNum);
            if (row == null || row.size() < count) {
                continue;
            }
            List<Plot> currentRun = new ArrayList<>();
            for (Plot plot : row) {
                if (plot.status() == PlotStatus.AVAILABLE && state.findActiveBookingForPlot(plot.id()) == null) {
                    currentRun.add(plot);
                    if (currentRun.size() >= count) {
                        int from = currentRun.size() - count;
                        runs.add(List.copyOf(currentRun.subList(from, currentRun.size())));
                    }
                } else {
                    currentRun.clear();
                }
            }
        }
        return runs;
    }

    public FamilyBundle placeFamilyDeal(
            String sectionId,
            int rowNumber,
            int startPosition,
            int count,
            String buyerName,
            String contactNumber,
            List<String> occupantNames,
            Headstone headstone,
            String epitaph,
            List<AddOn> addOns
    ) {
        if (count < Catalog.FAMILY_DEAL_MIN_PLOTS || count > Catalog.FAMILY_DEAL_MAX_PLOTS) {
            throw new ValidationException("plots", "A Family Meal Deal must include between 2 and 6 adjacent plots.");
        }
        Section section = requireSection(sectionId);
        LinkedList<Plot> row = state.rowsForSection(sectionId).get(rowNumber);
        if (row == null) {
            throw new ValidationException("plots", "Row " + rowNumber + " does not exist in section " + sectionId + ".");
        }
        List<Plot> selected = collectAdjacentPlots(row, startPosition, count);
        boolean discount = count >= Catalog.FAMILY_DISCOUNT_MIN_PLOTS;
        List<AddOn> safeAddOns = addOns == null ? List.of() : List.copyOf(addOns);
        Money perPlotTotal = Catalog.calculateBookingTotal(section.basePrice(), headstone, safeAddOns, discount);

        LocalDateTime now = LocalDateTime.now(clock);
        List<String> ids = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            ids.add(state.nextBookingId());
        }
        String bundleId = ids.get(0);

        List<Booking> created = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            String occupant = (occupantNames != null && i < occupantNames.size() && !occupantNames.get(i).isBlank())
                    ? occupantNames.get(i)
                    : "To be determined";
            Plot plot = selected.get(i);
            Booking booking = new Booking(
                    ids.get(i),
                    plot.id(),
                    buyerName,
                    contactNumber,
                    occupant,
                    headstone,
                    epitaph,
                    safeAddOns,
                    perPlotTotal,
                    BookingStatus.PENDING,
                    now,
                    bundleId
            );
            created.add(booking);
        }

        for (int i = 0; i < created.size(); i++) {
            Booking booking = created.get(i);
            Plot plot = selected.get(i);
            plot.setStatus(PlotStatus.RESERVED);
            state.bookings().add(booking);
            state.pendingQueue().offer(booking);
            state.pushActivity(new ActivityEntry(
                    state.nextActivityId(),
                    ActivityAction.ADD,
                    "Placed family bundle booking " + booking.id() + " (" + bundleId + ") for plot " + plot.id(),
                    now,
                    RecordType.BOOKING,
                    "",
                    RecordSnapshot.encodeBooking(booking, RecordSnapshot.SNAP_SEP)
            ));
        }

        store.save(state);
        return FamilyBundle.fromBookings(created);
    }

    private List<Plot> collectAdjacentPlots(LinkedList<Plot> row, int startPosition, int count) {
        List<Plot> chosen = new ArrayList<>(count);
        boolean started = false;
        int expectedPos = startPosition;
        for (Plot plot : row) {
            if (!started) {
                if (plot.position() == startPosition) {
                    started = true;
                } else {
                    continue;
                }
            }
            if (plot.position() != expectedPos) {
                break;
            }
            if (plot.status() != PlotStatus.AVAILABLE || state.findActiveBookingForPlot(plot.id()) != null) {
                throw new ValidationException("plots", "Plot " + plot.id() + " is not available for a Family Meal Deal.");
            }
            chosen.add(plot);
            expectedPos++;
            if (chosen.size() == count) {
                break;
            }
        }
        if (chosen.size() < count) {
            throw new ValidationException("plots", "Could not find " + count + " adjacent available plots starting at position " + startPosition + ".");
        }
        return chosen;
    }

    private Plot requireAvailablePlot(String plotId) {
        Plot plot = state.findPlot(plotId);
        if (plot == null) {
            throw new ValidationException("plotId", "Plot " + plotId + " was not found.");
        }
        if (plot.status() != PlotStatus.AVAILABLE || state.findActiveBookingForPlot(plotId) != null) {
            throw new ValidationException("plotId", "Plot " + plotId + " is no longer available.");
        }
        return plot;
    }

    private Section requireSection(String sectionId) {
        Section section = state.findSection(sectionId);
        if (section == null) {
            throw new ValidationException("sectionId", "Section " + sectionId + " was not found.");
        }
        return section;
    }
}
