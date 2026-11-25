package jollibye.domain;

public enum ActivityAction {
    ADD("Add"),
    UPDATE("Update"),
    DELETE("Delete"),
    APPROVE("Approve"),
    CANCEL("Cancel"),
    PLOT_UPDATE("Plot Update"),
    WAITLIST_JOIN("Waitlist Join"),
    WAITLIST_OFFER("Waitlist Offer");

    private final String displayName;

    ActivityAction(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    public static ActivityAction fromString(String value) {
        for (ActivityAction action : values()) {
            if (action.name().equalsIgnoreCase(value) || action.displayName.equalsIgnoreCase(value)) {
                return action;
            }
        }
        throw new ValidationException("action", "Unknown activity action: " + value);
    }

    @Override
    public String toString() {
        return displayName;
    }
}
