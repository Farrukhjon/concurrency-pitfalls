package io.github.farrukhjon.experiment.concurrency.pitfalls.atomic;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Arbiter;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.II_Result;

@JCStressTest
@Outcome(expect = Expect.ACCEPTABLE)
public class WordTearingTest {

    @Actor
    public void writer1(SomeState state) {
        state.intArr[0] = 10;
    }

    @Actor
    public void writer2(SomeState state) {
        state.intArr[1] = 20;
    }

    @Arbiter
    public void arbiter(SomeState state, II_Result r) {
        r.r1 = state.intArr[0];
        r.r2 = state.intArr[1];
    }

    @State
    public static class SomeState {
        int[] intArr = new int[2];
    }

}
