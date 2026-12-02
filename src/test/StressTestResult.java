package test;

import java.util.List;

/**
 * Holds aggregated statistics and individual run metrics from a stress test execution:

 * @param config Execution configuration
 * @param boundViolatedRuns Number of runs that violated the established invariant
 * @param errorRuns Number of runs that reported errors
 * @param runDetails Individual run metrics
 */
public record StressTestResult(StressTestConfig config, int boundViolatedRuns, int errorRuns,
        List<RunDetail> runDetails) {
    /**
     * Metrics captured for a single run iteration.
     *
     * @param runIndex Index of the run
     * @param maxSeenSize Maximum size seen during the run
     * @param errorCount Number of errors reported during the run
     */
    public record RunDetail(int runIndex, int maxSeenSize, int errorCount) {}

    /**
     * Total number of runs configured for the test.
     *
     * @return total run count
     */
    public int totalRuns() {
        return config.totalRuns();
    }

    /**
     * Formats the final summary report string.
     *
     * @return human-readable summary
     */
    public String formatSummary() {
        return String.format("'%s' mode, %d threads: bound violated in %d/%d runs, worker errors in %d/%d runs",
                config.mode(), config.threads(), boundViolatedRuns, totalRuns(), errorRuns,
                totalRuns());
    }
}
