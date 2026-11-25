package jollibye.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Recursive Family Meal Deal tree.
 * The lead booking is the root node, and each subsequent plot in row order is linked as its child.
 *
 * Recursion explanation (for presentation):
 * - Base case: when node.next() is null (the last plot in the chain), totalPrice returns node.booking().total()
 *   and plotCount returns 1.
 * - Recursive step: totalPrice returns node.booking().total().add(sumPrice(node.next())),
 *   and plotCount returns 1 + countPlots(node.next()).
 */
public final class FamilyBundle {
    private final BundleNode root;

    private FamilyBundle(BundleNode root) {
        this.root = root;
    }

    public static FamilyBundle fromBookings(List<Booking> bookings) {
        if (bookings == null || bookings.isEmpty()) {
            throw new ValidationException("plots", "A family bundle requires at least one booking.");
        }
        return new FamilyBundle(buildChain(bookings, 0));
    }

    private static BundleNode buildChain(List<Booking> bookings, int index) {
        if (index == bookings.size() - 1) {
            return new BundleNode(bookings.get(index), null);
        }
        return new BundleNode(bookings.get(index), buildChain(bookings, index + 1));
    }

    public BundleNode root() {
        return root;
    }

    public String bundleId() {
        return root.booking().bundleId().isEmpty() ? root.booking().id() : root.booking().bundleId();
    }

    public Money totalPrice() {
        return sumPrice(root);
    }

    private static Money sumPrice(BundleNode node) {
        if (node.next() == null) {
            return node.booking().total();
        }
        return node.booking().total().add(sumPrice(node.next()));
    }

    public int plotCount() {
        return countPlots(root);
    }

    private static int countPlots(BundleNode node) {
        if (node.next() == null) {
            return 1;
        }
        return 1 + countPlots(node.next());
    }

    public List<Booking> bookings() {
        List<Booking> out = new ArrayList<>();
        collect(root, out);
        return List.copyOf(out);
    }

    private static void collect(BundleNode node, List<Booking> out) {
        if (node == null) {
            return;
        }
        out.add(node.booking());
        collect(node.next(), out);
    }
}
