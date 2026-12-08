package jollibye.algorithms;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Hand-written Binary Search: iterative indexOf (Find Booking by ID) and recursive indexOfRecursive (Find Plot by ID).
 * Requires the input list to be sorted according to the supplied Comparator.
 * Repeatedly compares the target key with the middle element and discards half of the range.
 * Time complexity: O(log n) worst and average case, O(1) best case.
 * Space complexity: O(1) iterative, O(log n) call stack for the recursive variant.
 */
public final class BinarySearch {
    private BinarySearch() {
    }

    public static <T> int indexOf(List<T> sortedItems, T key, Comparator<? super T> comparator) {
        Objects.requireNonNull(sortedItems, "sortedItems must not be null");
        Objects.requireNonNull(comparator, "comparator must not be null");
        int low = 0;
        int high = sortedItems.size() - 1;
        while (low <= high) {
            int mid = low + ((high - low) >>> 1);
            int cmp = comparator.compare(sortedItems.get(mid), key);
            if (cmp == 0) {
                return mid;
            }
            if (cmp < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return -1;
    }

    public static <T> int indexOfRecursive(List<T> sortedItems, T key, Comparator<? super T> comparator) {
        Objects.requireNonNull(sortedItems, "sortedItems must not be null");
        Objects.requireNonNull(comparator, "comparator must not be null");
        return searchRange(sortedItems, key, comparator, 0, sortedItems.size() - 1);
    }

    private static <T> int searchRange(List<T> items, T key, Comparator<? super T> comparator, int low, int high) {
        if (low > high) {
            return -1;
        }
        int mid = low + ((high - low) >>> 1);
        int cmp = comparator.compare(items.get(mid), key);
        if (cmp == 0) {
            return mid;
        }
        if (cmp < 0) {
            return searchRange(items, key, comparator, mid + 1, high);
        }
        return searchRange(items, key, comparator, low, mid - 1);
    }
}
