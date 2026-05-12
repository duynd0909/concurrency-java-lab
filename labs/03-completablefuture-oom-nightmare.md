# Lab 3: CompletableFuture OOM Nightmare

## Goal

Cause an `OutOfMemoryError` by queuing massive response objects faster than the application can process them, then design a safer version with separated pools.

## Suggested Class

`com.netflix.lab.Lab03CompletableFutureOomNightmare`

## Required JVM Argument

Run this lab with:

```bash
-Xmx128m
```

## Scenario

Simulate a Netflix-style workflow:

Regions -> Orders -> Remote request -> Large response

The failure mode happens when too many async tasks create or retain large responses at the same time.

## Part 1: Reproduce the Failure

### Requirements

1. Create one `ExecutorService` with a fixed thread pool of 10.
2. Loop through:
   - 5 regions.
   - 1000 orders per region.
3. For each order, submit a `CompletableFuture.supplyAsync()` using the single executor.
4. Inside the async supplier:
   - Sleep for 10 ms to simulate network latency.
   - Return a large `byte[]`, for example `new byte[1024 * 100]`.
5. Collect every future in a list.
6. Wait with `CompletableFuture.allOf(...).join()`.
7. Print progress so you can see how many tasks were queued before failure.

### Expected Outcome

The application should eventually fail with:

```text
java.lang.OutOfMemoryError: Java heap space
```

The key lesson is that async code does not automatically provide back pressure. Futures and their results can accumulate faster than downstream processing can consume them.

## Part 2: Safer Pool Separation

### Requirements

1. Create a `requestPool`.
2. Create a separate `responsePool`.
3. Submit the simulated remote request on `requestPool`.
4. Use `.thenApplyAsync(result -> result, responsePool)` to move response handling onto the response pool.
5. Compare the behavior and memory pressure with Part 1.

## Expected Observation

Separating pools makes resource ownership easier to reason about, but it does not fully solve unbounded fan-out by itself. You should still think about back pressure, batching, or throttling.

## Reflection Questions

- Which objects are retained while futures are waiting for `allOf()`?
- What happens if you lower the byte array size?
- What happens if you process each region independently instead of collecting all futures globally?
- Would a semaphore make the design safer?
