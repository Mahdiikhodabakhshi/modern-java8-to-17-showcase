package com.showcase;

import com.showcase.collections.CollectionsComparison;
import com.showcase.patternmatching.PatternMatchingComparison;
import com.showcase.records.RecordComparison;
import com.showcase.sealedtypes.SealedTypesComparison;
import com.showcase.stringsfiles.StringsAndFilesComparison;
import com.showcase.switchexpr.SwitchComparison;
import com.showcase.textblocks.TextBlockComparison;
import com.showcase.varinference.VarInferenceComparison;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Java Evolution Core Language Features Tests")
class JavaEvolutionTest {

    @ParameterizedTest
    @EnumSource(SwitchComparison.Status.class)
    @DisplayName("Switch Statement vs Switch Expression produces identical status messages")
    void testSwitchExpressionParity(SwitchComparison.Status status) {
        String msg8 = SwitchComparison.getStatusMessageJava8(status);
        String msg17 = SwitchComparison.getStatusMessageJava17(status);
        assertEquals(msg8, msg17);
    }

    @ParameterizedTest
    @EnumSource(SwitchComparison.Status.class)
    @DisplayName("Switch calculateFeeJava8 vs calculateFeeJava17 parity")
    void testSwitchYieldFeeParity(SwitchComparison.Status status) {
        int fee8 = SwitchComparison.calculateFeeJava8(status, 150);
        int fee17 = SwitchComparison.calculateFeeJava17(status, 150);
        assertEquals(fee8, fee17);
    }

    @Test
    @DisplayName("Record compact constructor enforces null validation")
    void testRecordNullValidation() {
        assertThrows(NullPointerException.class, () -> new RecordComparison.UserDtoJava17(null, "user", "test@test.com"));
        assertThrows(NullPointerException.class, () -> new RecordComparison.UserDtoJava17(1L, null, "test@test.com"));
        assertThrows(NullPointerException.class, () -> new RecordComparison.UserDtoJava17(1L, "user", null));
    }

    @Test
    @DisplayName("Record compact constructor normalizes email and produces equal instances")
    void testRecordNormalizationAndEquality() {
        var record1 = new RecordComparison.UserDtoJava17(42L, "john_doe", "  John.Doe@Example.COM  ");
        var record2 = new RecordComparison.UserDtoJava17(42L, "john_doe", "john.doe@example.com");

        assertEquals("john.doe@example.com", record1.email());
        assertEquals(record1, record2);
        assertEquals(record1.hashCode(), record2.hashCode());
        assertTrue(record1.toString().contains("john_doe"));
    }

    @Test
    @DisplayName("Pattern Matching for instanceof produces exact parity with Java 8 casts")
    void testPatternMatchingParity() {
        Object stringObj = "Sample Test String";
        Object intObj = 25;
        Object doubleObj = 12.345;
        Object otherObj = List.of(1, 2, 3);

        assertEquals(PatternMatchingComparison.formatJava8(stringObj), PatternMatchingComparison.formatJava17(stringObj));
        assertEquals(PatternMatchingComparison.formatJava8(intObj), PatternMatchingComparison.formatJava17(intObj));
        assertEquals(PatternMatchingComparison.formatJava8(doubleObj), PatternMatchingComparison.formatJava17(doubleObj));
        assertEquals(PatternMatchingComparison.formatJava8(otherObj), PatternMatchingComparison.formatJava17(otherObj));
        assertEquals(PatternMatchingComparison.formatJava8(null), PatternMatchingComparison.formatJava17(null));

        assertTrue(PatternMatchingComparison.isNonEmptyStringJava17("Valid"));
        assertFalse(PatternMatchingComparison.isNonEmptyStringJava17("   "));
        assertFalse(PatternMatchingComparison.isNonEmptyStringJava17(null));
        assertFalse(PatternMatchingComparison.isNonEmptyStringJava17(12345));
    }

    @Test
    @DisplayName("Text Blocks vs Java 8 String Concatenation produce identical outputs")
    void testTextBlockParity() {
        String json8 = TextBlockComparison.getJsonPayloadJava8("api-gateway", "internal.network", 8443);
        String json17 = TextBlockComparison.getJsonPayloadJava17("api-gateway", "internal.network", 8443);

        assertEquals(json8, json17);
    }

    @Test
    @DisplayName("Sealed Types: ResultJava8 vs ResultJava17 behavior parity")
    void testSealedTypesParity() {
        var s8 = new SealedTypesComparison.ResultJava8.Success<>("Data 8");
        var f8 = new SealedTypesComparison.ResultJava8.Failure<>("Error 8");
        var s17 = new SealedTypesComparison.ResultJava17.Success<>("Data 17");
        var f17 = new SealedTypesComparison.ResultJava17.Failure<>("Error 17");

        assertTrue(s8.isSuccess());
        assertFalse(f8.isSuccess());
        assertTrue(s17.isSuccess());
        assertFalse(f17.isSuccess());

        assertEquals("Success: Data 17", SealedTypesComparison.describeJava17(s17));
        assertEquals("Failure: Error 17", SealedTypesComparison.describeJava17(f17));
    }

    @Test
    @DisplayName("Var Inference: verify data structure equality and readConfig")
    void testVarInference() throws IOException {
        Map<String, List<String>> map8 = VarInferenceComparison.setupDataJava8();
        Map<String, List<String>> map17 = VarInferenceComparison.setupDataJava17();

        assertEquals(map8, map17);

        byte[] payload = "config.key=true".getBytes(StandardCharsets.UTF_8);
        String res8 = VarInferenceComparison.readConfigJava8(new ByteArrayInputStream(payload));
        String res17 = VarInferenceComparison.readConfigJava17(new ByteArrayInputStream(payload));

        assertEquals(res8, res17);
        assertEquals("config.key=true", res17);
    }

    @Test
    @DisplayName("Collections and Stream.toList() immutability guarantees")
    void testCollectionImmutabilityGuarantees() {
        List<String> words = List.of("apple", "pear", "banana", "kiwi");

        List<String> list8 = CollectionsComparison.filterEvenLengthWordsJava8(words);
        List<String> list17 = CollectionsComparison.filterEvenLengthWordsJava17(words);

        assertEquals(list8, list17);

        // Java 8 Collectors.toList() returns a mutable ArrayList
        assertDoesNotThrow(() -> list8.add("orange"));

        // Java 16+ Stream.toList() returns an unmodifiable list
        assertThrows(UnsupportedOperationException.class, () -> list17.add("orange"));
    }

    @Test
    @DisplayName("Strings and Files convenience methods")
    void testStringsAndFiles() throws IOException {
        assertTrue(StringsAndFilesComparison.isBlankJava17("   \t\n  "));
        assertFalse(StringsAndFilesComparison.isBlankJava17(" hello "));
        assertEquals("abcabcabc", StringsAndFilesComparison.repeatJava17("abc", 3));
        assertEquals("trimmed", StringsAndFilesComparison.stripJava17("   trimmed   "));

        Path temp = Files.createTempFile("test-file-io", ".txt");
        try {
            StringsAndFilesComparison.writeFileJava17(temp, "Hello Modern Java 17!");
            String content = StringsAndFilesComparison.readFileJava17(temp);
            assertEquals("Hello Modern Java 17!", content);
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
