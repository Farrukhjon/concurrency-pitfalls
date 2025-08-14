package io.github.farrukhjon.experiment.concurrency.pitfalls.initialization;

import static org.openjdk.jcstress.annotations.Expect.FORBIDDEN;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.I_Result;

/*
    How to run:
    java -jar target/jcstress.jar -v -t io.github.farrukhjon.experiment.concurrency.pitfalls.initialization.SafeInitFinalSemanticTest
 */

/*
RUN RESULTS:
  Interesting tests: No matches.
  Failed tests: No matches.
  Error tests: No matches.
  All remaining tests: 1 matching test results.
.......... [OK] io.github.farrukhjon.experiment.concurrency.pitfalls.initialization.SafeInitFinalSemanticTest

  Results across all configurations:

  RESULT        SAMPLES     FREQ      EXPECT  DESCRIPTION
      -1  1,832,646,760   51.35%  Acceptable  State is not constructed yet
      42  1,736,538,654   48.65%  Acceptable  State is constructed fully
 */

@JCStressTest
@Outcome(id = "-1", expect = Expect.ACCEPTABLE, desc = "State is not constructed yet")
@Outcome(id = "42", expect = Expect.ACCEPTABLE, desc = "State is constructed fully")
@Outcome(expect = FORBIDDEN, desc = "Partially construction never happens!")
@State
public class SafeInitFinalSemanticTest {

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

        private final int value;

        public AState(int timeout) {
            this.value = timeout;
        }

        public int getValue() {
            return value;
        }
    }

}
