package io.github.farrukhjon.experiment.concurrency.pitfalls.initialization;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE;
import static org.openjdk.jcstress.annotations.Expect.FORBIDDEN;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.II_Result;

/*
    How to run:
    java -jar target/jcstress.jar -v -t io.github.farrukhjon.experiment.concurrency.pitfalls.initialization.SafeInitReadOnceTest
 */

/*
     - The "final" field semantic - Immutability
     - JMM offers a special guarantee of "initialization safety".
     -  Safely accessed even when synchronization is not used to publish the object reference.
    How to run this test:
        java -jar target/jcstress.jar -v -t SafeInitReadOnceTest
 */

@JCStressTest
@Outcome(id = "42, 42", expect = ACCEPTABLE, desc = "Boring")
@Outcome(expect = FORBIDDEN, desc = "Other cases impossible!")
@State
public class SafeInitReadOnceTest {

    int aVal = 42;

    AState state;

    @Actor
    public void actor1(II_Result r) {
        AState h = getOrCreateState();
        r.r1 = (h != null) ? h.val : -1; // -1 is a mock value in case null
    }

    @Actor
    public void actor2(II_Result r) {
        AState h = getOrCreateState();
        r.r2 = (h != null) ? h.val : -1; // -1 is a mock value in case null
    }

    // It makes failures even more likely by introducing the "eraser" actor.
    @Actor
    public void eraser() {
        state = null;
    }

    AState getOrCreateState() {
        var state = this.state;
        if (state == null) {
            state = new AState(aVal);
            this.state = state;
        }
        return state;
    }

    public static class AState {

        final int val;

        AState(int val) {
            this.val = val;
        }
    }


}
