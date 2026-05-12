# Lab 4: Self-Throttling with Semaphore and RateLimiter

## Goal

Protect a fictional downstream service from a denial-of-service pattern initiated by your own application.

## Suggested Class

`com.netflix.lab.Lab04SelfThrottling`

## Tools

Use:

- `java.util.concurrent.Semaphore`
- Guava `com.google.common.util.concurrent.RateLimiter`
- `CompletableFuture`
- A bounded or fixed-size `ExecutorService`

## Scenario

Simulate a burst of 1000 async calls to a downstream service.

Two separate controls are required:

- A semaphore limits how many calls are in flight at the same time.
- A rate limiter controls how quickly calls are allowed to start.

## Requirements

1. Create a burst of 1000 tasks.
2. Execute tasks using `CompletableFuture` on an executor.
3. Use `RateLimiter.create(10.0)` so no more than 10 tasks start per second.
4. Use a `Semaphore` with exactly 5 permits.
5. Acquire a rate-limit permit before submitting or starting each task.
6. Acquire the semaphore before the protected downstream call.
7. Release the semaphore in a `whenComplete` block or equivalent cleanup path.
8. Simulate the downstream call with `Thread.sleep()`.
9. Print timestamps and an in-flight counter.

## Expected Observations

- Starts should be spaced according to the 10-per-second rate limit.
- The in-flight count should never exceed 5.
- If each call takes long enough, the semaphore should become the main limiting factor.
- If each call is fast, the rate limiter should become the main limiting factor.

## Safety Requirements

- Always release semaphore permits in cleanup logic.
- Always shut down executors.
- Avoid swallowing exceptions silently.

## Reflection Questions

- What is the difference between limiting start rate and limiting concurrency?
- Which tool protects the downstream service from spikes?
- Which tool protects your own heap and thread resources?
