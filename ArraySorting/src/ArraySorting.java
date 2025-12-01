import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.Random;

public class ArraySorting {

    // Array sizes to test
    private static final int[] SIZES = {50, 500, 1000, 2000, 5000, 10000};
    // Number of times each experiment is repeated (results are averaged)
    private static final int NUM_TRIALS = 5;

    private static final Random RAND = new Random(42);  // fixed seed for reproducibility

    public static void main(String[] args) {
        try (PrintWriter out = new PrintWriter(new FileWriter("results.csv"))) {

            // CSV header
            out.println("algorithm,arraySize,cutoff,avgRuntimeNs,avgRuntimeMs,peakMemoryBytes");

            for (int size : SIZES) {
                // Test all algorithms for each size
                runAlgorithm("InsertionSort", size, 0, out);
                runAlgorithm("HeapSort", size, 0, out);
                runAlgorithm("MergeSort", size, 0, out);
                runAlgorithm("QuickSort", size, 0, out);
                runAlgorithm("QuickSortCutoff", size, 10, out);
                runAlgorithm("QuickSortCutoff", size, 50, out);
                runAlgorithm("QuickSortCutoff", size, 200, out);
            }

            System.out.println("\nDone. Results written to results.csv");

        } catch (IOException e) {
            System.err.println("Error writing results.csv: " + e.getMessage());
        }
    }

    /*
     * Runs one algorithm over NUM_TRIALS for a given size, averages the runtime,
     * tracks peak memory usage, prints to console, and writes a row to CSV.
     */
    private static void runAlgorithm(String algorithm, int size, int cutoff, PrintWriter out) {
        long totalTimeNs = 0L;
        long peakMemory = 0L;

        for (int trial = 0; trial < NUM_TRIALS; trial++) {
            int[] base = generateRandomArray(size);
            int[] arr = Arrays.copyOf(base, base.length);

            long start = System.nanoTime();
            switch (algorithm) {
                case "InsertionSort":
                    insertionSort(arr);
                    break;
                case "HeapSort":
                    heapSort(arr);
                    break;
                case "MergeSort":
                    mergeSort(arr);
                    break;
                case "QuickSort":
                    quickSort(arr);
                    break;
                case "QuickSortCutoff":
                    quickSortWithCutoff(arr, cutoff);
                    break;
                default:
                    throw new IllegalArgumentException("Unknown algorithm: " + algorithm);
            }
            long end = System.nanoTime();

            totalTimeNs += (end - start);

            long usedMem = getUsedMemory();
            if (usedMem > peakMemory) {
                peakMemory = usedMem;
            }
        }

        long avgNs = totalTimeNs / NUM_TRIALS;
        double avgMs = avgNs / 1_000_000.0;

        // Print a header once per array size — staring with InsertionSort
        if (algorithm.equals("InsertionSort") && cutoff == 0) {
            System.out.println();
            System.out.println("============================================");
            System.out.printf("             ARRAY SIZE: %d%n", size);
            System.out.println("============================================");
        }

        // Spaced algorithm output
        System.out.printf("%-16s cutoff=%4d -> avg=%.3f ms%n", 
                        algorithm, cutoff, avgMs);

        out.printf("%s,%d,%d,%d,%.3f,%d%n",
                    algorithm, size, cutoff, avgNs, avgMs, peakMemory);
    }

    // --------- Helper methods ---------

    private static int[] generateRandomArray(int size) {
        int[] arr = new int[size];
        int maxValue = size * 10;  // can be changed to test other ranges

        for (int i = 0; i < size; i++) {
            arr[i] = RAND.nextInt(maxValue);
        }
        return arr;
    }

    private static long getUsedMemory() {
        Runtime rt = Runtime.getRuntime();

        return rt.totalMemory() - rt.freeMemory();
    }

    // --------- Insertion Sort ---------

    public static void insertionSort(int[] arr) {
        insertionSort(arr, 0, arr.length - 1);
    }

