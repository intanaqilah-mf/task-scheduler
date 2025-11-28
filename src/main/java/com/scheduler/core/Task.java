package com.scheduler.core;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.Callable;

/**
 * Represents an executable task with priority, dependencies, and lifecycle management.
 * Demonstrates: Generics, Interfaces, Immutability patterns
 */
public class Task<T> implements Comparable<Task<T>> {
    private final String id;
    private final String name;
    private final Callable<T> callable;
    private final TaskPriority priority;
    private final Instant createdAt;
    private final long delayMillis;
    private volatile TaskStatus status;
    private volatile T result;
    private volatile Throwable error;

    private Task(Builder<T> builder) {
        this.id = builder.id;
        this.name = builder.name;
        this.callable = builder.callable;
        this.priority = builder.priority;
        this.createdAt = Instant.now();
        this.delayMillis = builder.delayMillis;
        this.status = TaskStatus.PENDING;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Callable<T> getCallable() {
        return callable;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public long getDelayMillis() {
        return delayMillis;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public T getResult() {
        return result;
    }

    public void setResult(T result) {
        this.result = result;
    }

    public Throwable getError() {
        return error;
    }

    public void setError(Throwable error) {
        this.error = error;
    }

    public Instant getScheduledExecutionTime() {
        return createdAt.plusMillis(delayMillis);
    }

    @Override
    public int compareTo(Task<T> other) {
        int priorityCompare = this.priority.compareTo(other.priority);
        if (priorityCompare != 0) {
            return priorityCompare;
        }
        return this.getScheduledExecutionTime().compareTo(other.getScheduledExecutionTime());
    }

    @Override
    public String toString() {
        return String.format("Task{id='%s', name='%s', priority=%s, status=%s}",
                id, name, priority, status);
    }

    /**
     * Builder pattern for flexible Task creation
     */
    public static class Builder<T> {
        private String id = UUID.randomUUID().toString();
        private String name;
        private Callable<T> callable;
        private TaskPriority priority = TaskPriority.MEDIUM;
        private long delayMillis = 0;

        public Builder<T> id(String id) {
            this.id = id;
            return this;
        }

        public Builder<T> name(String name) {
            this.name = name;
            return this;
        }

        public Builder<T> callable(Callable<T> callable) {
            this.callable = callable;
            return this;
        }

        public Builder<T> priority(TaskPriority priority) {
            this.priority = priority;
            return this;
        }

        public Builder<T> delay(long delayMillis) {
            this.delayMillis = delayMillis;
            return this;
        }

        public Task<T> build() {
            if (callable == null) {
                throw new IllegalStateException("Callable cannot be null");
            }
            if (name == null || name.isEmpty()) {
                throw new IllegalStateException("Task name cannot be null or empty");
            }
            return new Task<>(this);
        }
    }
}
