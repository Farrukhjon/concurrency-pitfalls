package io.github.farrukhjon.experiment.concurrency.pitfalls.atomic;

import java.util.concurrent.atomic.AtomicLong;
import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.L_Result;

public class LongTest {

    @JCStressTest
    @Outcome(id = "0", expect = Expect.ACCEPTABLE)
    @Outcome(id = "10", expect = Expect.ACCEPTABLE)
    @Outcome(expect = Expect.ACCEPTABLE_INTERESTING)
    @State
    public static class LongPrimitiveTest {

        int val = 10;

        long l;

        @Actor
        public void actor1() {
            l = val;
        }

        @Actor
        public void actor2(L_Result r) {
            r.r1 = l;
        }

    }

    @JCStressTest
    @Outcome(id = "0", expect = Expect.ACCEPTABLE)
    @Outcome(id = "-1", expect = Expect.ACCEPTABLE)
    @Outcome(expect = Expect.FORBIDDEN)
    @State
    public static class AtomicLongTest {

        AtomicLong aLong = new AtomicLong();

        @Actor
        public void actor1() {
            this.aLong.set(-1L);
        }

        @Actor
        public void actor2(L_Result r) {
            r.r1 = this.aLong.get();
        }

    }

}
