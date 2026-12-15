package com.showcase.sealedtypes;

/**
 * Demonstrates Sealed Classes and Interfaces (standardized in Java 17 via JEP 409).
 * Sealed hierarchies allow domain modelers to restrict which classes or interfaces may extend or implement them.
 */
public final class SealedTypesComparison {

    private SealedTypesComparison() {
        // Prevent instantiation
    }

    /**
     * Java 8: Emulating sealed hierarchies using an abstract class with a private constructor
     * and nested static subclasses. External classes cannot subclass ResultJava8.
     */
    public abstract static class ResultJava8<T> {
        private ResultJava8() {
            // Restricts subclassing strictly to nested classes inside ResultJava8
        }

        public abstract boolean isSuccess();

        public static final class Success<T> extends ResultJava8<T> {
            private final T data;

            public Success(T data) {
                this.data = data;
            }

            public T getData() {
                return data;
            }

            @Override
            public boolean isSuccess() {
                return true;
            }
        }

        public static final class Failure<T> extends ResultJava8<T> {
            private final String errorReason;

            public Failure(String errorReason) {
                this.errorReason = errorReason;
            }

            public String getErrorReason() {
                return errorReason;
            }

            @Override
            public boolean isSuccess() {
                return false;
            }
        }
    }

    /**
     * Java 17 (JEP 409): Sealed Interface with permitted Record implementations.
     * Compiler enforces that only Success and Failure can implement ResultJava17.
     */
    public sealed interface ResultJava17<T> permits ResultJava17.Success, ResultJava17.Failure {

        record Success<T>(T data) implements ResultJava17<T> {}

        record Failure<T>(String errorReason) implements ResultJava17<T> {}

        default boolean isSuccess() {
            return this instanceof Success<?>;
        }
    }

    /**
     * Helper to process ResultJava8.
     */
    public static String describeJava8(ResultJava8<?> result) {
        if (result instanceof ResultJava8.Success) {
            ResultJava8.Success<?> s = (ResultJava8.Success<?>) result;
            return "Success: " + s.getData();
        } else if (result instanceof ResultJava8.Failure) {
            ResultJava8.Failure<?> f = (ResultJava8.Failure<?>) result;
            return "Failure: " + f.getErrorReason();
        }
        throw new IllegalArgumentException("Unknown result type: " + result);
    }

    /**
     * Helper to process ResultJava17 using pattern matching for instanceof.
     */
    public static String describeJava17(ResultJava17<?> result) {
        if (result instanceof ResultJava17.Success<?> s) {
            return "Success: " + s.data();
        } else if (result instanceof ResultJava17.Failure<?> f) {
            return "Failure: " + f.errorReason();
        }
        throw new IllegalArgumentException("Unknown result type: " + result);
    }
}
