package io.github.farrukhjon.experiment.concurrency.pitfalls.visibility;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Description;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.II_Result;

/*
    How to run this tests:
    java -jar target/jcstress.jar -v -t MemoryReorderingClassicTest
 */

@JCStressTest
@Description("Classic test that demonstrates memory reordering")
@Outcome(id = {"1, 1"}, expect = Expect.ACCEPTABLE, desc = "Have seen both writes")
@Outcome(id = {"0, 1", "1, 0"}, expect = Expect.ACCEPTABLE, desc = "Have seen one of the writes")
@Outcome(id = {"0, 0"}, expect = Expect.ACCEPTABLE_INTERESTING, desc = "Have not seen any write")
@State
public class MemoryReorderingClassicTest {

    SharedState sharedState = new SharedState();

    @Actor
    public final void actor1(II_Result r) {
        r.r1 = sharedState.task1();
    }

    @Actor
    public final void actor2(II_Result r) {
        r.r2 = sharedState.task2();
    }

    public static class SharedState {

        int x = 0, y = 0;
        int a = 0, b = 0;

        public int task1() { //actor1
            a = 1;
            x = b;
            return x;
        }

        public int task2() { //actor2
            b = 1;
            y = a;
            return y;
        }
    }
}
/*
    actor1 ---> x = b(0) --> reorder ----> a = 1
    actor2 -----------> b=1 ---> y = a(0)
 */