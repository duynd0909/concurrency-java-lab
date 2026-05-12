# Lab 2: Parallel Stream Pitfalls

## Goal

Reproduce three common traps of Java parallel streams:

- Thread context loss.
- The `flatMap` parallelism trap.
- Nested parallel stream greediness.

## Suggested Class

`com.netflix.lab.Lab02ParallelStreamPitfalls`

## Part 1: Thread Context Loss

### Requirements

1. Create a `ThreadLocal<String>`.
2. Set its value on the main thread to `UserToken-123`.
3. Process a list using `parallelStream()`.
4. Inside the processing lambda, read the `ThreadLocal` value.
5. Print:
   - Current thread name.
   - Current item.
   - Thread-local value.

### Expected Outcome

Most worker threads should print `null` because ForkJoinPool workers do not inherit ordinary `ThreadLocal` values from the main thread.

## Part 2: The `flatMap` Trap

### Requirements

1. Create a `List<List<Integer>>`.
2. Process it with:

```java
outer.stream()
    .flatMap(innerList -> innerList.parallelStream().map(...))
```

3. Print the thread name inside the inner `parallelStream()` lambda.

### Expected Outcome

You should observe work running primarily on the `main` thread. This demonstrates that placing a parallel stream inside `flatMap` does not necessarily give useful nested parallelism.

## Part 3: Nesting Greediness

### Requirements

1. Create nested parallel stream processing.
2. Use a shape similar to:

```java
outer.parallelStream()
    .flatMap(...)
    .parallel()
```

3. Print thread names, active thread counts, or timing information.
4. Compare the result against a simpler sequential or single-level parallel version.

### Expected Outcome

Nested parallel work competes on the same common ForkJoinPool. You may observe degraded performance, confusing scheduling, or excessive context switching.

## Reflection Questions

- Why does `ThreadLocal` work differently on the main thread and ForkJoinPool workers?
- What happens if your application server also uses the common ForkJoinPool?
- Would a dedicated `ExecutorService` make context and capacity easier to reason about?
