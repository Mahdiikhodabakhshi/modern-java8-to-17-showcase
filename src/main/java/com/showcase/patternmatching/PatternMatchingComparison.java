package com.showcase.patternmatching;

/**
 * Demonstrates Pattern Matching for instanceof (standardized in Java 16 via JEP 394).
 * Eliminates repetitive explicit type casting and boilerplate after instanceof checks.
 */
public final class PatternMatchingComparison {

    private PatternMatchingComparison() {
        // Prevent instantiation
    }

    /**
     * Java 8: Explicit instanceof check followed by mandatory explicit cast.
     */
    public static String formatJava8(Object obj) {
        if (obj == null) {
            return "Null object";
        }
        if (obj instanceof String) {
            String s = (String) obj;
            return "String (length=" + s.length() + "): " + s.toUpperCase();
        } else if (obj instanceof Integer) {
            Integer i = (Integer) obj;
            return "Integer: " + (i * 2);
        } else if (obj instanceof Double) {
            Double d = (Double) obj;
            return String.format("Double: %.2f", d);
        } else {
            return "Unknown: " + obj.toString();
        }
    }

    /**
     * Java 17 (JEP 394): Pattern Matching for instanceof.
     * Binds the target variable directly into the local conditional scope without manual casting.
     */
    public static String formatJava17(Object obj) {
        if (obj == null) {
            return "Null object";
        }
        if (obj instanceof String s) {
            return "String (length=" + s.length() + "): " + s.toUpperCase();
        } else if (obj instanceof Integer i) {
            return "Integer: " + (i * 2);
        } else if (obj instanceof Double d) {
            return String.format("Double: %.2f", d);
        } else {
            return "Unknown: " + obj.toString();
        }
    }

    /**
     * Java 17: Pattern variable scoped conditionally with short-circuit evaluation.
     */
    public static boolean isNonEmptyStringJava17(Object obj) {
        return obj instanceof String s && !s.isBlank();
    }

    /**
     * Java 8 equivalent of the conditional pattern check.
     */
    public static boolean isNonEmptyStringJava8(Object obj) {
        if (obj instanceof String) {
            String s = (String) obj;
            return !s.trim().isEmpty();
        }
        return false;
    }
}
