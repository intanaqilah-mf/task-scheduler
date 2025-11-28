package com.scheduler.exceptions;

/**
 * Exception thrown when task execution fails.
 * Demonstrates: Custom exceptions, Exception hierarchy
 */
public class TaskExecutionException extends RuntimeException {

    private final String taskId;
    private final String taskName;

    public TaskExecutionException(String message) {
        super(message);
        this.taskId = null;
        this.taskName = null;
    }

    public TaskExecutionException(String message, String taskId, String taskName) {
        super(message);
        this.taskId = taskId;
        this.taskName = taskName;
    }

    public TaskExecutionException(String message, Throwable cause) {
        super(message, cause);
        this.taskId = null;
        this.taskName = null;
    }

    public TaskExecutionException(String message, Throwable cause, String taskId, String taskName) {
        super(message, cause);
        this.taskId = taskId;
        this.taskName = taskName;
    }

    public String getTaskId() {
        return taskId;
    }

    public String getTaskName() {
        return taskName;
    }

    @Override
    public String toString() {
        if (taskId != null && taskName != null) {
            return String.format("TaskExecutionException: %s [Task: %s (ID: %s)]",
                    getMessage(), taskName, taskId);
        }
        return super.toString();
    }
}
