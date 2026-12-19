package com.xuanfeiboss.modonomicon_tasks.bookscript;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Small reflection helper used to edit Modonomicon model objects in place from scripts. */
final class Reflect {
    private static final Map<String, Field> CACHE = new ConcurrentHashMap<>();

    private Reflect() {
    }

    static Field field(Class<?> type, String name) {
        String key = type.getName() + "#" + name;
        Field cached = CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        Class<?> current = type;
        while (current != null) {
            try {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                CACHE.put(key, field);
                return field;
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new IllegalArgumentException("Field '" + name + "' does not exist on " + type.getName());
    }

    static boolean hasField(Class<?> type, String name) {
        Class<?> current = type;
        while (current != null) {
            try {
                current.getDeclaredField(name);
                return true;
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        return false;
    }

    static Object get(Object target, String name) {
        try {
            return field(target.getClass(), name).get(target);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Cannot read field '" + name + "' from " + target.getClass().getName(), e);
        }
    }

    @SuppressWarnings("unchecked")
    static <T> T get(Object target, String name, Class<T> expected) {
        return (T) get(target, name);
    }

    static void set(Object target, String name, Object value) {
        try {
            field(target.getClass(), name).set(target, value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Cannot write field '" + name + "' on " + target.getClass().getName(), e);
        }
    }
}
