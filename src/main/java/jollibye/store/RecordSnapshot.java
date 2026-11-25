package jollibye.store;

import jollibye.domain.AddOn;
import jollibye.domain.Booking;
import jollibye.domain.BookingStatus;
import jollibye.domain.Headstone;
import jollibye.domain.Money;
import jollibye.domain.Plot;
import jollibye.domain.PlotStatus;
import jollibye.domain.Validator;
import jollibye.domain.WaitlistEntry;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Shared record serializer/deserializer for both pipe-delimited text files
 * and unit-separator activity undo snapshots.
 */
public final class RecordSnapshot {
    public static final String FILE_SEP = "|";
    public static final String SNAP_SEP = String.valueOf(Validator.UNIT_SEPARATOR);

    private RecordSnapshot() {
    }

    public static String encodePlot(Plot plot, String sep) {
        return String.join(sep,
                plot.id(),
                plot.sectionId(),
                Integer.toString(plot.row()),
                Integer.toString(plot.position()),
                plot.status().name()
        );
    }

    public static Plot decodePlot(String text, String sep) {
        String[] parts = splitExact(text, sep, 5);
        return new Plot(
                parts[0],
                parts[1],
                Integer.parseInt(parts[2]),
                Integer.parseInt(parts[3]),
                PlotStatus.fromString(parts[4])
        );
    }

    public static String encodeBooking(Booking booking, String sep) {
        StringBuilder addOns = new StringBuilder();
        for (int i = 0; i < booking.addOns().size(); i++) {
            if (i > 0) {
                addOns.append(',');
            }
            addOns.append(booking.addOns().get(i).name());
        }
        return String.join(sep,
                booking.id(),
                booking.plotId(),
                booking.buyerName(),
                booking.contactNumber(),
                booking.occupantName(),
                booking.headstone().name(),
                booking.epitaph(),
                addOns.toString(),
                Long.toString(booking.total().centavos()),
                booking.status().name(),
                booking.createdAt().toString(),
                booking.bundleId()
        );
    }

    public static Booking decodeBooking(String text, String sep) {
        String[] parts = splitExact(text, sep, 12);
        List<AddOn> addOns = new ArrayList<>();
        if (!parts[7].isEmpty()) {
            for (String token : parts[7].split(",")) {
                if (!token.isEmpty()) {
                    addOns.add(AddOn.fromString(token));
                }
            }
        }
        return new Booking(
                parts[0],
                parts[1],
                parts[2],
                parts[3],
                parts[4],
                Headstone.fromString(parts[5]),
                parts[6],
                addOns,
                Money.ofCentavos(Long.parseLong(parts[8])),
                BookingStatus.fromString(parts[9]),
                LocalDateTime.parse(parts[10]),
                parts[11]
        );
    }

    public static String encodeWaitlist(WaitlistEntry entry, String sep) {
        return String.join(sep,
                entry.id(),
                entry.sectionId(),
                entry.customerName(),
                entry.contactNumber(),
                entry.joinedAt().toString()
        );
    }

    public static WaitlistEntry decodeWaitlist(String text, String sep) {
        String[] parts = splitExact(text, sep, 5);
        return new WaitlistEntry(
                parts[0],
                parts[1],
                parts[2],
                parts[3],
                LocalDateTime.parse(parts[4])
        );
    }

    public static String[] splitExact(String text, String sep, int expectedCount) {
        String regex = sep.equals("|") ? "\\|" : java.util.regex.Pattern.quote(sep);
        String[] parts = text.split(regex, -1);
        if (parts.length != expectedCount) {
            throw new IllegalArgumentException("Expected " + expectedCount + " fields, got " + parts.length);
        }
        return parts;
    }
}
