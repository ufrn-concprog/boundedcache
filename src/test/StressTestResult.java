package test;

import java.util.List;

/**
 * Holds aggregated statistics and individual run metrics from a stress test execution:
 * <ul>
 *     <li>execution mode ({@code stress}, {@code fixed}, or {@code unit})</li>
 *     <li>number of worker threads</li>
 *     <li>number of runs that violated the established invariant</li>
 *     <li>total run count</li>
 *     <li>number of reported errors</li>
 * </ul>
 */
public record StressTestResult(StressTestConfig config, int boundViolatedRuns, int errorRuns,
        List<RunDetail> runDetails) {
    /**
     * Metrics captured for a single run iteration.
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
