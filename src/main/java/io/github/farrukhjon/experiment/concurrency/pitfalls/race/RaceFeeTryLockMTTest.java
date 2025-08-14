package io.github.farrukhjon.experiment.concurrency.pitfalls.race;

import java.util.concurrent.locks.ReentrantLock;
import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Arbiter;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.II_Result;

/*
    How to run this test:
        java -jar target/jcstress.jar -v -t RaceFeeTryLockMTTest
 */

/*
RUN RESULTS:
  Interesting tests: No matches.
  Failed tests: No matches.
  Error tests: No matches.
  All remaining tests: 1 matching test results.
.......... [OK] io.github.farrukhjon.experiment.concurrency.pitfalls.race.RaceFeeTryLockMTTest

  Results across all configurations:

      RESULT      SAMPLES     FREQ      EXPECT  DESCRIPTION
  7000, 3000  913,714,950   84.37%  Acceptable  Both actors made correct transfer
  8000, 2000   84,721,265    7.82%  Acceptable  Actor2 made correct transfer, meantime actor1 was asked t...
  9000, 1000   84,487,439    7.80%  Acceptable  Actor1 made correct transfer, meantime actor2 was asked t...
 */

@JCStressTest
@Outcome(id = "7000, 3000", expect = Expect.ACCEPTABLE, desc = "Both actors made correct transfer")
@Outcome(id = "9000, 1000", expect = Expect.ACCEPTABLE, desc = "Actor1 made correct transfer, meantime actor2 was asked to do other stuff")
@Outcome(id = "8000, 2000", expect = Expect.ACCEPTABLE, desc = "Actor2 made correct transfer, meantime actor1 was asked to do other stuff")
@Outcome(expect = Expect.FORBIDDEN, desc = "Other values are forbidden!")
@State
public class RaceFeeTryLockMTTest {

    RaceFreeTryLockMT mt = new RaceFreeTryLockMT();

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

    public static class RaceFreeTryLockMT {

        private int accountFrom = 10_000;
        private int accountTo = 0;

        final ReentrantLock lock = new ReentrantLock();

        void transfer(int amount) {
            if (lock.tryLock()) {
                try {
                    int balance = accountFrom;
                    if (balance < amount) {
                        return;
                    }
                    accountTo += amount;
                    accountFrom -= amount;
                } finally {
                    lock.unlock();
                }
            } else {
                // We do not keep blocked that thread(actor) which could not acquire the lock.
                // Let him do some other stuff.
            }
        }
    }

}
