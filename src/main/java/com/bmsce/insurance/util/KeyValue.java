package com.bmsce.insurance.util;

/**
 * Generic key-value container used for policy summaries and category counts.
 * Demonstrates Week 13 Java Concept: Generics and Auto-boxing (with Integer and Double).
 */
public class KeyValue<T, U> {

    private final T key;
    private final U value;

    public KeyValue(T key, U value) {
        this.key = key;
        this.value = value;
    }

    public T getKey() {
        return key;
    }

    public U getValue() {
        return value;
    }

    @Override
    public String toString() {
        return key + " => " + value;
    }
}
