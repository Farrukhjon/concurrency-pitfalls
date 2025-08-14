package io.github.farrukhjon.experiment.concurrency.pitfalls.initialization;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE;
import static org.openjdk.jcstress.annotations.Expect.FORBIDDEN;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.II_Result;

@JCStressTest
@Outcome(id = "42, 42", expect = ACCEPTABLE, desc = "Expected")
@Outcome(expect = FORBIDDEN, desc = "And other cases are impossible!")
@State
public class LazyInitSingletonSafeInitTest {

    LazyInitSingletonSafeInit factory = new LazyInitSingletonSafeInit();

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
