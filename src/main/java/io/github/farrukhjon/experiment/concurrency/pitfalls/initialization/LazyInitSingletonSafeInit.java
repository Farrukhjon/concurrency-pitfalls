package io.github.farrukhjon.experiment.concurrency.pitfalls.initialization;

/*
 - Only one instance
 - Lazily initialized
 - Safely initialized
 - Reordering is prevented
*/
public class LazyInitSingletonSafeInit {

    private Resource resource;

    public Resource getResource() {
        if (resource == null) {
            resource = new Resource(42);
        }
        return resource;
    }

    void setResource(Resource r) {
        resource = r;
    }

    public static class Resource {

        final int val;

        public Resource(final int val) {
            this.val = val;
        }
    }
}
