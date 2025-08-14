package io.github.farrukhjon.experiment.concurrency.pitfalls.deadlock;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class DeadlockFreeSimulation {

    private static final Lock payrollLock = new ReentrantLock();
    private static final Lock hrLock = new ReentrantLock();

    private static Thread processPayroll() {
        return new Thread(() -> {
            while (true) {
                try {
                    if (payrollLock.tryLock(50, TimeUnit.MILLISECONDS)) {
                        System.out.println("Payroll: Acquired payrollLock");
                        try {
                            Thread.sleep(50); // Simulate processing
                            if (hrLock.tryLock(50, TimeUnit.MILLISECONDS)) {
                                try {
                                    System.out.println("Payroll: Acquired hrLock");
                                    System.out.println("Payroll: Processing complete!");
                                    break; // Exit after successful work
                                } finally {
                                    hrLock.unlock();
                                }
                            } else {
                                System.out.println("Payroll: Could not acquire hrLock, retrying...");
                            }
                        } finally {
                            payrollLock.unlock();
                        }
                    } else {
                        System.out.println("Payroll: Could not acquire payrollLock, retrying...");
                    }
                    Thread.sleep(50); // Avoid tight loop
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }, "actor1");
    }

    private static Thread processHR() {
        return new Thread(() -> {
            while (true) {
                try {
                    if (hrLock.tryLock(50, TimeUnit.MILLISECONDS)) {
                        System.out.println("HR: Acquired hrLock");
                        try {
                            Thread.sleep(50); // Simulate processing
                            if (payrollLock.tryLock(50, TimeUnit.MILLISECONDS)) {
                                try {
                                    System.out.println("HR: Acquired payrollLock");
                                    System.out.println("HR: Processing complete!");
                                    break; // Exit after successful work
                                } finally {
                                    payrollLock.unlock();
                                }
                            } else {
                                System.out.println("HR: Could not acquire payrollLock, retrying...");
                            }
                        } finally {
                            hrLock.unlock();
                        }
                    } else {
                        System.out.println("HR: Could not acquire hrLock, retrying...");
                    }
                    Thread.sleep(50); // Avoid tight loop
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }, "actor2");
    }

    public static void main(String[] args) throws InterruptedException {
        var actor1 = processPayroll();
        var actor2 = processHR();
        actor1.start();
        actor2.start();
    }

}
