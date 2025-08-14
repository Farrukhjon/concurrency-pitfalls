package io.github.farrukhjon.experiment.concurrency.pitfalls.arrays;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.II_Result;

/*
    How to run:
        java -jar target/jcstress.jar -v -t ArrayElementsVolatilityTest
 */

/*
RUN RESULTS:
  Interesting tests: No matches.
  Failed tests: No matches.
  Error tests: No matches.
  All remaining tests: 1 matching test results.
.......... [OK] io.github.farrukhjon.experiment.concurrency.pitfalls.arrays.ArrayElementsVolatilityTest

  Results across all configurations:
  RESULT      SAMPLES     FREQ      EXPECT  DESCRIPTION
    0, 0  947,807,213   50.29%  Acceptable  Boring
    0, 1    2,640,810    0.14%  Acceptable  Ok
    1, 0            0    0.00%   Forbidden  Wondering!
    1, 1  934,226,671   49.57%  Acceptable  Boring
 */

@JCStressTest
@Outcome(id = {"0, 0", "1, 1"}, expect = Expect.ACCEPTABLE, desc = "Boring")
@Outcome(id = "0, 1", expect = Expect.ACCEPTABLE, desc = "Ok")
@Outcome(id = "1, 0", expect = Expect.FORBIDDEN, desc = "Wondering!")
@State
public class ArrayElementsVolatilityTest {

    static final VarHandle VH = MethodHandles.arrayElementVarHandle(int[].class);

    volatile int[] ints = new int[2];

    @Actor
    public void actor1() {
        int[] arr = ints;
        VH.set(arr, 0, 1);
        VH.setVolatile(arr, 1, 1);
    }

    @Actor
    public void observer(II_Result r) {
        int[] arr = ints;
        r.r1 = (int) VH.getVolatile(arr, 1);
        r.r2 = (int) VH.get(arr, 0);
    }

}
