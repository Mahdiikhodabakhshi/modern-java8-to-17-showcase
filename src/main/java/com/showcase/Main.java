package com.showcase;

import com.showcase.collections.CollectionsComparison;
import com.showcase.concurrency.ConcurrencyComparison;
import com.showcase.http.HttpClientComparison;
import com.showcase.io.ModernIOComparison;
import com.showcase.optionals.OptionalComparison;
import com.showcase.patternmatching.PatternMatchingComparison;
import com.showcase.predicates.PredicateComparison;
import com.showcase.records.RecordComparison;
import com.showcase.sealedtypes.SealedTypesComparison;
import com.showcase.streams.StreamEnhancementsComparison;
import com.showcase.stringsfiles.StringsAndFilesComparison;
import com.showcase.switchexpr.SwitchComparison;
import com.showcase.textblocks.TextBlockComparison;
import com.showcase.varinference.VarInferenceComparison;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Main application runner demonstrating side-by-side execution
 * of Java 8 idioms against modern Java 17 LTS features.
 */
public class Main {

    private static final String BANNER_DELIMITER = "=".repeat(80);
    private static final String SECTION_DELIMITER = "-".repeat(80);

    public static void main(String[] args) throws Exception {
        System.out.println(BANNER_DELIMITER);
        System.out.println("   MODERN JAVA (JDK 8 -> JDK 17 LTS) EDUCATIONAL SHOWCASE");
        System.out.println(BANNER_DELIMITER);

        runSwitchComparison();
        runRecordComparison();
        runPatternMatchingComparison();
        runTextBlockComparison();
        runSealedTypesComparison();
        runVarInferenceComparison();
        runCollectionsComparison();
        runStringsAndFilesComparison();
        runOptionalComparison();
        runStreamEnhancementsComparison();
        runHttpClientComparison();
        runConcurrencyComparison();
        runModernIOComparison();
        runPredicateComparison();

        System.out.println(BANNER_DELIMITER);
        System.out.println("All demonstration modules executed successfully!");
        System.out.println(BANNER_DELIMITER);
    }

    private static void printHeader(String title) {
        System.out.println("\n" + BANNER_DELIMITER);
        System.out.println("MODULE: " + title);
        System.out.println(SECTION_DELIMITER);
    }

    private static void runSwitchComparison() {
        printHeader("Switch Expressions (Java 14 JEP 361)");
        SwitchComparison.Status status = SwitchComparison.Status.COMPLETED;

        String msg8 = SwitchComparison.getStatusMessageJava8(status);
        String msg17 = SwitchComparison.getStatusMessageJava17(status);
        int fee17 = SwitchComparison.calculateFeeJava17(SwitchComparison.Status.PROCESSING, 100);

        System.out.println("[Java 8  Switch Statement]  : " + msg8);
        System.out.println("[Java 17 Switch Expression] : " + msg17);
        System.out.println("[Java 17 Yield Calculation] : Base $100 + Fee = $" + fee17);
    }

    private static void runRecordComparison() {
        printHeader("Records vs. POJOs (Java 16 JEP 395)");
        var pojo8 = new RecordComparison.UserDtoJava8(101L, "ada_lovelace", "ADA@EXAMPLE.COM ");
        var record17 = new RecordComparison.UserDtoJava17(101L, "ada_lovelace", "ADA@EXAMPLE.COM ");

        System.out.println("[Java 8  POJO]   : " + pojo8);
        System.out.println("[Java 17 Record] : " + record17);
        System.out.println("[Java 17 Compact Constructor Normalized Email] : " + record17.email());
    }

    private static void runPatternMatchingComparison() {
        printHeader("Pattern Matching for instanceof (Java 16 JEP 394)");
        Object strObj = "Modern Java 17";
        Object numObj = 42;

        System.out.println("[Java 8  Cast]     : " + PatternMatchingComparison.formatJava8(strObj));
        System.out.println("[Java 17 Pattern]  : " + PatternMatchingComparison.formatJava17(strObj));
        System.out.println("[Java 8  Cast Num] : " + PatternMatchingComparison.formatJava8(numObj));
        System.out.println("[Java 17 Patt Num] : " + PatternMatchingComparison.formatJava17(numObj));
    }

