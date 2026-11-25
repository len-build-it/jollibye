package jollibye.domain;

public enum RecordType {
    BOOKING("Booking"),
    PLOT("Plot"),
    WAITLIST("Waitlist");

    private final String displayName;

    RecordType(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    public static RecordType fromString(String value) {
        for (RecordType type : values()) {
            if (type.name().equalsIgnoreCase(value) || type.displayName.equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new ValidationException("recordType", "Unknown record type: " + value);
    }

    @Override
    public String toString() {
        return displayName;
    }
}
