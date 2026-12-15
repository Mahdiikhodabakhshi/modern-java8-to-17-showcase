# Modern Java 8 to 17 Showcase (`modern-java8-to-17-showcase`)

[![Java](https://img.shields.io/badge/JDK-17%20LTS-orange.svg)](https://openjdk.org/projects/jdk/17/)
[![Build](https://img.shields.io/badge/Build-Maven%203.9+-blue.svg)](https://maven.apache.org/)
[![Tests](https://img.shields.io/badge/Tests-JUnit%205.10+-green.svg)](https://junit.org/junit5/)
[![License](https://img.shields.io/badge/License-Apache%202.0-lightgrey.svg)](LICENSE)

An open-source educational reference comparing idiomatic historical **Java 8** patterns with modern **Java 17 LTS** syntax, runtime behavior, and APIs.

---

## Table of Contents
1. [Project Goals & Architectural Overview](#1-project-goals--architectural-overview)
2. [Master Feature Comparison Table](#2-master-feature-comparison-table)
3. [Deep-Dive Module Comparisons](#3-deep-dive-module-comparisons)
   - [Part A: Core Language Syntax](#part-a-core-language-syntax)
   - [Part B: API Enhancements, Concurrency, I/O & Networking](#part-b-api-enhancements-concurrency-io--networking)
4. [JVM & Runtime Architectural Evolution](#4-jvm--runtime-architectural-evolution)
   - [Garbage Collector Evolution (G1, ZGC, Shenandoah)](#garbage-collector-evolution)
   - [Memory Optimizations (Compact Strings, Elastic Metaspace)](#memory-optimizations)
   - [Class Loading & Startup (AppCDS)](#class-loading--startup)
   - [Strong Encapsulation of JDK Internals](#strong-encapsulation-of-jdk-internals)
5. [Directory Structure](#5-directory-structure)
6. [Building and Running](#6-building-and-running)

---

## 1. Project Goals & Architectural Overview

Between **Java 8 (March 2014)** and **Java 17 LTS (September 2021)**, the Java language underwent its most significant transformation since Java 5. The introduction of the six-month release cadence in Java 9 accelerated the delivery of language features, performance improvements, and security enhancements.

This repository serves as a side-by-side, compilable, and fully verified reference showing:
- **Zero Third-Party Runtime Dependencies**: Strictly leverages standard Java SE libraries.
- **Side-by-Side Isolation**: Every feature includes explicit Java 8 implementation against its Java 17 equivalent.
- **Verification via Automated Tests**: Comprehensive JUnit 5 test suites validating exact behavioral parity and new language constraints (e.g., immutability, pattern matching, constructor validation).

---

## 2. Master Feature Comparison Table

| Category / Feature | Historical Java 8 Pattern | Modern Java 17 Equivalent | JDK Version | JEP Reference |
|---|---|---|---|---|
| **Switch Expressions** | Verbose `switch` statement with mutable variables and `break` fall-through risk | Arrow syntax `case ->`, direct return, `yield` for blocks, compiler-enforced exhaustiveness | Java 14 | [JEP 361](https://openjdk.org/jeps/361) |
| **Data Carriers (Records)** | Mutable or verbose immutable POJO (~100 lines: fields, constructor, getters, `equals`, `hashCode`, `toString`) | `record UserDto(...)` concise syntax with compact constructors and compiler-generated accessors | Java 16 | [JEP 395](https://openjdk.org/jeps/395) |
| **Pattern Matching for `instanceof`** | `if (obj instanceof String)` followed by explicit cast `String s = (String) obj;` | `if (obj instanceof String s)` binding variable directly into scoped block with short-circuiting | Java 16 | [JEP 394](https://openjdk.org/jeps/394) |
| **Text Blocks** | String concatenation with `+`, escaped quotes `\"`, and manual `\n` | Multiline `"""` blocks preserving readable formatting and using `String#formatted` | Java 15 | [JEP 378](https://openjdk.org/jeps/378) |
| **Sealed Classes & Interfaces** | Emulated hierarchies via package-private/private constructors in abstract classes | `sealed interface / class ... permits ...` defining exhaustive algebraic data types (ADTs) | Java 17 | [JEP 409](https://openjdk.org/jeps/409) |
| **Local-Variable Type Inference** | Repetitive explicit types: `Map<String, List<String>> m = new HashMap<String, List<String>>();` | Type-safe inference using `var m = new HashMap<String, List<String>>();` | Java 10 | [JEP 286](https://openjdk.org/jeps/286) |
| **Unmodifiable Collections** | `Collections.unmodifiableList(new ArrayList<>(Arrays.asList(...)))` | `List.of(...)`, `Set.of(...)`, `Map.of(...)` (compact, truly immutable, null-hostile) | Java 9 | [JEP 269](https://openjdk.org/jeps/269) |
| **Stream Terminal Collection** | `.collect(Collectors.toList())` returning a mutable `ArrayList` | `Stream#toList()` returning an unmodifiable list directly | Java 16 | JDK-8180352 |
| **Stream Slicing** | Manual iteration loops with `break` / boolean flags | `stream.takeWhile(predicate)` and `stream.dropWhile(predicate)` | Java 9 | JDK-8050820 |
| **Composite Stream Reduction** | Multi-pass streams or custom stateful mutable accumulator classes | `Collectors.teeing(downstream1, downstream2, merger)` | Java 12 | JDK-8209685 |
| **String Utilities** | `str.trim().isEmpty()` (ASCII only) and manual `StringBuilder` repetition loops | `str.isBlank()`, `str.strip()`, `str.repeat(n)`, `str.lines()`, `str.transform()` | Java 11 | [JEP 320](https://openjdk.org/jeps/320) |
| **Files Convenience I/O** | `BufferedReader` + `lines().collect(Collectors.joining("\n"))` | `Files.readString(Path)` and `Files.writeString(Path, CharSequence)` | Java 11 | [JEP 330](https://openjdk.org/jeps/330) |
| **Optional Enhancements** | Imperative `if (opt.isPresent()) ... else ...`, missing fallback chaining | `opt.isEmpty()`, `opt.ifPresentOrElse(...)`, `opt.or(() -> fallback)`, `opt.stream()` | Java 9 / 11 | JDK-8050819 |
| **HTTP Client** | Blocking `HttpURLConnection` with manual stream pumping and no HTTP/2 | Standard reactive `java.net.http.HttpClient` with sync/async execution and HTTP/2 | Java 11 | [JEP 321](https://openjdk.org/jeps/321) |
| **CompletableFuture Timeouts** | External `ScheduledExecutorService` manually completing exceptionally | Native `.orTimeout(...)` and `.completeOnTimeout(fallback, ...)` | Java 9 | [JEP 266](https://openjdk.org/jeps/266) |
| **Reactive Streams** | Third-party libraries (RxJava 1.x) with no standard JDK interface | `java.util.concurrent.Flow` (Publisher, Subscriber, Subscription, Processor) | Java 9 | [JEP 266](https://openjdk.org/jeps/266) |
| **Stream Byte Transfer** | Manual 8192-byte buffer `while ((n = in.read(buf)) != -1)` loop | Native `in.transferTo(out)` and `in.readAllBytes()` | Java 9 | JDK-8080835 |
| **Predicate Negation & Null Defaults** | Full lambda `.filter(s -> !s.isEmpty())` and ternary `val != null ? val : def` | Fluent `Predicate.not(String::isBlank)` and `Objects.requireNonNullElse(val, def)` | Java 9 / 11 | [JEP 323](https://openjdk.org/jeps/323) |
| **Helpful NullPointerExceptions** | Generic message: `java.lang.NullPointerException` with no details | Pinpointed message: `Cannot invoke "String.length()" because "person.name" is null` | Java 15 | [JEP 358](https://openjdk.org/jeps/358) |

---

## 3. Deep-Dive Module Comparisons

### Part A: Core Language Syntax

#### 1. Switch Expressions (`com.showcase.switchexpr.SwitchComparison`)
- **Java 8**: Switch statements required mutable local variables, repeated `break` statements (risking accidental fall-through bugs), and mandatory `default` clauses.
- **Java 17**: Switch expressions use lambda arrow syntax (`->`), yield values directly, disallow fall-through, and verify compile-time exhaustiveness across all enum constants without requiring a fallback `default` branch. For multi-statement branches, the `yield` keyword produces the value.

```java
// Java 8:
String message;
switch (status) {
    case PENDING:
        message = "Order is awaiting confirmation.";
        break;
    case COMPLETED:
        message = "Order has successfully finished.";
        break;
    default:
        message = "Unhandled status.";
        break;
}

// Java 17:
return switch (status) {
    case PENDING -> "Order is awaiting confirmation.";
    case COMPLETED -> "Order has successfully finished.";
    case PROCESSING -> {
        int fee = 5;
        yield "Order in progress (fee: " + fee + ")";
    }
    case FAILED -> "Order encountered an error.";
    case UNKNOWN -> "Order status unrecognized.";
};
```

#### 2. Records (`com.showcase.records.RecordComparison`)
- **Java 8**: Data Transfer Objects (DTOs) required explicit declaration of private final fields, full constructors, getters, manual `equals()` and `hashCode()` methods, and string concatenation in `toString()`.
- **Java 17**: `record` creates transparent, immutable data carriers in a single line. Compact constructors provide validation and normalization without field assignment boilerplate.

```java
// Java 17 Record with compact constructor
public record UserDtoJava17(Long id, String username, String email) {
    public UserDtoJava17 {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(username, "username must not be null");
        Objects.requireNonNull(email, "email must not be null");
        email = email.trim().toLowerCase();
    }
}
```

#### 3. Pattern Matching for `instanceof` (`com.showcase.patternmatching.PatternMatchingComparison`)
- **Java 8**: Checking types required casting every time:
  ```java
  if (obj instanceof String) {
      String s = (String) obj;
      return s.toUpperCase();
  }
  ```
- **Java 17**: Pattern matching binds the variable directly into the conditional scope:
  ```java
  if (obj instanceof String s && !s.isBlank()) {
      return s.toUpperCase();
  }
  ```

#### 4. Text Blocks (`com.showcase.textblocks.TextBlockComparison`)
- **Java 8**: Multiline strings required tedious concatenations with `+`, escaped quotes `\"`, and `\n` line breaks.
- **Java 17**: Multiline text blocks enclosed in triple quotes (`"""`) preserve clean indentation, eliminate quote escaping, and integrate seamlessly with `String#formatted(...)`.

```java
// Java 17:
return """
        {
          "service": "%s",
          "host": "%s",
          "port": %d
        }""".formatted(serviceName, host, port);
```

#### 5. Sealed Classes & Interfaces (`com.showcase.sealedtypes.SealedTypesComparison`)
- **Java 8**: Restricting class hierarchies required abstract classes with package-private or private constructors and static nested implementations.
- **Java 17**: The `sealed` modifier explicitly lists allowed subtypes via `permits`. When combined with pattern matching and records, sealed hierarchies form clean Algebraic Data Types (sum types).

```java
public sealed interface ResultJava17<T> permits ResultJava17.Success, ResultJava17.Failure {
    record Success<T>(T data) implements ResultJava17<T> {}
    record Failure<T>(String errorReason) implements ResultJava17<T> {}
}
```

#### 6. Local-Variable Type Inference (`com.showcase.varinference.VarInferenceComparison`)
- Reduces redundant type ceremony:
  ```java
  // Java 8
  Map<String, List<String>> userRoles = new HashMap<String, List<String>>();

  // Java 17
  var userRoles = new HashMap<String, List<String>>();
  ```

#### 7. Collections & Stream Enhancements (`com.showcase.collections.CollectionsComparison`)
- `List.of()`, `Set.of()`, `Map.of()` create unmodifiable collections that reject `null`.
- `Stream#toList()` replaces `collect(Collectors.toList())` with a concise, unmodifiable list.
- `stream.takeWhile(predicate)` and `stream.dropWhile(predicate)` offer short-circuit stream slicing.

---

### Part B: API Enhancements, Concurrency, I/O & Networking

#### 1. Optional Improvements (`com.showcase.optionals.OptionalComparison`)
- `opt.isEmpty()`: Clean inverse of `isPresent()`.
- `opt.ifPresentOrElse(action, emptyAction)`: Handles both branches without manual conditionals.
- `opt.or(() -> fallback)`: Fluently chains secondary providers without evaluating fallbacks eagerly.
- `opt.stream()`: Directly integrates Optionals with `Stream#flatMap`.

#### 2. Collectors.teeing() (`com.showcase.streams.StreamEnhancementsComparison`)
- Computes two different aggregations over a single stream traversal without duplicating work:
  ```java
  public record Stats(double average, long count) {}

  Stats stats = numbers.stream().collect(
      Collectors.teeing(
          Collectors.averagingDouble(Integer::doubleValue),
          Collectors.counting(),
          Stats::new
      )
  );
  ```

#### 3. Standard HTTP Client (`com.showcase.http.HttpClientComparison`)
- Replaces legacy `HttpURLConnection` with non-blocking, asynchronous, HTTP/2-ready client:
  ```java
  HttpClient client = HttpClient.newHttpClient();
  HttpRequest request = HttpRequest.newBuilder().uri(uri).GET().build();
  CompletableFuture<String> future = client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
      .thenApply(HttpResponse::body);
  ```

#### 4. CompletableFuture Timeouts & Reactive Flow (`com.showcase.concurrency.ConcurrencyComparison`)
- Built-in timeout policies: `future.orTimeout(50, TimeUnit.MILLISECONDS)` and `future.completeOnTimeout("fallback", 50, TimeUnit.MILLISECONDS)`.
- Standard Reactive Streams contract via `java.util.concurrent.Flow` (Publisher/Subscriber with backpressure demand signaling).

#### 5. Modern I/O Streams (`com.showcase.io.ModernIOComparison`)
- `in.transferTo(out)`: Direct stream piping without manual 8KB loop buffers.
- `in.readAllBytes()`: Direct byte reading.

---

## 4. JVM & Runtime Architectural Evolution

Beyond syntax and libraries, the Java Virtual Machine (HotSpot) underwent major architectural upgrades from JDK 8 to JDK 17:

### Garbage Collector Evolution
- **Default Collector Switch (JDK 9 - JEP 248)**: Parallel GC was replaced by **Garbage-First (G1) GC** as the default garbage collector, trading raw peak throughput for bounded pause times. Throughout JDK 10–17, G1 received parallel full GC, NUMA-aware allocation, and concurrent marking optimizations.
- **Z Garbage Collector (ZGC) (JDK 15 - JEP 377)**: Scalable, low-latency garbage collector with pause times guaranteed under 1 millisecond regardless of heap size (from 8MB to 16TB). Achieves this via colored pointers and load barriers performing concurrent compaction.
- **Shenandoah GC (JDK 15 - JEP 379)**: Ultra-low pause time collector that performs concurrent evacuation concurrently with running application threads, reducing GC pauses to single-digit milliseconds independent of heap size.

### Memory Optimizations
- **Compact Strings (JDK 9 - JEP 254)**: Historically, `java.lang.String` stored characters in a UTF-16 `char[]` array (2 bytes per character). Compact Strings dynamically adopts a Latin-1 encoding (1 byte per char) when characters fit into ISO-8859-1, reducing heap usage by 15% to 30% for typical enterprise applications without code changes.
- **Elastic Metaspace (JDK 16 - JEP 387)**: Completely replaced the Metaspace memory allocator with a chunk-based buddy allocator. Unused Metaspace memory is promptly returned to the OS, reducing class metadata footprint and preventing native memory fragmentation.

### Class Loading & Startup
- **Application Class-Data Sharing (AppCDS) (JDK 10 JEP 310, JDK 13 JEP 350)**: Extends JVM CDS to include application classes. Pre-processes class metadata into a shared archive that can be memory-mapped across JVM instances, slashing startup latency by up to 50% and reducing resident memory (RSS).

### Strong Encapsulation of JDK Internals
- **Encapsulation by Default (JDK 16 JEP 396, JDK 17 JEP 403)**: In Java 8, code could access private JDK internal APIs (such as `sun.misc.Unsafe`) via reflection. In Java 17, `--illegal-access=deny` is enforced. Internal packages cannot be accessed via deep reflection unless explicitly permitted via `--add-opens` or `--add-exports` JVM flags, greatly enhancing platform integrity and security.

---

## 5. Directory Structure

```
modern-java8-to-17-showcase/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   └── java/
    │       └── com/showcase/
    │           ├── Main.java
    │           ├── switchexpr/SwitchComparison.java
    │           ├── records/RecordComparison.java
    │           ├── patternmatching/PatternMatchingComparison.java
    │           ├── textblocks/TextBlockComparison.java
    │           ├── sealedtypes/SealedTypesComparison.java
    │           ├── varinference/VarInferenceComparison.java
    │           ├── collections/CollectionsComparison.java
    │           ├── stringsfiles/StringsAndFilesComparison.java
    │           ├── optionals/OptionalComparison.java
    │           ├── streams/StreamEnhancementsComparison.java
    │           ├── http/HttpClientComparison.java
    │           ├── concurrency/ConcurrencyComparison.java
    │           ├── io/ModernIOComparison.java
    │           └── predicates/PredicateComparison.java
    └── test/
        └── java/
            └── com/showcase/
                ├── JavaEvolutionTest.java
                └── ExpandedJavaFeaturesTest.java
```

---

## 6. Building and Running

### Prerequisites
- **JDK 17 LTS** or newer installed.
- **Apache Maven 3.9+**.

Verify your environment:
```bash
java -version
mvn -version
```

### Build and Run Tests
Run the entire suite of JUnit 5 tests:
```bash
mvn clean test
```

### Run All Demonstrations
Execute the main application runner via the packaged JAR:
```bash
mvn clean package
java -jar target/modern-java8-to-17-showcase-1.0.0.jar
```

Or execute via Maven:
```bash
mvn compile exec:java -Dexec.mainClass="com.showcase.Main"
```
