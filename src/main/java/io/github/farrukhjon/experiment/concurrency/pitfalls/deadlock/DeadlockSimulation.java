package io.github.farrukhjon.experiment.concurrency.pitfalls.deadlock;
/*
"actor1" #21 [27139] prio=5 os_prio=31 cpu=1.22ms elapsed=9.72s tid=0x00007fdd38818800 nid=27139 waiting for monitor entry  [0x00007000084bb000]
   java.lang.Thread.State: BLOCKED (on object monitor)
	at io.github.farrukhjon.experiment.concurrency.pitfalls.deadlock.DeadlockSimulation.lambda$actor1$0(DeadlockSimulation.java:19)
	- waiting to lock <0x000000061ffda300> (a java.lang.Object)
	- locked <0x000000061ffda2f0> (a java.lang.Object)
	at io.github.farrukhjon.experiment.concurrency.pitfalls.deadlock.DeadlockSimulation$$Lambda/0x00000008000c29f8.run(Unknown Source)
	at java.lang.Thread.runWith(java.base@21.0.7/Thread.java:1596)
	at java.lang.Thread.run(java.base@21.0.7/Thread.java:1583)

"actor2" #22 [32771] prio=5 os_prio=31 cpu=0.93ms elapsed=9.72s tid=0x00007fdd28882a00 nid=32771 waiting for monitor entry  [0x00007000085be000]
   java.lang.Thread.State: BLOCKED (on object monitor)
	at io.github.farrukhjon.experiment.concurrency.pitfalls.deadlock.DeadlockSimulation.lambda$actor2$1(DeadlockSimulation.java:35)
	- waiting to lock <0x000000061ffda2f0> (a java.lang.Object)
	- locked <0x000000061ffda300> (a java.lang.Object)
	at io.github.farrukhjon.experiment.concurrency.pitfalls.deadlock.DeadlockSimulation$$Lambda/0x00000008000c2c08.run(Unknown Source)
	at java.lang.Thread.runWith(java.base@21.0.7/Thread.java:1596)
	at java.lang.Thread.run(java.base@21.0.7/Thread.java:1583)


 */
public class DeadlockSimulation {

    private static final Object payrollLock = new Object();

    private static final Object hrLock = new Object();

    public static Thread processPayroll() {
        return new Thread(() -> {
            synchronized (payrollLock) {
                System.out.println("Payroll: Holding payrollLock...");
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                }
                System.out.println("Payroll: Waiting to acquire hrLock...");
                synchronized (hrLock) {
                    System.out.println("Payroll: Acquired hrLock!");
                }
            }
        }, "actor1");
    }

    public static Thread processHR() {
        return new Thread(() -> {
            synchronized (hrLock) {
                System.out.println("HR: Holding hrLock...");
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                }
                System.out.println("HR: Waiting to acquire payrollLock...");
                synchronized (payrollLock) {
                    System.out.println("HR: Acquired payrollLock!");
                }
            }
        }, "actor2");
    }

    public static void main(String[] args) throws InterruptedException {
        var actor1 = processPayroll();
        var actor2 = processHR();
        actor1.start();
        actor2.start();
        actor1.join();
        actor2.join();
    }

}

