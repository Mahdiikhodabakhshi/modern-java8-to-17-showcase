package com.showcase.io;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Demonstrates stream I/O modernization introduced in Java 9:
 * - InputStream#transferTo(OutputStream)
 * - InputStream#readAllBytes()
 */
public final class ModernIOComparison {

    private static final int BUFFER_SIZE = 8192;

    private ModernIOComparison() {
        // Prevent instantiation
    }

    /**
     * Java 8: Transferring stream data required allocating a manual byte array buffer
     * and writing an imperative loop tracking bytes read and written.
     */
    public static long transferDataJava8(InputStream in, OutputStream out) throws IOException {
        long totalBytes = 0;
        byte[] buffer = new byte[BUFFER_SIZE];
        int bytesRead;
        while ((bytesRead = in.read(buffer)) != -1) {
            out.write(buffer, 0, bytesRead);
            totalBytes += bytesRead;
        }
        return totalBytes;
    }

    /**
     * Java 17 (Java 9): InputStream#transferTo(OutputStream) transfers all remaining bytes
     * to the destination stream with internal buffer management.
     */
    public static long transferDataJava17(InputStream in, OutputStream out) throws IOException {
        return in.transferTo(out);
    }

    /**
     * Java 8: Reading all bytes from an InputStream required a ByteArrayOutputStream
     * and a manual buffer pumping loop.
     */
    public static byte[] readAllBytesJava8(InputStream in) throws IOException {
        try (ByteArrayOutputStream buffer = new ByteArrayOutputStream()) {
            byte[] data = new byte[BUFFER_SIZE];
            int nRead;
            while ((nRead = in.read(data, 0, data.length)) != -1) {
                buffer.write(data, 0, nRead);
            }
            buffer.flush();
            return buffer.toByteArray();
        }
    }

    /**
     * Java 17 (Java 9): InputStream#readAllBytes() directly returns all bytes as a byte array.
     */
    public static byte[] readAllBytesJava17(InputStream in) throws IOException {
        return in.readAllBytes();
    }
}
