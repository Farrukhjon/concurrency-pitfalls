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
        java -jar target/jcstress.jar -v -t RaceMTTest
 */
/*
RUN RESULTS:
  Interesting tests: 1 matching test results.
.......... [OK] io.github.farrukhjon.experiment.concurrency.pitfalls.race.RaceMTTest
  Results across all configurations:

      RESULT        SAMPLES     FREQ       EXPECT  DESCRIPTION
  7000, 1000        124,739   <0.01%  Interesting  Other cases produce races! (data & condition)
  7000, 2000        108,793   <0.01%  Interesting  Other cases produce races! (data & condition)
  7000, 3000  2,287,812,108   94.53%   Acceptable  Both actors made correct transfer
  8000, 1000        531,531    0.02%  Interesting  Other cases produce races! (data & condition)
  8000, 2000     62,318,334    2.58%  Interesting  Other cases produce races! (data & condition)
  8000, 3000      3,626,874    0.15%  Interesting  Other cases produce races! (data & condition)
  9000, 1000     61,691,735    2.55%  Interesting  Other cases produce races! (data & condition)
  9000, 2000        510,808    0.02%  Interesting  Other cases produce races! (data & condition)
  9000, 3000      3,368,652    0.14%  Interesting  Other cases produce races! (data & condition)

  Failed tests: No matches.
  Error tests: No matches.
  All remaining tests: No matches.
 */
@JCStressTest
@Outcome(id = "7000, 3000", expect = Expect.ACCEPTABLE, desc = "Both actors made correct transfer")
@Outcome(expect = Expect.ACCEPTABLE_INTERESTING, desc = "Other cases produce races! (data & condition)")
@State
public class RaceMTTest {

    RaceMT mt = new RaceMT();

    /* Actor marks the method that hold the action done by a thread */
    @Actor
    public void actor1() {
        mt.transfer(1000);
    }

    /* Actor marks the method that hold the action done by a thread */
    @Actor
    public void actor2() {
        mt.transfer(2000);
    }

    /* The Arbiter runs after all actors, and therefore can observe the final result. */
    @Arbiter
    public void actor3(II_Result r) {
        r.r1 = mt.accountFrom;
        r.r2 = mt.accountTo;
    }

    /* Class that holds the data mutated/read by the test */
    public static class RaceMT {

        private int accountFrom = 10_000;
        private int accountTo = 0;

        public void transfer(int amount) {
            int balance = accountFrom;
            if (balance < amount) {
                return;
            }
            accountTo += amount;
            accountFrom -= amount;
        }
    }

}
