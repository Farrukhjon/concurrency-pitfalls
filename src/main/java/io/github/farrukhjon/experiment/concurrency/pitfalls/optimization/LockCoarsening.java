package io.github.farrukhjon.experiment.concurrency.pitfalls.optimization;

public class LockCoarsening {

    //before lock coarsening
    void m() {
        synchronized (this) {
            // statements 1
        }
        synchronized (this) {
            // statements 2
        }
    }

    //after lock coarsening
    void optM() {
        synchronized (this) {
            // statements 1
            // statements 2
        }
    }
}
