package com.showcase.predicates;

import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Demonstrates readability improvements for stream filtering and null handling:
 * - Predicate.not() introduced in Java 11 (JEP 323)
 * - Objects.requireNonNullElse() and Objects.requireNonNullElseGet() introduced in Java 9
 */
public final class PredicateComparison {

    private PredicateComparison() {
        // Prevent instantiation
    }

    /**
     * Java 8: Filtering with negated logic required explicit lambda syntax 's -> !s.isEmpty()'
     * because method references cannot be syntactically negated (e.g. '!String::isEmpty' is invalid syntax).
     */
    public static List<String> filterNonEmptyJava8(List<String> list) {
        return list.stream()
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    /**
     * Java 17 (Java 11): Predicate.not() enables fluent method reference negation.
     * Combined with String#isBlank, it cleanly eliminates empty or whitespace-only elements.
     */
    public static List<String> filterNonBlankJava17(List<String> list) {
        return list.stream()
                .filter(Predicate.not(String::isBlank))
                .toList();
    }

    /**
     * Java 8: Fallback to default value using the ternary operator.
     */
    public static String getWithDefaultJava8(String val, String defaultValue) {
        return val != null ? val : defaultValue;
    }

    /**
     * Java 17 (Java 9): Objects.requireNonNullElse() provides a standard, explicit default provider.
     */
    public static String getWithDefaultJava17(String val, String defaultValue) {
        return Objects.requireNonNullElse(val, defaultValue);
    }

    /**
     * Java 17 (Java 9): Objects.requireNonNullElseGet() provides a lazy supplier for default values.
     */
    public static String getWithLazyDefaultJava17(String val, Supplier<String> supplier) {
        return Objects.requireNonNullElseGet(val, supplier);
    }
}
