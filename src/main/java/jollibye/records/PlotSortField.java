package jollibye.records;

public enum PlotSortField {
    ID("Plot ID"),
    SECTION("Section"),
    STATUS("Status");

    private final String displayName;

    PlotSortField(String displayName) {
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
