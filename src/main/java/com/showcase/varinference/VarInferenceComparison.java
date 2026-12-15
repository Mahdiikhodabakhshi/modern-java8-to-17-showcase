package com.showcase.varinference;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Demonstrates Local-Variable Type Inference (var), introduced in Java 10 (JEP 286).
 * Reduces boilerplate ceremony while preserving compile-time static type safety.
 */
public final class VarInferenceComparison {

    private VarInferenceComparison() {
        // Prevent instantiation
    }

    /**
     * Java 8: Explicit, redundant type declarations on both declaration and instantiation.
     */
    public static Map<String, List<String>> setupDataJava8() {
        Map<String, List<String>> map = new HashMap<String, List<String>>();
        List<String> adminRoles = new ArrayList<String>();
        adminRoles.add("READ");
        adminRoles.add("WRITE");
        adminRoles.add("DELETE");
        map.put("admin", adminRoles);

        List<String> userRoles = new ArrayList<String>();
        userRoles.add("READ");
        map.put("user", userRoles);

        return map;
    }

    /**
     * Java 17 (JEP 286): Local-Variable Type Inference with 'var'.
     * The compiler infers static types cleanly without losing type checking.
     */
    public static Map<String, List<String>> setupDataJava17() {
        var userRoles = new HashMap<String, List<String>>();
        var adminRoles = new ArrayList<String>();
        adminRoles.add("READ");
        adminRoles.add("WRITE");
        adminRoles.add("DELETE");
        userRoles.put("admin", adminRoles);

        var memberRoles = new ArrayList<String>();
        memberRoles.add("READ");
        userRoles.put("user", memberRoles);

        return userRoles;
    }

    /**
     * Java 8: Reading an InputStream with manual byte loop and verbose stream variables.
     */
    public static String readConfigJava8(InputStream inputStream) throws IOException {
        try (InputStream in = inputStream;
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    /**
     * Java 17: Reading an InputStream using 'var' inside try-with-resources
     * and Java 9's InputStream#readAllBytes().
     */
    public static String readConfigJava17(InputStream inputStream) throws IOException {
        try (var in = inputStream) {
            var bytes = in.readAllBytes();
            return new String(bytes, StandardCharsets.UTF_8);
        }
    }
}
