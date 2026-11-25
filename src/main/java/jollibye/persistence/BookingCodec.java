package jollibye.persistence;

import jollibye.domain.Booking;
import jollibye.store.RecordSnapshot;

public final class BookingCodec {
    public static final String HEADER = "#jollibye-bookings v1";

    private BookingCodec() {
    }

    public static String encode(Booking booking) {
        return RecordSnapshot.encodeBooking(booking, RecordSnapshot.FILE_SEP);
    }

    public static Booking decode(String line) {
        return RecordSnapshot.decodeBooking(line, RecordSnapshot.FILE_SEP);
    }
}
