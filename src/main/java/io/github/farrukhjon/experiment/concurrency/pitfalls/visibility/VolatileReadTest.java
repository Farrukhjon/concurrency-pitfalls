package io.github.farrukhjon.experiment.concurrency.pitfalls.visibility;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Description;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.III_Result;

//JMM semantics regarding volatile field.
//Visibility - Guarantees of visibility to other reading threads
//Ordering - Guarantees of Sequential Ordering
//Memory consistency
//NOTE: Volatile ensures visibility, it does not guarantee Atomicity for compound operations
//Volatile fields is more convenient than locking for Some Purposes
//Visibility of the volatile write:
//When a thread writes to a volatile variable, that write is immediately flushed to main memory,
// making it visible to other threads.
//Visibility of preceding actions:
//Any actions that occurred before the write to the volatile variable in the writing thread are also guaranteed to be visible
// to any thread that subsequently reads that same volatile variable.

@JCStressTest
@Description("Non volatile long")
@Outcome(id = "100, 10, 20", expect = Expect.ACCEPTABLE, desc = "The reader reads after the writer writes volatile field")
@Outcome(expect = Expect.ACCEPTABLE_INTERESTING, desc = "No HB relationship")
@State
public class VolatileReadTest {

    int y;
    int x;
    volatile int t;

    @Actor
    public void writer() {
        x = 10; //<<--?
        y = 20; //<<--?
        t = 100; //<<-?
    }

    @Actor
    public void reader(III_Result r) {
        if (t == 100) { // if written to the volatile t, then JMM guarantees that x and y also got written.
            r.r1 = t;// consistent order
            r.r2 = x;// consistent order
            r.r3 = y;// consistent order
        } else {
            r.r1 = t;
            r.r2 = x;
            r.r3 = y;
        }
    }

}
