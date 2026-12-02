package test;

import cache.Cache;
import cache.ProblemCache;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Runs deterministic single-threaded verification of cache eviction and sizing behavior.
 */
public class UnitTestRunner {
    /**
     * Executes the unit test against a small-capacity cache and reports the result.
     */
    public static void run() {
        try {
            new UnitTestRunner().evictsWhenFull();
            System.out.println("unit test size == 2: true");
        } catch (AssertionError | Exception e) {
            System.out.println("unit test size == 2: false");
        }
    }

    /**
     * Verifies that eviction logic functions as intended in single-threaded execution.
     */
    public void evictsWhenFull() {
        Cache<Integer, Integer> cache = new ProblemCache<>(2);
        cache.put(1, 1);
        cache.put(2, 2);
        cache.put(3, 3);
        assertEquals(2, cache.size());
    }
}
