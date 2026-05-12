package com.netflix.lab;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Lab03CompletableFutureOomNightmare {

    ExecutorService executor = Executors.newFixedThreadPool(10);

    //Regions -> Orders -> Remote request -> Large response
    public static void main(String[] args) {
        List<String> regions = List.of("US", "EU", "APAC", "LATAM", "ME");
        List<String> orders = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            orders.add("Order-" + i);
        }
        Runtime rt = Runtime.getRuntime();
        for (String region : regions) {
            System.out.println("\n=== Region: " + region + " ===");
            long start = System.currentTimeMillis();
            for (int batch = 0; batch < orders.size(); batch += 100) {
                int end = Math.min(batch + 100, orders.size());
                System.out.printf("  Queuing orders %d-%d/%d  [heap used: %d MB, free: %d MB]%n",
                    batch, end - 1, orders.size(),
                    (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024),
                    rt.freeMemory() / (1024 * 1024));
                List<CompletableFuture<Void>> batchFutures = orders.subList(batch, end).stream()
                    .map(item -> CompletableFuture.supplyAsync(
                        () -> {
                            try {
                                Thread.sleep(100); // Simulate network latency
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                            }
                            return new byte[20 * 1024 * 1024]; // Simulate large response (10 MB)
                        }
                    ).thenAccept(response ->
                        System.out.println("  [" + region + "] Processed " + item + " on " + Thread.currentThread().getName())
                    )).toList();
                CompletableFuture.allOf(batchFutures.toArray(new CompletableFuture[0])).join();
            }
            System.out.println("  Region " + region + " done in " + (System.currentTimeMillis() - start) + " ms");
        }
    }
}
