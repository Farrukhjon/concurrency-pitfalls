# Concurrency Hazards and How to Avoid Them

## Literature and Resources

- Java Concurrency in Practice, by B. Goetz
- Effective Java, by J. Bloch
- https://shipilev.net/blog/2014/jmm-pragmatics/

## Agenda

- Concurrency Pitfalls: Causes & Consequences
- Data Race & Race Conditions
- Visibility & Memory Consistency Issues
- The Liveness Hazards: Deadlock, Livelock and Starvation
- Thread Terminations
- Pinning Pitfalls of Virtual Threads

## Concurrency Pitfalls

### Causes:

- Interleaving of operations
- Absence of sufficient synchronization (or coordination)
- Ordering of operations
- Timing/scheduling of operations
- Caching of variables (on CPU registers/caches)

### Consequences:

- Data corruption
- Undesired/incorrect outcomes
- Poor performance

## The Race Issues

- Data Race
- Race Conditions

## Data Race & Race Conditions

### Data Race

Definition

- When a program contains two conflicting accesses, and
- if at least one of the accesses is a write operation, and
- if they are not synchronized* (or are not ordered by a happens-before)

*synchronized eq. to “synchronized”, “volatile”, “Lock”, “Thread.start()/joint()” etc.

#### Data race: categories

- Harmful (bug)
- Benign (harmless)

### Race Conditions

Definition:

- Multiple threads concurrently access a shared variable
- Outcome of the access depends on timing of thread execution (or execution order), but not expected, logical flow
- Several possible outcomes can exist
- As result, it causes logical errors or incorrect or non-deterministic outcomes

#### Data Race Types

- Read-Modify-Write
- Then-Then-Act

#### Read-Modify-Write Race Condition

![rc-rmw](./images/rc-read-modify-write.png)

#### Check-Then-Act Race Condition

![rc-cta](./images/rc-check-then-act.png)

## Visibility & Memory Consistency Issues

### Factors that can stop a thread from seeing the latest value:

- Compiler might change the order of instructions when it creates the program.
- A variable’s value might be kept in a CPU register instead of main memory.
- Processor might run instructions at the same time or in a different order than written.
- CPU’s cache might save changes for a while before commiting to the main memory.

But these changes or rearrangements are a good reason why modern computers run faster.

## Minimal JVM Concurrency Guarantees

The Java Memory Model (JMM) gives only **_minimal guarantees_** if you _do not use_ **synchronization**, **volatile**,
or
other **memory barriers**.

1. **Atomicity for some operations**
    * Reads and writes to variables of size **32 bits or less** (e.g., `int`, `float`, references) are atomic.
    * `long` and `double` **are not guaranteed** to be atomic unless declared `volatile` (except since Java 5, where
      they are atomic on most platforms, but the spec still doesn’t promise it).
2. **No guarantee of visibility without synchronization**
    * One thread may keep seeing an **old value** forever if no happens-before relationship exists.
    * Changes in one thread may never become visible to another thread.
3. **No guarantee of ordering without synchronization**
    * The JVM, compiler, and CPU can **reorder instructions** as long as single-threaded behavior is preserved.
    * This means operations can appear in a different order to other threads.
4. **Thread start/join guarantees** (even without extra sync)
    * After a thread starts (`t.start()`), it will see all writes made before the start call.
    * After `t.join()` returns, the joining thread sees all writes made by `t`.
5. **Exceptions to chaos: final fields**
    * Properly constructed objects (no `this` escaping during construction) have their `final` fields safely published —
      all threads see the correctly initialized value.

---

💡 **In other words**: Without `synchronization` or `volatile`, the JVM basically guarantees only **atomic
single-variable
access** and **start/join ordering**. Everything else (visibility, ordering, freshness of data) is unpredictable.

### The Rules for Happens-Before

#### Program order rule:

Each action in a thread happens-before every action in that thread that comes later in the program order.

#### Monitor lock rule:

An unlock on a monitor lock happens-before every subsequent lock on that same monitor lock

#### Volatile variable rule:

A write to a volatile field happens-before every subsequent read of that same field

