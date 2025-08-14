package io.github.farrukhjon.experiment.concurrency.pitfalls;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.II_Result;

@JCStressTest
@Outcome(id = "1, 2", expect = Expect.ACCEPTABLE)
@Outcome(id = "2, 1", expect = Expect.ACCEPTABLE)
@Outcome(id = "1, 1", expect = Expect.ACCEPTABLE_INTERESTING)
@State
public class JCStressDemoTest {

    volatile int count;

    @Actor
    public void actor1(II_Result r) {
        r.r1 = ++count;
    }

    @Actor
    public void actor2(II_Result r) {
        r.r2 = ++count;
    }

}