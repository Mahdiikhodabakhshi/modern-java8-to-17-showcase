package com.showcase.stringsfiles;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;

/**
 * Demonstrates modern String enhancements (Java 11 JEP 320/Java 12)
 * and Files I/O convenience methods (Java 11 JEP 330).
 */
public final class StringsAndFilesComparison {

    private StringsAndFilesComparison() {
        // Prevent instantiation
    }

    /**
     * Java 8: Checking if a string is blank requires trimming and checking isEmpty().
     * Note: String#trim() only inspects ASCII space <= U+0020, failing on Unicode whitespaces.
     */
    public static boolean isBlankJava8(String str) {
        return str == null || str.trim().isEmpty();
    }

    /**
     * Java 17 (Java 11): String#isBlank() checks emptiness and full Unicode-aware whitespace.
     */
    public static boolean isBlankJava17(String str) {
        return str == null || str.isBlank();
    }

    /**
     * Java 8: Manual repetition of a string using StringBuilder.
     */
    public static String repeatJava8(String str, int count) {
        if (count < 0) {
            throw new IllegalArgumentException("count cannot be negative");
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(str);
        }
        return sb.toString();
    }

    /**
     * Java 17 (Java 11): String#repeat(int).
     */
    public static String repeatJava17(String str, int count) {
        return str.repeat(count);
    }

    /**
     * Java 8: Stripping whitespace via trim() (ASCII only).
     */
    public static String stripJava8(String str) {
        return str != null ? str.trim() : null;
    }

    /**
     * Java 17 (Java 11): String#strip() handles full Unicode whitespace correctly.
     */
    public static String stripJava17(String str) {
        return str != null ? str.strip() : null;
    }

    /**
     * Java 8: Reading entire file contents into a String via BufferedReader.
     */
    public static String readFileJava8(Path path) throws IOException {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(path.toFile()), StandardCharsets.UTF_8))) {
            return reader.lines().collect(Collectors.joining("\n"));
        }
    }

    /**
     * Java 17 (Java 11): Reading an entire file directly via Files#readString(Path).
     */
    public static String readFileJava17(Path path) throws IOException {
        return Files.readString(path, StandardCharsets.UTF_8);
    }

    /**
     * Java 8: Writing a string to a file via OutputStreamWriter.
     */
    public static void writeFileJava8(Path path, String content) throws IOException {
        try (OutputStreamWriter writer = new OutputStreamWriter(
                new FileOutputStream(path.toFile()), StandardCharsets.UTF_8)) {
            writer.write(content);
        }
    }

    /**
     * Java 17 (Java 11): Writing a string directly via Files#writeString(Path, CharSequence).
     */
    public static void writeFileJava17(Path path, String content) throws IOException {
        Files.writeString(path, content, StandardCharsets.UTF_8);
    }
}
