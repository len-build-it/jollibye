package jollibye.domain;

import java.time.LocalDateTime;
import java.util.Objects;

public record ActivityEntry(
        String id,
        ActivityAction action,
        String description,
        LocalDateTime timestamp,
        RecordType recordType,
        String beforeSnapshot,
        String afterSnapshot
) {
    public ActivityEntry {
        id = Validator.requireText("activityId", id);
        Objects.requireNonNull(action, "action must not be null");
        description = Validator.requireText("description", description);
        Objects.requireNonNull(timestamp, "timestamp must not be null");
        Objects.requireNonNull(recordType, "recordType must not be null");
        beforeSnapshot = beforeSnapshot == null ? "" : beforeSnapshot;
        afterSnapshot = afterSnapshot == null ? "" : afterSnapshot;
    }
}
