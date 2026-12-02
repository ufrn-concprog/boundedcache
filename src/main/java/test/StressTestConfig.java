package test;

/**
 * Immutable configuration parameters for concurrency stress testing:
 *
 * @param mode Execution mode ({@code stress}, {@code fixed}, or {@code unit})
 * @param threads Default number of worker threads
 * @param opsPerThread Default number of operations per worker thread
 * @param totalRuns Default total number of runs
 * @param maxCapacity Default maximum capacity
 */
public record StressTestConfig(String mode, int threads, int opsPerThread, int totalRuns,
        int maxCapacity) {
    public static final String MODE_STRESS = "stress";
    public static final String MODE_FIXED = "fixed";
    public static final String MODE_UNIT = "unit";

    public static final int DEFAULT_THREADS = 16;
    public static final int DEFAULT_OPS_PER_THREAD = 5_000;
    public static final int DEFAULT_TOTAL_RUNS = 20;
    public static final int DEFAULT_MAX_CAPACITY = 100;

    /**
     * Factory method creating a {@link StressTestConfig} with standard defaults.
     *
     * @param mode          execution mode ({@code stress}, {@code fixed}, or {@code unit})
     * @param threads       number of concurrent worker threads
     * @param opsPerThread  operations executed per thread
     * @return configured   {@link StressTestConfig} instance
     */
    public static StressTestConfig of(String mode, int threads, int opsPerThread) {
        return new StressTestConfig(mode, threads, opsPerThread, DEFAULT_TOTAL_RUNS, DEFAULT_MAX_CAPACITY);
    }
}