#### Thread start rule:

A call to Thread.start() on a thread happens-before every action in the started thread.

#### Thread termination rule:

Any action in a thread happens-before any other thread detects that thread has terminated, either by successfully return
from Thread.join() or by Thread.isAlive() returning false.

#### Interruption rule:

A thread calling interrupt on another thread happens-before the interrupted thread detects the interrupt (either by
having InterruptedException thrown, or invoking isInterrupted or interrupted).

#### Finalizer rule:

The end of a constructor for an object happens-before the start of the finalizer for that object.

#### Transitivity:

If A happens-before B, and B happens-before C, then A happens-before C.

### The volatile keyword adds two guarantees from the Java Memory Model (JMM):

1. **_Visibility guarantee_**
   Every read of a volatile variable sees the most recent write by any thread.
2. **Ordering** (prevents reordering) **guarantees** via HB
   Prevents the compiler from reordering reads and writes of other variables around the volatile variable access.

### Atomicity

## The Liveness Hazards: Deadlock, Livelock and Starvation

### Deadlock

#### How to avoid

- Ensure that when threads acquire multiple locks, they do it in a consistent order
- Abort and restart it: A logic finds and aborts a deadlocked thread as a victim (like it's done in DB transaction) -
  this releases the locks
  held by the victim, allowing the other threads to proceed, then retry the aborted task

### Livelock

- Livelock is a form of liveness failure
- A thread, while not blocked, still cannot make progress
- It's because of keeping retrying an operation that will always fail
- E.g.: livelock often comes from overeager error-recovery code that mistakenly treats an unrecoverable error as a
  recoverable one

#### How to avoid

- Retrying with random waits and backoff can be equally effective for avoiding livelock in concurrent applications

### Starvation

- Avoid the temptation to use thread priorities
- They increase platform dependence and can cause liveness problems
- Most concurrent applications can use the default priority for all threads

### Factors of Threads Contention

- High frequent lock requests
- Long time of holding acquired lock

### The Ways To Reduce Lock Contention

- Reduce the duration for which locks are held;
- Reduce the frequency with which locks are requested; or
- Replace exclusive locks with coordination mechanisms that permit greater concurrency.

## Thread Safety When Sharing Objects Across Multiple Threads

## Safe Publication

- An object in Java can be **_Safely_** and **_Unsafely_** **_published_** in multithreaded environment.
- This concept is more about publishing **mutable objects**, but also applicable for immutable objects
- **Publishing** an object means _sharing_ it
- Publication of an object is done by
    - **storing a reference** to this object.
    - **returning it from a method**, or
    - **sending it to another** class’s method.

### **_Safely published_**

- Mutable shared objects should be safely published
- It **the process** of making
    - an object's _reference_, and
    - an object's _sate_
    - _visible_ to other threads at the same time

### **_Unsafely published_**

- It is consequences of the absence of a happens-before ordering between publishing a shared object and accessing it
  from another thread.
- It leads to the _partially constructed object_ issue.
- A case can be incorrect _lazy initialization_

## Safe Initialization (guarantee) - The Final Freez Semantic

- It's more about **immutable objects**
- **A JMM guarantee** that a properly constructed **immutable object** will be seen by all threads in a fully
  initialized
  state
- Regardless of how its reference is **published** (**safe** or **unsafe**, even published using a **data race**!)
- This guarantee is provided by the Java Memory Model (JMM) for immutable objects that meet specific criteria
    - **Immutable State**: The object's state cannot be modified after construction
    - **All Fields are final**: All fields within the object are declared as final
    - **Proper Construction**: The object's this reference does not "escape" during construction (i.e., it is not
      published
      before the constructor completes).
- Even if the reference itself is published without explicit synchronization.
- Allows properly constructed _immutable_ objects to be safely shared across threads
- **No need for synchronization**
- All threads will see the correct values of _final_ fields
- All writes to final fields made by the constructor, as well as to any variables reachable through those fields, become
  “_frozen_” when the constructor completes.
- There is a synthetic freeze action at the end of constructor.

## Pinning Pitfalls of Virtual Threads