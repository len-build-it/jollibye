package jollibye.domain;

import java.time.LocalDateTime;
import java.util.Objects;

public record WaitlistEntry(
        String id,
        String sectionId,
        String customerName,
        String contactNumber,
        LocalDateTime joinedAt
) {
    public WaitlistEntry {
        id = Validator.requireText("waitlistId", id);
        sectionId = Validator.requireText("sectionId", sectionId);
        customerName = Validator.requireText("customerName", customerName);
        contactNumber = Validator.normalizePhone("contactNumber", contactNumber);
        Objects.requireNonNull(joinedAt, "joinedAt must not be null");
    }
}
