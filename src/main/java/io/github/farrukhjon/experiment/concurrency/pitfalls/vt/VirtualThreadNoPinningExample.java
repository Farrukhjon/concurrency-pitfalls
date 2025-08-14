package io.github.farrukhjon.experiment.concurrency.pitfalls.vt;

import java.util.concurrent.locks.ReentrantLock;

/*
 - Run with the -Djdk.tracePinnedThreads=full JVm option whether the pinning issue has happened.
 - This approach uses a ReentrantLock instead of a synchronized block.
 - The thread can acquire the lock and release it immediately after it completes its operation.
 - Reduces locking time compared to a synchronized block which might hold the lock for a longer period.
 */

public class VirtualThreadNoPinningExample {

    public static void main(String[] args) {

        Counter counter = new Counter();

        Runnable incrementTask = () -> {
            for (int i = 0; i < 100; i++) {
                counter.increment();
            }
        };

        Thread thread1 = Thread.ofVirtual().start(incrementTask);
        Thread thread2 = Thread.ofVirtual().start(incrementTask);

        try {
            thread1.join();
            thread2.join();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        System.out.println("Final counter value: " + counter.getCount());
    }

    static class Counter {

        private int count = 0;

        private final ReentrantLock lock = new ReentrantLock();

        public void increment() {
            lock.lock();
            try {
                Thread.sleep(100); // This simulates a blocking call
                count++;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                lock.unlock();
            }
        }

        public int getCount() {
            return count;
        }
    }
}

