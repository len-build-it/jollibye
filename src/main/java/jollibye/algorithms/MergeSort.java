package jollibye.algorithms;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Hand-written Recursive Merge Sort (stable, non-mutating).
 * Divides the list into two halves, recursively sorts each half, and merges them in order.
 * Ties favor the left half (<= 0), preserving the original relative order of equal items.
 * Time complexity: O(n log n) in best, average, and worst cases.
 * Space complexity: O(n) auxiliary space for the merged output lists.
 */
public final class MergeSort {
    private MergeSort() {
    }

    public static <T> List<T> sort(List<T> items, Comparator<? super T> comparator) {
        Objects.requireNonNull(items, "items must not be null");
        Objects.requireNonNull(comparator, "comparator must not be null");
        if (items.size() <= 1) {
            return new ArrayList<>(items);
        }
        int mid = items.size() / 2;
        List<T> left = sort(slice(items, 0, mid), comparator);
        List<T> right = sort(slice(items, mid, items.size()), comparator);
        return merge(left, right, comparator);
    }

    private static <T> List<T> slice(List<T> source, int from, int to) {
        List<T> copy = new ArrayList<>(to - from);
        for (int i = from; i < to; i++) {
            copy.add(source.get(i));
        }
        return copy;
    }

    private static <T> List<T> merge(List<T> left, List<T> right, Comparator<? super T> comparator) {
        List<T> merged = new ArrayList<>(left.size() + right.size());
        int i = 0;
        int j = 0;
        while (i < left.size() && j < right.size()) {
            if (comparator.compare(left.get(i), right.get(j)) <= 0) {
                merged.add(left.get(i++));
            } else {
                merged.add(right.get(j++));
            }
        }
        while (i < left.size()) {
            merged.add(left.get(i++));
        }
        while (j < right.size()) {
            merged.add(right.get(j++));
        }
        return merged;
    }
}
