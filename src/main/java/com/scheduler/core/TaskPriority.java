package com.scheduler.core;

/**
 * Enum representing task priority levels.
 * Higher priority tasks are executed first.
 */
public enum TaskPriority {
    CRITICAL(0),
    HIGH(1),
    MEDIUM(2),
    LOW(3),
    BACKGROUND(4);

    private final int level;

    TaskPriority(int level) {
        this.level = level;
    }

    public int getLevel() {
        return level;
    }

    public boolean isHigherThan(TaskPriority other) {
        return this.level < other.level;
    }
}
