package jollibye.domain;

public enum BookingStatus {
    PENDING("Pending"),
    APPROVED("Approved"),
    OCCUPIED("Occupied"),
    CANCELLED("Cancelled");

    private final String displayName;

    BookingStatus(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    public boolean canTransitionTo(BookingStatus next) {
        if (next == null) {
            return false;
        }
        return switch (this) {
            case PENDING -> next == APPROVED || next == CANCELLED;
            case APPROVED -> next == OCCUPIED || next == CANCELLED;
            case OCCUPIED, CANCELLED -> false;
        };
    }

    public boolean isActive() {
        return this == PENDING || this == APPROVED || this == OCCUPIED;
    }

    public PlotStatus correspondingPlotStatus() {
        return switch (this) {
            case PENDING, APPROVED -> PlotStatus.RESERVED;
            case OCCUPIED -> PlotStatus.OCCUPIED;
            case CANCELLED -> PlotStatus.AVAILABLE;
        };
    }

    public static BookingStatus fromString(String value) {
        for (BookingStatus status : values()) {
            if (status.name().equalsIgnoreCase(value) || status.displayName.equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new ValidationException("status", "Unknown booking status: " + value);
    }

    @Override
    public String toString() {
        return displayName;
    }
}
