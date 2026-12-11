package com.demo.selenium.utils;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Generates unique, traceable test data compliant with Mini Shop validation rules.
 */
public final class DataGenerator {

    private static final AtomicInteger COUNTER = new AtomicInteger(10);
    private static final DateTimeFormatter SHORT_TIME = DateTimeFormatter.ofPattern("HHmmss");

    private DataGenerator() {
    }

    public static String uniqueSuffix() {
        return LocalTime.now().format(SHORT_TIME) + COUNTER.getAndIncrement();
    }

    /**
     * Generates a valid username (4..20 chars, only letters, digits, underscore).
     */
    public static String uniqueUsername(String tag) {
        String cleanTag = tag.replaceAll("[^a-zA-Z0-9_]", "");
        if (cleanTag.length() > 4) {
            cleanTag = cleanTag.substring(0, 4);
        }
        String candidate = "auto_" + cleanTag + "_" + uniqueSuffix();
        return candidate.length() > 20 ? candidate.substring(0, 20) : candidate;
    }

    public static String uniqueEmail(String tag) {
        String cleanTag = tag.replaceAll("[^a-zA-Z0-9]", "").toLowerCase();
        return "auto_" + cleanTag + "_" + uniqueSuffix() + "@test.vn";
    }

    public static String uniqueProductCode(String prefix) {
        String cleanPrefix = prefix.replaceAll("[^a-zA-Z0-9]", "");
        return cleanPrefix + uniqueSuffix();
    }
}
