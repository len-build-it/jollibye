package jollibye.domain;

public enum PlotStatus {
    AVAILABLE("Available"),
    RESERVED("Reserved"),
    OCCUPIED("Occupied");

    private final String displayName;

    PlotStatus(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    public static PlotStatus fromString(String value) {
        for (PlotStatus status : values()) {
            if (status.name().equalsIgnoreCase(value) || status.displayName.equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new ValidationException("status", "Unknown plot status: " + value);
    }

    @Override
    public String toString() {
        return displayName;
    }
}
