package io.github.farrukhjon.experiment.concurrency.pitfalls.publication;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE;
import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE_INTERESTING;
import static org.openjdk.jcstress.annotations.Expect.FORBIDDEN;

import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.I_Result;

public class TheFinalVisibilityGuaranteeSafePub {

    /*
    How to run:
        java -jar target/jcstress.jar -v -t UnsafePubTest

    RUN RESULTS:
    Interesting tests: 1 matching test results.

    .......... [OK] io.github.farrukhjon.experiment.concurrency.pitfalls.publication.TheFinalVisibilityGuaranteeSafePub.UnsafePubTest

      Results across all configurations:
      RESULT        SAMPLES     FREQ       EXPECT  DESCRIPTION
          -1  2,189,333,087   52.87%   Acceptable  Object is not seen yet.
           0        275,434   <0.01%  Interesting  Seeing partially constructed object.
          42  1,951,491,133   47.12%   Acceptable  Seen the complete object.
     */

    @JCStressTest
    @Outcome(id = "-1", expect = ACCEPTABLE, desc = "Object is not seen yet.")
    @Outcome(id = "42", expect = ACCEPTABLE, desc = "Seen the complete object.")
    @Outcome(expect = ACCEPTABLE_INTERESTING, desc = "Seeing partially constructed object.")
    @State
    public static class UnsafePubTest {

        int v = 42;

        Box box;

        @Actor
        public void actor1() {
            box = new Box(v);
        }

        @Actor
        public void actor2(I_Result r) {
            Box o = this.box;
            if (o != null) {
                r.r1 = o.val;
            } else {
                r.r1 = -1; //mock
            }
        }

        public static class Box {

            int val;

            public Box(int v) {
                val = v;
            }
        }
    }

    @JCStressTest
    @Outcome(id = "-1", expect = ACCEPTABLE, desc = "Object is not seen yet.")
    @Outcome(id = "42", expect = ACCEPTABLE, desc = "Seen the complete object.")
    @Outcome(expect = FORBIDDEN, desc = "Everything else is forbidden.")
    @State
    public static class SafePubTest {

        int v = 42;

        Box box;

        @Actor
        public void actor1() {
            box = new Box(v);
        }

        @Actor
        public void actor2(I_Result r) {
            Box o = this.box;
            if (o != null) {
                r.r1 = o.val;
            } else {
                r.r1 = -1; //mock
            }
        }

        public static class Box {

            /* The final semantic guarantees that:
                Safe Initialization:
                    Final fields are guaranteed to be properly initialized by the time the constructor finishes and the object reference is published.
                Visibility:
                    If a thread obtains a reference to a final-bearing object after the constructor has completed,
                    it is guaranteed to see the correctly initialized values of the final fields and any data reachable through those fields,
                    according to the Java Memory Model.
                No Reordering:
                    The JMM prohibits reordering any part of the constructor's actions with the initial load of the object's reference.
                Immutability:
                    Once a final field is initialized, its value cannot be changed by any thread, ensuring data consistency and eliminating the need for synchronization in many cases.
                Safe Publication:
                    Final fields enable safe publication of objects.
                    When an object with final fields is published, all threads that see the reference will also see the properly initialized final fields.
                Proper Construction:
                    The key to this guarantee is proper construction.
                    An object is considered properly constructed if its reference does not "escape" during its initialization.
                    This means the "this" reference is not leaked to another thread before the constructor has finished executing.
             */
            final int val;

            public Box(int v) {
                val = v;
            }
        }
    }
}
