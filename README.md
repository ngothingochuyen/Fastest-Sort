# Fastest-Sort
1. Algorithm Selection

QuickSort – Parallelized is chosen as the core foundation of the solution.

Reasons for choosing it:

Superior average-case performance:
QuickSort is widely known for its average time complexity of O(N log N). In practice, it is often faster than other O(N log N) algorithms such as Merge Sort thanks to smaller constant factors and better cache locality.

Naturally parallelizable:
The “Divide and Conquer” nature of QuickSort makes it easy to split the input into independent subproblems. This property is ideal for leveraging modern multi-core systems, especially when handling large datasets.

2. Optimization Techniques Applied

The main objectives were to minimize the worst-case risk (O(N²)) of QuickSort and fully exploit multithreading capabilities. The team applied several optimizations:

2.1. Parallelization using ForkJoinPool

Technique:
Used Java’s RecursiveAction and ForkJoinPool, which are specifically designed for recursive parallel algorithms.

Benefit:
Allows left and right subarray tasks (QuickSortTask) to run concurrently.
ForkJoinPool manages threads efficiently with its work-stealing mechanism, keeping CPU cores busy and achieving near-linear performance scaling on multi-core systems.

2.2. Adaptive Parallelism

Technique:
Introduced a threshold PARALLEL_THRESHOLD = 10,000.
Forking (parallel execution) occurs only when a subarray exceeds this size.

Benefit:
This is a crucial optimization. Fork/join operations have overhead.
For smaller subarrays (< 10,000 elements), the algorithm switches to sequential recursion (compute()), reducing task creation overhead.
This ensures that parallelization is only used when its benefits outweigh its costs.

2.3. Multi-Level Pivot Selection

Technique:
A flexible pivot selection strategy:

Median-of-Nine (MoN) for large subarrays (> 128).

Benefit:
Dual optimization.
MoN significantly decreases the risk of worst-case behavior in large arrays, while MoT reduces pivot selection overhead for smaller arrays—important in recursive tasks.

2.4.Partition

Technique:
Applied the partition3 algorithm to divide the array into three regions:
< pivot, = pivot, > pivot.

Benefit:
Extremely effective when data contains many duplicate values.
By removing elements equal to the pivot from subsequent recursive calls, the subproblem size is reduced, helping maintain O(N log N) performance.
