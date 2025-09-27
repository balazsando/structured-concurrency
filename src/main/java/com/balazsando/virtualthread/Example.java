package com.balazsando.virtualthread;

import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;

public class Example {
    public static void main(String[] args) throws InterruptedException {
//        oldExecutors();
        virtualExecutors();
    }

    private static void oldExecutors() {
        var set = ConcurrentHashMap.<String>newKeySet();
        Runnable task = () -> set.add(Thread.currentThread().toString());

        int N_TASKS = 200;

        try (var es1 = Executors.newFixedThreadPool(10)) {
            for (int i = 0; i < N_TASKS; i++) {
                es1.submit(task);
            }
        }

        System.out.println("# threads used = " + set.size());
    }

    private static void virtualExecutors() throws InterruptedException {
        Set<String> poolNames = ConcurrentHashMap.newKeySet();
        Set<String> pThreadNames = ConcurrentHashMap.newKeySet();

        int N_TASKS = 1_000_000;

        var threads = IntStream.range(0, N_TASKS)
                .mapToObj(i -> Thread.ofVirtual().unstarted(() -> {
                    String poolName = readPoolName();
                    poolNames.add(poolName);
                    String workerName = readWorkerName();
                    pThreadNames.add(workerName);
                }))
                .toList();

        Instant begin = Instant.now();
        for (var thread : threads) {
            thread.start();
        }
        for (var thread : threads) {
            thread.join();
        }

        Instant end = Instant.now();
        System.out.println("# threads used = " + N_TASKS);
        System.out.println("# cores = " + Runtime.getRuntime().availableProcessors());
        System.out.println("Time = " + Duration.between(begin, end).toMillis() + " ms");
        System.out.println("### pools");
        poolNames.forEach(System.out::println);
        System.out.println("### pThreads = " + pThreadNames.size());
    }

    private static String readWorkerName() {
        String name = Thread.currentThread().toString();
        Matcher workerMatcher = Pattern.compile("worker-\\d+").matcher(name);
        if (workerMatcher.find()) {
            return workerMatcher.group();
        }
        return "unknown";
    }

    private static String readPoolName() {
        String name = Thread.currentThread().toString();
        Matcher poolMatcher = Pattern.compile("ForkJoinPool-\\d+").matcher(name);
        if (poolMatcher.find()) {
            return poolMatcher.group();
        }
        return "unknown";
    }
}
