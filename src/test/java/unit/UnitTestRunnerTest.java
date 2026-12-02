package unit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import test.UnitTestRunner;

/**
 * Unit tests verifying cache eviction and capacity behavior in single-threaded scenarios.
 */
public class UnitTestRunnerTest {
    @Test
    @DisplayName("Evicts entries when full in single-threaded execution")
    void evictsWhenFull() {
        new UnitTestRunner().evictsWhenFull();
    }
}