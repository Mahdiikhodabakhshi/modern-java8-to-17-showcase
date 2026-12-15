package com.showcase.switchexpr;

/**
 * Demonstrates the evolution from Java 8 switch statements to Java 17 switch expressions.
 * Feature introduced in Java 12/13 (preview) and standardized in Java 14 (JEP 361).
 */
public final class SwitchComparison {

    private SwitchComparison() {
        // Prevent instantiation of utility class
    }

    public enum Status {
        PENDING,
        PROCESSING,
        COMPLETED,
        FAILED,
        UNKNOWN
    }

    /**
     * Java 8: Traditional switch statement.
     * Characteristics:
     * - Requires a mutable accumulator variable.
     * - Requires explicit 'break' statements; omitting break causes fall-through bugs.
     * - Does not enforce compile-time exhaustiveness on enums without a default branch.
     * - Statement-only, cannot directly return or assign an expression.
     */
    public static String getStatusMessageJava8(Status status) {
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        String message;
        switch (status) {
            case PENDING:
                message = "Order is awaiting confirmation.";
                break;
            case PROCESSING:
                message = "Order is actively being processed.";
                break;
            case COMPLETED:
                message = "Order has successfully finished.";
                break;
            case FAILED:
                message = "Order processing encountered an error.";
                break;
            case UNKNOWN:
                message = "Order status is unrecognizable.";
                break;
            default:
                message = "Unhandled status.";
                break;
        }
        return message;
    }

    /**
     * Java 17 (JEP 361): Switch expression with arrow syntax.
     * Characteristics:
     * - Evaluates directly as an expression (direct return/assignment).
     * - Arrow syntax ('->') prevents accidental fall-through.
     * - Compile-time exhaustiveness guaranteed without needing a 'default' branch.
     */
    public static String getStatusMessageJava17(Status status) {
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        return switch (status) {
            case PENDING -> "Order is awaiting confirmation.";
            case PROCESSING -> "Order is actively being processed.";
            case COMPLETED -> "Order has successfully finished.";
            case FAILED -> "Order processing encountered an error.";
            case UNKNOWN -> "Order status is unrecognizable.";
        };
    }

    /**
     * Java 17 (JEP 361): Multi-line switch expression branches using the 'yield' keyword.
     * Allows executing statements and then yielding a value back to the expression.
     */
    public static int calculateFeeJava17(Status status, int baseAmount) {
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        return switch (status) {
            case PENDING -> 0;
            case PROCESSING -> {
                int processingFee = 5;
                yield baseAmount + processingFee;
            }
            case COMPLETED -> {
                int completionFee = 10;
                yield baseAmount + completionFee;
            }
            case FAILED -> 1;
            case UNKNOWN -> {
                int auditPenalty = 20;
                yield baseAmount + auditPenalty;
            }
        };
    }

    /**
     * Java 8 equivalent of fee calculation for comparison.
     */
    public static int calculateFeeJava8(Status status, int baseAmount) {
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        int fee;
        switch (status) {
            case PENDING:
                fee = 0;
                break;
            case PROCESSING: {
                int processingFee = 5;
                fee = baseAmount + processingFee;
                break;
            }
            case COMPLETED: {
                int completionFee = 10;
                fee = baseAmount + completionFee;
                break;
            }
            case FAILED:
                fee = 1;
                break;
            case UNKNOWN: {
                int auditPenalty = 20;
                fee = baseAmount + auditPenalty;
                break;
            }
            default:
                throw new IllegalArgumentException("Unsupported status: " + status);
        }
        return fee;
    }
}
