package com.showcase.collections;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Demonstrates the evolution of Collection factory methods and Stream capabilities
 * from Java 8 to Java 17 (JEP 269: Convenience Factory Methods for Collections,
 * Stream#toList introduced in Java 16, and takeWhile/dropWhile introduced in Java 9).
 */
public final class CollectionsComparison {

    private CollectionsComparison() {
        // Prevent instantiation
    }

    /**
     * Java 8: Creating unmodifiable collections required wrapping existing collections
     * with Collections.unmodifiableList/Set/Map, resulting in verbosity and potential mutation leakage.
     */
    public static List<String> createUnmodifiableListJava8() {
        List<String> list = new ArrayList<>(Arrays.asList("Alpha", "Beta", "Gamma"));
        return Collections.unmodifiableList(list);
    }

    public static Set<String> createUnmodifiableSetJava8() {
        Set<String> set = new HashSet<>(Arrays.asList("Red", "Green", "Blue"));
        return Collections.unmodifiableSet(set);
    }

    public static Map<String, Integer> createUnmodifiableMapJava8() {
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        return Collections.unmodifiableMap(map);
    }

    /**
     * Java 8: Stream filtering terminating in Collectors.toList(),
     * which yields a mutable ArrayList.
     */
    public static List<String> filterEvenLengthWordsJava8(List<String> words) {
        return words.stream()
                .filter(w -> w.length() % 2 == 0)
                .collect(Collectors.toList());
    }

    /**
     * Java 17 (Java 9 JEP 269): Direct immutable collection factory methods.
     * Truly immutable, memory-efficient, and reject null elements.
     */
    public static List<String> createUnmodifiableListJava17() {
        return List.of("Alpha", "Beta", "Gamma");
    }

    public static Set<String> createUnmodifiableSetJava17() {
        return Set.of("Red", "Green", "Blue");
    }

    public static Map<String, Integer> createUnmodifiableMapJava17() {
        return Map.of("one", 1, "two", 2, "three", 3);
    }

    /**
     * Java 17 (Java 16 Stream#toList): Terminal operation returning an unmodifiable list
     * directly without needing Collectors.toList() or Collectors.toUnmodifiableList().
     */
    public static List<String> filterEvenLengthWordsJava17(List<String> words) {
        return words.stream()
                .filter(w -> w.length() % 2 == 0)
                .toList();
    }

    /**
     * Java 17 (Java 9): takeWhile takes elements as long as the predicate matches,
     * short-circuiting as soon as the first element fails.
     */
    public static List<Integer> takeWhileLessThanJava17(List<Integer> sortedNumbers, int limit) {
        return sortedNumbers.stream()
                .takeWhile(n -> n < limit)
                .toList();
    }

    /**
     * Java 17 (Java 9): dropWhile drops elements as long as the predicate matches,
     * returning the remainder of the stream from the first failure onward.
     */
    public static List<Integer> dropWhileLessThanJava17(List<Integer> sortedNumbers, int limit) {
        return sortedNumbers.stream()
                .dropWhile(n -> n < limit)
                .toList();
    }

    /**
     * Java 8 equivalent of takeWhile (requires manual loop with break).
     */
    public static List<Integer> takeWhileLessThanJava8(List<Integer> sortedNumbers, int limit) {
        List<Integer> result = new ArrayList<>();
        for (Integer n : sortedNumbers) {
            if (n >= limit) {
                break;
            }
            result.add(n);
        }
        return Collections.unmodifiableList(result);
    }

    /**
     * Java 8 equivalent of dropWhile (requires manual loop with boolean flag).
     */
    public static List<Integer> dropWhileLessThanJava8(List<Integer> sortedNumbers, int limit) {
        List<Integer> result = new ArrayList<>();
        boolean dropping = true;
        for (Integer n : sortedNumbers) {
            if (dropping && n < limit) {
                continue;
            }
            dropping = false;
            result.add(n);
        }
        return Collections.unmodifiableList(result);
    }
}
