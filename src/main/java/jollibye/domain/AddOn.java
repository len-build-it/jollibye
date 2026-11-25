package jollibye.domain;

public enum AddOn {
    JOLLY_SPOOK_GHETTI("Jolly Spook-ghetti", "Flowers", Money.ofPesos(3_500)),
    REST_IN_PEACH_MANGO_PIE("Rest in Peach Mango Pie", "Candle set", Money.ofPesos(1_200)),
    BURIAL_STEAK("Burial Steak", "Lifetime lawn care", Money.ofPesos(15_000)),
    TOMB_BURGER("Tomb-burger", "Photo plate", Money.ofPesos(4_800)),
    COFFINJOY_BUCKET("Coffinjoy Bucket", "Family visit bench", Money.ofPesos(8_000));

    private final String displayName;
    private final String description;
    private final Money price;

    AddOn(String displayName, String description, Money price) {
        this.displayName = displayName;
        this.description = description;
        this.price = price;
    }

    public String displayName() {
        return displayName;
    }

    public String description() {
        return description;
    }

    public Money price() {
        return price;
    }

    public static AddOn fromString(String value) {
        for (AddOn item : values()) {
            if (item.name().equalsIgnoreCase(value) || item.displayName.equalsIgnoreCase(value)) {
                return item;
            }
        }
        throw new ValidationException("addOns", "Unknown add-on: " + value);
    }

    @Override
    public String toString() {
        return displayName + " - " + description + " (" + price.format() + ")";
    }
}
