package io.github.farrukhjon.experiment.concurrency.pitfalls.arrays;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.II_Result;

/*
    How to run:
        java -jar target/jcstress.jar -v -t ArrayVolatilityTest
 */

/*
RUN RESULTS:
  Interesting tests: 1 matching test results.
.......... [OK] io.github.farrukhjon.experiment.concurrency.pitfalls.arrays.ArrayVolatilityTest

  Results across all configurations:
  RESULT        SAMPLES     FREQ       EXPECT  DESCRIPTION
    0, 0    579,773,883   21.75%   Acceptable  Boring
    0, 1      1,530,298    0.06%   Acceptable  Ok
    1, 0      1,568,226    0.06%  Interesting  Wondering!
    1, 1  2,082,766,127   78.13%   Acceptable  Boring

  Failed tests: No matches.
  Error tests: No matches.
  All remaining tests: No matches.
 */

@JCStressTest
@Outcome(id = {"0, 0", "1, 1"}, expect = Expect.ACCEPTABLE, desc = "Boring")
@Outcome(id = "0, 1", expect = Expect.ACCEPTABLE, desc = "Ok")
@Outcome(id = "1, 0", expect = Expect.ACCEPTABLE_INTERESTING, desc = "Wondering!")
@State
public class ArrayVolatilityTest {

    volatile int[] ints = new int[2];

    @Actor
    public void actor1() {
        int[] arr = ints;
        arr[0] = 1;
        arr[1] = 1;
    }

    @Actor
    public void observer(II_Result r) {
        int[] arr = ints;
        r.r1 = arr[1];
        r.r2 = arr[0];
    }

}
