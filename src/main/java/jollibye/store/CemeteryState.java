package jollibye.store;

import jollibye.algorithms.MergeSort;
import jollibye.domain.ActivityEntry;
import jollibye.domain.Booking;
import jollibye.domain.BookingStatus;
import jollibye.domain.Plot;
import jollibye.domain.PlotStatus;
import jollibye.domain.Section;
import jollibye.domain.WaitlistEntry;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

/**
 * Single in-memory source of truth for Jollibye.
 * Holds ArrayLists of records, one LinkedList<Plot> per row, one Queue<WaitlistEntry> per section,
 * the pending Queue<Booking>, and the activity Deque<ActivityEntry> used strictly as a Stack.
 */
public final class CemeteryState {
    private final ArrayList<Section> sections = new ArrayList<>();
    private final ArrayList<Plot> plots = new ArrayList<>();
    private final ArrayList<Booking> bookings = new ArrayList<>();
    private final ArrayList<WaitlistEntry> waitlistEntries = new ArrayList<>();

    private final Map<String, Map<Integer, LinkedList<Plot>>> rowsBySection = new HashMap<>();
    private final Map<String, Queue<WaitlistEntry>> waitlistQueues = new HashMap<>();
    private final Queue<Booking> pendingQueue = new LinkedList<>();
    private final Deque<ActivityEntry> activityStack = new ArrayDeque<>();

    private int nextBookingNumber = 1;
    private int nextWaitlistNumber = 1;
    private int nextActivityNumber = 1;

    public void reset(
            List<Section> loadedSections,
            List<Plot> loadedPlots,
            List<Booking> loadedBookings,
            List<WaitlistEntry> loadedWaitlist,
            List<ActivityEntry> loadedActivityNewestFirst
    ) {
        sections.clear();
        sections.addAll(loadedSections);
        plots.clear();
        plots.addAll(loadedPlots);
        bookings.clear();
        bookings.addAll(loadedBookings);
        waitlistEntries.clear();
        waitlistEntries.addAll(loadedWaitlist);
        activityStack.clear();
        for (int i = loadedActivityNewestFirst.size() - 1; i >= 0; i--) {
            activityStack.push(loadedActivityNewestFirst.get(i));
        }
        nextBookingNumber = 1;
        nextWaitlistNumber = 1;
        nextActivityNumber = 1;
        rebuildDerivedStructures();
    }

    public void rebuildDerivedStructures() {
        rebuildRowLinkedLists();
        rebuildPendingQueue();
        rebuildWaitlistQueues();
        syncIdCounters();
    }

    public void rebuildRowLinkedLists() {
        rowsBySection.clear();
        Comparator<Plot> plotOrder = Comparator.comparing(Plot::sectionId)
                .thenComparingInt(Plot::row)
                .thenComparingInt(Plot::position);
        List<Plot> ordered = MergeSort.sort(plots, plotOrder);
        for (Plot plot : ordered) {
            Map<Integer, LinkedList<Plot>> sectionRows = rowsBySection.computeIfAbsent(plot.sectionId(), k -> new LinkedHashMap<>());
            LinkedList<Plot> rowList = sectionRows.computeIfAbsent(plot.row(), k -> new LinkedList<>());
            rowList.add(plot);
        }
    }

    public void rebuildPendingQueue() {
        pendingQueue.clear();
        List<Booking> pending = new ArrayList<>();
        for (Booking booking : bookings) {
            if (booking.status() == BookingStatus.PENDING) {
                pending.add(booking);
            }
        }
        List<Booking> sorted = MergeSort.sort(pending,
                Comparator.comparing(Booking::createdAt).thenComparing(Booking::id));
        for (Booking booking : sorted) {
            pendingQueue.offer(booking);
        }
    }

    public void rebuildWaitlistQueues() {
        waitlistQueues.clear();
        for (Section section : sections) {
            waitlistQueues.put(section.id(), new LinkedList<>());
        }
        for (WaitlistEntry entry : waitlistEntries) {
            waitlistQueues.computeIfAbsent(entry.sectionId(), k -> new LinkedList<>()).offer(entry);
        }
    }

