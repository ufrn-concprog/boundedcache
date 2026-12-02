# Stress Testing of Concurrent Programs

[![Java](https://img.shields.io/badge/Java-17%2B-orange?logo=java)](https://www.oracle.com/java/technologies/javase-downloads.html)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Docs](https://img.shields.io/badge/docs-Javadoc-green)](./doc/index.html)

A pedagogical and practical benchmarking project that demonstrates that conventional testing of concurrent programs is insufficient to prove correctness. In particular, it highlights the differences between unit and stress testing. A functional unit test checks that an operation produces the right result. On the other hand, concurrency correctness requires that the result remain right (or the invariants hold) under every interleaving of overlapping operations.

This project is part of the Concurrent Programming module at the [Federal University of Rio Grande do Norte (UFRN)](https://www.ufrn.br/), Natal, Brazil.

## 📚 Description

This project features a **bounded cache**: a key-value storage structure with a fixed maximum capacity (*capacity*), ensuring the number of stored entries (*size*) never exceeds a predefined upper limit. It is defined by the [`Cache` interface](cache/Cache.java) with the basic operations including `put(key, value)`, `get(key)`, `containsKey(key)`, `size()`, `capacity()`, and `clear()`. Whenever a new mapping is inserted via `put` into a cache that has already reached its capacity, an *eviction mechanism* must remove an existing key-value pair to accommodate the incoming entry, preventing unbounded memory growth.

To facilitate concurrent access across multiple worker threads, the cache implementations employ a `ConcurrentHashMap` as their underlying storage engine. The `ConcurrentHashMap` class offers thread-safe access for individual atomic operations (such as `get`, `put`, and `remove`). However, enforcing the bounded invariant requires compound actions across multiple distinct operations (such as getting the cache's size, choosing and removing an existing entry, and storing the new mapping).

### A Check-then-Act Race Condition

The [`ProblemCache` class](cache/ProblemCache.java) implements the [`Cache` interface](cache/Cache.java) while illustrating the classic *check-then-act* compound action race condition in `ProblemCache`:

1. *Check*: The cache checks whether its current size has reached the maximum capacity (`map.size() >= maxCapacity`).
2. *Act (Evict & Insert)**: If full, it evicts an existing key (`map.remove(...)`), and then inserts the new key-value pair (`map.put(key, value)`).

Even though each individual call to `ConcurrentHashMap` is thread-safe, the entire sequence is non-atomic. When multiple threads execute this sequence concurrently:

- Multiple threads may evaluate `map.size() >= maxCapacity` as `false` simultaneously before any thread performs an eviction or insertion.
- Multiple threads may attempt to evict keys simultaneously, potentially causing `NoSuchElementException` or inconsistent state if keys are concurrently modified. 

As a result, the cache size frequently exceeds the configured upper bound, violating the capacity invariant and risking memory exhaustion in resource-constrained environments. Race conditions are not just edge cases under extreme load; even minimal concurrency with very few operations can violate system invariants and cause data inconsistency.

### The Synchronized Solution

The [`FixedCache` class](cache/FixedCache.java) is another implementation of the [`Cache`](cache/Cache.java) interface that resolves the vulnerability by ensuring atomicity across the entire compound operation. By synchronizing the methods that operate on the `ConcurrentHashMap` (`put`, `get`, `size`, `containsKey`, `clear`), critical sections are serialized, guaranteeing that:

- Size validation, eviction, and insertion happen atomically without thread interleaving.
- The maximum capacity invariant strictly holds across all concurrent runs.
- Concurrency errors and out-of-bounds size violations are completely eliminated.

## 📂 Repository Structure

```
boundedcache/
├── pom.xml                         # Maven project configuration and dependencies
├── doc/                            # JavaDoc documentation generated from source code
├── README.md
└── src/
    ├── main/
    │   └── java/
    │       ├── Main.java                   # Entry point; handles CLI arguments and orchestrates runners
    │       ├── cache/                      # Cache interfaces and implementations
    │       │   ├── Cache.java              # Generic cache interface defining essential operations
    │       │   ├── FixedCache.java         # Synchronized, thread-safe cache implementation
    │       │   └── ProblemCache.java       # Unsynchronized cache demonstrating check-then-act races
    │       └── test/                       # Testing harness and configuration
    │           ├── StressTestConfig.java   # Immutable record for test parameters and defaults
    │           ├── StressTestResult.java   # Record holding aggregated run statistics and details
    │           ├── StressTestRunner.java   # Multi-threaded stress test harness with barrier synchronization
    │           └── UnitTestRunner.java     # Deterministic single-threaded verification for CLI
    └── test/
        └── java/
            └── test/
                └── UnitTestRunnerTest.java # JUnit 5 test suite
```

## 🚀 Getting Started

### Prerequisites

- Java Development Kit (JDK) 17 or newer
- Apache Maven 3.8+
- A terminal or IDE (IntelliJ, Eclipse, VS Code, etc.)

### Build & Test with Maven

Compile the code and run automated tests:

```bash
# Run unit tests
mvn test

# Package executable JAR
mvn package
```

### Running

Run the application using Maven `exec:java` or directly via the packaged JAR:

```bash
# Using Maven Exec plugin:
mvn exec:java [-Dexec.args="[mode] [threads] [opsPerThread]"]

# Using the packaged JAR:
java -jar target/boundedcache-1.0.0-SNAPSHOT.jar [mode] [threads] [opsPerThread]
```

#### CLI Arguments:

- `mode` (optional): Execution mode
   - `stress` (default): Executes multi-threaded stress tests against the unsynchronized `ProblemCache`
   - `fixed`: Executes multi-threaded stress tests against the thread-safe `FixedCache`
   - `unit`: Runs single-threaded functional unit verification
- `threads` (optional, positive integer): Number of concurrent worker threads (default: `16`)
- `opsPerThread` (optional, positive integer): Number of `put` operations executed per thread (default: `5000`)

#### Examples of Arguments:

1. Run single-threaded unit verification:

```bash
mvn exec:java -Dexec.args="unit"

# or via JAR:
java -jar target/boundedcache-1.0.0-SNAPSHOT.jar unit
```

2. Run a stress test on `ProblemCache` with default settings (16 threads, 5,000 operations/thread):

```bash
mvn exec:java

# or explicitly:
mvn exec:java -Dexec.args="stress"

# or via JAR:
java -jar target/boundedcache-1.0.0-SNAPSHOT.jar stress
```

3. Run a stress test on `ProblemCache` with custom parameters (2 threads, 150 operations/thread):

```bash
mvn exec:java -Dexec.args="stress 2 150"

# or via JAR:
java -jar target/boundedcache-1.0.0-SNAPSHOT.jar stress 2 150
```

4. Run verification on `FixedCache` with 4 threads and 1,000 operations/thread:

```bash
mvn exec:java -Dexec.args="fixed 4 1000"

# or via JAR:
java -jar target/boundedcache-1.0.0-SNAPSHOT.jar fixed 4 1000
```

### Output Example

1. **Unit test mode (`unit`).** The deterministic test inserts three entries into a cache of capacity 2. It verifies that eviction logic functions as intended when no concurrent interference exists (`size == 2`).

```plain
$ java -cp out Main unit
unit test size == 2: true
```

2. **Stress test mode on `ProblemCache` (`stress`, default configurations).** The cache capacity bound (`100`) may be violated in the runs due to interleaved execution between size checks and evictions:

```plain
$ java -cp out Main stress
run 1, max seen = 40724, errors = 0
run 2, max seen = 49914, errors = 0
run 3, max seen = 44337, errors = 0
...
run 18, max seen = 51708, errors = 0
run 19, max seen = 48992, errors = 0
run 20, max seen = 50410, errors = 0
'stress' mode, 16 threads: bound violated in 20/20 runs, worker errors in 0/20 runs
```

3. **Fixed cache mode (`fixed 2 150`).** The synchronized implementation guarantees that maximum capacity (`100`) is never exceeded.

```plain
$ java -cp out Main fixed 2 150
run 1, max seen = 100, errors = 0
run 2, max seen = 100, errors = 0
run 3, max seen = 100, errors = 0
...
run 19, max seen = 100, errors = 0
run 20, max seen = 100, errors = 0
'fixed' mode, 2 threads: bound violated in 0/20 runs, worker errors in 0/20 runs
```
