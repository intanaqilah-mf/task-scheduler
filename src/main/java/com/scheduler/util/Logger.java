package com.scheduler.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Custom logging utility with different log levels.
 * Demonstrates: Singleton pattern, Thread-safety, Enum usage
 */
public class Logger {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
    private static final ConcurrentMap<Class<?>, Logger> loggers = new ConcurrentHashMap<>();

    private final String className;
    private volatile LogLevel level = LogLevel.INFO;

    private Logger(Class<?> clazz) {
        this.className = clazz.getSimpleName();
    }

    public static Logger getLogger(Class<?> clazz) {
        return loggers.computeIfAbsent(clazz, Logger::new);
    }

    public void setLevel(LogLevel level) {
        this.level = level;
    }

    public void debug(String message) {
        log(LogLevel.DEBUG, message, null);
    }

    public void info(String message) {
        log(LogLevel.INFO, message, null);
    }

    public void warn(String message) {
        log(LogLevel.WARN, message, null);
    }

    public void error(String message) {
        log(LogLevel.ERROR, message, null);
    }

    public void error(String message, Throwable throwable) {
        log(LogLevel.ERROR, message, throwable);
    }

    private void log(LogLevel logLevel, String message, Throwable throwable) {
        if (logLevel.ordinal() >= this.level.ordinal()) {
            String timestamp = LocalDateTime.now().format(FORMATTER);
            String logMessage = String.format("[%s] %s [%s] - %s",
                    timestamp, logLevel, className, message);

            switch (logLevel) {
                case ERROR:
                    System.err.println(logMessage);
                    if (throwable != null) {
                        throwable.printStackTrace(System.err);
                    }
                    break;
                default:
                    System.out.println(logMessage);
            }
        }
    }

    public enum LogLevel {
        DEBUG, INFO, WARN, ERROR
    }
}
