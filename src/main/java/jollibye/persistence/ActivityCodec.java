package jollibye.persistence;

import jollibye.domain.ActivityAction;
import jollibye.domain.ActivityEntry;
import jollibye.domain.RecordType;
import jollibye.store.RecordSnapshot;

import java.time.LocalDateTime;

public final class ActivityCodec {
    public static final String HEADER = "#jollibye-activity v1";

    private ActivityCodec() {
    }

    public static String encode(ActivityEntry entry) {
        return String.join(RecordSnapshot.FILE_SEP,
                entry.id(),
                entry.action().name(),
                entry.description(),
                entry.timestamp().toString(),
                entry.recordType().name(),
                entry.beforeSnapshot(),
                entry.afterSnapshot()
        );
    }

    public static ActivityEntry decode(String line) {
        String[] parts = RecordSnapshot.splitExact(line, RecordSnapshot.FILE_SEP, 7);
        return new ActivityEntry(
                parts[0],
                ActivityAction.fromString(parts[1]),
                parts[2],
                LocalDateTime.parse(parts[3]),
                RecordType.fromString(parts[4]),
                parts[5],
                parts[6]
        );
    }
}
