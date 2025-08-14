## Summary of the key Java Memory Model (JMM) concepts

## Reordering

- Compile and JIT instruction reordering

## Caching

- CPUs changes and registers

## The JMM Guarantees

How threads interact with memory?

- Visibility
- Ordering

## **1. Ordering**

* **Meaning:**
  The sequence in which operations appear to happen to different threads.
* **JMM:**
  Compilers, the JVM, and CPUs can **reorder instructions** for performance as long as the single-thread result is
  unchanged.
* **Guarantee:**
  JMM enforces certain orderings through *happens-before* rules — without those, cross-thread operation order is not
  guaranteed.

## **2. Visibility**

* **Meaning:**
  Whether a thread sees the **latest value** of a variable written by another thread.
* **JMM:**
  Without synchronization, a thread may see **stale values** due to caches, registers, and reordering.
* **Guarantee:**
  Synchronization actions (locks, `volatile`, final fields in properly constructed objects) ensure visibility of the
  latest values.

## **3. Atomicity**

* **Meaning:**
  An operation is *atomic* if it is **indivisible** — no other thread can see it halfway done.
* **JMM:**
  Reads/writes of most primitives up to 32 bits (`int`, `float`) are atomic.
  **Not atomic:** 64-bit reads/writes (`long`, `double`) without `volatile` on 32-bit JVMs, and compound actions (
  check-then-act, read-modify-write).
* **Guarantee:**
  Use `volatile` or synchronization for compound atomicity.

## **4. Safe Publication**

* **Meaning:**
  Making an object available to other threads in a way that **both the reference and the state are visible at the same
  time**.
* **How:**
    * Static initializers
    * Writing to a `volatile` or `AtomicReference`
    * Writing to a final field in a properly constructed object
    * Writing to a field guarded by a lock
* **Why:**
  Without it, another thread might see a *partially constructed* object.

## **5. Safe Initialization (Freeze Semantics)**

* **Meaning:**
  Once a properly constructed object is safely published, its **final fields** are *frozen* — all threads see the
  initialized values and anything reachable from them.
* **Guarantee:**
    * Final fields can be read without synchronization after safe publication.
    * For non-final fields, you still need synchronization for visibility.
* **Key point:**
  This prevents other threads from seeing default values (like `null` or `0`) in final fields of an object that’s
  already been constructed.

### **In short:**

* **Ordering** → Rules for execution sequence
* **Visibility** → Making changes seen by other threads
* **Atomicity** → Operations happen as one indivisible step
* **Safe Publication** → Share objects so others see *fully constructed* versions
* **Safe Initialization** → Final fields are visible after publication without extra synchronization
