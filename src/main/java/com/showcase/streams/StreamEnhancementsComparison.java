package com.showcase.streams;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Demonstrates modern Stream API enhancements:
 * - Collectors.teeing() introduced in Java 12
 * - Conditional stream slicing (takeWhile and dropWhile) introduced in Java 9
 * - Stream.toList() introduced in Java 16
 */
public final class StreamEnhancementsComparison {

    private StreamEnhancementsComparison() {
        // Prevent instantiation
    }

    /**
     * Immutable data carrier representing combined statistical metrics.
     */
    public record Stats(double average, long count) {}

    /**
     * Java 8: Multi-pass calculation or custom mutable accumulator
     * required to compute both average and count in a single flow.
     */
    public static Stats summarizeJava8(List<Integer> numbers) {
        if (numbers == null || numbers.isEmpty()) {
            return new Stats(0.0, 0L);
        }
        long count = numbers.size();
        double sum = 0.0;
        for (Integer n : numbers) {
            sum += n;
        }
        double average = sum / count;
        return new Stats(average, count);
    }

    /**
     * Java 17 (Java 12 JEP 325 / Collectors.teeing):
     * Single-pass execution combining two downstream collectors into a final composite result.
     */
    public static Stats summarizeJava17(List<Integer> numbers) {
        if (numbers == null) {
            return new Stats(0.0, 0L);
        }
        return numbers.stream().collect(
                Collectors.teeing(
                        Collectors.averagingDouble(Integer::doubleValue),
                        Collectors.counting(),
                        Stats::new
                )
        );
    }

    /**
     * Java 8: Early termination required an imperative loop with 'break',
     * because Stream#filter() eagerly examines all elements.
     */
    public static List<Integer> filterUntilLimitJava8(List<Integer> sortedNumbers, int threshold) {
        List<Integer> result = new ArrayList<>();
        for (Integer n : sortedNumbers) {
            if (n >= threshold) {
                break;
            }
            result.add(n);
        }
        return result;
    }

    /**
     * Java 17 (Java 9): stream.takeWhile() terminates processing at the first failing element.
     */
    public static List<Integer> filterUntilLimitJava17(List<Integer> sortedNumbers, int threshold) {
        return sortedNumbers.stream()
                .takeWhile(n -> n < threshold)
                .toList();
    }

    /**
     * Java 8: Skipping elements until a condition fails required stateful iteration flags.
     */
    public static List<Integer> dropUntilLimitJava8(List<Integer> sortedNumbers, int threshold) {
        List<Integer> result = new ArrayList<>();
        boolean dropping = true;
        for (Integer n : sortedNumbers) {
            if (dropping && n < threshold) {
                continue;
            }
            dropping = false;
            result.add(n);
        }
        return result;
    }

    /**
     * Java 17 (Java 9): stream.dropWhile() discards elements until the predicate condition fails.
     */
    public static List<Integer> dropUntilLimitJava17(List<Integer> sortedNumbers, int threshold) {
        return sortedNumbers.stream()
                .dropWhile(n -> n < threshold)
                .toList();
    }
}
