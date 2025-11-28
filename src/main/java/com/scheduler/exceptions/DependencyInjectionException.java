package com.scheduler.exceptions;

/**
 * Exception thrown during dependency injection failures
 */
public class DependencyInjectionException extends RuntimeException {

    private final Class<?> targetClass;

    public DependencyInjectionException(String message, Class<?> targetClass) {
        super(message);
        this.targetClass = targetClass;
    }

    public DependencyInjectionException(String message, Throwable cause, Class<?> targetClass) {
        super(message, cause);
        this.targetClass = targetClass;
    }

    public Class<?> getTargetClass() {
        return targetClass;
    }

    @Override
    public String toString() {
        return String.format("DependencyInjectionException: %s [Class: %s]",
                getMessage(), targetClass.getName());
    }
}
