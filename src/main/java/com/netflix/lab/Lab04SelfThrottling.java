package com.netflix.lab;

import com.google.common.util.concurrent.RateLimiter;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

    public class Lab04SelfThrottling {
        public static void main(String[] args) {
        try (ExecutorService executor = Executors.newFixedThreadPool(20)) {
            RateLimiter rateLimiter = RateLimiter.create(10.0);
            Semaphore semaphore = new Semaphore(5);
            AtomicInteger inFlight = new AtomicInteger(0);
            List<CompletableFuture<Void>> futureList = new ArrayList<>();
            for (int i = 0; i < 1000; i++) {
                int finalI = i;
                rateLimiter.acquire();
                CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                    boolean acquired = false;
                    try {
                        semaphore.acquire();
                        acquired = true;
                        int currentInFlight = inFlight.incrementAndGet();
                        System.out.printf(
                                "%tT.%<tL - Started %d on %s, in-flight=%d%n",
                                System.currentTimeMillis(),
                                finalI,
                                Thread.currentThread().getName(),
                                currentInFlight
                        );
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("Task " + finalI + " was interrupted", e);
                    } finally {
                        if (acquired) {
                            int currentInFlight = inFlight.decrementAndGet();
                            semaphore.release();
                            System.out.printf(
                                    "%tT.%<tL - Finished %d on %s, in-flight=%d%n",
                                    System.currentTimeMillis(),
                                    finalI,
                                    Thread.currentThread().getName(),
                                    currentInFlight
                            );
                        }
                    }
                }, executor).whenComplete(
                        (r, e) -> {
                            if (e != null) {
                                e.printStackTrace();
                            }
                        }
                );
                futureList.add(future);
            }
            CompletableFuture.allOf(futureList.toArray(new CompletableFuture[0])).join();
        }
    }
}
