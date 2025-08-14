package io.github.farrukhjon.experiment.concurrency.pitfalls.publication;

/*
 - Thread safe
 - Eager initialization
 - Safe publication
 - No need for the synchronization on each call to getResource()
 */
public class EagerInitSingletonSafe {

    private static Resource resource = new Resource();

    public static Resource getResource() {
        return resource;
    }

    public static class Resource {
        int value;
    }
}
