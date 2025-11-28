package com.scheduler.core;

/**
 * Represents the lifecycle states of a task
 */
public enum TaskStatus {
    PENDING,
    SCHEDULED,
    RUNNING,
    COMPLETED,
    FAILED,
    CANCELLED
}
