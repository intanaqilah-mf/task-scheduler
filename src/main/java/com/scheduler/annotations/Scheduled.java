package com.scheduler.annotations;

import com.scheduler.core.TaskPriority;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom annotation to mark methods for automatic scheduling.
 * Demonstrates: Custom annotations, Reflection, Metadata programming
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Scheduled {
    String name() default "";
    TaskPriority priority() default TaskPriority.MEDIUM;
    long delayMs() default 0;
    boolean async() default true;
}
