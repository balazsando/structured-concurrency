package com.balazsando.virtualthread;

import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.concurrent.locks.ReentrantLock;

import static com.balazsando.virtualthread.BlockingTask.sleepFor;

public class PinningDemo {
    private static int counter;

    public static void main(String[] args) throws InterruptedException {
//        var lock = new Object();
        var lock = new ReentrantLock();

        Runnable r1 = () -> {
            System.out.println(Thread.currentThread());
            lock.lock();
//            synchronized {
            try {
                counter++;
                sleepFor(1, ChronoUnit.MICROS);
            } finally {
                lock.unlock();
            }
//           }
            System.out.println(Thread.currentThread());
        };

        Runnable r2 = () -> {
            lock.lock();
            try {
                counter++;
                sleepFor(1, ChronoUnit.MICROS);
            } finally {
                lock.unlock();
            }
        };

        int N_THREADS = 10;

        var threads = new ArrayList<Thread>();

        for (int i = 0; i < N_THREADS; i++) {
            var thread = i == 0
                    ? Thread.ofVirtual().unstarted(r1)
                    : Thread.ofVirtual().unstarted(r2);
            threads.add(thread);

        }

        for (Thread thread : threads) {
            thread.start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        System.out.println("# threads = " + N_THREADS);
        System.out.println("counter = " + counter);
    }
}
