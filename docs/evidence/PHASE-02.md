# Phase 2 evidence: Hand-written search and sort algorithms

Created: 2026-11-25T10:35:25+08:00
Updated: 2026-11-25T10:35:25+08:00
Phase: 2
Plan: docs/plans/IMPLEMENTATION_PLAN.md r2

## Commands and actual results

| Timestamp (+08:00) | Command | Result | Summary |
| --- | --- | --- | --- |
| 2026-11-25T10:35:14+08:00 | `.\scripts\check.ps1` | Pass (exit 0) | `ArchitectureChecks` and `AlgorithmChecks` passed (2 passed, 0 failed, zero file-size warnings). |

## Requirement coverage

| Requirement | Implementation | Verification | Status |
| --- | --- | --- | --- |
| REQ-001 (`LinearSearch.findAll` and `findFirst`) | `src/main/java/jollibye/algorithms/LinearSearch.java` | `AlgorithmChecks.checkLinearSearch` (empty, single hit/miss, duplicates order, first/last/missing) | Pass |
| REQ-002 (`BinarySearch.indexOf` iterative + `indexOfRecursive`) | `src/main/java/jollibye/algorithms/BinarySearch.java` | `AlgorithmChecks.checkBinarySearch` (empty, one item, first/middle/last, before/between/after misses, descending comparator, recursive parity) | Pass |
| REQ-003 (`MergeSort.sort` recursive, stable, non-mutating) | `src/main/java/jollibye/algorithms/MergeSort.java` | `AlgorithmChecks.checkSortAlgorithm(MERGE)` + `checkDirectMergeAndInsertion` | Pass |
| REQ-004 (`InsertionSort.sort` stable, non-mutating) | `src/main/java/jollibye/algorithms/InsertionSort.java` | `AlgorithmChecks.checkSortAlgorithm(INSERTION)` + `checkDirectMergeAndInsertion` | Pass |
| REQ-005 (no built-in sort/search calls in `jollibye.algorithms`) | `SourceScanner` + `ArchitectureChecks` | `ArchitectureChecks` scans `src/main/java` and self-checks `list.sort(...)` inside `jollibye.algorithms` | Pass |
| D-01 (`SortAlgorithm` enum for MERGE and INSERTION) | `src/main/java/jollibye/algorithms/SortAlgorithm.java` | `AlgorithmChecks.checkSortAlgorithm` | Pass |

## Diff review

- All changes trace to phase 2 tasks and REQ-001 to REQ-005.
- Zero imports from `jollibye`, `javafx`, `java.io`, or `java.nio.file` inside `jollibye.algorithms`.
- Every file has a presentation-ready header comment with time and space complexity and is well under 300 lines.

## Pending Len checks

- None for phase 2.
