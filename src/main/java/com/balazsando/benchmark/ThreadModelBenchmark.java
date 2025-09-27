package com.balazsando.benchmark;

import java.util.concurrent.*;
import java.util.*;

public class ThreadModelBenchmark {

    private static final int TASKS = 100;

    public static void main(String[] args) throws Exception {
        System.out.println("=== CPU Bound Benchmark ===");
        runBenchmark("ForkJoinPool", Executors.newWorkStealingPool(), ThreadModelBenchmark::cpuBoundTask);
        runBenchmark("Virtual Threads", Executors.newVirtualThreadPerTaskExecutor(), ThreadModelBenchmark::cpuBoundTask);
        runBenchmark("FixedThreadPool", Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors()), ThreadModelBenchmark::cpuBoundTask);

        System.out.println("\n=== IO Bound Benchmark ===");
        runBenchmark("ForkJoinPool", Executors.newWorkStealingPool(), ThreadModelBenchmark::ioBoundTask);
        runBenchmark("Virtual Threads", Executors.newVirtualThreadPerTaskExecutor(), ThreadModelBenchmark::ioBoundTask);
        runBenchmark("FixedThreadPool", Executors.newFixedThreadPool(200), ThreadModelBenchmark::ioBoundTask);
    }

    // CPU-heavy: calculate primes up to N
    private static void cpuBoundTask() {
        int limit = 10_000;
        List<Integer> primes = new ArrayList<>();
        for (int i = 2; i < limit; i++) {
            boolean prime = true;
            for (int j = 2; j * j <= i; j++) {
                if (i % j == 0) {
                    prime = false;
                    break;
                }
            }
            if (prime) primes.add(i);
        }
    }

    // I/O-simulated: sleep to mimic blocking
    private static void ioBoundTask() {
        try {
            Thread.sleep(100); // simulate network/disk latency
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void runBenchmark(String name, ExecutorService executor, Runnable task) throws Exception {
        long start = System.currentTimeMillis();

        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < TASKS; i++) {
            futures.add(executor.submit(task));
        }
        for (Future<?> f : futures) {
            f.get(); // wait
        }

        long end = System.currentTimeMillis();
        executor.shutdown();

        System.out.printf("%s finished in %d ms%n", name, (end - start));
    }
}
