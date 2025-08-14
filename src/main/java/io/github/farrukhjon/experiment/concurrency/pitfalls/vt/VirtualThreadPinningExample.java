package io.github.farrukhjon.experiment.concurrency.pitfalls.vt;

/*

 - To detect the pinning issue run with -Djdk.tracePinnedThreads=full JVM option
 - Tracing information about virtual thread pinning is printed as the pinging is detected:

    VirtualThread[#21]/runnable@ForkJoinPool-1-worker-1 reason:MONITOR
        java.base/java.lang.VirtualThread$VThreadContinuation.onPinned(VirtualThread.java:199)
        java.base/jdk.internal.vm.Continuation.onPinned0(Continuation.java:393)
        java.base/java.lang.VirtualThread.parkNanos(VirtualThread.java:635)
        java.base/java.lang.VirtualThread.sleepNanos(VirtualThread.java:807)
        java.base/java.lang.Thread.sleep(Thread.java:507)
        io.github.farrukhjon.experiment.concurrency.pitfalls.vt.VirtualThreadPinningExample$Counter.increment(VirtualThreadPinningExample.java:40) <== monitors:1
        io.github.farrukhjon.experiment.concurrency.pitfalls.vt.VirtualThreadPinningExample.lambda$main$0(VirtualThreadPinningExample.java:17)
        java.base/java.lang.VirtualThread.run(VirtualThread.java:329)

 */

public class VirtualThreadPinningExample {

    public static void main(String[] args) {

        Counter counter = new Counter();

        Runnable task = () -> {
            for (int i = 0; i < 100; i++) {
                counter.increment();
            }
        };

        Thread thread1 = Thread.ofVirtual().start(task);
        Thread thread2 = Thread.ofVirtual().start(task);

        try {
            thread1.join();
            thread2.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("Final counter value: " + counter.getCount());
    }

    static class Counter {
        private int count = 0;

        public void increment() {
            synchronized (this) {
                try {
                    Thread.sleep(100); // This simulates a blocking call within the synchronized block
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                count++;
            }
        }

        public synchronized int getCount() {
            return count;
        }
    }

}