    private static void runTextBlockComparison() {
        printHeader("Text Blocks (Java 15 JEP 378)");
        String json8 = TextBlockComparison.getJsonPayloadJava8("order-service", "localhost", 8080);
        String json17 = TextBlockComparison.getJsonPayloadJava17("order-service", "localhost", 8080);

        System.out.println("[Java 8  Concatenated JSON]:\n" + json8);
        System.out.println("[Java 17 Text Block JSON]:\n" + json17);
    }

    private static void runSealedTypesComparison() {
        printHeader("Sealed Classes & Interfaces (Java 17 JEP 409)");
        var success8 = new SealedTypesComparison.ResultJava8.Success<>("Payload loaded");
        var success17 = new SealedTypesComparison.ResultJava17.Success<>("Payload loaded");

        System.out.println("[Java 8  Private-Constructor Sealed Hierarchy] : " + SealedTypesComparison.describeJava8(success8));
        System.out.println("[Java 17 Sealed Interface + Record Permitted]  : " + SealedTypesComparison.describeJava17(success17));
    }

    private static void runVarInferenceComparison() throws Exception {
        printHeader("Local-Variable Type Inference (Java 10 JEP 286)");
        var data8 = VarInferenceComparison.setupDataJava8();
        var data17 = VarInferenceComparison.setupDataJava17();

        byte[] sample = "key=value\nversion=17".getBytes(StandardCharsets.UTF_8);
        String config17 = VarInferenceComparison.readConfigJava17(new ByteArrayInputStream(sample));

        System.out.println("[Java 8  Verbose Types] Map keys: " + data8.keySet());
        System.out.println("[Java 17 Inferred 'var'] Map keys: " + data17.keySet());
        System.out.println("[Java 17 'var' + try-with-resources + readAllBytes()]:\n" + config17);
    }

    private static void runCollectionsComparison() {
        printHeader("Collections & Stream Improvements (Java 9, 11, 16)");
        List<String> unmodifiable8 = CollectionsComparison.createUnmodifiableListJava8();
        List<String> unmodifiable17 = CollectionsComparison.createUnmodifiableListJava17();

        List<Integer> sorted = List.of(2, 4, 6, 8, 10, 12, 14);
        List<Integer> taken = CollectionsComparison.takeWhileLessThanJava17(sorted, 9);
        List<Integer> dropped = CollectionsComparison.dropWhileLessThanJava17(sorted, 9);

        System.out.println("[Java 8  Collections.unmodifiableList] : " + unmodifiable8);
        System.out.println("[Java 17 List.of() Immutable Factory]  : " + unmodifiable17);
        System.out.println("[Java 17 Stream#takeWhile (< 9)]        : " + taken);
        System.out.println("[Java 17 Stream#dropWhile (< 9)]        : " + dropped);
    }

