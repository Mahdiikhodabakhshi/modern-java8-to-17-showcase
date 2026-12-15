package com.showcase;

import com.showcase.concurrency.ConcurrencyComparison;
import com.showcase.http.HttpClientComparison;
import com.showcase.io.ModernIOComparison;
import com.showcase.optionals.OptionalComparison;
import com.showcase.predicates.PredicateComparison;
import com.showcase.streams.StreamEnhancementsComparison;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Expanded Java Features Tests (API, Concurrency, I/O, Networking)")
class ExpandedJavaFeaturesTest {

    @Test
    @DisplayName("1. testOptionalEvolution(): Verifies extraction, or() chaining, and stream flatMap")
    void testOptionalEvolution() {
        Optional<String> present = Optional.of("ModernJava");
        Optional<String> empty = Optional.empty();
        Optional<String> backup = Optional.of("BackupService");

        // Present & Empty extraction parity
        assertEquals(OptionalComparison.extractValueJava8(present), OptionalComparison.extractValueJava17(present));
        assertEquals(OptionalComparison.extractValueJava8(empty), OptionalComparison.extractValueJava17(empty));

        // Fallback chaining with or()
        assertEquals(Optional.of("ModernJava"), OptionalComparison.chainFallbackJava17(present, backup));
        assertEquals(Optional.of("BackupService"), OptionalComparison.chainFallbackJava17(empty, backup));
        assertEquals(OptionalComparison.chainFallbackJava8(empty, backup), OptionalComparison.chainFallbackJava17(empty, backup));

        // Stream unwrapping
        List<Optional<String>> optionalList = Arrays.asList(
                Optional.of("First"),
                Optional.empty(),
                Optional.of("Second"),
                Optional.empty(),
                Optional.of("Third")
        );

        List<String> unwrapped8 = OptionalComparison.unwrapStreamsJava8(optionalList);
        List<String> unwrapped17 = OptionalComparison.unwrapStreamsJava17(optionalList);

        assertEquals(List.of("First", "Second", "Third"), unwrapped17);
        assertEquals(unwrapped8, unwrapped17);
    }

    @Test
    @DisplayName("2. testCollectorsTeeingAndSlicing(): Verifies teeing stats, takeWhile, and dropWhile")
    void testCollectorsTeeingAndSlicing() {
        List<Integer> dataset = List.of(10, 20, 30, 40, 50);

        StreamEnhancementsComparison.Stats stats8 = StreamEnhancementsComparison.summarizeJava8(dataset);
        StreamEnhancementsComparison.Stats stats17 = StreamEnhancementsComparison.summarizeJava17(dataset);

        assertEquals(stats8, stats17);
        assertEquals(5L, stats17.count());
        assertEquals(30.0, stats17.average());

        // Empty list handling
        StreamEnhancementsComparison.Stats emptyStats = StreamEnhancementsComparison.summarizeJava17(List.of());
        assertEquals(0L, emptyStats.count());
        assertEquals(0.0, emptyStats.average());

        // Stream slicing (takeWhile and dropWhile)
        List<Integer> sorted = List.of(2, 4, 6, 8, 10, 12, 14, 16);
        int threshold = 10;

        List<Integer> taken8 = StreamEnhancementsComparison.filterUntilLimitJava8(sorted, threshold);
        List<Integer> taken17 = StreamEnhancementsComparison.filterUntilLimitJava17(sorted, threshold);
        assertEquals(List.of(2, 4, 6, 8), taken17);
        assertEquals(taken8, taken17);

        List<Integer> dropped8 = StreamEnhancementsComparison.dropUntilLimitJava8(sorted, threshold);
        List<Integer> dropped17 = StreamEnhancementsComparison.dropUntilLimitJava17(sorted, threshold);
        assertEquals(List.of(10, 12, 14, 16), dropped17);
        assertEquals(dropped8, dropped17);
    }

    @Test
    @DisplayName("3. testInputStreamTransferAndReadAll(): Verifies transferTo and readAllBytes byte parity")
    void testInputStreamTransferAndReadAll() throws IOException {
        byte[] original = new byte[24_000];
        for (int i = 0; i < original.length; i++) {
            original[i] = (byte) (i % 127);
        }

        // Test transferData parity
        ByteArrayOutputStream out8 = new ByteArrayOutputStream();
        ByteArrayOutputStream out17 = new ByteArrayOutputStream();

        long bytes8 = ModernIOComparison.transferDataJava8(new ByteArrayInputStream(original), out8);
        long bytes17 = ModernIOComparison.transferDataJava17(new ByteArrayInputStream(original), out17);

        assertEquals(original.length, bytes17);
        assertEquals(bytes8, bytes17);
        assertArrayEquals(out8.toByteArray(), out17.toByteArray());

        // Test readAllBytes parity
        byte[] read8 = ModernIOComparison.readAllBytesJava8(new ByteArrayInputStream(original));
        byte[] read17 = ModernIOComparison.readAllBytesJava17(new ByteArrayInputStream(original));

        assertEquals(original.length, read17.length);
        assertArrayEquals(read8, read17);
        assertArrayEquals(original, read17);
    }

