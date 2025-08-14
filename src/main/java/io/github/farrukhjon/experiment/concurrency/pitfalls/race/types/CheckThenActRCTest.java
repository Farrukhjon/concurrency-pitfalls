package io.github.farrukhjon.experiment.concurrency.pitfalls.race.types;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE;
import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE_INTERESTING;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.I_Result;

/*
    How to run this test:
        java -jar target/jcstress.jar -v -t CheckThenActRCTest
 */

/*
  Results across all configurations:

  RESULT         SAMPLES     FREQ       EXPECT  DESCRIPTION
      -1       4,134,336    0.04%  Interesting  WTF?
       1  10,481,664,846   99.96%   Acceptable  Boring
 */

@JCStressTest
@Outcome(id = "1", expect = ACCEPTABLE, desc = "Boring")
@Outcome(id = "-1", expect = ACCEPTABLE_INTERESTING, desc = "WTF?")
@State
public class CheckThenActRCTest {

    @Actor
    public void actor1(I_Result r) {
        r.r1 = this.getInstance() != null ? 1 : -1;
    }

    @Actor
    public void actor2(I_Result r) {
        r.r1 = this.getInstance() != null ? 1 : -1;
    }

    @Actor
    public void eraser() {
        instance = null;
    }

    private Object instance = null;

    public Object getInstance() {
        if (instance == null) {
            instance = new Object();
        }
        return instance;
    }

}
