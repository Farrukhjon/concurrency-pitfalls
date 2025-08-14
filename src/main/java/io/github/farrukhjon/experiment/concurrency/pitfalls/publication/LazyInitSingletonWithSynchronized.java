package io.github.farrukhjon.experiment.concurrency.pitfalls.publication;

/*
  - LazyInitSingletonWithSynchronized is just a factory class, we are publishing the instance of the Resource class
  - Thread safe
  - Lazy initialization
  - Publishing through a lock (synchronized)
  - Mutual exclusion
  - Synchronization overhead (blocking, exclusive lock)
 */
public class LazyInitSingletonWithSynchronized {

    private static Resource resource;

    // Lazy initialization of instance resource - synchronized accessor
    public synchronized static Resource getInstance() {
        if (resource == null) {
            resource = new Resource();
        }
        return resource;
    }

    public static class Resource {
        int value;
    }

}
