package jollibye.algorithms;

import java.util.Comparator;
import java.util.List;

/**
 * Selector for the two hand-written sorting algorithms required by the course brief.
 * Delegates to MergeSort (O(n log n) recursive) or InsertionSort (O(n^2) / O(n) nearly sorted).
 */
public enum SortAlgorithm {
    MERGE("Merge Sort"),
    INSERTION("Insertion Sort");

    private final String displayName;

    SortAlgorithm(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    public <T> List<T> sort(List<T> items, Comparator<? super T> comparator) {
        return switch (this) {
            case MERGE -> MergeSort.sort(items, comparator);
            case INSERTION -> InsertionSort.sort(items, comparator);
        };
    }

    @Override
    public String toString() {
        return displayName;
    }
}
