package jollibye.persistence;

import jollibye.domain.ActivityEntry;
import jollibye.domain.AddOn;
import jollibye.domain.Booking;
import jollibye.domain.BookingStatus;
import jollibye.domain.Catalog;
import jollibye.domain.Headstone;
import jollibye.domain.Money;
import jollibye.domain.Plot;
import jollibye.domain.PlotStatus;
import jollibye.domain.Section;
import jollibye.domain.WaitlistEntry;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class SeedData {
    private SeedData() {
    }

    public static List<Section> sections() {
        return List.of(
                new Section("HILL", "Premium Hillside", Money.ofPesos(185_000)),
                new Section("GRDN", "Garden of Rest", Money.ofPesos(95_000)),
                new Section("SUNR", "Sunrise Lawn", Money.ofPesos(120_000)),
                new Section("FAMT", "Family Terrace", Money.ofPesos(140_000)),
                new Section("QUIE", "Quiet Corner", Money.ofPesos(65_000))
        );
    }

    public static List<Booking> bookings() {
        Map<String, Money> base = new HashMap<>();
        for (Section s : sections()) {
            base.put(s.id(), s.basePrice());
        }
        List<Booking> list = new ArrayList<>();
        LocalDateTime t = LocalDateTime.of(2026, 11, 10, 9, 0);

        // Approved and Occupied bookings across sections
        list.add(make("B-0021", "HILL-R1-01", "Roberto Santos", "09171110001", "Lola Remedios Santos",
                Headstone.MARBLE, "Forever smiling", List.of(AddOn.BURIAL_STEAK, AddOn.JOLLY_SPOOK_GHETTI),
                base.get("HILL"), BookingStatus.OCCUPIED, t.plusDays(1), "", false));
        list.add(make("B-0022", "HILL-R1-02", "Clarissa Mendoza", "09171110002", "Arturo Mendoza",
                Headstone.GRANITE, "Always remembered", List.of(AddOn.TOMB_BURGER),
                base.get("HILL"), BookingStatus.OCCUPIED, t.plusDays(2), "", false));
        list.add(make("B-0023", "HILL-R1-05", "Danilo Bautista", "09181110003", "To be determined",
                Headstone.MARBLE, "Reserved with love", List.of(AddOn.COFFINJOY_BUCKET),
                base.get("HILL"), BookingStatus.APPROVED, t.plusDays(3), "", false));

        // Garden of Rest
        list.add(make("B-0024", "GRDN-R1-01", "Marisol Aquino", "09172220004", "Ernesto Aquino",
                Headstone.GRANITE, "Resting among blooms", List.of(AddOn.JOLLY_SPOOK_GHETTI),
                base.get("GRDN"), BookingStatus.OCCUPIED, t.plusDays(4), "", false));
        list.add(make("B-0025", "GRDN-R1-02", "Jomar Villanueva", "09172220005", "Teresita Villanueva",
                Headstone.BRONZE_PLAQUE, "In peaceful slumber", List.of(AddOn.REST_IN_PEACH_MANGO_PIE),
                base.get("GRDN"), BookingStatus.OCCUPIED, t.plusDays(5), "", false));
        list.add(make("B-0026", "GRDN-R2-04", "Liza Navarro", "09172220006", "To be determined",
                Headstone.GRANITE, "", List.of(AddOn.JOLLY_SPOOK_GHETTI, AddOn.REST_IN_PEACH_MANGO_PIE),
                base.get("GRDN"), BookingStatus.APPROVED, t.plusDays(6), "", false));
        list.add(make("B-0027", "GRDN-R3-02", "Ramon Castro", "09172220007", "Victor Castro",
                Headstone.MARBLE, "Gone fishing forever", List.of(AddOn.BURIAL_STEAK),
                base.get("GRDN"), BookingStatus.OCCUPIED, t.plusDays(7), "", false));

        // Sunrise Lawn (sold out section)
        list.add(make("B-0028", "SUNR-R1-01", "Elena Flores", "09193330008", "Mateo Flores",
                Headstone.MARBLE, "Chasing the sunrise", List.of(AddOn.BURIAL_STEAK, AddOn.TOMB_BURGER),
                base.get("SUNR"), BookingStatus.OCCUPIED, t.plusDays(8), "", false));
        list.add(make("B-0029", "SUNR-R1-02", "Paulo Ramos", "09193330009", "Nelia Ramos",
                Headstone.GRANITE, "Warm light always", List.of(AddOn.JOLLY_SPOOK_GHETTI),
                base.get("SUNR"), BookingStatus.OCCUPIED, t.plusDays(9), "", false));
        list.add(make("B-0030", "SUNR-R2-03", "Grace Soriano", "09193330010", "To be determined",
                Headstone.BRONZE_PLAQUE, "Morning peace", List.of(AddOn.COFFINJOY_BUCKET),
                base.get("SUNR"), BookingStatus.APPROVED, t.plusDays(10), "", false));
        list.add(make("B-0031", "SUNR-R3-04", "Hector Lim", "09193330011", "Sonia Lim",
                Headstone.MARBLE, "Forever bright", List.of(AddOn.REST_IN_PEACH_MANGO_PIE),
                base.get("SUNR"), BookingStatus.APPROVED, t.plusDays(11), "", false));

        // Family Terrace (3-plot Family Meal Deal bundle with 10% discount)
        list.add(make("B-0032", "FAMT-R1-01", "Garcia Family", "09174440012", "Emilio Garcia",
                Headstone.GRANITE, "Together always", List.of(AddOn.COFFINJOY_BUCKET),
                base.get("FAMT"), BookingStatus.APPROVED, t.plusDays(11).plusHours(2), "B-0032", true));
        list.add(make("B-0033", "FAMT-R1-02", "Garcia Family", "09174440012", "Corazon Garcia",
                Headstone.GRANITE, "Together always", List.of(),
                base.get("FAMT"), BookingStatus.APPROVED, t.plusDays(11).plusHours(2), "B-0032", true));
        list.add(make("B-0034", "FAMT-R1-03", "Garcia Family", "09174440012", "To be determined",
                Headstone.GRANITE, "Together always", List.of(),
                base.get("FAMT"), BookingStatus.APPROVED, t.plusDays(11).plusHours(2), "B-0032", true));

        // Quiet Corner + one Cancelled booking
        list.add(make("B-0035", "QUIE-R1-01", "Nora Mercado", "09175550015", "Lito Mercado",
                Headstone.BRONZE_PLAQUE, "Finally some quiet", List.of(AddOn.REST_IN_PEACH_MANGO_PIE),
                base.get("QUIE"), BookingStatus.OCCUPIED, t.plusDays(12), "", false));
        list.add(make("B-0036", "QUIE-R2-03", "Benjie Torres", "09175550016", "To be determined",
                Headstone.BRONZE_PLAQUE, "Do not disturb", List.of(),
                base.get("QUIE"), BookingStatus.CANCELLED, t.plusDays(12).plusHours(3), "", false));

        // Signature booking B-0042 Ana Dela Cruz on HILL-R2-07
        list.add(make("B-0042", "HILL-R2-07", "Ana Dela Cruz", "09178880042", "Juan Dela Cruz",
                Headstone.MARBLE, "A service to die for, forever loved",
                List.of(AddOn.JOLLY_SPOOK_GHETTI, AddOn.BURIAL_STEAK),
                base.get("HILL"), BookingStatus.APPROVED, t.plusDays(13), "", false));

        // Three Pending bookings for the FIFO Pending Approvals queue
        list.add(make("B-0043", "HILL-R3-02", "Marco Pascual", "09189990043", "To be determined",
                Headstone.GRANITE, "Planning ahead", List.of(AddOn.TOMB_BURGER),
                base.get("HILL"), BookingStatus.PENDING, t.plusDays(14).plusHours(1), "", false));
        list.add(make("B-0044", "GRDN-R4-05", "Tricia Ocampo", "09189990044", "Dante Ocampo",
                Headstone.MARBLE, "Sweet rest", List.of(AddOn.JOLLY_SPOOK_GHETTI, AddOn.REST_IN_PEACH_MANGO_PIE),
                base.get("GRDN"), BookingStatus.PENDING, t.plusDays(14).plusHours(2), "", false));
        list.add(make("B-0045", "QUIE-R1-06", "Kevin Salazar", "09189990045", "To be determined",
                Headstone.BRONZE_PLAQUE, "Peace and quiet", List.of(AddOn.COFFINJOY_BUCKET),
                base.get("QUIE"), BookingStatus.PENDING, t.plusDays(14).plusHours(3), "", false));

        return list;
    }

    public static List<Plot> plots() {
        List<Plot> list = new ArrayList<>(176);
        addGrid(list, "HILL", 4, 10, PlotStatus.AVAILABLE);
        addGrid(list, "GRDN", 6, 10, PlotStatus.AVAILABLE);
        addGrid(list, "SUNR", 4, 9, PlotStatus.OCCUPIED); // Sold out section
        addGrid(list, "FAMT", 2, 8, PlotStatus.AVAILABLE);
        addGrid(list, "QUIE", 3, 8, PlotStatus.AVAILABLE);

        Map<String, Plot> byId = new HashMap<>();
        for (Plot plot : list) {
            byId.put(plot.id(), plot);
        }
        // Keep a few Sunrise Lawn plots Reserved and the rest Occupied (0 Available)
        for (int pos = 5; pos <= 9; pos++) {
            byId.get(Plot.formatId("SUNR", 4, pos)).setStatus(PlotStatus.RESERVED);
        }
        // Align plot statuses with all active seeded bookings
        for (Booking b : bookings()) {
            if (b.status().isActive()) {
                Plot plot = byId.get(b.plotId());
                if (plot != null) {
                    plot.setStatus(b.status().correspondingPlotStatus());
                }
            }
        }
        return list;
    }

    public static List<WaitlistEntry> waitlistEntries() {
        return List.of(
                new WaitlistEntry("W-0001", "SUNR", "Camille Reyes", "09176660001", LocalDateTime.of(2026, 11, 23, 14, 15)),
                new WaitlistEntry("W-0002", "SUNR", "Gideon Morales", "09176660002", LocalDateTime.of(2026, 11, 24, 11, 30))
        );
    }

    public static List<ActivityEntry> activityEntries() {
        return List.of();
    }

    private static void addGrid(List<Plot> list, String sectionId, int rows, int perRow, PlotStatus defaultStatus) {
        for (int r = 1; r <= rows; r++) {
            for (int p = 1; p <= perRow; p++) {
                list.add(new Plot(Plot.formatId(sectionId, r, p), sectionId, r, p, defaultStatus));
            }
        }
    }

    private static Booking make(
            String id, String plotId, String buyer, String contact, String occupant,
            Headstone headstone, String epitaph, List<AddOn> addOns,
            Money sectionBase, BookingStatus status, LocalDateTime createdAt, String bundleId, boolean discount
    ) {
        Money total = Catalog.calculateBookingTotal(sectionBase, headstone, addOns, discount);
        return new Booking(id, plotId, buyer, contact, occupant, headstone, epitaph, addOns, total, status, createdAt, bundleId);
    }
}