    // Insertion sort on subarray [left, right]
    public static void insertionSort(int[] arr, int left, int right) {
        for (int i = left + 1; i <= right; i++) {
            int key = arr[i];
            int j = i - 1;

            while (j >= left && arr[j] > key) {
                arr[j + 1] = arr[j];
                j--;
            }

            arr[j + 1] = key;
        }
    }

    // --------- Heap Sort ---------

    public static void heapSort(int[] arr) {
        int n = arr.length;

        // Build max heap
        for (int i = n / 2 - 1; i >= 0; i--) {
            heapify(arr, n, i);
        }

        // Extract elements one by one
        for (int i = n - 1; i > 0; i--) {
            swap(arr, 0, i);
            heapify(arr, i, 0);
        }
    }

    private static void heapify(int[] arr, int heapSize, int i) {
        int largest = i;
        int left = 2 * i + 1;
        int right = 2 * i + 2;

        if (left < heapSize && arr[left] > arr[largest]) {
            largest = left;
        }

        if (right < heapSize && arr[right] > arr[largest]) {
            largest = right;
        }

        if (largest != i) {
            swap(arr, i, largest);
            heapify(arr, heapSize, largest);
        }
    }

    // --------- Merge Sort ---------

    public static void mergeSort(int[] arr) {
        int[] temp = new int[arr.length];
        mergeSort(arr, temp, 0, arr.length - 1);
    }

    private static void mergeSort(int[] arr, int[] temp, int left, int right) {
        if (left >= right) return;

        int mid = left + (right - left) / 2;
        mergeSort(arr, temp, left, mid);
        mergeSort(arr, temp, mid + 1, right);
        merge(arr, temp, left, mid, right);
    }

    private static void merge(int[] arr, int[] temp, int left, int mid, int right) {
        int i = left;
        int j = mid + 1;
        int k = left;

        while (i <= mid && j <= right) {
            if (arr[i] <= arr[j]) {
                temp[k++] = arr[i++];
            } else {
                temp[k++] = arr[j++];
            }
        }

        while (i <= mid) {
            temp[k++] = arr[i++];
        }

        while (j <= right) {
            temp[k++] = arr[j++];
        }

        for (i = left; i <= right; i++) {
            arr[i] = temp[i];
        }
    }

    // --------- Quick Sort ---------

    public static void quickSort(int[] arr) {
        quickSort(arr, 0, arr.length - 1);
    }

    private static void quickSort(int[] arr, int low, int high) {
        if (low < high) {
            int p = partition(arr, low, high);
            quickSort(arr, low, p - 1);
            quickSort(arr, p + 1, high);
        }
    }

    private static int partition(int[] arr, int low, int high) {
        int pivot = arr[high];
        int i = low - 1;

        for (int j = low; j < high; j++) {
            if (arr[j] <= pivot) {
                i++;
                swap(arr, i, j);
            }
        }
        
        swap(arr, i + 1, high);
        return i + 1;
    }

    // --------- Quick Sort with cutoff ---------

    public static void quickSortWithCutoff(int[] arr, int cutoff) {
        quickSortWithCutoff(arr, 0, arr.length - 1, cutoff);
    }

    private static void quickSortWithCutoff(int[] arr, int low, int high, int cutoff) {
        while (low < high) {
            if (high - low + 1 <= cutoff) {
                // For small subarrays, use insertion sort
                insertionSort(arr, low, high);
                return;
            } else {
                int p = partition(arr, low, high);
                // Tail recursion elimination: recurse on smaller part first
                if (p - low < high - p) {
                    quickSortWithCutoff(arr, low, p - 1, cutoff);
                    low = p + 1;
                } else {
                    quickSortWithCutoff(arr, p + 1, high, cutoff);
                    high = p - 1;
                }
            }
        }
    }

    // --------- Utility ---------

    private static void swap(int[] arr, int i, int j) {
        int tmp = arr[i];
        arr[i] = arr[j];
        arr[j] = tmp;
    }
}
