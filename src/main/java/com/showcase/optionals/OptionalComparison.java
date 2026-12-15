package com.showcase.optionals;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Demonstrates the enhancements to java.util.Optional introduced across Java 9 and 11.
 * - Java 9: ifPresentOrElse(), or(), stream()
 * - Java 11: isEmpty()
 */
public final class OptionalComparison {

    private OptionalComparison() {
        // Prevent instantiation
    }

    /**
     * Java 8: Value extraction requiring verbose isPresent() / get() branches.
     */
    public static String extractValueJava8(Optional<String> opt) {
        if (opt.isPresent()) {
            return "Found: " + opt.get();
        } else {
            return "Value missing";
        }
    }

    /**
     * Java 17: Uses opt.isEmpty() (Java 11) and opt.ifPresentOrElse() (Java 9).
     */
    public static String extractValueJava17(Optional<String> opt) {
        if (opt.isEmpty()) {
            return "Value missing";
        }
        var container = new StringBuilder();
        opt.ifPresentOrElse(
                val -> container.append("Found: ").append(val),
                () -> container.append("Value missing")
        );
        return container.toString();
    }

    /**
     * Java 8: Fallback chaining requiring imperative isPresent() checking.
     */
    public static Optional<String> chainFallbackJava8(Optional<String> first, Optional<String> second) {
        if (first.isPresent()) {
            return first;
        } else {
            return second;
        }
    }

    /**
     * Java 17 (Java 9): Optional#or() provides fluent, lazy fallback composition.
     */
    public static Optional<String> chainFallbackJava17(Optional<String> first, Optional<String> second) {
        return first.or(() -> second);
    }

    /**
     * Java 8: Unwrapping a collection of Optionals via filter() and map().
     */
    public static List<String> unwrapStreamsJava8(List<Optional<String>> optionals) {
        return optionals.stream()
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());
    }

    /**
     * Java 17 (Java 9): Optional#stream() seamlessly bridges Optional with Stream#flatMap.
     */
    public static List<String> unwrapStreamsJava17(List<Optional<String>> optionals) {
        return optionals.stream()
                .flatMap(Optional::stream)
                .toList();
    }
}
