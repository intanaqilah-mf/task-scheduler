package com.scheduler.di;

import com.scheduler.exceptions.DependencyInjectionException;

import java.lang.reflect.Constructor;
import java.lang.reflect.Parameter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Simple Dependency Injection container.
 * Demonstrates: Reflection, Generics, Factory pattern, Singleton pattern
 */
public class DIContainer {
    private final Map<Class<?>, Object> singletons;
    private final Map<Class<?>, Supplier<?>> factories;
    private final Map<Class<?>, Class<?>> bindings;

    public DIContainer() {
        this.singletons = new ConcurrentHashMap<>();
        this.factories = new ConcurrentHashMap<>();
        this.bindings = new ConcurrentHashMap<>();
    }

    /**
     * Registers a singleton instance
     */
    public <T> void registerSingleton(Class<T> type, T instance) {
        singletons.put(type, instance);
    }

    /**
     * Registers a factory for creating instances
     */
    public <T> void registerFactory(Class<T> type, Supplier<T> factory) {
        factories.put(type, factory);
    }

    /**
     * Binds an interface to an implementation
     */
    public <T> void bind(Class<T> interfaceType, Class<? extends T> implementationType) {
        bindings.put(interfaceType, implementationType);
    }

    /**
     * Resolves and returns an instance of the requested type
     */
    @SuppressWarnings("unchecked")
    public <T> T resolve(Class<T> type) {
        if (singletons.containsKey(type)) {
            return (T) singletons.get(type);
        }

        if (factories.containsKey(type)) {
            return (T) factories.get(type).get();
        }

        Class<?> implementationType = bindings.getOrDefault(type, type);

        if (implementationType.isAnnotationPresent(Injectable.class)) {
            Injectable annotation = implementationType.getAnnotation(Injectable.class);
            if (annotation.singleton()) {
                return (T) singletons.computeIfAbsent(type, k -> createInstance(implementationType));
            }
        }

        return (T) createInstance(implementationType);
    }

    /**
     * Creates an instance using constructor injection
     */
    private Object createInstance(Class<?> type) {
        try {
            Constructor<?> constructor = findInjectableConstructor(type);
            Parameter[] parameters = constructor.getParameters();
            Object[] args = new Object[parameters.length];

            for (int i = 0; i < parameters.length; i++) {
                args[i] = resolve(parameters[i].getType());
            }

            return constructor.newInstance(args);
        } catch (Exception e) {
            throw new DependencyInjectionException(
                    "Failed to create instance of " + type.getName(), e, type);
        }
    }

    /**
     * Finds constructor marked with @Inject or the default constructor
     */
    private Constructor<?> findInjectableConstructor(Class<?> type) {
        for (Constructor<?> constructor : type.getDeclaredConstructors()) {
            if (constructor.isAnnotationPresent(Inject.class)) {
                constructor.setAccessible(true);
                return constructor;
            }
        }

        try {
            Constructor<?> defaultConstructor = type.getDeclaredConstructor();
            defaultConstructor.setAccessible(true);
            return defaultConstructor;
        } catch (NoSuchMethodException e) {
            throw new DependencyInjectionException(
                    "No @Inject constructor or default constructor found for " + type.getName(), type);
        }
    }

    /**
     * Clears all registrations
     */
    public void clear() {
        singletons.clear();
        factories.clear();
        bindings.clear();
    }
}
