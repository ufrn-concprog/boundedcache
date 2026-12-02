package test;

import cache.Cache;
import cache.ProblemCache;

/**
 * Runs deterministic single-threaded verification of cache eviction and sizing behavior.
 */
public class UnitTestRunner {
    private UnitTestRunner() {}

    /**
     * Executes the unit test against a small-capacity cache.
     */
    public static void run() {
        Cache<Integer, Integer> cache = new ProblemCache<>(2);
        cache.put(1, 1);
        cache.put(2, 2);
        cache.put(3, 3);
        boolean passed = cache.size() == 2;
        System.out.println("unit test size == 2: " + passed);
    }
}
