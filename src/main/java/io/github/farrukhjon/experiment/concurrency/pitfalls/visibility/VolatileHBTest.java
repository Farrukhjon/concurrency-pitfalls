package io.github.farrukhjon.experiment.concurrency.pitfalls.visibility;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.I_Result;

@JCStressTest
@Outcome(id = "5", expect = Expect.ACCEPTABLE_INTERESTING, desc = "Returned correct value")
@Outcome(id = "-1", expect = Expect.ACCEPTABLE, desc = "The initialized flag is false")
@Outcome(expect = Expect.FORBIDDEN, desc = "Other cases forbidden!")
public class VolatileHBTest {

    @Actor
    public void writer(SomeState someState) {
        someState.updateFields();
    }

    @Actor
    public void reader(SomeState someState, I_Result r) {
        r.r1 = someState.getX();
    }

    @State
    public static class SomeState {

        private int x;

        private volatile boolean initialized = false;

        public void updateFields() {
            x = 5; //W1
            initialized = true; //W2
        }

        public int getX() {
            boolean r1 = initialized; //R1
            if (r1) {
                int r2 = x; //R2 - always guaranteed that x = 5.
                return r2;
            }
            return -1;  // return mock value if not initialized - may be valid case!
        }
    }
}