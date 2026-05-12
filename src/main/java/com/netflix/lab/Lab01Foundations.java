package com.netflix.lab;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Lab01Foundations {

    public static void main(String[] args) {
        List<String> itemList = new ArrayList<>(30000);
        for (int i = 0; i < 30000; i++) {
            itemList.add("Item " + i);
        }

//        System.out.println("=== CPU-INTENSIVE (sequential) ===");
//        long cpuSeqStart = System.currentTimeMillis();
//        itemList.stream().peek(item -> {
//            long startTime = System.currentTimeMillis();
//            cpuIntensiveTask();
//            long endTime = System.currentTimeMillis();
//            System.out.println("[CPU-SEQUENTIAL] " + item + " in " + (endTime - startTime) + " ms");
//        }).toList();
//        long cpuSeqTotal = System.currentTimeMillis() - cpuSeqStart;

        System.out.println("\n=== CPU-INTENSIVE (parallel) ===");
        long cpuParStart = System.currentTimeMillis();
        itemList.parallelStream().peek(item -> {
            long startTime = System.currentTimeMillis();
            cpuIntensiveTask();
            long endTime = System.currentTimeMillis();
            System.out.println("[CPU-PARALLEL]   " + item + " in " + (endTime - startTime) + " ms");
        }).toList();
        long cpuParTotal = System.currentTimeMillis() - cpuParStart;

//        System.out.println("\n=== IO-BOUND (sequential) ===");
//        long ioSeqStart = System.currentTimeMillis();
//        itemList.stream().peek(item -> {
//            long startTime = System.currentTimeMillis();
//            ioBoundTask();
//            long endTime = System.currentTimeMillis();
//            System.out.println("[IO-SEQUENTIAL]  " + item + " in " + (endTime - startTime) + " ms");
//        }).toList();
//        long ioSeqTotal = System.currentTimeMillis() - ioSeqStart;

        System.out.println("\n=== IO-BOUND (parallel) ===");
        long ioParStart = System.currentTimeMillis();
        itemList.parallelStream().peek(item -> {
            long startTime = System.currentTimeMillis();
            ioBoundTask();
            long endTime = System.currentTimeMillis();
            System.out.println("[IO-PARALLEL]    " + item + " in " + (endTime - startTime) + " ms");
        }).toList();
        long ioParTotal = System.currentTimeMillis() - ioParStart;

//        System.out.println("\n========== COMPARISON ==========");
//        System.out.println("  CPU-INTENSIVE  sequential: " + cpuSeqTotal + " ms");
//        System.out.println("  CPU-INTENSIVE  parallel:   " + cpuParTotal + " ms  (speedup: " + String.format("%.2f", (double) cpuSeqTotal / cpuParTotal) + "x)");
//        System.out.println("  IO-BOUND       sequential: " + ioSeqTotal + " ms");
//        System.out.println("  IO-BOUND       parallel:   " + ioParTotal + " ms  (speedup: " + String.format("%.2f", (double) ioSeqTotal / ioParTotal) + "x)");
//        System.out.println("================================");

        System.out.println("\n========== COMPARISON ==========");
        System.out.println("  CPU-INTENSIVE  parallel:   " + cpuParTotal);
        System.out.println("  IO-BOUND       parallel:   " + ioParTotal );
        System.out.println("================================");
    }

    private static void cpuIntensiveTask() {
        // Simulate a CPU-intensive task
        long sum = 0;
        for (long i = 0; i < 500000000L; i++) {
            sum += i;
        }
    }

    private static void ioBoundTask() {
        // Simulate an I/O-bound task (e.g., reading from a file or making a network call)
        try {
            Thread.sleep(250); // Simulate I/O delay
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
