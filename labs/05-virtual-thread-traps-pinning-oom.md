# Lab 5: Virtual Thread Traps - Pinning and OOM

## Goal

Experience two virtual-thread failure modes:

- Carrier thread pinning caused by blocking inside `synchronized`.
- Unbounded memory consumption caused by launching too much payload work.

## Suggested Class

`com.netflix.lab.Lab05VirtualThreadTraps`

## Part 1: Pinning Problem

### Required JVM Argument

Run this part with:

```bash
-Djdk.tracePinnedThreads=short
```

### Requirements

1. Create a class with a `synchronized` method.
2. Inside that method, call `Thread.sleep(1000)`.
3. Launch 20 virtual threads with `Thread.startVirtualThread()`.
4. Have every virtual thread call the synchronized method at roughly the same time.
5. Join all virtual threads.
6. Measure total execution time.

### Expected Outcome

The console should print a warning about a pinned virtual thread. The synchronized method serializes access, and sleeping while holding the monitor can pin the virtual thread to its carrier.

## Part 2: Pinning Fix

### Requirements

1. Replace the `synchronized` method with a `ReentrantLock`.
2. Use `lock.lock()` and `lock.unlock()`.
3. Ensure `unlock()` happens in a `finally` block.
4. Run the same 20 virtual-thread test again.
5. Compare runtime and pinning output.

### Expected Outcome

The pinning warnings should disappear. The code may still be logically serialized if the lock guards the whole sleep, but it should avoid monitor pinning.

## Part 3: OOM with Virtual Threads

### Required JVM Argument

Run this part with:

```bash
-Xmx128m
```

### Requirements

1. Launch up to 1,000,000 virtual threads.
2. Inside each virtual thread:
   - Allocate `new byte[1024]`.
   - Sleep for 5000 ms.
3. Print progress periodically.

### Expected Outcome

The application should run out of memory. Virtual threads are lightweight, but their captured state and payload allocations still consume heap.

## Part 4: OOM Fix with Back Pressure

### Requirements

1. Create a `Semaphore` with 100 permits.
2. Acquire a permit before starting each virtual thread or before allocating payload.
3. Release the permit when the virtual thread finishes.
4. Run the same workload shape again.

### Expected Outcome

The program should avoid unbounded memory growth because only a limited number of virtual-thread payloads are active at one time.

## Reflection Questions

- What exactly is lightweight about a virtual thread?
- What is not lightweight?
- Why is back pressure still required when thread creation becomes cheap?
- How does `synchronized` differ from `ReentrantLock` under virtual threads?
