package io.github.farrukhjon.experiment.concurrency.pitfalls;

public class NaiveTest {

    volatile int count;

    //@Test
    void doTest() throws InterruptedException {
        var t1 = new Thread(() -> this.count++);
        var t2 = new Thread(() -> this.count++);
        t1.start(); t2.start(); t1.join(); t2.join();

        assert 2 == this.count;
    }


}