package com.showcase.http;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

/**
 * Demonstrates HTTP client evolution from legacy HttpURLConnection (Java 1.1 - 8)
 * to modern java.net.http.HttpClient standardized in Java 11 (JEP 321).
 */
public final class HttpClientComparison {

    private HttpClientComparison() {
        // Prevent instantiation
    }

    /**
     * Java 8: Legacy HttpURLConnection.
     * Pain points:
     * - Blocking, cumbersome connection lifecycle and stream management.
     * - No native asynchronous or reactive programming support.
     * - No native HTTP/2 or WebSocket support.
     */
    public static String executeGetJava8(String urlString) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) URI.create(urlString).toURL().openConnection();
        try {
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);

            int responseCode = connection.getResponseCode();
            InputStream stream = (responseCode >= 200 && responseCode < 300)
                    ? connection.getInputStream()
                    : connection.getErrorStream();

            if (stream == null) {
                return "";
            }

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                StringBuilder builder = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    if (builder.length() > 0) {
                        builder.append("\n");
                    }
                    builder.append(line);
                }
                return builder.toString();
            }
        } finally {
            connection.disconnect();
        }
    }

    /**
     * Java 17 (Java 11 JEP 321): Synchronous GET request using standard java.net.http.HttpClient.
     * Features:
     * - Fluent request builder pattern.
     * - Native HTTP/2 protocol support with transparent HTTP/1.1 fallback.
     * - Type-safe BodyHandlers.
     */
    public static String executeGetSyncJava17(URI uri) throws IOException, InterruptedException {
        return executeGetSyncJava17(HttpClient.newHttpClient(), uri);
    }

    public static String executeGetSyncJava17(HttpClient client, URI uri) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .timeout(Duration.ofSeconds(5))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return response.body();
    }

    /**
     * Java 17 (Java 11 JEP 321): Asynchronous non-blocking GET returning CompletableFuture.
     */
    public static CompletableFuture<String> executeGetAsyncJava17(URI uri) {
        return executeGetAsyncJava17(HttpClient.newHttpClient(), uri);
    }

    public static CompletableFuture<String> executeGetAsyncJava17(HttpClient client, URI uri) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .timeout(Duration.ofSeconds(5))
                .header("Accept", "application/json")
                .GET()
                .build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(HttpResponse::body);
    }
}