    private static void runStringsAndFilesComparison() throws Exception {
        printHeader("String & Files Convenience APIs (Java 11 JEP 320 / JEP 330)");
        String sampleWhitespace = "   ";
        System.out.println("[Java 8  trim().isEmpty()] : " + StringsAndFilesComparison.isBlankJava8(sampleWhitespace));
        System.out.println("[Java 17 String#isBlank()] : " + StringsAndFilesComparison.isBlankJava17(sampleWhitespace));
        System.out.println("[Java 17 String#repeat(3)] : " + StringsAndFilesComparison.repeatJava17("ModernJava-", 3));

        Path tempFile = Files.createTempFile("showcase", ".txt");
        try {
            StringsAndFilesComparison.writeFileJava17(tempFile, "Java 17 Files.writeString() and readString()!");
            String content = StringsAndFilesComparison.readFileJava17(tempFile);
            System.out.println("[Java 17 Files#readString()] Content: " + content);
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    private static void runOptionalComparison() {
        printHeader("Optional Enhancements (Java 9 JEP 269 & Java 11)");
        Optional<String> emptyOpt = Optional.empty();
        Optional<String> presentOpt = Optional.of("Active Service");
        Optional<String> fallbackOpt = Optional.of("Secondary Service");

        String val8 = OptionalComparison.extractValueJava8(presentOpt);
        String val17 = OptionalComparison.extractValueJava17(presentOpt);
        Optional<String> chained = OptionalComparison.chainFallbackJava17(emptyOpt, fallbackOpt);

        List<Optional<String>> list = Arrays.asList(Optional.of("A"), Optional.empty(), Optional.of("B"));
        List<String> unwrapped = OptionalComparison.unwrapStreamsJava17(list);

        System.out.println("[Java 8  extractValue] : " + val8);
        System.out.println("[Java 17 extractValue] : " + val17);
        System.out.println("[Java 17 Optional#or]  : " + chained.orElse("none"));
        System.out.println("[Java 17 Optional#stream flatMap] : " + unwrapped);
    }

    private static void runStreamEnhancementsComparison() {
        printHeader("Stream Collectors.teeing() & Slicing (Java 12)");
        List<Integer> scores = List.of(10, 20, 30, 40, 50);

        StreamEnhancementsComparison.Stats stats8 = StreamEnhancementsComparison.summarizeJava8(scores);
        StreamEnhancementsComparison.Stats stats17 = StreamEnhancementsComparison.summarizeJava17(scores);

        System.out.println("[Java 8  Multi-pass Stats] : Count=" + stats8.count() + ", Avg=" + stats8.average());
        System.out.println("[Java 17 Collectors.teeing]: Count=" + stats17.count() + ", Avg=" + stats17.average());
    }

    private static void runHttpClientComparison() {
        printHeader("HTTP Client Evolution (Java 11 JEP 321)");
        System.out.println("[Java 8  Legacy] : HttpURLConnection (blocking, manual stream pumping, no HTTP/2)");
        System.out.println("[Java 17 Modern] : java.net.http.HttpClient (fluent builder, non-blocking CompletableFuture, HTTP/2)");
    }

    private static void runConcurrencyComparison() {
        printHeader("CompletableFuture Timeouts & Reactive Flow (Java 9 JEP 266)");
        var slowFuture = new CompletableFuture<String>();
        var fallbackFuture = ConcurrencyComparison.withFallbackTimeoutJava17(slowFuture, "Fallback Value", 50);
        String result = fallbackFuture.join();
        System.out.println("[Java 17 completeOnTimeout()] Result: " + result);

        List<String> flowResults = ConcurrencyComparison.processFlowBatch(List.of("Event 1", "Event 2", "Event 3"));
        System.out.println("[Java 17 java.util.concurrent.Flow Publisher/Subscriber Batch]: " + flowResults);
    }

    private static void runModernIOComparison() throws Exception {
        printHeader("Modern I/O InputStream APIs (Java 9)");
        byte[] inputData = "Data transferred using Java 9 transferTo()".getBytes(StandardCharsets.UTF_8);

        ByteArrayInputStream in = new ByteArrayInputStream(inputData);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        long bytesTransferred = ModernIOComparison.transferDataJava17(in, out);

        System.out.println("[Java 17 InputStream#transferTo] Transferred " + bytesTransferred + " bytes: " + out.toString(StandardCharsets.UTF_8));
    }

    private static void runPredicateComparison() {
        printHeader("Predicate.not() & Objects.requireNonNullElse() (Java 9 & 11)");
        List<String> items = Arrays.asList("apple", "", "   ", "banana", "cherry");
        List<String> filtered8 = PredicateComparison.filterNonEmptyJava8(items);
        List<String> filtered17 = PredicateComparison.filterNonBlankJava17(items);

        String fallback = PredicateComparison.getWithDefaultJava17(null, "DefaultFallback");

        System.out.println("[Java 8  filter(!isEmpty)] : " + filtered8);
        System.out.println("[Java 17 filter(Predicate.not(isBlank))] : " + filtered17);
        System.out.println("[Java 17 Objects.requireNonNullElse]     : " + fallback);
    }
}
