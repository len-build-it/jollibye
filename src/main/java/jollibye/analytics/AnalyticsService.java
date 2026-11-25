package jollibye.analytics;

import jollibye.algorithms.MergeSort;
import jollibye.domain.AddOn;
import jollibye.domain.Booking;
import jollibye.domain.BookingStatus;
import jollibye.domain.Money;
import jollibye.domain.Plot;
import jollibye.domain.PlotStatus;
import jollibye.domain.Section;
import jollibye.store.CemeteryState;
import jollibye.store.DataStore;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class AnalyticsService {
    private final CemeteryState state;

    public AnalyticsService(CemeteryState state, DataStore store, Clock clock) {
        this.state = Objects.requireNonNull(state, "state must not be null");
        Objects.requireNonNull(store, "store must not be null");
        Objects.requireNonNull(clock, "clock must not be null");
    }

    public DashboardMetrics compute() {
        Money totalRevenue = Money.ZERO;
        int availablePlots = 0;
        int reservedPlots = 0;
        int occupiedPlots = 0;

        Map<String, String> plotToSection = new HashMap<>();
        Map<String, int[]> sectionPlotCounts = new HashMap<>();
        for (Section s : state.sections()) {
            sectionPlotCounts.put(s.id(), new int[3]); // [available, reserved, occupied]
        }
        for (Plot p : state.plots()) {
            plotToSection.put(p.id(), p.sectionId());
            int[] counts = sectionPlotCounts.computeIfAbsent(p.sectionId(), k -> new int[3]);
            if (p.status() == PlotStatus.AVAILABLE) {
                counts[0]++;
                availablePlots++;
            } else if (p.status() == PlotStatus.RESERVED) {
                counts[1]++;
                reservedPlots++;
            } else {
                counts[2]++;
                occupiedPlots++;
            }
        }

        Map<String, Money> revenueBySection = new HashMap<>();
        Map<String, Integer> bookingsBySection = new HashMap<>();
        Map<AddOn, Integer> addOnCounts = new HashMap<>();
        for (AddOn addOn : AddOn.values()) {
            addOnCounts.put(addOn, 0);
        }
        Map<LocalDate, Money> revenueByDate = new HashMap<>();

        for (Booking b : state.bookings()) {
            String sectionId = plotToSection.getOrDefault(b.plotId(), "");
            if (b.status() == BookingStatus.APPROVED || b.status() == BookingStatus.OCCUPIED) {
                totalRevenue = totalRevenue.add(b.total());
                revenueBySection.put(sectionId, revenueBySection.getOrDefault(sectionId, Money.ZERO).add(b.total()));
                bookingsBySection.put(sectionId, bookingsBySection.getOrDefault(sectionId, 0) + 1);
                LocalDate day = b.createdAt().toLocalDate();
                revenueByDate.put(day, revenueByDate.getOrDefault(day, Money.ZERO).add(b.total()));
            }
            if (b.status().isActive()) {
                for (AddOn addOn : b.addOns()) {
                    addOnCounts.put(addOn, addOnCounts.getOrDefault(addOn, 0) + 1);
                }
            }
        }

        List<SectionMetric> sectionMetrics = new ArrayList<>();
        for (Section s : state.sections()) {
            int[] c = sectionPlotCounts.getOrDefault(s.id(), new int[3]);
            sectionMetrics.add(new SectionMetric(
                    s.id(), s.name(), c[0] + c[1] + c[2], c[0], c[1], c[2],
                    bookingsBySection.getOrDefault(s.id(), 0),
                    revenueBySection.getOrDefault(s.id(), Money.ZERO)
            ));
        }

        List<AddOnMetric> rawAddOns = new ArrayList<>();
        for (AddOn addOn : AddOn.values()) {
            rawAddOns.add(new AddOnMetric(addOn, addOnCounts.getOrDefault(addOn, 0)));
        }
        List<AddOnMetric> sortedAddOns = MergeSort.sort(rawAddOns,
                Comparator.comparingInt(AddOnMetric::count).reversed().thenComparing(m -> m.addOn().displayName()));

        List<LocalDate> sortedDates = MergeSort.sort(new ArrayList<>(revenueByDate.keySet()), LocalDate::compareTo);
        List<String> dailyLabels = new ArrayList<>(sortedDates.size());
        List<Money> dailyValues = new ArrayList<>(sortedDates.size());
        for (LocalDate day : sortedDates) {
            dailyLabels.add(day.toString());
            dailyValues.add(revenueByDate.get(day));
        }

        return new DashboardMetrics(
                totalRevenue,
                state.plots().size(),
                availablePlots,
                reservedPlots,
                occupiedPlots,
                state.pendingQueue().size(),
                state.waitlistEntries().size(),
                state.bookings().size(),
                List.copyOf(sectionMetrics),
                List.copyOf(sortedAddOns),
                List.copyOf(dailyLabels),
                List.copyOf(dailyValues),
                100,
                0
        );
    }
}
