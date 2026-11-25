package jollibye.ui.staff;

public enum StaffSection {
    DASHBOARD("Dashboard"),
    BOOKINGS("Bookings"),
    PLOTS("Plots"),
    PENDING("Pending Approvals"),
    WAITLISTS("Waitlists"),
    ACTIVITY("Activity Log");

    private final String label;

    StaffSection(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
