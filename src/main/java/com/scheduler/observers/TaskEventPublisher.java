package com.scheduler.observers;

import com.scheduler.core.Task;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Event publisher for notifying listeners of task events.
 * Demonstrates: Observer Pattern, Thread-safe collections, Async event handling
 */
public class TaskEventPublisher {
    private final List<TaskEventListener> listeners;
    private final ExecutorService eventExecutor;

    public TaskEventPublisher() {
        this.listeners = new CopyOnWriteArrayList<>();
        this.eventExecutor = Executors.newFixedThreadPool(2, r -> {
            Thread thread = new Thread(r, "EventPublisher");
            thread.setDaemon(true);
            return thread;
        });
    }

    public void addListener(TaskEventListener listener) {
        listeners.add(listener);
    }

    public void removeListener(TaskEventListener listener) {
        listeners.remove(listener);
    }

    public void publishTaskScheduled(Task<?> task) {
        notifyListeners(listener -> listener.onTaskScheduled(task));
    }

    public void publishTaskStarted(Task<?> task) {
        notifyListeners(listener -> listener.onTaskStarted(task));
    }

    public void publishTaskCompleted(Task<?> task) {
        notifyListeners(listener -> listener.onTaskCompleted(task));
    }

    public void publishTaskFailed(Task<?> task, Throwable error) {
        notifyListeners(listener -> listener.onTaskFailed(task, error));
    }

    private void notifyListeners(ListenerNotification notification) {
        listeners.forEach(listener ->
            eventExecutor.submit(() -> {
                try {
                    notification.notify(listener);
                } catch (Exception e) {
                    System.err.printf("Error notifying listener %s: %s%n",
                            listener.getListenerName(), e.getMessage());
                }
            })
        );
    }

    public void shutdown() {
        eventExecutor.shutdown();
    }

    @FunctionalInterface
    private interface ListenerNotification {
        void notify(TaskEventListener listener);
    }
}