    @Test
    @DisplayName("4. testCompletableFutureTimeouts(): Verifies orTimeout and completeOnTimeout with delayedExecutor")
    void testCompletableFutureTimeouts() throws Exception {
        // Case A: orTimeout triggers ExecutionException wrapping TimeoutException using delayedExecutor
        var delayedFuture = new CompletableFuture<String>();
        CompletableFuture.delayedExecutor(500, TimeUnit.MILLISECONDS).execute(() -> delayedFuture.complete("CompletedLate"));
        var timedOutFuture = ConcurrencyComparison.withTimeoutJava17(delayedFuture, 50);

        ExecutionException exception = assertThrows(ExecutionException.class, timedOutFuture::get);
        assertInstanceOf(TimeoutException.class, exception.getCause());

        // Case B: completeOnTimeout returns default fallback value upon timeout using delayedExecutor
        var delayedWithFallback = new CompletableFuture<String>();
        CompletableFuture.delayedExecutor(500, TimeUnit.MILLISECONDS).execute(() -> delayedWithFallback.complete("CompletedLate"));
        var fallbackFuture = ConcurrencyComparison.withFallbackTimeoutJava17(
                delayedWithFallback, "DefaultFallback", 50);

        assertEquals("DefaultFallback", fallbackFuture.get(1, TimeUnit.SECONDS));

        // Case C: Value completed prior to timeout should return normally
        var fastFuture = new CompletableFuture<String>();
        CompletableFuture.delayedExecutor(10, TimeUnit.MILLISECONDS).execute(() -> fastFuture.complete("FastSuccess"));
        var normalFuture = ConcurrencyComparison.withFallbackTimeoutJava17(
                fastFuture, "DefaultFallback", 500);

        assertEquals("FastSuccess", normalFuture.get(1, TimeUnit.SECONDS));

        // Case D: Flow reactive streams batch processing
        List<String> items = List.of("A", "B", "C", "D");
        List<String> processed = ConcurrencyComparison.processFlowBatch(items);
        assertEquals(items, processed);
    }

    @Test
    @DisplayName("5. testPredicateNotAndRequireNonNullElse(): Verifies Predicate.not and null fallbacks")
    void testPredicateNotAndRequireNonNullElse() {
        List<String> rawData = Arrays.asList("hello", "", "   ", "world", "\t\n", "java");

        List<String> nonEmpty8 = PredicateComparison.filterNonEmptyJava8(rawData);
        List<String> nonBlank17 = PredicateComparison.filterNonBlankJava17(rawData);

        // Java 8 filter (!isEmpty) leaves whitespace strings intact
        assertEquals(Arrays.asList("hello", "   ", "world", "\t\n", "java"), nonEmpty8);
        // Java 17 filter (Predicate.not(isBlank)) strips whitespace-only strings
        assertEquals(List.of("hello", "world", "java"), nonBlank17);

        // Null fallbacks
        assertEquals("Fallback", PredicateComparison.getWithDefaultJava8(null, "Fallback"));
        assertEquals("Value", PredicateComparison.getWithDefaultJava8("Value", "Fallback"));

        assertEquals("Fallback", PredicateComparison.getWithDefaultJava17(null, "Fallback"));
        assertEquals("Value", PredicateComparison.getWithDefaultJava17("Value", "Fallback"));

        assertEquals("LazyFallback", PredicateComparison.getWithLazyDefaultJava17(null, () -> "LazyFallback"));
        assertEquals("DirectValue", PredicateComparison.getWithLazyDefaultJava17("DirectValue", () -> "LazyFallback"));

        assertThrows(NullPointerException.class, () -> Objects.requireNonNullElse(null, null));
    }

    @Test
    @DisplayName("6. testHttpClientRequestBuilder(): Verifies modern HttpRequest and URI configuration")
    void testHttpClientRequestBuilder() {
        URI uri = URI.create("https://api.example.com/data");
        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .header("Accept", "application/json")
                .GET()
                .build();

        assertEquals(uri, request.uri());
        assertEquals("GET", request.method());
        assertEquals(List.of("application/json"), request.headers().allValues("Accept"));
    }
}
