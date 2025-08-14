package io.github.farrukhjon.experiment.concurrency.pitfalls.publication;

/*
 - Classic DCL
 - Synchronized DCL.
 - It is broken without volatile field

 */
public class LazyInitSingletonWithDCL {

    private static Resource resource; // Missing volatile keyword

    public static Resource getResource() {
        if (resource == null) {
            synchronized (LazyInitSingletonWithDCL.class) {
                if (resource == null) {
                    resource = new Resource(); // <-- is not atomic: 1. Allocate memory, 2. Initialize, 3. Assign the reference to the
                    // resource filed
                    // The 1, 2 and 3 operations free for reordering.
                }
            }
        }
        return resource;
    }

    public static class Resource {

    }

}
