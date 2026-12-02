package test;

import cache.Cache;
import cache.FixedCache;
import cache.ProblemCache;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Orchestrates multi-threaded stress testing to demonstrate or verify concurrency invariants.
 */
public class StressTestRunner {
    private final StressTestConfig config;

    /**
     * Constructs a runner with the given configuration.
     * @param config test configuration
     */
    public StressTestRunner(StressTestConfig config) {
        this.config = config;
    }

    /**
     * Executes the stress test across configured runs and threads.
     *
     * @return test results including aggregate and per-run metrics
     * @throws InterruptedException if interrupted during thread execution
     */
    public StressTestResult execute() throws InterruptedException {
        int boundViolatedRuns = 0;
        int errorRuns = 0;
        List<StressTestResult.RunDetail> details = new ArrayList<>();

        for (int run = 0; run < config.totalRuns(); run++) {
            Cache<Integer, Integer> cache = StressTestConfig.MODE_FIXED.equalsIgnoreCase(config.mode())
                    ? new FixedCache<>(config.maxCapacity())
                    : new ProblemCache<>(config.maxCapacity());

            // Barrier to release all worker threads and the coordinating thread simultaneously
            CyclicBarrier startBarrier = new CyclicBarrier(config.threads() + 1);

            // Invariant monitor tracking the peak cache size observed during the run
            AtomicInteger maxSeenSize = new AtomicInteger();

            // Error capture queue for exceptions thrown by worker threads
            ConcurrentLinkedQueue<Throwable> errors = new ConcurrentLinkedQueue<>();

            ExecutorService pool = Executors.newFixedThreadPool(config.threads());
            try {
                for (int t = 0; t < config.threads(); t++) {
                    final int threadId = t;
                    pool.submit(() -> {
                        try {
                            startBarrier.await();
                            for (int i = 0; i < config.opsPerThread(); i++) {
                                int key = threadId * config.opsPerThread() + i;
                                cache.put(key, i);
                                maxSeenSize.accumulateAndGet(cache.size(), Math::max);
                            }
                        } catch (Throwable e) {
                            errors.add(e);
                        }
                    });
                }

                try {
                    startBarrier.await();
                } catch (BrokenBarrierException e) {
                    errors.add(e);
                }
            } finally {
                pool.shutdown();
                if (!pool.awaitTermination(60, TimeUnit.SECONDS)) {
                    System.err.println("TIMEOUT in run " + run);
                    pool.shutdownNow();
                }
            }

            if (maxSeenSize.get() > config.maxCapacity()) {
                boundViolatedRuns++;
            }
            if (!errors.isEmpty()) {
                errorRuns++;
            }

            details.add(new StressTestResult.RunDetail(run, maxSeenSize.get(), errors.size()));
        }

        return new StressTestResult(config, boundViolatedRuns, errorRuns, details);
    }
}
