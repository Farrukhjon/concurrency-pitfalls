package io.github.farrukhjon.experiment.concurrency.pitfalls.initialization;

/*
 - Only one instance
 - Lazily initialized
 - Safely initialized
 - Reordering is prevented
*/
public class LazyInitSingletonSafeInit2 {

    private Resource resource;

    public Resource getResource() {
        Resource res = resource;
        if (res == null) {
            res = new Resource(42);
            resource = res;
        }
        return res;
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
