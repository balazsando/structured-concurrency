package com.balazsando.virtualthread;

import java.sql.SQLOutput;
import java.util.concurrent.Executors;

public class Main
{
	public static void main(String[] args) throws InterruptedException {
//        traditionalWay();
        shortCutWay();
	}

    private static void shortCutWay() {
        Runnable t = () -> {
            System.out.println("I am running in: " + Thread.currentThread());
            System.out.println("I am running in daemon thread? " + Thread.currentThread().isDaemon());
        };

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            executor.submit(t);
        }
    }

    private static void traditionalWay() throws InterruptedException {
        Runnable t = () -> {
            System.out.println("I am running in: " + Thread.currentThread().getName());
            System.out.println("I am running in daemon thread? " + Thread.currentThread().isDaemon());
        };

        Thread t1 = new Thread(t);
        t1.start();
        t1.join();

        Thread t2 = Thread.ofPlatform()
                .daemon()
                .name("Platform thread 2")
                .unstarted(t);
        t2.start();
        t2.join();

        Thread t3 = Thread.ofVirtual()
                .name("Virtual thread 3")
                .unstarted(t);
        t3.start();
        t3.join();

        Thread t4 = Thread.startVirtualThread(t);
        t4.join();
    }
}
