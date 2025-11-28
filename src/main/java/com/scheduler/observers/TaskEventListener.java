package com.scheduler.observers;

import com.scheduler.core.Task;

/**
 * Observer interface for task lifecycle events.
 * Demonstrates: Observer Pattern, Event-driven architecture
 */
public interface TaskEventListener {

    void onTaskScheduled(Task<?> task);

    void onTaskStarted(Task<?> task);

    void onTaskCompleted(Task<?> task);

    void onTaskFailed(Task<?> task, Throwable error);

    default String getListenerName() {
        return this.getClass().getSimpleName();
    }
}
