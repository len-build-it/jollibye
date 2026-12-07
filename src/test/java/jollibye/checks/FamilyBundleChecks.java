package jollibye.checks;

import jollibye.domain.AddOn;
import jollibye.domain.Booking;
import jollibye.domain.BookingStatus;
import jollibye.domain.Catalog;
import jollibye.domain.FamilyBundle;
import jollibye.domain.Headstone;
import jollibye.domain.Money;
import jollibye.domain.ValidationException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class FamilyBundleChecks implements Check {
    @Override
    public String name() {
        return "FamilyBundleChecks";
    }

    @Override
    public void run() {
        Assert.assertThrows(ValidationException.class, () -> FamilyBundle.fromBookings(List.of()), "Empty bundle rejected");

        // 1 plot (base case)
        Booking one = makeBooking("B-0001", "FAMT-R1-01", "B-0001", false);
        FamilyBundle single = FamilyBundle.fromBookings(List.of(one));
        Assert.assertEquals(1, single.plotCount(), "1-plot count");
        Assert.assertEquals(one.total(), single.totalPrice(), "1-plot total");
        Assert.assertEquals(List.of(one), single.bookings(), "1-plot chain holds only the lead booking");

        // 3 plots with 10% discount on section base price (140,000 -> 126,000 + 18,000 Granite = 144,000 each)
        List<Booking> threeBookings = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            threeBookings.add(makeBooking("B-001" + i, "FAMT-R1-0" + i, "B-0011", true));
        }
        FamilyBundle three = FamilyBundle.fromBookings(threeBookings);
        Assert.assertEquals(3, three.plotCount(), "3-plot count");
        Assert.assertEquals(Money.ofPesos(432_000), three.totalPrice(), "3-plot recursive total with discount");
        Assert.assertEquals("B-0011", three.bundleId(), "Bundle ID matches lead booking");

        // 6 plots with 10% discount
        List<Booking> sixBookings = new ArrayList<>();
        for (int i = 1; i <= 6; i++) {
            sixBookings.add(makeBooking("B-002" + i, "FAMT-R2-0" + i, "B-0021", true));
        }
        FamilyBundle six = FamilyBundle.fromBookings(sixBookings);
        Assert.assertEquals(6, six.plotCount(), "6-plot count");
        Assert.assertEquals(Money.ofPesos(864_000), six.totalPrice(), "6-plot recursive total");
        Assert.assertEquals(6, six.bookings().size(), "6 bookings collected recursively");
    }

    private static Booking makeBooking(String id, String plotId, String bundleId, boolean discount) {
        Money total = Catalog.calculateBookingTotal(Money.ofPesos(140_000), Headstone.GRANITE, List.<AddOn>of(), discount);
        return new Booking(id, plotId, "Santos Family", "09171234567", "To be determined",
                Headstone.GRANITE, "Together forever", List.of(), total,
                BookingStatus.PENDING, LocalDateTime.of(2026, 11, 25, 10, 0), bundleId);
    }
}
