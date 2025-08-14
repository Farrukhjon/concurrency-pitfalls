package io.github.farrukhjon.experiment.concurrency.pitfalls.atomic;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE;
import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE_INTERESTING;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.II_Result;

/*
    How to run this test:
        $ java -jar target/jcstress.jar -v -t CounterTest

        .......... [OK] io.github.farrukhjon.experiment.concurrency.pitfalls.atomic.CounterTest

      Results across all configurations:

      RESULT      SAMPLES     FREQ       EXPECT  DESCRIPTION
        1, 1  652,531,799   29.79%  Interesting  Both actors came up with the same value: atomicity failure.
        1, 2  758,865,274   34.65%   Acceptable  actor1 incremented, then actor2 - a ''success'' outcome
        2, 1  778,685,621   35.56%   Acceptable  actor2 incremented, then actor1 - a ''success'' outcome

*/
@JCStressTest

// These are the test outcomes.
@Outcome(id = "1, 1", expect = ACCEPTABLE_INTERESTING, desc = "Both actors came up with the same value: atomicity failure.")
@Outcome(id = "1, 2", expect = ACCEPTABLE, desc = "actor1 incremented, then actor2 - a ''success'' outcome")
@Outcome(id = "2, 1", expect = ACCEPTABLE, desc = "actor2 incremented, then actor1 - a ''success'' outcome")
//The id() is cross-matched with Result-class (see below: II_Result.r1 and II_Result.r2 respectively)

// This is shared state object (Counter) - shared between the actors.
@State
public class CounterTest {

    Counter counter = new Counter();

    @Actor
    public void actor1(II_Result r) {
        r.r1 = counter.increment();
    }

    @Actor
    public void actor2(II_Result r) {
        r.r2 = counter.increment();
    }

    public static class Counter {

        int counter = 0;

        int increment() {
            return ++counter; //Pre-increment
        }
    }

}

// Mark the class as JCStress test.

