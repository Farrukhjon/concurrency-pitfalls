package io.github.farrukhjon.experiment.concurrency.pitfalls.publication;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE;
import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE_INTERESTING;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.II_Result;

/*
    How to run this test:
        java -jar target/jcstress.jar -v -t LazyInitSingletonUnsafePubTest
 */

/*
RUN RESULTS:
  Interesting tests: 1 matching test results.

.......... [OK] io.github.farrukhjon.experiment.concurrency.pitfalls.publication.LazyInitSingletonUnsafePubTest

  Results across all configurations:

  RESULT        SAMPLES     FREQ       EXPECT  DESCRIPTION
  -1, -1          1,974   <0.01%  Interesting  WTF?
  -1, 42      2,011,471    0.03%  Interesting  WTF?
  42, -1      2,128,902    0.03%  Interesting  WTF?
  42, 42  7,126,592,515   99.94%   Acceptable  Boring
 */

@JCStressTest
@Outcome(id = "42, 42", expect = ACCEPTABLE, desc = "Boring")
@Outcome(expect = ACCEPTABLE_INTERESTING, desc = "WTF?")
@State
public class LazyInitSingletonUnsafePubTest {

    LazyInitSingletonUnsafe factory = new LazyInitSingletonUnsafe();

    @Actor
    public void actor1(II_Result r) {
        var resource = factory.getResource();
        r.r1 = resource != null ? resource.val : -1;
    }

    @Actor
    public void actor2(II_Result r) {
        var resource = factory.getResource();
        r.r2 = resource != null ? resource.val : -1;
    }

    @Actor
    public void eraser() {
        factory.setResource(null);
    }

    /*
    Thread unsafe lazy initialization.
    Expected order:
        1. Allocate memory for Singleton
        2. Call Singleton() constructor
        3. Assign reference to instance
    Reordering:
        1. Allocate memory for Singleton
        2. Assign reference to instance  (!!! Now visible to other threads)
        3. Call Singleton() constructor
*/
    public static class LazyInitSingletonUnsafe {

        private Resource resource;

        public Resource getResource() {
            if (resource == null) {
                resource = new Resource(42);
            }
            return resource;
        }

        public void setResource(Resource resource) {
            this.resource = resource;
        }

        public static class Resource {

            int val;

            public Resource(final int val) {
                this.val = val;
            }
        }
    }

}
