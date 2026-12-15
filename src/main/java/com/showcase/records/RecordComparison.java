package com.showcase.records;

import java.util.Objects;

/**
 * Demonstrates the transition from verbose Java 8 POJOs to Java 17 Records (JEP 395).
 * Records provide transparent, immutable data carriers with compiler-generated
 * accessors, equals(), hashCode(), and toString().
 */
public final class RecordComparison {

    private RecordComparison() {
        // Prevent instantiation
    }

    /**
     * Java 8: Immutable Data Transfer Object (POJO).
     * Requires extensive boilerplate:
     * - Explicit private final fields
     * - Full constructor
     * - Accessor methods (getters)
     * - Verbose equals() and hashCode()
     * - Verbose toString()
     */
    public static final class UserDtoJava8 {
        private final Long id;
        private final String username;
        private final String email;

        public UserDtoJava8(Long id, String username, String email) {
            this.id = Objects.requireNonNull(id, "id must not be null");
            this.username = Objects.requireNonNull(username, "username must not be null");
            Objects.requireNonNull(email, "email must not be null");
            this.email = email.trim().toLowerCase();
        }

        public Long getId() {
            return id;
        }

        public String getUsername() {
            return username;
        }

        public String getEmail() {
            return email;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            UserDtoJava8 that = (UserDtoJava8) o;
            return Objects.equals(id, that.id) &&
                    Objects.equals(username, that.username) &&
                    Objects.equals(email, that.email);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id, username, email);
        }

        @Override
        public String toString() {
            return "UserDtoJava8{" +
                    "id=" + id +
                    ", username='" + username + '\'' +
                    ", email='" + email + '\'' +
                    '}';
        }
    }

    /**
     * Java 17: Record (JEP 395).
     * A concise, immutable data carrier.
     * Features demonstrated:
     * - Implicit private final fields and canonical constructor.
     * - Implicit accessors (id(), username(), email()).
     * - Implicit equals(), hashCode(), and toString().
     * - Compact constructor for invariant validation and field normalization.
     */
    public record UserDtoJava17(Long id, String username, String email) {

        /**
         * Compact constructor:
         * Parameters are implicitly declared matching the record components.
         * Assignments to component variables mutate the values passed into the fields.
         */
        public UserDtoJava17 {
            Objects.requireNonNull(id, "id must not be null");
            Objects.requireNonNull(username, "username must not be null");
            Objects.requireNonNull(email, "email must not be null");
            email = email.trim().toLowerCase();
        }
    }
}
