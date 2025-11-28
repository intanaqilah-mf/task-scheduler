package com.scheduler.core;

import com.scheduler.observers.TaskEventPublisher;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;

/**
 * Advanced task scheduler with priority queue and delayed execution.
 * Demonstrates: Concurrency, Collections, Locks, Thread-safety
 */
public class TaskScheduler {
    private final PriorityBlockingQueue<Task<?>> taskQueue;
    private final TaskExecutor taskExecutor;
    private final ScheduledExecutorService schedulerService;
    private final Map<String, Task<?>> taskRegistry;
    private final ReadWriteLock registryLock;
    private volatile boolean running;

    public TaskScheduler(TaskExecutor taskExecutor) {
        this.taskQueue = new PriorityBlockingQueue<>(100);
        this.taskExecutor = taskExecutor;
        this.schedulerService = Executors.newScheduledThreadPool(2);
        this.taskRegistry = new ConcurrentHashMap<>();
        this.registryLock = new ReentrantReadWriteLock();
        this.running = false;
    }

    /**
     * Submits a task to the scheduler
     */
    public <T> String submitTask(Task<T> task) {
        registryLock.writeLock().lock();
        try {
            taskRegistry.put(task.getId(), task);
            taskQueue.offer(task);
            return task.getId();
        } finally {
            registryLock.writeLock().unlock();
        }
    }

    /**
     * Starts the scheduler loop
     */
    public void start() {
        if (running) {
            throw new IllegalStateException("Scheduler is already running");
        }

        running = true;

        schedulerService.scheduleAtFixedRate(() -> {
            try {
                processQueue();
            } catch (Exception e) {
                System.err.println("Error in scheduler loop: " + e.getMessage());
            }
        }, 0, 100, TimeUnit.MILLISECONDS);
    }

    /**
     * Processes tasks from the priority queue
     */
    private void processQueue() {
        Instant now = Instant.now();

        List<Task<?>> tasksToExecute = new ArrayList<>();
        taskQueue.drainTo(tasksToExecute, 10);

        for (Task<?> task : tasksToExecute) {
            if (task.getScheduledExecutionTime().isAfter(now)) {
                taskQueue.offer(task);
            } else {
                executeTask(task);
            }
        }
    }

    /**
     * Executes a task using type-safe helper
     */
    @SuppressWarnings("unchecked")
    private <T> void executeTask(Task<T> task) {
        taskExecutor.execute(task)
                .whenComplete((result, error) -> {
                    if (error != null) {
                        System.err.printf("Task %s failed: %s%n", task.getName(), error.getMessage());
                    }
                });
    }

    /**
     * Retrieves task by ID
     */
    public Optional<Task<?>> getTask(String taskId) {
        registryLock.readLock().lock();
        try {
            return Optional.ofNullable(taskRegistry.get(taskId));
        } finally {
            registryLock.readLock().unlock();
        }
    }

    /**
     * Returns all tasks with a specific status
     */
    public List<Task<?>> getTasksByStatus(TaskStatus status) {
        registryLock.readLock().lock();
        try {
            return taskRegistry.values().stream()
                    .filter(task -> task.getStatus() == status)
                    .collect(Collectors.toList());
        } finally {
            registryLock.readLock().unlock();
        }
    }

    /**
     * Returns scheduler statistics
     */
    public SchedulerStats getStats() {
        registryLock.readLock().lock();
        try {
            Map<TaskStatus, Long> statusCounts = taskRegistry.values().stream()
                    .collect(Collectors.groupingBy(Task::getStatus, Collectors.counting()));

            return new SchedulerStats(
                    taskQueue.size(),
                    taskRegistry.size(),
                    statusCounts
            );
        } finally {
            registryLock.readLock().unlock();
        }
    }

    /**
     * Stops the scheduler
     */
    public void stop() {
        running = false;
        schedulerService.shutdown();
        try {
            if (!schedulerService.awaitTermination(10, TimeUnit.SECONDS)) {
                schedulerService.shutdownNow();
            }
        } catch (InterruptedException e) {
            schedulerService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Scheduler statistics
     */
    public static class SchedulerStats {
        public final int queuedTasks;
        public final int totalTasks;
        public final Map<TaskStatus, Long> statusDistribution;

        public SchedulerStats(int queuedTasks, int totalTasks, Map<TaskStatus, Long> statusDistribution) {
            this.queuedTasks = queuedTasks;
            this.totalTasks = totalTasks;
            this.statusDistribution = Collections.unmodifiableMap(statusDistribution);
        }

        @Override
        public String toString() {
            return String.format("SchedulerStats{queued=%d, total=%d, distribution=%s}",
                    queuedTasks, totalTasks, statusDistribution);
        }
    }
}
