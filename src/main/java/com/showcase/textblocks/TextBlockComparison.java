package com.showcase.textblocks;

/**
 * Demonstrates the transition from Java 8 escaped multi-line strings
 * to Java 17 Text Blocks (standardized in Java 15 via JEP 378).
 */
public final class TextBlockComparison {

    private TextBlockComparison() {
        // Prevent instantiation
    }

    /**
     * Java 8: Multi-line string created using concatenation (+),
     * manual newline escapes (\n), and escaped double quotes (\").
     */
    public static String getJsonPayloadJava8(String serviceName, String host, int port) {
        return "{\n" +
                "  \"service\": \"" + serviceName + "\",\n" +
                "  \"host\": \"" + host + "\",\n" +
                "  \"port\": " + port + "\n" +
                "}";
    }

    /**
     * Java 17 (JEP 378): Multi-line Text Block enclosed in \"\"\".
     * Preserves indentation, eliminates the need to escape double quotes,
     * and utilizes the convenience method String#formatted.
     */
    public static String getJsonPayloadJava17(String serviceName, String host, int port) {
        return """
                {
                  "service": "%s",
                  "host": "%s",
                  "port": %d
                }""".formatted(serviceName, host, port);
    }

    /**
     * Java 17: Multi-line SQL query formatted with a Text Block.
     */
    public static String getSqlQueryJava17(String table, String status) {
        return """
                SELECT id, name, created_at
                FROM %s
                WHERE status = '%s'
                ORDER BY created_at DESC
                """.formatted(table, status);
    }

    /**
     * Java 8 equivalent for SQL query.
     */
    public static String getSqlQueryJava8(String table, String status) {
        return "SELECT id, name, created_at\n" +
                "FROM " + table + "\n" +
                "WHERE status = '" + status + "'\n" +
                "ORDER BY created_at DESC\n";
    }
}
