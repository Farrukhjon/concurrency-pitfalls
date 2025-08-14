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
        java -jar target/jcstress.jar -v -t RaceBenignMTTest
 */
/*
RUN RESULTS:
  Interesting tests: No matches.
  Failed tests: No matches.
  Error tests: No matches.
  All remaining tests: 1 matching test results.
.......... [OK] io.github.farrukhjon.experiment.concurrency.pitfalls.race.RaceBenignMTTest

  Results across all configurations:
      RESULT        SAMPLES     FREQ      EXPECT  DESCRIPTION
  7000, 3000  1,303,329,414  100.00%  Acceptable  Both actors made correct transfer
 */
@JCStressTest
@Outcome(id = "7000, 3000", expect = Expect.ACCEPTABLE, desc = "Both actors made correct transfer")
@Outcome(expect = Expect.FORBIDDEN, desc = "Other values are forbidden!")
@State
public class RaceBenignMTTest {

    RaceBenignMT mt = new RaceBenignMT();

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

    public static class RaceBenignMT {

        private int accountFrom = 10_000;
        private int accountTo = 0;
        private boolean isProcessed;

        final Object mutex = new Object();

        void transfer(int amount) {
            isProcessed = true; // Data race, but benign
            synchronized (mutex) {
                int balance = accountFrom;
                if (balance < amount) {
                    return;
                }
                accountTo += amount;
                accountFrom -= amount;
            }
        }

        /**
         * Not synchronized getter — benign data race.
         * If only used for approximate statistics or monitoring.
         **/
        public boolean isProcessed() {
            return isProcessed;
        }

    }

}
