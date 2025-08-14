package io.github.farrukhjon.experiment.concurrency.pitfalls.publication;

/*
    - Use case:  lazy initialization for performance on a static field
    - Thread-safe: JVM guarantees static class initialization is thread-safe.
    - Lazy load: INSTANCE is created only when you first call getInstance().
    - No synchronization cost on every call.
    - Simple and avoids the Double-Checked Locking (DCL) complexity and antipattern.
 */
public class LazyInitSingletonWithHolder {

    private static final class ResourceHolder {
        private static final Resource resource = new Resource();
    }

    public static Resource getResource() {
        return ResourceHolder.resource;
    }

    public static class Resource {
        public Resource() {
            System.out.println("Singleton instance created");
        }
    }

}
