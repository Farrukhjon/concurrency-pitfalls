# JCStress (Java Concurrency Stress tests)

- It is a test framework/suite
- It's designed to aid in researching the correctness of concurrency support within the
  JVM, Java class libraries, and underlying hardware.
- Its architecture revolves around defining concurrent scenarios
- Observing their outcomes to identify potential concurrency issues like data races, reordering, and visibility
  problems.

## Core Components

### Test Classes

Users define test classes annotated with @JCStressTest.
These classes contain the concurrent logic to be tested.

### Actors

Methods within the test class annotated with @Actor represent independent concurrent threads of execution. JCStress runs
these actors concurrently, often in their own dedicated threads.

### State

A class annotated with @State holds the shared data or state that the actors interact with. This is where potential
concurrency issues can manifest.

### Arbiters

- Methods annotated with @Arbiter are executed after all @Actor methods have completed.
- Arbiters are responsible for observing the final state and analyzing the results, often using I_Result objects to
  record outcomes.

### Outcomes

@Outcome annotations define expected or forbidden outcomes of the concurrent execution, providing a way to assert the
correctness of the concurrent behavior.
These outcomes are associated with specific ids and descriptions, and are marked as ACCEPTABLE, FORBIDDEN, or SPECIAL.

### Harness

The JCStress harness orchestrates the execution of the tests. It runs the defined scenarios multiple times, potentially
with different compiler optimizations and execution order variations, to increase the likelihood of exposing concurrency
bugs.

### Reporting

- The harness collects the observed outcomes and reports whether they align with the expected outcomes defined by the
  @Outcome annotations.
- This reporting highlights any FORBIDDEN outcomes or unexpected ACCEPTABLE outcomes.