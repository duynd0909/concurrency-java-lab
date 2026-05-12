package com.netflix.lab;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ForkJoinPool;

public class Lab02ParallelStreamPitfalls {

    public static void main(String[] args) {
//        threadContextLoss();
//        flatMapTrap();
        nestinGreedy();
    }

    private static void threadContextLoss() {
        ThreadLocal<String> token = new ThreadLocal<>();
        token.set("UserToken-123");
        List<String> itemList = new ArrayList<>(50);
        for (int i = 0; i < 50; i++) {
            itemList.add("Item " + i);
        }
        itemList.parallelStream().peek(item -> {
            System.out.println("Thread Name: " + Thread.currentThread().getName());
            System.out.println("Thread-Local Value: " + token.get());
        }).toList();
    }

    private static void flatMapTrap() {
        List<List<Integer>> outer = List.of(
            List.of(1, 2, 3),
            List.of(4, 5, 6),
            List.of(7, 8, 9)
        );
        // Incorrect: flatMap with parallelStream can cause issues if the inner lists are not thread
        outer.stream().flatMap(innerList -> innerList.parallelStream().map(
            i -> {
                System.out.println(
                    "Processing " + i + " in thread " + Thread.currentThread().getName());
                return i * 2;
            }
        )).toList();

    }

    private static void nestinGreedy() {
        int outerSize = 20;
        int innerSize = 1000;
        List<List<Integer>> outer = new ArrayList<>(outerSize);
        for (int i = 0; i < outerSize; i++) {
            List<Integer> inner = new ArrayList<>(innerSize);
            for (int j = 0; j < innerSize; j++) {
                inner.add(i * innerSize + j);
            }
            outer.add(inner);
        }

        System.out.println("=== Single-level parallelStream ===");
        long singleStart = System.currentTimeMillis();
        long singleCount = outer.stream()
            .flatMap(Collection::stream)
            .parallel()
            .map(i -> {
                cpuWork();
                return i * 2;
            })
            .count();
        long singleTotal = System.currentTimeMillis() - singleStart;
        System.out.println("  Items: " + singleCount + "  Threads (pool): "
            + ForkJoinPool.commonPool().getParallelism()
            + "  Time: " + singleTotal + " ms\n");

        System.out.println("=== Nested parallelStream ===");
        long nestedStart = System.currentTimeMillis();
        long nestedCount = outer.parallelStream()
            .flatMap(innerList -> innerList.parallelStream().map(i -> {
                cpuWork();
                return i * 2;
            }))
            .count();
        long nestedTotal = System.currentTimeMillis() - nestedStart;
        System.out.println("  Items: " + nestedCount + "  Threads (pool): "
            + ForkJoinPool.commonPool().getParallelism()
            + "  Time: " + nestedTotal + " ms\n");

        System.out.println("========== COMPARISON ==========");
        System.out.println("  Single-level parallel: " + singleTotal + " ms");
        System.out.println("  Nested parallel:       " + nestedTotal + " ms");
        System.out.println("================================");
    }

    private static void cpuWork() {
        long sum = 0;
        for (long i = 0; i < 5_000_000L; i++) {
            sum += i;
        }
    }
}
