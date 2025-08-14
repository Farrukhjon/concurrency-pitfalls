package io.github.farrukhjon.experiment.concurrency.pitfalls.initialization;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE_INTERESTING;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.I_Result;

/*
    How to run:
    java -jar target/jcstress.jar -v -t io.github.farrukhjon.experiment.concurrency.pitfalls.initialization.UnsafeInitTest
 */

/*
.......... [OK] io.github.farrukhjon.experiment.concurrency.pitfalls.initialization.UnsafeInitTest

  Results across all configurations:

  RESULT        SAMPLES     FREQ       EXPECT  DESCRIPTION
      -1  2,045,310,473   52.61%   Acceptable  State is not constructed yet
       0        214,611   <0.01%  Interesting  State is partially constructed: state != null, but 'value' is not initialized
      42  1,842,349,610   47.39%   Acceptable  State is fully constructed
 */

@JCStressTest
@Outcome(id = "-1", expect = Expect.ACCEPTABLE, desc = "State is not constructed yet")
@Outcome(id = "42", expect = Expect.ACCEPTABLE, desc = "State is fully constructed")
@Outcome(expect = ACCEPTABLE_INTERESTING, desc = "State is partially constructed: state != null, but 'value' is not initialized")
@State
public class UnsafeInitTest {

    int aValue = 42;

    AState state;

    @Actor
    public void actor1() {
        state = new AState(aValue);
    }

    @Actor
    public void actor2(I_Result r) {
        AState state = this.state;
        r.r1 = state != null ? this.state.getValue() : -1;
    }

    public static class AState {

        private int value;

        public AState(int timeout) {
            this.value = timeout;
        }

        public int getValue() {
            return value;
        }
    }

}
