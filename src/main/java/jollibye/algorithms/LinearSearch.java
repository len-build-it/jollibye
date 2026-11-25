package jollibye.algorithms;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * Hand-written Linear Search.
 * Checks each element from index 0 to n - 1 against a predicate.
 * Works on any list (sorted or unsorted).
 * Time complexity: O(n) worst and average case, O(1) best case for findFirst.
 * Space complexity: O(1) extra space for findFirst; O(k) for findAll with k matches.
 */
public final class LinearSearch {
    private LinearSearch() {
    }

    public static <T> List<T> findAll(List<T> items, Predicate<T> predicate) {
        Objects.requireNonNull(items, "items must not be null");
        Objects.requireNonNull(predicate, "predicate must not be null");
        List<T> matches = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            T item = items.get(i);
            if (predicate.test(item)) {
                matches.add(item);
            }
        }
        return matches;
    }

    public static <T> int findFirst(List<T> items, Predicate<T> predicate) {
        Objects.requireNonNull(items, "items must not be null");
        Objects.requireNonNull(predicate, "predicate must not be null");
        for (int i = 0; i < items.size(); i++) {
            if (predicate.test(items.get(i))) {
                return i;
            }
        }
        return -1;
    }
}
