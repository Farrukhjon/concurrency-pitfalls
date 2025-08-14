package io.github.farrukhjon.experiment.concurrency.pitfalls.race.types;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE;
import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE_INTERESTING;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Arbiter;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.I_Result;

/*
    How to run this test:
        java -jar target/jcstress.jar -v -t ReadModifyWriteRCTest
 */

/*
    RUN RESULTS:
    Interesting tests: 1 matching test results.

    .......... [OK] io.github.farrukhjon.experiment.concurrency.pitfalls.race.types.ReadModifyWriteRCTest

    Results across all configurations:

    RESULT        SAMPLES     FREQ       EXPECT  DESCRIPTION
           1    134,553,069    3.19%  Interesting  Both actors came up with the same value: race condition!
        2  4,087,739,545   96.81%   Acceptable  actor1 incremented, then actor2 - an expected outcome
*/

@JCStressTest
// These are the test outcomes.
@Outcome(id = "2", expect = ACCEPTABLE, desc = "actor1 incremented, then actor2 - an expected outcome")
@Outcome(id = "1", expect = ACCEPTABLE_INTERESTING, desc = "Both actors came up with the same value: race condition!")
//The id() is cross-matched with Result-class (see below: II_Result.r1 and II_Result.r2 respectively)
@State
public class ReadModifyWriteRCTest {

    // This is shared state object (Counter) - shared between the actors.
    Counter counter = new Counter();

    @Actor
    public void actor1() {
        counter.increment();
    }

    @Actor
    public void actor2() {
        counter.increment();
    }

    @Arbiter
    public void actor3(I_Result r) {
        r.r1 = counter.count;
    }

    static class Counter {

        int count;

        void increment() {
            count++; //Post-increment: count = count + 1;
        }
    }

}
