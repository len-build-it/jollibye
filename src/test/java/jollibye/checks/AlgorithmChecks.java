package jollibye.checks;

import jollibye.algorithms.BinarySearch;
import jollibye.algorithms.InsertionSort;
import jollibye.algorithms.LinearSearch;
import jollibye.algorithms.MergeSort;
import jollibye.algorithms.SortAlgorithm;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class AlgorithmChecks implements Check {
    private record Tagged(int key, String tag) {
    }

    @Override
    public String name() {
        return "AlgorithmChecks";
    }

    @Override
    public void run() {
        checkLinearSearch();
        checkBinarySearch();
        checkSortAlgorithm(SortAlgorithm.MERGE);
        checkSortAlgorithm(SortAlgorithm.INSERTION);
        checkDirectMergeAndInsertion();
    }

    private static void checkLinearSearch() {
        Assert.assertEquals(List.of(), LinearSearch.findAll(List.<String>of(), s -> true), "Empty findAll");
        Assert.assertEquals(-1, LinearSearch.findFirst(List.<String>of(), s -> true), "Empty findFirst");

        List<String> one = List.of("solo");
        Assert.assertEquals(List.of("solo"), LinearSearch.findAll(one, s -> s.equals("solo")), "Single match");
        Assert.assertEquals(0, LinearSearch.findFirst(one, s -> s.equals("solo")), "Single index");
        Assert.assertEquals(-1, LinearSearch.findFirst(one, s -> s.equals("nope")), "Single miss");

        List<String> names = List.of("Ana", "Ben", "Cara", "Ana", "Dan");
        Assert.assertEquals(List.of("Ana", "Ana"), LinearSearch.findAll(names, s -> s.equals("Ana")), "Duplicates order");
        Assert.assertEquals(0, LinearSearch.findFirst(names, s -> s.equals("Ana")), "First position");
        Assert.assertEquals(4, LinearSearch.findFirst(names, s -> s.equals("Dan")), "Last position");
        Assert.assertEquals(-1, LinearSearch.findFirst(names, s -> s.equals("Zoe")), "Not found");
    }

    private static void checkBinarySearch() {
        Comparator<String> asc = Comparator.naturalOrder();
        Assert.assertEquals(-1, BinarySearch.indexOf(List.of(), "A", asc), "Empty binary search");
        Assert.assertEquals(-1, BinarySearch.indexOfRecursive(List.of(), "A", asc), "Empty recursive binary search");

        List<String> one = List.of("B-0001");
        Assert.assertEquals(0, BinarySearch.indexOf(one, "B-0001", asc), "One item found");
        Assert.assertEquals(-1, BinarySearch.indexOf(one, "B-0002", asc), "One item miss");
        Assert.assertEquals(0, BinarySearch.indexOfRecursive(one, "B-0001", asc), "One item recursive found");

        List<String> ids = List.of("B-0001", "B-0005", "B-0010", "B-0020", "B-0042");
        Assert.assertEquals(0, BinarySearch.indexOf(ids, "B-0001", asc), "First item");
        Assert.assertEquals(2, BinarySearch.indexOf(ids, "B-0010", asc), "Middle item");
        Assert.assertEquals(4, BinarySearch.indexOf(ids, "B-0042", asc), "Last item");
        Assert.assertEquals(-1, BinarySearch.indexOf(ids, "B-0000", asc), "Before first");
        Assert.assertEquals(-1, BinarySearch.indexOf(ids, "B-0015", asc), "Between items");
        Assert.assertEquals(-1, BinarySearch.indexOf(ids, "B-9999", asc), "After last");

        for (String id : ids) {
            Assert.assertEquals(
                    BinarySearch.indexOf(ids, id, asc),
                    BinarySearch.indexOfRecursive(ids, id, asc),
                    "Recursive matches iterative for " + id
            );
        }
        Assert.assertEquals(-1, BinarySearch.indexOfRecursive(ids, "B-0015", asc), "Recursive miss");

        List<Integer> descList = List.of(50, 40, 30, 20, 10);
        Comparator<Integer> desc = Comparator.reverseOrder();
        Assert.assertEquals(0, BinarySearch.indexOf(descList, 50, desc), "Desc first");
        Assert.assertEquals(4, BinarySearch.indexOf(descList, 10, desc), "Desc last");
        Assert.assertEquals(-1, BinarySearch.indexOf(descList, 25, desc), "Desc miss");
    }

    private static void checkSortAlgorithm(SortAlgorithm algo) {
        Comparator<Integer> asc = Comparator.naturalOrder();
        Comparator<Integer> desc = Comparator.reverseOrder();

        Assert.assertEquals(List.of(), algo.sort(List.<Integer>of(), asc), algo + " empty");
        Assert.assertEquals(List.of(7), algo.sort(List.of(7), asc), algo + " one item");

        List<Integer> sorted = List.of(1, 2, 3, 4, 5);
        Assert.assertEquals(sorted, algo.sort(sorted, asc), algo + " already sorted");

        List<Integer> reverse = new ArrayList<>(List.of(5, 4, 3, 2, 1));
        List<Integer> copyBefore = List.copyOf(reverse);
        Assert.assertEquals(List.of(1, 2, 3, 4, 5), algo.sort(reverse, asc), algo + " reverse sorted");
        Assert.assertEquals(copyBefore, reverse, algo + " must not mutate input");

        Assert.assertEquals(List.of(5, 4, 3, 2, 1), algo.sort(List.of(3, 1, 5, 2, 4), desc), algo + " descending");

        List<Tagged> dups = List.of(
                new Tagged(2, "first-2"),
                new Tagged(1, "first-1"),
                new Tagged(2, "second-2"),
                new Tagged(1, "second-1"),
                new Tagged(2, "third-2")
        );
        List<Tagged> stable = algo.sort(dups, Comparator.comparingInt(Tagged::key));
        Assert.assertEquals(List.of("first-1", "second-1", "first-2", "second-2", "third-2"),
                stable.stream().map(Tagged::tag).toList(),
                algo + " must be stable");
    }

    private static void checkDirectMergeAndInsertion() {
        List<String> input = List.of("Sunrise", "Hillside", "Garden", "Quiet");
        List<String> expected = List.of("Garden", "Hillside", "Quiet", "Sunrise");
        Assert.assertEquals(expected, MergeSort.sort(input, Comparator.naturalOrder()), "MergeSort direct");
        Assert.assertEquals(expected, InsertionSort.sort(input, Comparator.naturalOrder()), "InsertionSort direct");
    }
}
