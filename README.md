# Multithreading Producer-Consumer Example

This project demonstrates a classic Producer-Consumer problem using Java multithreading. Producers add goods to a shared
storage, while consumers remove goods. Synchronization ensures thread safety and correct coordination.

## Features

- Multiple producer and consumer threads
- Thread-safe storage using `synchronized`, `wait()`, and `notifyAll()`
- Logging with SLF4J and Logback

## Build & Run

1. **Build the project:**
   ```
   mvn clean package
   ```

2. **Run the application:**
   ```
   mvn exec:java -Dexec.mainClass=ua.foxminded.multithreading.Main
   ```

## Synchronization

The `Storage` class uses the `synchronized` keyword to prevent race conditions when multiple threads access shared
resources. `wait()` and `notifyAll()` are used to coordinate producer and consumer threads, ensuring correct item counts
and preventing deadlocks.

**Why this synchronization?**

The `synchronized` keyword is used in the `Storage` methods to ensure that only one thread can access critical
sections (like adding or removing goods) at a time. This prevents race conditions and data corruption when multiple
producer and consumer threads interact with the shared storage. Additionally, `wait()` and `notifyAll()` are used to
coordinate threads: consumers wait when storage is empty, and producers notify consumers when new goods are added. This
type of synchronization ensures thread safety and correct coordination between producers and consumers.

## Requirements

- Java 17+
- Maven

## Project Structure

- `Producer.java` — Producer thread implementation (each producer produces 100 goods)
- `Consumer.java` — Consumer thread implementation
- `Storage.java` — Shared storage with synchronization
- `Main.java` — Entry point to start the simulation

## Logging

- Uses SLF4J API with Logback as the implementation.
- Default log level is INFO, configured in `src/main/resources/logback.xml`.

## Testing

- Includes JUnit 5 tests to verify correct producer-consumer behavior.
- Example: 10 producers and 2 consumers, with assertions on final storage state.

## Analysis

- Results of the analysis of the program's execution saved as application.log file in the root directory of the project.
- For analysis used multiplied operations (producing 100,000,000 and consuming 499,999,960) for observability .