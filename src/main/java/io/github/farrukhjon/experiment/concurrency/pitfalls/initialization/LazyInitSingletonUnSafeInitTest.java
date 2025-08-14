package io.github.farrukhjon.experiment.concurrency.pitfalls.initialization;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE;
import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE_INTERESTING;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.II_Result;

@JCStressTest
@Outcome(id = "42, 42", expect = ACCEPTABLE, desc = "Expected")
@Outcome(expect = ACCEPTABLE_INTERESTING, desc = "And other cases are possible!")
@State
public class LazyInitSingletonUnSafeInitTest {

    LazyInitSingletonUnSafeInit factory = new LazyInitSingletonUnSafeInit();

    @Actor
    public void actor1(II_Result r) {
        var resource = factory.getResource();
        r.r1 = resource != null ? resource.val : -1; // -1 is a mock value in case null
    }

    @Actor
    public void actor2(II_Result r) {
        var resource = factory.getResource();
        r.r2 = resource != null ? resource.val : -1; // -1 is a mock value in case null
    }

    // It makes failures even more likely by introducing the "eraser" actor.
    @Actor
    public void eraser() {
        factory.setResource(null);
    }
}
