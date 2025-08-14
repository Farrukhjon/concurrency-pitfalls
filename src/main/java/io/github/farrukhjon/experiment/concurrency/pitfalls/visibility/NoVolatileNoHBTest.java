package io.github.farrukhjon.experiment.concurrency.pitfalls.visibility;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.I_Result;

@JCStressTest
@Outcome(id = "5", expect = Expect.ACCEPTABLE, desc = "Returned correct value")
@Outcome(id = "-1", expect = Expect.ACCEPTABLE, desc = "The initialized flag is false")
@Outcome(id = "0", expect = Expect.ACCEPTABLE_INTERESTING, desc = "The default field's value")
@Outcome(expect = Expect.FORBIDDEN, desc = "Other cases forbidden!")
public class NoVolatileNoHBTest {

    @Actor
    public void writer(SomeState state) {
        state.updateFields();
    }

    @Actor
    public void reader(SomeState someState, I_Result r) {
        r.r1 = someState.getXField();
    }

    @State
    public static class SomeState {

        private int x;
        private boolean initialized = false;

        public void updateFields() {
            this.x = 5;
            this.initialized = true;
        }

        public int getXField() {
            boolean r1 = this.initialized;
            if (r1) {
                int r2 = this.x;
                return r2;
            }
            return -1;
        }
    }
}