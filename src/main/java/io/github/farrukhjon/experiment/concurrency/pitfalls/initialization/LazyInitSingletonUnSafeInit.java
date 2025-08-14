package io.github.farrukhjon.experiment.concurrency.pitfalls.initialization;

/*
 - Is primarily used for optimization
 - Only one instance
 - Lazily initialized
 - UnSafely initialized
 - Reordering is happening
 - Don't do it unless you need to (Item 67, Effective Java)
*/
public class LazyInitSingletonUnSafeInit {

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

        int val;

        public Resource(final int val) {
            this.val = val;
        }
    }
}
