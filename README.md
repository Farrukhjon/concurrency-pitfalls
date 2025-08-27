Concurrency Hazards and How to Avoid Them
---

<!-- TOC -->
  * [Concurrency Hazards and How to Avoid Them](#concurrency-hazards-and-how-to-avoid-them)
  * [Literature and Resources](#literature-and-resources)
  * [Agenda](#agenda)
  * [Introduction to Concurrency](#introduction-to-concurrency)
    * [Concurrency – WHY?](#concurrency--why)
    * [Concurrency – WHAT?](#concurrency--what)
    * [Concurrency – HOW?](#concurrency--how)
  * [Concurrency Pitfalls](#concurrency-pitfalls)
    * [Causes](#causes)
    * [Consequences](#consequences)
  * [The Race Issues](#the-race-issues)
  * [Data Race & Race Conditions](#data-race--race-conditions)
    * [Data Race](#data-race)
      * [Data Race Types](#data-race-types)
    * [Race Conditions](#race-conditions)
      * [Race Condition Types](#race-condition-types)
      * [Read-Modify-Write RC](#read-modify-write-rc)
      * [Check-Then-Act RC](#check-then-act-rc)
  * [Visibility & Memory Consistency](#visibility--memory-consistency)
    * [Visibility factors](#visibility-factors)
    * [How to avoid memory consistency issue](#how-to-avoid-memory-consistency-issue)
    * [JMM Guarantees](#jmm-guarantees)
    * [Happens-Before Rules](#happens-before-rules)
      * [Program order rule](#program-order-rule)
      * [Monitor lock rule](#monitor-lock-rule)
      * [Volatile variable rule](#volatile-variable-rule)
      * [Thread start rule](#thread-start-rule)
      * [Thread termination rule](#thread-termination-rule)
      * [Interruption rule](#interruption-rule)
      * [Finalizer rule](#finalizer-rule)
      * [Transitivity](#transitivity)
    * [The volatile (two guarantees)](#the-volatile-two-guarantees)
    * [Visibility](#visibility)
    * [Ordering](#ordering)
    * [Atomicity](#atomicity)
    * [Safe Publication](#safe-publication)
      * [Safely published](#safely-published)
      * [Unsafely published](#unsafely-published)
    * [Safe Initialization (guarantee) - The Final Freez Semantic](#safe-initialization-guarantee---the-final-freez-semantic)
  * [The Liveness Hazards: Deadlock, Livelock and Starvation](#the-liveness-hazards-deadlock-livelock-and-starvation)
    * [Deadlock](#deadlock)
      * [How to avoid](#how-to-avoid)
    * [Livelock](#livelock)
      * [How to avoid](#how-to-avoid-1)
    * [Starvation](#starvation)
    * [Factors of Threads Contention](#factors-of-threads-contention)
    * [The Ways To Reduce Lock Contention](#the-ways-to-reduce-lock-contention)
  * [Pinning Pitfalls in Virtual Threads](#pinning-pitfalls-in-virtual-threads)
    * [Goal of Virtual Threads](#goal-of-virtual-threads)
    * [Abstraction](#abstraction)
    * [The pinning pitfall](#the-pinning-pitfall)
    * [Scenarios](#scenarios)
    * [How to avoid](#how-to-avoid-2)
    * [Use Cases of VT](#use-cases-of-vt)
<!-- TOC -->

## Literature and Resources

1. The Java Language Specification, Chapter 17, Threads and Locks
2. Java Concurrency in Practice, by B. Goetz, T. Peierls, J. Bloch
3. Effective Java 3rd Edition, by J. Bloch
4. https://shipilev.net/
5. https://github.com/openjdk/jcstress

## Agenda

- Introduction to Concurrency
- Concurrency Pitfalls: Causes & Consequences
- Data Race & Race Conditions
- Visibility & Memory Consistency
- The Liveness Hazards: Deadlock, Livelock and Starvation
- Thread Terminations
- Pinning Pitfalls of Virtual Threads

## Introduction to Concurrency

### Concurrency – WHY?

- Performance
    - Reduce tasks execution time
    - Improved speed of overall application
- Responsiveness
    - Prevent the main thread being blocked
    - User interface remains interactive
- Effective Machine Utilization
    - Prevent idle time of CPU
    - Distribute tasks across multiple CPU's cores
- Scalability
    - Handle larger amount of workloads
    - Satisfy increasing users demands
- Concurrency is everywhere
    - JDK
    - 3rd-party frameworks and libs

### Concurrency – WHAT?

- Threads
    - Ability of a systems to do more than one thing at a time
    - Threads are the smallest units of execution
    - Threads enable concurrency within a program
    - Threads are lightweight process
- Challenges
    - Threads communicate/exchange via shared variable (state)
    - Correct managing access to shared variables
    - Uncontrolled access to shared variables can cause inconsistent or corrupted data

### Concurrency – HOW?

- Fundamental tools
    - Thread objects (The Thread class)
    - The _synchronized_ constructs
    - The _volatile_ keywords
    - The _final_ field semantic
    - The JMM/HB rules
- JDK Concurrency Frameworks/API
    - Executor & Fork/Join Frameworks
    - Advanced locking API
    - Atomic Variables
    - Thread-local Variables
    - Synchronizer Primitives
    - Asynchronous execution (The CompletableFuture class)
    - Thread.ofVirtual()
- Concurrent Collections
    - ConcurrentHashMap<K,V>
    - ConcurrentSkipListSet<E>
    - ConcurrentLinkedQueue<E>
    - CopyOnWriteArrayList<E>
    - LinkedBlockingQueue<E>
    - PriorityBlockingQueue<E>
- Java 21
    - Virtual Threads
    - Structured Concurrency

## Concurrency Pitfalls

### Causes

- Interleaving of operations
- Absence of sufficient synchronization (or coordination)
- Ordering of operations
- Timing/scheduling of operations
- Caching of variables (on CPU registers/caches)

### Consequences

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

#### Data Race Types

- Harmful (bug)
- Benign (harmless)

### Race Conditions

Definition:

- Multiple threads concurrently access a shared variable
- Outcome of the access depends on timing of thread execution (or execution order), but not expected, logical flow
- Several possible outcomes can exist
- As result, it causes logical errors or incorrect or non-deterministic outcomes

#### Race Condition Types

- Read-Modify-Write
- Then-Then-Act

#### Read-Modify-Write RC

![rc-rmw](./images/rc-read-modify-write.png)

#### Check-Then-Act RC

![rc-cta](./images/rc-check-then-act.png)

## Visibility & Memory Consistency

- When a thread sees stale, inconsistent, or out-of-order memory values
- Missing memory visibility controls
- Seeing Stale/Old Data
- Threads might read outdated values of an object's fields.
- Seeing Partially Constructed Objects
- Threads might access an object before its constructor has fully completed
- It leads to NP exception or other inconsistencies.
- Threads see unexpected or old values, even if writes occurred
- Reordering made by compiler, JVM, OS or CPU for the same optimization

### Visibility factors

That can stop a thread from seeing the latest value:

- Compiler might change the order of instructions when it creates the program.
- A variable’s value might be kept in a CPU register instead of main memory.
- Processor might run instructions at the same time or in a different order than written.
- CPU’s cache might save changes for a while before commiting to the main memory.

But these changes or rearrangements are a good reason why modern computers run faster.

### How to avoid memory consistency issue

- Enforce visibility via the volatile keyword
- Enforce visibility and consistency via the synchronization
    - Use advanced Locks
    - Take advantage from the Atomic variables
- Establish other HB relationship actions on threads communication

### JMM Guarantees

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

### Happens-Before Rules

#### Program order rule

Each action in a thread happens-before every action in that thread that comes later in the program order.

#### Monitor lock rule

An unlock on a monitor lock happens-before every subsequent lock on that same monitor lock

#### Volatile variable rule

A write to a volatile field happens-before every subsequent read of that same field

#### Thread start rule

A call to Thread.start() on a thread happens-before every action in the started thread.

#### Thread termination rule

Any action in a thread happens-before any other thread detects that thread has terminated, either by successfully return
from Thread.join() or by Thread.isAlive() returning false.

#### Interruption rule

A thread calling interrupt on another thread happens-before the interrupted thread detects the interrupt (either by
having InterruptedException thrown, or invoking isInterrupted or interrupted).

#### Finalizer rule

The end of a constructor for an object happens-before the start of the finalizer for that object.

#### Transitivity

If A happens-before B, and B happens-before C, then A happens-before C.

### The volatile (two guarantees)

1. **_Visibility guarantee_**
   Every read of a volatile variable sees the most recent write by any thread.
2. **Ordering** (prevents reordering) **guarantees** via HB
   Prevents the compiler from reordering reads and writes of other variables around the volatile variable access.

### Visibility

- A JMM guarantee, that other threads can see the latest change made by this thread
- The JMM defines mechanisms like volatile, synchronized, and final field rules to flush/refresh these values
  consistently

### Ordering

- When one threads writes become visible to others and in what order they appear.
- The JMM gives ordering rules via happens-before relationships
- Without HB, each thread may see operations in a completely different sequence

### Atomicity

- A guarantee and process of completeness of a compound operations
- Compound operations: (e.g.: check-then-act, read-modify-write, etc.)
- Atomic operation is executed in an all or nothing manner
- In atomic operation no partial state is possible

### Safe Publication

- This is a process/practice to publish mutable shared state among threads safely
- The reference to the object is visible for all threads
- The object's internal state is up-to-date
- An object in Java can be **_Safely_** and **_Unsafely_** **_published_** in multithreaded environment.
- This concept is more about publishing **mutable objects**, but also applicable for immutable objects
- **Publishing** an object means _sharing_ it
- Publication of an object is done by
    - **storing a reference** to this object.
    - **returning it from a method**, or
    - **sending it to another** class’s method.

#### Safely published

- Mutable shared objects should be safely published
- It **the process** of making
    - an object's _reference_, and
    - an object's _sate_
    - _visible_ to other threads at the same time

#### Unsafely published

- It is consequences of the absence of a happens-before ordering between publishing a shared object and accessing it
  from another thread.
- It leads to the _partially constructed object_ issue.
- A case can be incorrect _lazy initialization_

### Safe Initialization (guarantee) - The Final Freez Semantic

- This is a JMM guarantee
- The "final" fields are special the JMM gives extra guarantees for them, even without synchronization
- There is a synthetic freeze action at the end of constructor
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

## Pinning Pitfalls in Virtual Threads

### Goal of Virtual Threads

- Enable applications written in the simple thread-per-request style to scale with near-optimal hardware utilization.
- Enable existing code that uses the java.lang.Thread API to adopt with minimal change.
- Enable easy troubleshooting, debugging, and profiling with existing JDK tools.

### Abstraction

- The number of virtual threads can be much larger than the number of Platform/OS threads.
- VTs are scheduled on JVM, not directly on OS scheduler
- The platform thread to which the scheduler assigns a virtual thread is called the virtual thread's carrier
- A virtual thread can be scheduled on different carriers over the course of its lifetime
- A running virtual thread is logically independent of its current carrier
- VT scheduler is a work-stealing ForkJoinPool that operates in FIFO mode.

![vt](./images/vt-abstraction.png)

### The pinning pitfall

- When the JVM schedules a VT, it mounts the VT on a PT
- Then OS schedules that PT (as usual)
- This PT is called a carrier
- The mounted VT can be unmounted (e.g.: after some time)
- The VT unmounting happens, e.g.: when it preforms a blocking I/O operation
- A VT said to be pinned when it cannot be unmounted
- The pinning pitfall is not a disaster issue, but it limits scalability and performance

### Scenarios

- Pinning caused by using synchronized blocks
- Pinning due to native calls (e.g., File I/O) or a foreign function (see Foreign Function and Memory API)
- Pinning caused by using blocking methods (e.g.: Thread.sleep or Object.wait)

### How to avoid

- Prefer the advanced Locks (e.g.: ReentrantLock) over synchronized construct
- If you must use a synchronized block, then minimize synchronized blocks and methods
- Avoid blocking operations within synchronized sections
- Non-blocking and asynchronous tasks won't benefit much from virtual threads
- For asynchronous: use non-blocking I/O and asynchronous libraries
- Detect pinning with diagnostic tools
    - Add this JVM argument to print a full stack trace, e.g.: `-Djdk.tracePinnedThreads=full`
    - JDK Flight Recorder (JFR): JFR records pinning events, which can be analyzed with the Java Mission Control (JMC)
      tool.
    - Thread dumps: You can examine a thread dump (`jcmd <pid> Thread.dump_to_file`)

### Use Cases of VT

- Virtual Threads
    - I/O-bound tasks
    - Huge requests involving frequent I/O calls
        - to databases
        - to other services
    - Processing messages from queues
    - Network communication
- Platform Threads
    - CPU-bound tasks
    - Intensive computation
    - Parallel data processing
    - Heavy mathematical calculations
    - Video and Image processing
    - Legacy code
    - Native methods