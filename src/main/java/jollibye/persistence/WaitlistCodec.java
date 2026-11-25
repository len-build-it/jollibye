package jollibye.persistence;

import jollibye.domain.WaitlistEntry;
import jollibye.store.RecordSnapshot;

public final class WaitlistCodec {
    public static final String HEADER = "#jollibye-waitlist v1";

    private WaitlistCodec() {
    }

    public static String encode(WaitlistEntry entry) {
        return RecordSnapshot.encodeWaitlist(entry, RecordSnapshot.FILE_SEP);
    }

    public static WaitlistEntry decode(String line) {
        return RecordSnapshot.decodeWaitlist(line, RecordSnapshot.FILE_SEP);
    }
}
