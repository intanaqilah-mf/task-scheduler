package com.scheduler.annotations;

import com.scheduler.core.Task;
import com.scheduler.core.TaskScheduler;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

/**
 * Scans classes for @Scheduled annotations and registers tasks automatically.
 * Demonstrates: Reflection, Annotation processing, Dynamic task creation
 */
public class TaskScanner {

    /**
     * Scans an object for @Scheduled methods and submits them to the scheduler
     */
    public static List<String> scanAndSchedule(Object targetObject, TaskScheduler scheduler) {
        Class<?> clazz = targetObject.getClass();
        List<String> taskIds = new ArrayList<>();

        for (Method method : clazz.getDeclaredMethods()) {
            if (method.isAnnotationPresent(Scheduled.class)) {
                Scheduled annotation = method.getAnnotation(Scheduled.class);
                String taskId = createAndScheduleTask(targetObject, method, annotation, scheduler);
                taskIds.add(taskId);
            }
        }

        return taskIds;
    }

    private static String createAndScheduleTask(Object target, Method method,
                                               Scheduled annotation, TaskScheduler scheduler) {
        method.setAccessible(true);

        String taskName = annotation.name().isEmpty()
                ? method.getName()
                : annotation.name();

        Callable<Object> callable = () -> {
            try {
                return method.invoke(target);
            } catch (Exception e) {
                throw new RuntimeException("Failed to execute scheduled method: " + method.getName(), e);
            }
        };

        Task<Object> task = new Task.Builder<Object>()
                .name(taskName)
                .callable(callable)
                .priority(annotation.priority())
                .delay(annotation.delayMs())
                .build();

        return scheduler.submitTask(task);
    }

    /**
     * Wraps a method with retry logic if @Retry is present
     */
    public static <T> Callable<T> wrapWithRetry(Callable<T> callable, Method method) {
        if (!method.isAnnotationPresent(Retry.class)) {
            return callable;
        }

        Retry retry = method.getAnnotation(Retry.class);

        return () -> {
            int attempts = 0;
            Throwable lastException = null;

            while (attempts < retry.maxAttempts()) {
                try {
                    return callable.call();
                } catch (Throwable e) {
                    lastException = e;
                    attempts++;

                    if (attempts < retry.maxAttempts() && shouldRetry(e, retry)) {
                        Thread.sleep(retry.backoffMs() * attempts);
                    } else {
                        break;
                    }
                }
            }

            throw new RuntimeException("Task failed after " + attempts + " attempts", lastException);
        };
    }

    private static boolean shouldRetry(Throwable e, Retry retry) {
        for (Class<? extends Throwable> retryClass : retry.retryOn()) {
            if (retryClass.isInstance(e)) {
                return true;
            }
        }
        return false;
    }
}
