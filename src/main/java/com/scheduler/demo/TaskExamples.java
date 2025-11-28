package com.scheduler.demo;

import com.scheduler.annotations.Retry;
import com.scheduler.annotations.Scheduled;
import com.scheduler.core.TaskPriority;

import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * Example class demonstrating annotation-based task scheduling.
 * Demonstrates: Annotations, Method references, Real-world scenarios
 */
public class TaskExamples {
    private final Random random = new Random();

    @Scheduled(name = "Data Processing Task", priority = TaskPriority.HIGH)
    public String processData() {
        System.out.println("  → Processing data batch...");
        sleep(500);
        return "Processed 1000 records";
    }

    @Scheduled(name = "Email Notification", priority = TaskPriority.MEDIUM, delayMs = 1000)
    public String sendNotification() {
        System.out.println("  → Sending email notifications...");
        sleep(300);
        return "Sent 50 emails";
    }

    @Scheduled(name = "Database Backup", priority = TaskPriority.CRITICAL)
    public String performBackup() {
        System.out.println("  → Performing database backup...");
        sleep(800);
        return "Backup completed: 2.5 GB";
    }

    @Scheduled(name = "Cache Refresh", priority = TaskPriority.LOW, delayMs = 2000)
    public String refreshCache() {
        System.out.println("  → Refreshing cache...");
        sleep(400);
        return "Cache refreshed: 500 entries";
    }

    @Scheduled(name = "Analytics Report", priority = TaskPriority.MEDIUM)
    @Retry(maxAttempts = 3, backoffMs = 500)
    public String generateReport() {
        System.out.println("  → Generating analytics report...");
        sleep(600);

        if (random.nextInt(10) < 3) {
            throw new RuntimeException("Report generation failed - will retry");
        }

        return "Report generated: 25 pages";
    }

    @Scheduled(name = "API Health Check", priority = TaskPriority.HIGH)
    public String healthCheck() {
        System.out.println("  → Running health check...");
        sleep(200);
        return "All services healthy";
    }

    @Scheduled(name = "Log Cleanup", priority = TaskPriority.BACKGROUND, delayMs = 3000)
    public String cleanupLogs() {
        System.out.println("  → Cleaning up old logs...");
        sleep(1000);
        return "Deleted 1024 old log files";
    }

    private void sleep(long millis) {
        try {
            TimeUnit.MILLISECONDS.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
