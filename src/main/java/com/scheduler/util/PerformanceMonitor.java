package com.scheduler.util;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Utility for monitoring code performance.
 * Demonstrates: Functional interfaces, Generics, Lambda expressions
 */
public class PerformanceMonitor {
    private static final Map<String, OperationStats> stats = new ConcurrentHashMap<>();

    /**
     * Measures execution time of a runnable operation
     */
    public static void measure(String operationName, Runnable operation) {
        Instant start = Instant.now();
        try {
            operation.run();
        } finally {
            recordExecution(operationName, start);
        }
    }

    /**
     * Measures execution time of a supplier and returns its result
     */
    public static <T> T measure(String operationName, Supplier<T> operation) {
        Instant start = Instant.now();
        try {
            return operation.get();
        } finally {
            recordExecution(operationName, start);
        }
    }

    private static void recordExecution(String operationName, Instant start) {
        long durationMs = Duration.between(start, Instant.now()).toMillis();
        stats.computeIfAbsent(operationName, k -> new OperationStats())
                .record(durationMs);
    }

    public static Map<String, OperationStats> getStats() {
        return new ConcurrentHashMap<>(stats);
    }

    public static void reset() {
        stats.clear();
    }

    public static class OperationStats {
        private long totalExecutions = 0;
        private long totalTimeMs = 0;
        private long minTimeMs = Long.MAX_VALUE;
        private long maxTimeMs = 0;

        public synchronized void record(long durationMs) {
            totalExecutions++;
            totalTimeMs += durationMs;
            minTimeMs = Math.min(minTimeMs, durationMs);
            maxTimeMs = Math.max(maxTimeMs, durationMs);
        }

        public synchronized long getAverageTimeMs() {
            return totalExecutions > 0 ? totalTimeMs / totalExecutions : 0;
        }

        public synchronized long getTotalExecutions() {
            return totalExecutions;
        }

        public synchronized long getMinTimeMs() {
            return minTimeMs == Long.MAX_VALUE ? 0 : minTimeMs;
        }

        public synchronized long getMaxTimeMs() {
            return maxTimeMs;
        }

        @Override
        public synchronized String toString() {
            return String.format("Stats{executions=%d, avg=%dms, min=%dms, max=%dms}",
                    totalExecutions, getAverageTimeMs(), getMinTimeMs(), maxTimeMs);
        }
    }
}
