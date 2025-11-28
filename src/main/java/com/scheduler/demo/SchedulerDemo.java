package com.scheduler.demo;

import com.scheduler.annotations.TaskScanner;
import com.scheduler.core.*;
import com.scheduler.di.DIContainer;
import com.scheduler.observers.*;
import com.scheduler.util.Logger;
import com.scheduler.util.PerformanceMonitor;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

/**
 * Main demo application showcasing all framework features.
 * Demonstrates: Full system integration, Streams API, CompletableFuture
 */
public class SchedulerDemo {
    private static final Logger logger = Logger.getLogger(SchedulerDemo.class);

    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════════════════════════════╗");
        System.out.println("║   Advanced Task Scheduler - Java Interview Demonstration      ║");
        System.out.println("╚════════════════════════════════════════════════════════════════╝\n");

        DIContainer container = new DIContainer();
        TaskEventPublisher eventPublisher = new TaskEventPublisher();
        MetricsTaskListener metricsListener = new MetricsTaskListener();

        eventPublisher.addListener(new LoggingTaskListener());
        eventPublisher.addListener(metricsListener);

        TaskExecutor executor = new TaskExecutor(4, 8, eventPublisher);
        TaskScheduler scheduler = new TaskScheduler(executor);

        container.registerSingleton(TaskEventPublisher.class, eventPublisher);
        container.registerSingleton(TaskExecutor.class, executor);
        container.registerSingleton(TaskScheduler.class, scheduler);

        try {
            runDemonstration(scheduler, executor, metricsListener);
        } catch (Exception e) {
            logger.error("Demo failed", e);
        } finally {
            cleanup(scheduler, executor, eventPublisher);
        }
    }

    private static void runDemonstration(TaskScheduler scheduler, TaskExecutor executor,
                                        MetricsTaskListener metricsListener) throws InterruptedException {

        System.out.println("\n┌─ Part 1: Annotation-based Task Scheduling ─────────────────────┐\n");
        TaskExamples taskExamples = new TaskExamples();
        TaskScanner.scanAndSchedule(taskExamples, scheduler);
        scheduler.start();

        TimeUnit.SECONDS.sleep(5);

        System.out.println("\n┌─ Part 2: Programmatic Task Creation with Priorities ───────────┐\n");

        IntStream.rangeClosed(1, 5).forEach(i -> {
            Task<String> task = new Task.Builder<String>()
                    .name("Concurrent Task #" + i)
                    .priority(i % 2 == 0 ? TaskPriority.HIGH : TaskPriority.LOW)
                    .callable(() -> {
                        System.out.printf("  → Executing concurrent task #%d on thread %s%n",
                                i, Thread.currentThread().getName());
                        TimeUnit.MILLISECONDS.sleep(300);
                        return "Task " + i + " completed";
                    })
                    .build();

            scheduler.submitTask(task);
        });

        TimeUnit.SECONDS.sleep(3);

        System.out.println("\n┌─ Part 3: CompletableFuture and Async Composition ──────────────┐\n");

        Task<Integer> task1 = new Task.Builder<Integer>()
                .name("Fetch User Data")
                .priority(TaskPriority.HIGH)
                .callable(() -> {
                    System.out.println("  → Fetching user data...");
                    TimeUnit.MILLISECONDS.sleep(500);
                    return 42;
                })
                .build();

        Task<String> task2 = new Task.Builder<String>()
                .name("Fetch User Preferences")
                .priority(TaskPriority.HIGH)
                .callable(() -> {
                    System.out.println("  → Fetching preferences...");
                    TimeUnit.MILLISECONDS.sleep(400);
                    return "dark-mode";
                })
                .build();

        CompletableFuture<Integer> future1 = executor.execute(task1);
        CompletableFuture<String> future2 = executor.execute(task2);

        CompletableFuture.allOf(future1, future2)
                .thenRun(() -> {
                    try {
                        Integer userId = future1.get();
                        String preference = future2.get();
                        System.out.printf("  ✓ Combined result: User %d prefers %s%n", userId, preference);
                    } catch (Exception e) {
                        logger.error("Failed to combine results", e);
                    }
                })
                .join();

        TimeUnit.SECONDS.sleep(2);

        System.out.println("\n┌─ Part 4: Stream Processing with Performance Monitoring ────────┐\n");

        PerformanceMonitor.measure("BatchProcessing", () -> {
            IntStream.rangeClosed(1, 10)
                    .parallel()
                    .mapToObj(i -> new Task.Builder<String>()
                            .name("Stream Task " + i)
                            .priority(TaskPriority.MEDIUM)
                            .callable(() -> {
                                TimeUnit.MILLISECONDS.sleep(100);
                                return "Result-" + i;
                            })
                            .build())
                    .forEach(scheduler::submitTask);
        });

        TimeUnit.SECONDS.sleep(3);

        printStatistics(scheduler, executor, metricsListener);
    }

    private static void printStatistics(TaskScheduler scheduler, TaskExecutor executor,
                                       MetricsTaskListener metricsListener) {
        System.out.println("\n╔════════════════════════════════════════════════════════════════╗");
        System.out.println("║                     Final Statistics                           ║");
        System.out.println("╠════════════════════════════════════════════════════════════════╣");

        TaskScheduler.SchedulerStats schedulerStats = scheduler.getStats();
        System.out.println("║ " + schedulerStats);

        TaskExecutor.ExecutorStats executorStats = executor.getStats();
        System.out.println("║ " + executorStats);

        MetricsTaskListener.TaskMetrics metrics = metricsListener.getMetrics();
        System.out.println("║ " + metrics);

        System.out.println("╠════════════════════════════════════════════════════════════════╣");
        System.out.println("║              Performance Monitoring Results                    ║");
        System.out.println("╠════════════════════════════════════════════════════════════════╣");

        PerformanceMonitor.getStats().forEach((operation, stats) ->
                System.out.printf("║ %s: %s%n", operation, stats)
        );

        System.out.println("╚════════════════════════════════════════════════════════════════╝\n");
    }

    private static void cleanup(TaskScheduler scheduler, TaskExecutor executor,
                               TaskEventPublisher eventPublisher) {
        System.out.println("\n⏳ Shutting down scheduler...");
        scheduler.stop();
        executor.shutdown();
        eventPublisher.shutdown();
        System.out.println("✓ Shutdown complete!\n");
    }
}
