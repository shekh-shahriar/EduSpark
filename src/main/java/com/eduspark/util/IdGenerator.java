package com.eduspark.util;

import java.time.Year;

/** [OOP: final class, private constructor, static methods] utility that cannot be instantiated or extended. */
public final class IdGenerator {
    private IdGenerator() { }

    public static String receipt() {
        return "RCPT-" + Long.toString(System.currentTimeMillis(), 36).toUpperCase();
    }

    public static String roll(long serial) {
        return String.format("ES-%d-%04d", Year.now().getValue(), serial);
    }
}
