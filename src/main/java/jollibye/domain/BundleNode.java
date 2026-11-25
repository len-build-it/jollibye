package jollibye.domain;

import java.util.Objects;

/**
 * One node in the Family Meal Deal chain tree.
 * The lead booking is the root; each next plot in row order is the child (next) of the one before it.
 */
public final class BundleNode {
    private final Booking booking;
    private final BundleNode next;

    public BundleNode(Booking booking, BundleNode next) {
        this.booking = Objects.requireNonNull(booking, "booking must not be null");
        this.next = next;
    }

    public Booking booking() {
        return booking;
    }

    public BundleNode next() {
        return next;
    }
}