    private void syncIdCounters() {
        for (Booking b : bookings) {
            nextBookingNumber = Math.max(nextBookingNumber, parseIdNumber(b.id()) + 1);
        }
        for (WaitlistEntry w : waitlistEntries) {
            nextWaitlistNumber = Math.max(nextWaitlistNumber, parseIdNumber(w.id()) + 1);
        }
        for (ActivityEntry a : activityStack) {
            nextActivityNumber = Math.max(nextActivityNumber, parseIdNumber(a.id()) + 1);
        }
    }

    private static int parseIdNumber(String id) {
        if (id == null) {
            return 0;
        }
        int dash = id.lastIndexOf('-');
        if (dash < 0 || dash + 1 >= id.length()) {
            return 0;
        }
        try {
            return Integer.parseInt(id.substring(dash + 1));
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    public String nextBookingId() {
        return String.format("B-%04d", nextBookingNumber++);
    }

    public String nextWaitlistId() {
        return String.format("W-%04d", nextWaitlistNumber++);
    }

    public String nextActivityId() {
        return String.format("A-%04d", nextActivityNumber++);
    }

    public ArrayList<Section> sections() {
        return sections;
    }

    public ArrayList<Plot> plots() {
        return plots;
    }

    public ArrayList<Booking> bookings() {
        return bookings;
    }

    public ArrayList<WaitlistEntry> waitlistEntries() {
        return waitlistEntries;
    }

    public Map<Integer, LinkedList<Plot>> rowsForSection(String sectionId) {
        return rowsBySection.getOrDefault(sectionId, Map.of());
    }

    public List<Integer> sortedRowNumbers(String sectionId) {
        List<Integer> rowNums = new ArrayList<>(rowsForSection(sectionId).keySet());
        return MergeSort.sort(rowNums, Integer::compareTo);
    }

    public Queue<Booking> pendingQueue() {
        return pendingQueue;
    }

    public Queue<WaitlistEntry> waitlistQueue(String sectionId) {
        return waitlistQueues.computeIfAbsent(sectionId, k -> new LinkedList<>());
    }

    public void pushActivity(ActivityEntry entry) {
        activityStack.push(entry);
    }

    public ActivityEntry peekActivity() {
        return activityStack.peek();
    }

    public ActivityEntry popActivity() {
        return activityStack.pop();
    }

    public boolean hasActivity() {
        return !activityStack.isEmpty();
    }

    public List<ActivityEntry> activityNewestFirst() {
        return new ArrayList<>(activityStack);
    }

    public Section findSection(String sectionId) {
        for (Section s : sections) {
            if (s.id().equals(sectionId)) {
                return s;
            }
        }
        return null;
    }

    public Plot findPlot(String plotId) {
        for (Plot p : plots) {
            if (p.id().equals(plotId)) {
                return p;
            }
        }
        return null;
    }

    public Booking findBooking(String bookingId) {
        for (Booking b : bookings) {
            if (b.id().equals(bookingId)) {
                return b;
            }
        }
        return null;
    }

    public Booking findActiveBookingForPlot(String plotId) {
        for (Booking b : bookings) {
            if (b.plotId().equals(plotId) && b.status().isActive()) {
                return b;
            }
        }
        return null;
    }

    public boolean replaceBooking(Booking updated) {
        for (int i = 0; i < bookings.size(); i++) {
            if (bookings.get(i).id().equals(updated.id())) {
                bookings.set(i, updated);
                return true;
            }
        }
        return false;
    }

    public boolean removeBookingById(String bookingId) {
        for (int i = 0; i < bookings.size(); i++) {
            if (bookings.get(i).id().equals(bookingId)) {
                bookings.remove(i);
                return true;
            }
        }
        return false;
    }

    public int availablePlotCount(String sectionId) {
        int count = 0;
        for (Plot p : plots) {
            if (p.sectionId().equals(sectionId) && p.status() == PlotStatus.AVAILABLE) {
                count++;
            }
        }
        return count;
    }

    public int totalPlotCount(String sectionId) {
        int count = 0;
        for (Plot p : plots) {
            if (p.sectionId().equals(sectionId)) {
                count++;
            }
        }
        return count;
    }

    public boolean isSectionSoldOut(String sectionId) {
        return availablePlotCount(sectionId) == 0;
    }
}
