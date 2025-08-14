package io.github.farrukhjon.experiment.concurrency.pitfalls.publication;

import java.util.concurrent.atomic.AtomicInteger;
import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.I_Result;

/*
     - The JMM volatile fields do not include the final field semantics
     - When a reference to an object published racily, then we can see the default value for the "volatile" field of the object
 */

/*
    How to run:
        java -jar target/jcstress.jar -v -t AtomicVarUnsafePubTest
 */

/*
Some platforms allow such acceptance, e.g. AArch64:
  RESULT        SAMPLES     FREQ       EXPECT  DESCRIPTION
      -1  1,428,517,070   91.74%   Acceptable  Not interesting
       0          7,105   <0.01%  Interesting  Wondering!
      42    128,534,641    8.25%   Acceptable  Not interesting

Some platforms (x86_64) go beyond the formal JMM requirement, and forbid the "Wondering" result.

  RESULT        SAMPLES     FREQ       EXPECT  DESCRIPTION
      -1  2,382,476,007   72.37%   Acceptable  Not interesting
       0              0    0.00%  Interesting  Wondering!
      24    909,533,087   27.63%   Acceptable  Not interesting

 */

@JCStressTest
@State
@Outcome(id = {"24", "-1"}, expect = Expect.ACCEPTABLE, desc = "Not interesting")
@Outcome(id = "0", expect = Expect.ACCEPTABLE_INTERESTING, desc = "Wondering!") // <-- Some platforms allow such acceptance, e.g. AArch64,
public class AtomicVarUnsafePubTest {

    AtomicInteger ai;

    @Actor
    public void publisher() {
        ai = new AtomicInteger(24);
    }

    @Actor
    public void reader(I_Result r) {
        AtomicInteger lai = ai;
        if (lai != null) {
            r.r1 = lai.get();
        } else {
            r.r1 = -1; //mock
        }
    }

}
