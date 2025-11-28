package com.scheduler.core;

import com.scheduler.observers.TaskEventPublisher;
import com.scheduler.exceptions.TaskExecutionException;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Advanced task executor with custom thread pool and lifecycle management.
 * Demonstrates: Concurrency, Thread Management, Observer Pattern integration
 */
public class TaskExecutor {
    private final ExecutorService executorService;
    private final TaskEventPublisher eventPublisher;
    private final ConcurrentMap<String, Future<?>> runningTasks;
    private final AtomicInteger completedTaskCount;
    private final AtomicInteger failedTaskCount;
    private volatile boolean shutdown;

    public TaskExecutor(int corePoolSize, int maxPoolSize, TaskEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
        this.runningTasks = new ConcurrentHashMap<>();
        this.completedTaskCount = new AtomicInteger(0);
        this.failedTaskCount = new AtomicInteger(0);
        this.shutdown = false;

        ThreadFactory threadFactory = new ThreadFactory() {
            private final AtomicInteger threadNumber = new AtomicInteger(1);

            @Override
            public Thread newThread(Runnable r) {
                Thread thread = new Thread(r, "TaskExecutor-" + threadNumber.getAndIncrement());
                thread.setDaemon(false);
                thread.setPriority(Thread.NORM_PRIORITY);
                return thread;
            }
        };

        RejectedExecutionHandler rejectionHandler = (r, executor) -> {
            throw new TaskExecutionException("Task rejected: Thread pool is saturated");
        };

        this.executorService = new ThreadPoolExecutor(
                corePoolSize,
                maxPoolSize,
                60L,
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(100),
                threadFactory,
                rejectionHandler
        );
    }

    /**
     * Executes a task and returns a CompletableFuture for async handling
     */
    public <T> CompletableFuture<T> execute(Task<T> task) {
        if (shutdown) {
            throw new IllegalStateException("TaskExecutor has been shut down");
        }

        task.setStatus(TaskStatus.SCHEDULED);
        eventPublisher.publishTaskScheduled(task);

        CompletableFuture<T> future = CompletableFuture.supplyAsync(() -> {
            task.setStatus(TaskStatus.RUNNING);
            eventPublisher.publishTaskStarted(task);

            try {
                T result = task.getCallable().call();
                task.setResult(result);
                task.setStatus(TaskStatus.COMPLETED);
                completedTaskCount.incrementAndGet();
                eventPublisher.publishTaskCompleted(task);
                return result;
            } catch (Exception e) {
                task.setError(e);
                task.setStatus(TaskStatus.FAILED);
                failedTaskCount.incrementAndGet();
                eventPublisher.publishTaskFailed(task, e);
                throw new CompletionException(e);
            } finally {
                runningTasks.remove(task.getId());
            }
        }, executorService);

        runningTasks.put(task.getId(), future);
        return future;
    }

    /**
     * Executes a delayed task
     */
    public <T> ScheduledFuture<T> executeDelayed(Task<T> task, long delay, TimeUnit unit) {
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

        return scheduler.schedule(() -> {
            execute(task);
            return task.getResult();
        }, delay, unit);
    }

    /**
     * Cancels a running task by ID
     */
    public boolean cancelTask(String taskId) {
        Future<?> future = runningTasks.get(taskId);
        if (future != null && !future.isDone()) {
            boolean cancelled = future.cancel(true);
            if (cancelled) {
                runningTasks.remove(taskId);
            }
            return cancelled;
        }
        return false;
    }

    /**
     * Returns executor statistics
     */
    public ExecutorStats getStats() {
        ThreadPoolExecutor tpe = (ThreadPoolExecutor) executorService;
        return new ExecutorStats(
                tpe.getActiveCount(),
                tpe.getCompletedTaskCount(),
                tpe.getTaskCount(),
                runningTasks.size(),
                completedTaskCount.get(),
                failedTaskCount.get()
        );
    }

    /**
     * Graceful shutdown
     */
    public void shutdown() {
        shutdown = true;
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(30, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Statistics holder class
     */
    public static class ExecutorStats {
        public final int activeThreads;
        public final long completedTasks;
        public final long totalTasks;
        public final int runningTasks;
        public final int successfulTasks;
        public final int failedTasks;

        public ExecutorStats(int activeThreads, long completedTasks, long totalTasks,
                           int runningTasks, int successfulTasks, int failedTasks) {
            this.activeThreads = activeThreads;
            this.completedTasks = completedTasks;
            this.totalTasks = totalTasks;
            this.runningTasks = runningTasks;
            this.successfulTasks = successfulTasks;
            this.failedTasks = failedTasks;
        }

        @Override
        public String toString() {
            return String.format("ExecutorStats{active=%d, running=%d, completed=%d/%d, success=%d, failed=%d}",
                    activeThreads, runningTasks, completedTasks, totalTasks, successfulTasks, failedTasks);
        }
    }
}
