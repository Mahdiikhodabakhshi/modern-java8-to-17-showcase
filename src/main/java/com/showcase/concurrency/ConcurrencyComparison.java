package com.showcase.concurrency;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Flow;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.SubmissionPublisher;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Demonstrates Concurrency and Reactive enhancements:
 * - CompletableFuture timeouts (orTimeout and completeOnTimeout) introduced in Java 9
 * - Reactive Streams API via java.util.concurrent.Flow introduced in Java 9 (JEP 266)
 */
public final class ConcurrencyComparison {

    private ConcurrencyComparison() {
        // Prevent instantiation
    }

    /**
     * Java 8: CompletableFuture lacked native timeout support.
     * Enforcing timeouts required maintaining an external ScheduledExecutorService
     * and imperatively invoking completeExceptionally().
     */
    public static CompletableFuture<String> withTimeoutJava8(
            CompletableFuture<String> future,
            long timeoutMs,
            ScheduledExecutorService scheduler) {

        scheduler.schedule(() -> {
            if (!future.isDone()) {
                future.completeExceptionally(new TimeoutException("Timeout after " + timeoutMs + " ms"));
            }
        }, timeoutMs, TimeUnit.MILLISECONDS);

        return future;
    }

    /**
     * Java 17 (Java 9): Native CompletableFuture#orTimeout().
     * Automatically completes exceptionally with java.util.concurrent.TimeoutException
     * if not completed within the given duration.
     */
    public static CompletableFuture<String> withTimeoutJava17(CompletableFuture<String> future, long timeoutMs) {
        return future.orTimeout(timeoutMs, TimeUnit.MILLISECONDS);
    }

    /**
     * Java 17 (Java 9): Native CompletableFuture#completeOnTimeout().
     * Automatically completes with the default fallback value if the timeout expires.
     */
    public static CompletableFuture<String> withFallbackTimeoutJava17(
            CompletableFuture<String> future,
            String fallback,
            long timeoutMs) {
        return future.completeOnTimeout(fallback, timeoutMs, TimeUnit.MILLISECONDS);
    }

    /**
     * Java 17 (Java 9 JEP 266): java.util.concurrent.Flow Reactive Streams.
     * Demonstrates publisher-subscriber interaction with backpressure demand signaling.
     */
    public static List<String> processFlowBatch(List<String> items) {
        List<String> received = new ArrayList<>();
        CompletableFuture<Void> done = new CompletableFuture<>();

        try (SubmissionPublisher<String> publisher = new SubmissionPublisher<>()) {
            publisher.subscribe(new Flow.Subscriber<String>() {
                private Flow.Subscription subscription;

                @Override
                public void onSubscribe(Flow.Subscription subscription) {
                    this.subscription = subscription;
                    this.subscription.request(1); // Request initial item
                }

                @Override
                public void onNext(String item) {
                    received.add(item);
                    subscription.request(1); // Demand next item (backpressure control)
                }

                @Override
                public void onError(Throwable throwable) {
                    done.completeExceptionally(throwable);
                }

                @Override
                public void onComplete() {
                    done.complete(null);
                }
            });

            for (String item : items) {
                publisher.submit(item);
            }
        } // Closing the SubmissionPublisher automatically signals onComplete to subscribers

        done.join();
        return received;
    }
}
