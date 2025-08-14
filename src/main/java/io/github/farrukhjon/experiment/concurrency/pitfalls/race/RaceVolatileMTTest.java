package io.github.farrukhjon.experiment.concurrency.pitfalls.race;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Arbiter;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.II_Result;

/*
    How to run this test:
        java -jar target/jcstress.jar -v -t RaceVolatileMTTest
 */

/*
RUN RESULTS:
  Interesting tests: 1 matching test results.
.......... [OK] io.github.farrukhjon.experiment.concurrency.pitfalls.race.RaceVolatileMTTest

  Results across all configurations:

      RESULT        SAMPLES     FREQ       EXPECT  DESCRIPTION
  7000, 1000     23,961,910    1.87%  Interesting  Other cases produce race condition
  7000, 2000     24,081,917    1.88%  Interesting  Other cases produce race condition
  7000, 3000  1,186,232,249   92.80%   Acceptable  Both actors made correct transfer
  8000, 1000      3,299,364    0.26%  Interesting  Other cases produce race condition
  8000, 2000      3,977,441    0.31%  Interesting  Other cases produce race condition
  8000, 3000     14,703,381    1.15%  Interesting  Other cases produce race condition
  9000, 1000      3,945,791    0.31%  Interesting  Other cases produce race condition
  9000, 2000      3,295,232    0.26%  Interesting  Other cases produce race condition
  9000, 3000     14,733,889    1.15%  Interesting  Other cases produce race condition

  Failed tests: No matches.
  Error tests: No matches.
  All remaining tests: No matches.
 */

@JCStressTest
@Outcome(id = "7000, 3000", expect = Expect.ACCEPTABLE, desc = "Both actors made correct transfer")
@Outcome(expect = Expect.ACCEPTABLE_INTERESTING, desc = "Other cases produce race condition")
@State
public class RaceVolatileMTTest {

    RaceVolatileMT mt = new RaceVolatileMT();

    @Actor
    public void actor1() {
        mt.transfer(1000);
    }

    @Actor
    public void actor2() {
        mt.transfer(2000);
    }

    @Arbiter
    public void actor3(II_Result r) {
        r.r1 = mt.accountFrom;
        r.r2 = mt.accountTo;
    }

    @SuppressWarnings("NonAtomicOperationOnVolatileField")
    public static class RaceVolatileMT {

        // Make fields volatile to prevent the data races.
        private volatile int accountFrom = 10_000;
        private volatile int accountTo = 0;

        public void transfer(int amount) { // But the method as a whole logical unit, still has Race Condition.
            int balance = accountFrom;
            if (balance < amount) {
                return;
            }
            accountTo += amount;
            accountFrom -= amount;
        }
    }

}
