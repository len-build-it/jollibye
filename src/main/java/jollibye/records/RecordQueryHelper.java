package jollibye.records;

import jollibye.algorithms.BinarySearch;
import jollibye.algorithms.LinearSearch;
import jollibye.algorithms.MergeSort;
import jollibye.algorithms.SortAlgorithm;
import jollibye.domain.Booking;
import jollibye.domain.BookingStatus;
import jollibye.domain.Headstone;
import jollibye.domain.Money;
import jollibye.domain.Plot;
import jollibye.domain.PlotStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Pure search and sort helpers for bookings and plots, using the hand-written algorithms.
 */
final class RecordQueryHelper {
    private RecordQueryHelper() {
    }

    static TimedResult<List<Booking>> searchBookings(List<Booking> bookings, String text) {
        long start = System.nanoTime();
        String needle = text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
        List<Booking> result = needle.isEmpty()
                ? new ArrayList<>(bookings)
                : LinearSearch.findAll(bookings, b ->
                b.id().toLowerCase(Locale.ROOT).contains(needle)
                        || b.buyerName().toLowerCase(Locale.ROOT).contains(needle)
                        || b.occupantName().toLowerCase(Locale.ROOT).contains(needle)
                        || b.contactNumber().toLowerCase(Locale.ROOT).contains(needle)
                        || b.plotId().toLowerCase(Locale.ROOT).contains(needle));
        return new TimedResult<>(result, "Linear Search", System.nanoTime() - start);
    }

    static TimedResult<Booking> findBookingById(List<Booking> bookings, String id) {
        long start = System.nanoTime();
        if (id == null || id.isBlank()) {
            return new TimedResult<>(null, "Binary Search", System.nanoTime() - start);
        }
        String target = id.trim().toUpperCase(Locale.ROOT);
        Comparator<Booking> byId = Comparator.comparing(b -> b.id().toUpperCase(Locale.ROOT));
        List<Booking> sorted = MergeSort.sort(bookings, byId);
        Booking key = new Booking(target, "KEY", "Key", "09000000000", "Key",
                Headstone.GRANITE, "", List.of(), Money.ZERO, BookingStatus.PENDING,
                LocalDateTime.MIN, "");
        int idx = BinarySearch.indexOf(sorted, key, byId);
        return new TimedResult<>(idx >= 0 ? sorted.get(idx) : null,
                "Binary Search (Merge Sort + Binary Search)", System.nanoTime() - start);
    }

    static TimedResult<List<Booking>> sortBookings(
            List<Booking> input, BookingSortField field, SortDirection direction, SortAlgorithm algorithm
    ) {
        long start = System.nanoTime();
        Comparator<Booking> cmp = switch (field) {
            case BUYER_NAME -> Comparator.comparing(b -> b.buyerName().toLowerCase(Locale.ROOT));
            case OCCUPANT_NAME -> Comparator.comparing(b -> b.occupantName().toLowerCase(Locale.ROOT));
            case TOTAL -> Comparator.comparing(Booking::total);
            case DATE -> Comparator.comparing(Booking::createdAt);
            case STATUS -> Comparator.comparing(b -> b.status().displayName());
            case ID -> Comparator.comparing(Booking::id);
        };
        if (direction == SortDirection.DESC) {
            cmp = cmp.reversed();
        }
        List<Booking> sorted = algorithm.sort(input, cmp);
        return new TimedResult<>(sorted, algorithm.displayName(), System.nanoTime() - start);
    }

    static TimedResult<List<Plot>> searchPlots(List<Plot> plots, String text) {
        long start = System.nanoTime();
        String needle = text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
        List<Plot> result = needle.isEmpty()
                ? new ArrayList<>(plots)
                : LinearSearch.findAll(plots, p ->
                p.id().toLowerCase(Locale.ROOT).contains(needle)
                        || p.sectionId().toLowerCase(Locale.ROOT).contains(needle)
                        || p.status().displayName().toLowerCase(Locale.ROOT).contains(needle));
        return new TimedResult<>(result, "Linear Search", System.nanoTime() - start);
    }

    static TimedResult<Plot> findPlotById(List<Plot> plots, String plotId) {
        long start = System.nanoTime();
        if (plotId == null || plotId.isBlank()) {
            return new TimedResult<>(null, "Recursive Binary Search", System.nanoTime() - start);
        }
        String target = plotId.trim().toUpperCase(Locale.ROOT);
        Comparator<Plot> byId = Comparator.comparing(p -> p.id().toUpperCase(Locale.ROOT));
        List<Plot> sorted = MergeSort.sort(plots, byId);
        Plot key = new Plot(target, "KEY", 1, 1, PlotStatus.AVAILABLE);
        int idx = BinarySearch.indexOfRecursive(sorted, key, byId);
        return new TimedResult<>(idx >= 0 ? sorted.get(idx) : null, "Recursive Binary Search", System.nanoTime() - start);
    }

    static TimedResult<List<Plot>> sortPlots(
            List<Plot> input, PlotSortField field, SortDirection direction, SortAlgorithm algorithm
    ) {
        long start = System.nanoTime();
        Comparator<Plot> cmp = switch (field) {
            case ID -> Comparator.comparing(Plot::id);
            case SECTION -> Comparator.comparing(Plot::sectionId)
                    .thenComparingInt(Plot::row)
                    .thenComparingInt(Plot::position);
            case STATUS -> Comparator.comparing(p -> p.status().displayName());
        };
        if (direction == SortDirection.DESC) {
            cmp = cmp.reversed();
        }
        List<Plot> sorted = algorithm.sort(input, cmp);
        return new TimedResult<>(sorted, algorithm.displayName(), System.nanoTime() - start);
    }
}
