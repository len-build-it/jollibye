package jollibye.domain;

public enum Headstone {
    GRANITE("Granite", Money.ofPesos(18_000)),
    MARBLE("Marble", Money.ofPesos(25_000)),
    BRONZE_PLAQUE("Bronze plaque", Money.ofPesos(12_000));

    private final String displayName;
    private final Money price;

    Headstone(String displayName, Money price) {
        this.displayName = displayName;
        this.price = price;
    }

    public String displayName() {
        return displayName;
    }

    public Money price() {
        return price;
    }

    public static Headstone fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new ValidationException("headstone", "Headstone is required.");
        }
        for (Headstone item : values()) {
            if (item.name().equalsIgnoreCase(value) || item.displayName.equalsIgnoreCase(value)) {
                return item;
            }
        }
        throw new ValidationException("headstone", "Unknown headstone: " + value);
    }

    @Override
    public String toString() {
        return displayName + " (" + price.format() + ")";
    }
}
