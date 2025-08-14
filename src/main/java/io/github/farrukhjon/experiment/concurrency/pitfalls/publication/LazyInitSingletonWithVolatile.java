package io.github.farrukhjon.experiment.concurrency.pitfalls.publication;

/*
 - Use case: lazy initialization for performance on an instance field
 - DCL - Double-Checked Locking pattern
 - Volatile DCL idiom.
 - Safely publish the singleton via volatile
 - The volatile keyword adds two guarantees from the Java Memory Model (JMM):
    1. Visibility guarantee:
        Every read of a volatile variable sees the most recent write by any thread.
    2. Happens-before guarantee (prevents reordering):
        Writes before setting the volatile variable are visible to any thread that reads it later.
    This means:
     - The JVM cannot reorder constructor calls and reference assignment.
     - The write to instance happens after the object is fully constructed.
 */

public class LazyInitSingletonWithVolatile {

    private volatile Resource resource;

    public Resource getInstance() {
        if (resource == null) { // First check (no lock, fast path, also see the 1 and 2 guarantees above.
            synchronized (LazyInitSingletonWithVolatile.class) {
                if (resource == null) { // Second check (with lock, slow path)
                    resource = new Resource();
                }
            }
        }
        return resource;
    }

    public static class Resource {

    }

}
