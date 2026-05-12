# Lab 6: Final Solution - Virtual Threads with Semaphores

## Goal

Combine virtual threads and semaphores into a clean, readable version of the Netflix-style workflow.

## Suggested Class

`com.netflix.lab.Lab06FinalSolution`

## Scenario

Simulate:

Regions -> Orders -> Products -> gRPC calls

Use virtual threads for readable blocking code, and use a semaphore for order-level back pressure.

## Scale

Use:

- 2 regions.
- 100 orders per region.
- 50 products per order.
- A semaphore with 50 permits.
- A simulated gRPC call using `Thread.sleep(50)`.

## Requirements

1. Create a `Semaphore` with 50 permits.
2. Iterate over regions.
3. Iterate over orders inside each region.
4. For each order:
   - Acquire one semaphore permit.
   - Start one virtual thread.
   - Process all products for that order inside the virtual thread.
   - Release the semaphore permit when the order finishes.
5. Inside the virtual thread, process product calls using simple top-to-bottom code.
6. Avoid complex `CompletableFuture` chaining.
7. Join all virtual threads before the program exits.
8. Print useful progress:
   - Region id.
   - Order id.
   - Product count.
   - Current in-flight order count.
   - Total elapsed time.

## ThreadLocal Observation

Set a `ThreadLocal<String>` or `InheritableThreadLocal<String>` in the parent flow and check what is visible inside virtual threads.

Important nuance:

- Virtual threads can inherit inheritable thread-local values from their parent.
- Ordinary `ThreadLocal` values are not automatically copied to child threads.

Use this lab to compare context behavior against the ForkJoinPool behavior from Lab 2.

## Expected Observations

- The code reads like synchronous code.
- The workflow behaves asynchronously because each order runs in a virtual thread.
- The semaphore prevents unbounded order fan-out.
- Memory should remain stable compared with the OOM exercises.
- The design is easier to reason about than deeply chained `CompletableFuture` code.

## Reflection Questions

- Where is back pressure applied?
- What would happen if the semaphore had 1000 permits?
- What would happen if product calls also needed their own downstream throttle?
- Which parts of this solution are simpler because virtual threads make blocking cheap?
