package jollibye.checks;

import jollibye.algorithms.SortAlgorithm;
import jollibye.booking.CancellationResult;
import jollibye.domain.AddOn;
import jollibye.domain.Booking;
import jollibye.domain.BookingStatus;
import jollibye.domain.Headstone;
import jollibye.domain.Plot;
import jollibye.domain.PlotStatus;
import jollibye.domain.ValidationException;
import jollibye.records.BookingSortField;
import jollibye.records.PlotSortField;
import jollibye.records.RecordsService;
import jollibye.records.SortDirection;
import jollibye.records.TimedResult;
import jollibye.store.CemeteryState;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

public final class RecordsServiceChecks implements Check {
    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-11-25T02:20:00Z"), ZoneOffset.ofHours(8));

    @Override
    public String name() {
        return "RecordsServiceChecks";
    }

    @Override
    public void run() {
        InMemoryDataStore store = new InMemoryDataStore();
        CemeteryState state = new CemeteryState();
        store.load(state);
        RecordsService service = new RecordsService(state, store, FIXED_CLOCK);

        // REQ-034: linear search case-insensitive
        List<Booking> foundAna = service.searchTimed("dela cruz").value();
        Assert.assertEquals(1, foundAna.size(), "Found Ana by buyer name");
        Assert.assertEquals("B-0042", foundAna.get(0).id(), "Matched B-0042");
        Assert.assertEquals(1, service.searchTimed("hill-r2-07").value().size(), "Found by plot ID");
        Assert.assertEquals(1, service.searchTimed("09178880042").value().size(), "Found by phone");

        // REQ-035: binary search by ID
        Booking byId = service.findByIdTimed("B-0042").value();
        Assert.assertNotNull(byId, "Binary search finds B-0042");
        Assert.assertEquals("Ana Dela Cruz", byId.buyerName(), "Correct booking");
        Assert.assertNull(service.findByIdTimed("B-9999").value(), "Missing ID returns null");

        // REQ-036: sorting bookings (both algorithms, both directions)
        List<Booking> byTotalMergeAsc = service.sortTimed(service.allBookings(), BookingSortField.TOTAL, SortDirection.ASC, SortAlgorithm.MERGE).value();
        List<Booking> byTotalInsAsc = service.sortTimed(service.allBookings(), BookingSortField.TOTAL, SortDirection.ASC, SortAlgorithm.INSERTION).value();
        Assert.assertEquals(byTotalMergeAsc.size(), byTotalInsAsc.size(), "Same count");
        for (int i = 1; i < byTotalMergeAsc.size(); i++) {
            Assert.assertTrue(byTotalMergeAsc.get(i - 1).total().compareTo(byTotalMergeAsc.get(i).total()) <= 0, "Total asc order");
            Assert.assertEquals(byTotalMergeAsc.get(i).total(), byTotalInsAsc.get(i).total(), "Merge and Insertion agree");
        }
        List<Booking> byNameDesc = service.sortTimed(service.allBookings(), BookingSortField.BUYER_NAME, SortDirection.DESC, SortAlgorithm.INSERTION).value();
        Assert.assertTrue(byNameDesc.get(0).buyerName().compareToIgnoreCase(byNameDesc.get(byNameDesc.size() - 1).buyerName()) >= 0, "Buyer desc");

        // Plot sorting
        List<Plot> plotsBySection = service.sortPlotsTimed(service.allPlots(), PlotSortField.SECTION, SortDirection.ASC, SortAlgorithm.MERGE).value();
        Assert.assertEquals("FAMT", plotsBySection.get(0).sectionId(), "First section alphabetically is FAMT");

        // REQ-033: Add, Update, Cancel, Delete, and Plot Status guard
        Booking added = service.addBooking("QUIE-R3-08", "Dina Lopez", "09175551234", "To be determined",
                Headstone.BRONZE_PLAQUE, "", List.of(), BookingStatus.APPROVED);
        Assert.assertEquals(PlotStatus.RESERVED, state.findPlot("QUIE-R3-08").status(), "Approved add sets plot Reserved");

        // Refuses setting booked plot to Available
        Assert.assertThrows(ValidationException.class,
                () -> service.updatePlotStatus("QUIE-R3-08", PlotStatus.AVAILABLE),
                "Cannot set booked plot to Available");

        // Updating booking to Occupied updates plot to Occupied
        Booking updated = service.updateBooking(added.id(), "Dina Lopez", "09175551234", "Lolo Tomas",
                Headstone.MARBLE, "Peaceful rest", List.of(AddOn.TOMB_BURGER), BookingStatus.OCCUPIED);
        Assert.assertEquals(PlotStatus.OCCUPIED, state.findPlot("QUIE-R3-08").status(), "Occupied booking sets plot Occupied");
        Assert.assertEquals("Lolo Tomas", updated.occupantName(), "Occupant updated");

        // Cancelling a SUNR booking reports waitlistWaiting == true!
        CancellationResult sunrCancel = service.cancelBooking("B-0030");
        Assert.assertEquals(PlotStatus.AVAILABLE, state.findPlot("SUNR-R2-03").status(), "Cancelled booking frees plot");
        Assert.assertTrue(sunrCancel.waitlistWaiting(), "SUNR has waitlist waiting");

        // Deleting a booking removes it and frees its plot
        service.deleteBooking(added.id());
        Assert.assertNull(service.findByIdTimed(added.id()).value(), "Deleted booking removed");
        Assert.assertEquals(PlotStatus.AVAILABLE, state.findPlot("QUIE-R3-08").status(), "Deleted active booking frees plot");

        // Direct plot status edit on unbooked plot succeeds
        service.updatePlotStatus("QUIE-R3-08", PlotStatus.OCCUPIED);
        Assert.assertEquals(PlotStatus.OCCUPIED, state.findPlot("QUIE-R3-08").status(), "Unbooked plot marked Occupied directly");

        // Microsecond timing uses µs symbol
        Assert.assertEquals("441.3 \u00B5s", new TimedResult<>(null, "Test", 441_300L).formattedDuration(),
                "Microsecond timing formats with µs");
    }
}
