package jollibye.checks;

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
import jollibye.domain.WaitlistEntry;

import java.time.LocalDateTime;
import java.util.List;

public final class DomainChecks implements Check {
    @Override
    public String name() {
        return "DomainChecks";
    }

    @Override
    public void run() {
        checkMoney();
        checkStatusesAndTransitions();
        checkCatalog();
        checkEntities();
    }

    private static void checkMoney() {
        Money base = Money.ofPesos(185_000);
        Assert.assertEquals(18_500_000L, base.centavos(), "Centavos conversion");
        Assert.assertEquals("\u20B1185,000.00", base.format(), "Formatted peso string");
        Assert.assertEquals("\u20B10.05", Money.ofCentavos(5).format(), "Small centavos format");
        Assert.assertEquals(Money.ofPesos(203_000), base.add(Money.ofPesos(18_000)), "Money add");
        Assert.assertEquals(Money.ofPesos(555_000), base.multiply(3), "Money multiply");
        Assert.assertEquals(Money.ofPesos(166_500), base.discountPercent(10), "10% discount");
        Assert.assertThrows(ValidationException.class, () -> Money.ofCentavos(-1), "Negative centavos rejected");
        Assert.assertThrows(ValidationException.class, () -> Money.ofPesos(-100), "Negative pesos rejected");
    }

    private static void checkStatusesAndTransitions() {
        Assert.assertEquals(3, PlotStatus.values().length, "Three plot statuses");
        Assert.assertEquals(4, BookingStatus.values().length, "Four booking statuses");

        Assert.assertTrue(BookingStatus.PENDING.canTransitionTo(BookingStatus.APPROVED), "Pending -> Approved");
        Assert.assertTrue(BookingStatus.PENDING.canTransitionTo(BookingStatus.CANCELLED), "Pending -> Cancelled");
        Assert.assertFalse(BookingStatus.PENDING.canTransitionTo(BookingStatus.OCCUPIED), "Pending cannot jump to Occupied");

        Assert.assertTrue(BookingStatus.APPROVED.canTransitionTo(BookingStatus.OCCUPIED), "Approved -> Occupied");
        Assert.assertTrue(BookingStatus.APPROVED.canTransitionTo(BookingStatus.CANCELLED), "Approved -> Cancelled");
        Assert.assertFalse(BookingStatus.APPROVED.canTransitionTo(BookingStatus.PENDING), "Approved cannot return to Pending");

        for (BookingStatus target : BookingStatus.values()) {
            Assert.assertFalse(BookingStatus.OCCUPIED.canTransitionTo(target), "Nothing leaves Occupied");
            Assert.assertFalse(BookingStatus.CANCELLED.canTransitionTo(target), "Nothing leaves Cancelled");
        }

        Booking b = sampleBooking(BookingStatus.PENDING);
        Booking approved = b.transitionTo(BookingStatus.APPROVED);
        Assert.assertEquals(BookingStatus.APPROVED, approved.status(), "Transitioned to Approved");
        Booking occupied = approved.transitionTo(BookingStatus.OCCUPIED);
        Assert.assertEquals(BookingStatus.OCCUPIED, occupied.status(), "Transitioned to Occupied");

        Assert.assertThrows(ValidationException.class, () -> occupied.transitionTo(BookingStatus.CANCELLED), "Occupied cannot cancel");
        Booking cancelled = b.transitionTo(BookingStatus.CANCELLED);
        Assert.assertThrows(ValidationException.class, () -> cancelled.transitionTo(BookingStatus.APPROVED), "Cancelled cannot approve");
    }

    private static void checkCatalog() {
        Assert.assertEquals(3, Catalog.headstones().size(), "Three headstones");
        Assert.assertEquals(5, Catalog.addOns().size(), "Five add-ons");

        Money total = Catalog.calculateBookingTotal(
                Money.ofPesos(185_000),
                Headstone.GRANITE,
                List.of(AddOn.JOLLY_SPOOK_GHETTI, AddOn.REST_IN_PEACH_MANGO_PIE),
                false
        );
        Assert.assertEquals(Money.ofPesos(207_700), total, "Standard total");

        Money discounted = Catalog.calculateBookingTotal(
                Money.ofPesos(140_000),
                Headstone.BRONZE_PLAQUE,
                List.of(AddOn.COFFINJOY_BUCKET),
                true
        );
        // 140,000 * 0.9 = 126,000 + 12,000 + 8,000 = 146,000
        Assert.assertEquals(Money.ofPesos(146_000), discounted, "Discounted family deal total");
    }

    private static void checkEntities() {
        Section s = new Section("HILL", "Premium Hillside", Money.ofPesos(185_000));
        Assert.assertEquals("HILL", s.id(), "Section id");

        Plot p = new Plot(Plot.formatId("HILL", 2, 7), "HILL", 2, 7, PlotStatus.AVAILABLE);
        Assert.assertEquals("HILL-R2-07", p.id(), "Plot id formatting D-22");
        Plot copy = p.copy();
        p.setStatus(PlotStatus.RESERVED);
        Assert.assertEquals(PlotStatus.AVAILABLE, copy.status(), "Plot copy is independent");

        WaitlistEntry w = new WaitlistEntry("W-0001", "SUNR", "Pedro Reyes", "0917 123 4567", LocalDateTime.of(2026, 11, 25, 10, 0));
        Assert.assertEquals("09171234567", w.contactNumber(), "Waitlist phone normalized");

        ActivityEntry a = new ActivityEntry("A-0001", ActivityAction.ADD, "Added booking",
                LocalDateTime.of(2026, 11, 25, 10, 0), RecordType.BOOKING, "", "after");
        Assert.assertEquals("", a.beforeSnapshot(), "Empty before snapshot");
    }

    private static Booking sampleBooking(BookingStatus status) {
        return new Booking(
                "B-0001", "HILL-R2-07", "Ana Dela Cruz", "0917 555 0101", "Juan Dela Cruz",
                Headstone.GRANITE, "Forever in our hearts", List.of(AddOn.JOLLY_SPOOK_GHETTI),
                Money.ofPesos(206_500), status, LocalDateTime.of(2026, 11, 25, 10, 0), ""
        );
    }
}
