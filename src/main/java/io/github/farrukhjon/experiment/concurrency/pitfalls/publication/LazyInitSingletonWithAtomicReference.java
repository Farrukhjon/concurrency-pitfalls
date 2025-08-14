package io.github.farrukhjon.experiment.concurrency.pitfalls.publication;

import java.util.concurrent.atomic.AtomicReference;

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
public class LazyInitSingletonWithAtomicReference {

    private AtomicReference<Resource> resource;

    public Resource getResource() {
        if (resource.get() == null) {
            resource.set(new Resource(42));
        }
        return resource.get();
    }

    public void setResource(Resource resource) {
        this.resource.set(resource);
    }

    public static class Resource {
        int val;

        public Resource(final int val) {
            this.val = val;
        }
    }
}
