# Lab 1: Foundations - CPU vs IO Bound

## Goal

Prove that parallel streams are useful for CPU-bound work, but a poor default for IO-bound work.

## Suggested Class

`com.netflix.lab.Lab01Foundations`

## Scenario

Simulate a Netflix-style processing step where a batch of 50 items must be transformed. Each item either performs CPU-heavy computation or waits on a fake remote call.

## Requirements

1. Create a mock `cpuIntensiveTask()` method.
   - It should calculate prime numbers, run a tight loop, or perform similar CPU-heavy work.
   - Tune it so each item takes roughly 50 ms on your machine.
2. Create a mock `ioBoundTask()` method.
   - It should call `Thread.sleep(50)`.
3. Create a list of 50 input items.
4. Process the list using all four combinations:
   - Sequential stream + CPU task.
   - Parallel stream + CPU task.
   - Sequential stream + IO task.
   - Parallel stream + IO task.
5. Measure and print execution time for each run.
6. Print enough context to compare the four results clearly.

## Expected Observations

- Sequential CPU should be slow because work runs on one thread.
- Parallel CPU should improve because the common ForkJoinPool can use multiple cores.
- Sequential IO should be slow because each sleep waits after the previous sleep.
- Parallel IO may appear faster in a tiny demo, but it blocks ForkJoinPool worker threads.
- The important lesson is that parallel streams are tied to the common ForkJoinPool and are not a safe default for production IO.

## Reflection Questions

- How many CPU cores does your machine expose to the JVM?
- How does the parallel CPU result change if the CPU task is too small?
- What might break if unrelated application code also depends on the common ForkJoinPool?
