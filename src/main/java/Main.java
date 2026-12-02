import test.StressTestConfig;
import test.StressTestResult;
import test.StressTestRunner;
import test.UnitTestRunner;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Pedagogical demonstration of concurrency issues in bounded caching.
 *
 * <p>Demonstrates a classic "check-then-act" compound action race condition:
 * Even though {@link ConcurrentHashMap} is internally thread-safe for individual operations,
 * combining multiple operations (check size, evict key, insert new entry) without external
 * synchronization creates a race condition where the maximum capacity invariant
 * can be violated or eviction can fail.</p>
 *
 * <p>Usage:<br/>
 * {@code java BoundedCache [unit | stress | fixed] [threads] [opsPerThread]}
 * </p>
 *
 * <p>Example:<br/>
 * {@code java BoundedCache stress 2 150}<br/>
 * runs a stress test with 2 threads and 150 operations per thread.
 * </p>
 */
public class Main {
    private Main() {}

    /**
     * Main method
     * @param args CLI arguments
     * @throws IllegalArgumentException if CLI arguments are invalid
     * @throws InterruptedException if interrupted during stress test execution
     */
    public static void main(String[] args) throws IllegalArgumentException, InterruptedException {
        String mode = args.length > 0 ? args[0] : StressTestConfig.MODE_STRESS;
        int threads = args.length > 1 ? Integer.parseInt(args[1]) : StressTestConfig.DEFAULT_THREADS;
        int opsPerThread = args.length > 2 ? Integer.parseInt(args[2]) : StressTestConfig.DEFAULT_OPS_PER_THREAD;

        // If unit testing
        if (StressTestConfig.MODE_UNIT.equalsIgnoreCase(mode)) {
            UnitTestRunner.run();
            return;
        }

        if (threads <= 0) {
            throw new IllegalArgumentException("threads must be positive");
        }

        if (opsPerThread <= 0) {
            throw new IllegalArgumentException("opsPerThread must be positive");
        }

        // If stress testing
        StressTestConfig config = StressTestConfig.of(mode, threads, opsPerThread);
        StressTestRunner runner = new StressTestRunner(config);
        StressTestResult result = runner.execute();
        for (StressTestResult.RunDetail detail : result.runDetails()) {
            System.out.println("run " + (detail.runIndex() + 1) +
                        ", max seen = " + detail.maxSeenSize() + ", errors = " + detail.errorCount());
        }

        System.out.println(result.formatSummary());
    }
}
