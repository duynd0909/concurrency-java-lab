# Lab Setup Requirements

## Goal

Prepare a Java 21 Maven project for experimenting with platform threads, parallel streams, `CompletableFuture`, semaphores, Guava `RateLimiter`, and virtual threads.

## Required Runtime

- Java 21 or newer.
- Maven 3.8 or newer.
- Package for your classes: `com.netflix.lab`.

## Maven Configuration

The project must use:

- `maven.compiler.source` = `21`
- `maven.compiler.target` = `21`
- Google Guava `33.0.0-jre`

The root `pom.xml` in this repository already includes this setup.

## Required JVM Arguments

Use these arguments only for the labs that require them.

### Virtual Thread Pinning Trace

```bash
-Djdk.tracePinnedThreads=short
```

Use this when running the pinning portion of Lab 5.

### Small Heap for OOM Exercises

```bash
-Xmx128m
```

Use this when running Lab 3 and the OOM portion of Lab 5.

## Suggested Commands

Compile the project:

```bash
mvn compile
```

Run a class after you implement it:

```bash
mvn exec:java -Dexec.mainClass="com.netflix.lab.Lab01Foundations"
```

Run a class with pinning trace:

```bash
mvn exec:java -Dexec.mainClass="com.netflix.lab.Lab05VirtualThreadTraps" -Dexec.jvmArgs="-Djdk.tracePinnedThreads=short"
```

Run a class with a small heap:

```bash
mvn exec:java -Dexec.mainClass="com.netflix.lab.Lab03CompletableFutureOomNightmare" -Dexec.jvmArgs="-Xmx128m"
```

## Implementation Rule

Do not share code between labs until you understand each mechanism in isolation. Small duplicated mock methods are acceptable in this project because the purpose is learning, not library design.
