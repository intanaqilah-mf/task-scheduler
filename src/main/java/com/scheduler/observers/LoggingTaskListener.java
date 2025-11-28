package com.scheduler.observers;

import com.scheduler.core.Task;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Concrete implementation of TaskEventListener that logs all events.
 * Demonstrates: Observer Pattern implementation, Logging
 */
public class LoggingTaskListener implements TaskEventListener {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    @Override
    public void onTaskScheduled(Task<?> task) {
        log("SCHEDULED", task);
    }

    @Override
    public void onTaskStarted(Task<?> task) {
        log("STARTED", task);
    }

    @Override
    public void onTaskCompleted(Task<?> task) {
        log("COMPLETED", task);
    }

    @Override
    public void onTaskFailed(Task<?> task, Throwable error) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        System.out.printf("[%s] ❌ FAILED - %s | Error: %s%n",
                timestamp, task.getName(), error.getMessage());
    }

    private void log(String event, Task<?> task) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        System.out.printf("[%s] 📋 %s - %s [%s]%n",
                timestamp, event, task.getName(), task.getPriority());
    }
}
