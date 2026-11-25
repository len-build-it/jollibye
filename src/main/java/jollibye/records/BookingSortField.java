package jollibye.records;

public enum BookingSortField {
    BUYER_NAME("Buyer Name"),
    OCCUPANT_NAME("Occupant Name"),
    TOTAL("Total Price"),
    DATE("Date Created"),
    STATUS("Status"),
    ID("Booking ID");

    private final String displayName;

    BookingSortField(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
