package io.github.farrukhjon.experiment.concurrency.pitfalls.race;

import java.util.concurrent.atomic.AtomicInteger;
import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Arbiter;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.II_Result;

/*
    How to run this test:
        java -jar target/jcstress.jar -v -t RaceFeeAtomicMTTest
 */
/*
RUN RESULTS:
  Interesting tests: No matches.
  Failed tests: No matches.
  Error tests: No matches.
  All remaining tests: 1 matching test results.
.......... [OK] io.github.farrukhjon.experiment.concurrency.pitfalls.race.RaceFeeAtomicMTTest

  Results across all configurations:
      RESULT        SAMPLES     FREQ      EXPECT  DESCRIPTION
  7000, 3000  1,194,539,654  100.00%  Acceptable  Both actors made correct transfer
 */

@JCStressTest
@Outcome(id = "7000, 3000", expect = Expect.ACCEPTABLE, desc = "Both actors made correct transfer")
@Outcome(expect = Expect.FORBIDDEN, desc = "Other values are forbidden!")
@State
public class RaceFeeAtomicMTTest {

    RaceFeeAtomicMT mt = new RaceFeeAtomicMT();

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
        r.r1 = mt.accountFrom.get();
        r.r2 = mt.accountTo.get();
    }

    public static class RaceFeeAtomicMT {

        private final AtomicInteger accountFrom = new AtomicInteger(10_000);
        private final AtomicInteger accountTo = new AtomicInteger(0);

        void transfer(int amount) {
            while (true) { //is needed to retry the transfer if another thread modifies the balance
                // before this thread can update it.
                int balance = accountFrom.get(); // volatile read - always gets the latest write to the accountFrom.
                if (balance < amount) {
                    return;
                }
                if (accountFrom.compareAndSet(balance, balance - amount)) {
                    accountTo.addAndGet(amount);
                    break;
                }
                // else: retry
            }
        }
    }

}
