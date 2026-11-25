package jollibye.ui.common;

/**
 * Single home for all Jollibye parody voice, slogans, disclaimers, and UI copy.
 * Services stay strictly plain facts; all cheerful fast-food cemetery puns live here.
 */
public final class Copy {
    public static final String BRAND_NAME = "Jollibye";
    public static final String SLOGAN = "Bida ang himlay.";
    public static final String TAGLINE = "A service to die for.";
    public static final String ATTRACT_CTA = "Dying to see you! Tap to start.";
    public static final String DISCLAIMER_SHORT =
            "Student project parody for CC 104. Not affiliated with or endorsed by any real company.";
    public static final String DISCLAIMER_FULL =
            "Jollibye is a fictional cemetery point-of-sale kiosk built as a student final project for CC 104 "
                    + "(Data Structures and Algorithms). It is an original classroom parody and is not affiliated with, "
                    + "sponsored by, or endorsed by Jollibee Foods Corporation or any real business. "
                    + "All logos, mascot art, names, phone numbers, and records are completely fictional.";

    public static final String HOME_SUBTITLE = "Freshly dug deals, served with a smile! What can we get started for you today?";
    public static final String MENU_SUBTITLE = "Pick a neighborhood on our menu board. Would you like to upsize your plot?";
    public static final String FAMILY_SUBTITLE = "Family Meal Deal: 2 to 6 plots side by side - 10% off base price for 3 or more!";
    public static final String RECEIPT_HEADER = "Order up!";
    public static final String RECEIPT_PAYMENT_NOTE = "Please pay at the front counter. Your order is waiting for staff approval.";
    public static final String WAITLIST_SUBTITLE = "This section is packed to the brim! Hop in line and we will call when a spot opens.";

    public static final String EMPTY_SEARCH = "Nothing dug up for that search! Try another name, phone, or plot ID.";
    public static final String EMPTY_PENDING = "All caught up! No orders waiting at the counter right now.";
    public static final String EMPTY_WAITLIST = "No guests waiting in line for this section right now.";
    public static final String EMPTY_ACTIVITY = "Fresh shift! No actions logged yet.";

    public static final String JOKE_RETENTION_LABEL = "Customer Retention Rate";
    public static final String JOKE_RETENTION_NOTE = "Nobody has ever left!";
    public static final String JOKE_COMPLAINTS_LABEL = "Resident Complaints";
    public static final String JOKE_COMPLAINTS_NOTE = "Dead silent satisfaction.";

    public static final String CONFIRM_LOGOUT_TITLE = "Clock out of staff mode?";
    public static final String CONFIRM_LOGOUT_BODY = "Are you sure you want to log out and return to the customer kiosk?";
    public static final String CONFIRM_EXIT_TITLE = "Close Jollibye Kiosk?";
    public static final String CONFIRM_EXIT_BODY = "All records will be saved before shutting down the kiosk. Continue?";
    public static final String CONFIRM_DELETE_TITLE = "Delete this booking?";
    public static final String CONFIRM_DELETE_BODY = "This removes the booking and frees its plot if active. You can still undo it from the Activity Log.";

    private Copy() {
    }

    public static String orderPlacedBanner(String bookingId) {
        return "Order up! Booking " + bookingId + " is waiting for approval.";
    }

    public static String familyDealBanner(String bundleId, int count) {
        return "Family Meal Deal served! " + count + " plots reserved under bundle " + bundleId + ".";
    }

    public static String waitlistJoinedBanner(String waitlistId, int position) {
        return "You are in line! Waitlist ticket " + waitlistId + " is #" + position + " in the queue.";
    }

    public static String bookingApprovedBanner(String bookingId) {
        return "Order approved! Booking " + bookingId + " is confirmed and ready.";
    }

    public static String bookingCancelledBanner(String bookingId, String plotId) {
        return "Booking " + bookingId + " cancelled. Plot " + plotId + " is back on the menu.";
    }

    public static String bookingSavedBanner(String bookingId) {
        return "Served fresh! Booking " + bookingId + " saved.";
    }

    public static String bookingDeletedBanner(String bookingId) {
        return "Cleared from the tray! Booking " + bookingId + " deleted.";
    }

    public static String plotUpdatedBanner(String plotId, String status) {
        return "Plot " + plotId + " updated to " + status + ".";
    }

    public static String undoSuccessBanner(String actionDescription) {
        return "Back from the grave! Undid: " + actionDescription;
    }

    public static String loginWelcomeBanner(String username) {
        return "Welcome to the back counter, " + username + "!";
    }
}
