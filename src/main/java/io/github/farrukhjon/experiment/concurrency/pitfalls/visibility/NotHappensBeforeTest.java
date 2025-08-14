package io.github.farrukhjon.experiment.concurrency.pitfalls.visibility;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Description;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.I_Result;

@JCStressTest
@Description("Triggers memory reordering")
@Outcome(id = "5", expect = Expect.ACCEPTABLE_INTERESTING, desc = "Returned correct value")
@Outcome(id = "-1", expect = Expect.ACCEPTABLE, desc = "Not Initialized!")
@Outcome(id = "0", expect = Expect.ACCEPTABLE, desc = "Initialized but returned default value")
public class NotHappensBeforeTest {

    @Actor
    public final void writerThread(MutableObj mutableObj) {
        mutableObj.writer();
    }

    @Actor
    public final void readerThread(MutableObj mutableObj, I_Result r) {
        r.r1 = mutableObj.reader();
    }

    @State
    public static class MutableObj {

        private int x;

        private boolean initialized = false;

        public void writer() {
            x = 5; //W1
            initialized = true; //W2
        }

        public int reader() {
            boolean r1 = initialized; //R1
            if (r1) {
                int r2 = x; //R2 - no guaranteed that x = 5.
                return r2;
            }
            return -1;  // return mock value if not initialized.
        }
    }
}