package com.scheduler.observers;

import com.scheduler.core.Task;
import com.scheduler.core.TaskPriority;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Collects metrics about task execution.
 * Demonstrates: Observer Pattern, Metrics collection, Atomic operations
 */
public class MetricsTaskListener implements TaskEventListener {
    private final Map<String, Instant> taskStartTimes;
    private final AtomicInteger totalScheduled;
    private final AtomicInteger totalCompleted;
    private final AtomicInteger totalFailed;
    private final AtomicLong totalExecutionTimeMs;
    private final Map<TaskPriority, AtomicInteger> priorityDistribution;

    public MetricsTaskListener() {
        this.taskStartTimes = new ConcurrentHashMap<>();
        this.totalScheduled = new AtomicInteger(0);
        this.totalCompleted = new AtomicInteger(0);
        this.totalFailed = new AtomicInteger(0);
        this.totalExecutionTimeMs = new AtomicLong(0);
        this.priorityDistribution = new ConcurrentHashMap<>();

        for (TaskPriority priority : TaskPriority.values()) {
            priorityDistribution.put(priority, new AtomicInteger(0));
        }
    }

    @Override
    public void onTaskScheduled(Task<?> task) {
        totalScheduled.incrementAndGet();
        priorityDistribution.get(task.getPriority()).incrementAndGet();
    }

    @Override
    public void onTaskStarted(Task<?> task) {
        taskStartTimes.put(task.getId(), Instant.now());
    }

    @Override
    public void onTaskCompleted(Task<?> task) {
        totalCompleted.incrementAndGet();
        recordExecutionTime(task.getId());
    }

    @Override
    public void onTaskFailed(Task<?> task, Throwable error) {
        totalFailed.incrementAndGet();
        recordExecutionTime(task.getId());
    }

    private void recordExecutionTime(String taskId) {
        Instant startTime = taskStartTimes.remove(taskId);
        if (startTime != null) {
            long executionTime = Duration.between(startTime, Instant.now()).toMillis();
            totalExecutionTimeMs.addAndGet(executionTime);
        }
    }

    public TaskMetrics getMetrics() {
        return new TaskMetrics(
                totalScheduled.get(),
                totalCompleted.get(),
                totalFailed.get(),
                totalExecutionTimeMs.get(),
                priorityDistribution
        );
    }

    public static class TaskMetrics {
        public final int totalScheduled;
        public final int totalCompleted;
        public final int totalFailed;
        public final long totalExecutionTimeMs;
        public final Map<TaskPriority, AtomicInteger> priorityDistribution;

        public TaskMetrics(int totalScheduled, int totalCompleted, int totalFailed,
                          long totalExecutionTimeMs, Map<TaskPriority, AtomicInteger> priorityDistribution) {
            this.totalScheduled = totalScheduled;
            this.totalCompleted = totalCompleted;
            this.totalFailed = totalFailed;
            this.totalExecutionTimeMs = totalExecutionTimeMs;
            this.priorityDistribution = priorityDistribution;
        }

        public double getAverageExecutionTimeMs() {
            int total = totalCompleted + totalFailed;
            return total > 0 ? (double) totalExecutionTimeMs / total : 0;
        }

        public double getSuccessRate() {
            int total = totalCompleted + totalFailed;
            return total > 0 ? (double) totalCompleted / total * 100 : 0;
        }

        @Override
        public String toString() {
            return String.format(
                    "TaskMetrics{scheduled=%d, completed=%d, failed=%d, avgTime=%.2fms, successRate=%.2f%%}",
                    totalScheduled, totalCompleted, totalFailed, getAverageExecutionTimeMs(), getSuccessRate()
            );
        }
    }
}
