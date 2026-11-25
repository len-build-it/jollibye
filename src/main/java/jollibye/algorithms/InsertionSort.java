package jollibye.algorithms;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Hand-written Insertion Sort (stable, non-mutating).
 * Builds a sorted prefix one element at a time by shifting larger elements right.
 * Shifts only while compare(sorted, key) > 0, keeping equal items in their original order.
 * Time complexity: O(n^2) worst and average case, O(n) best case on already-sorted input.
 * Space complexity: O(n) for the returned copy (O(1) working space during the sort).
 */
public final class InsertionSort {
    private InsertionSort() {
    }

    public static <T> List<T> sort(List<T> items, Comparator<? super T> comparator) {
        Objects.requireNonNull(items, "items must not be null");
        Objects.requireNonNull(comparator, "comparator must not be null");
        List<T> result = new ArrayList<>(items);
        for (int i = 1; i < result.size(); i++) {
            T key = result.get(i);
            int j = i - 1;
            while (j >= 0 && comparator.compare(result.get(j), key) > 0) {
                result.set(j + 1, result.get(j));
                j--;
            }
            result.set(j + 1, key);
        }
        return result;
    }
}
