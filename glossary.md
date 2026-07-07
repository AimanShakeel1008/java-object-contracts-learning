# Glossary — Course 03: Object Contracts

Running index of every term this course introduces, in plain language, with the lesson where it first appeared. This is an index — the full explanation always lives inline in the lesson itself.

| Term | Plain-language meaning | First appeared |
| --- | --- | --- |
| contract (in programming) | A set of promises about how a method behaves, which other code relies on. Not enforced by the compiler — breaking it causes silent misbehavior, not errors. | Lesson 00 |
| `Object` (the class) | The root ancestor of every Java class; the source of the inherited `equals`, `hashCode`, and `toString` every object carries. | Lesson 00 |
| reference equality (identity) | "Are these two references pointing at the very same object in memory?" — the question `==` asks, and what the default `equals` answers. | Lesson 00 |
| logical equality | "Do these two objects mean the same thing, even if they are separate objects in memory?" — what a well-written `equals` answers for data classes. | Lesson 00 |
| deduplication (dedup) | Removing duplicates so each distinct thing is kept exactly once. What our project, dedup-engine, exists to do. | Lesson 00 |
| set / `HashSet` | A set is a collection that keeps each distinct element once, rejecting duplicates; `HashSet` is Java's standard implementation. It delegates "what counts as duplicate" entirely to your objects' `equals`/`hashCode`. (Internals: lesson 02 and course 04.) | Lesson 00 |
| build tool / Maven | A program that compiles, fetches libraries, tests, and packages a project from one recipe file. Maven is the Java standard; `mvn test` runs everything. | Lesson 00 |
| `pom.xml` (POM) | Maven's per-project recipe file (Project Object Model): the project's name, Java version, dependencies, and plugins. | Lesson 00 |
| dependency | A library your project uses but doesn't contain; declared in `pom.xml`, downloaded by Maven from a central repository. | Lesson 00 |
| unit test | A small program that checks another piece of code behaves as expected, failing loudly if not. | Lesson 00 |
| assertion | The checked statement inside a test ("the set's size is 2") — from "to assert": to state firmly. | Lesson 00 |
| JUnit 5 | The standard Java library for writing and running unit tests. Pinned at 5.13.4 for this course. | Lesson 00 |
| Surefire | The Maven plugin that actually runs tests during `mvn test`. Pinned at 3.5.2 because old versions silently ignore JUnit 5 tests. | Lesson 00 |
| LTS (Long-Term Support) | A version the vendor promises to maintain for years; why companies standardize on Java 21. | Lesson 00 |
| scaffold | To put up supporting structure before the real building starts — here, creating the Maven project skeleton. | Lesson 00 |
| pinning (characterization) test | A test that asserts the current behavior — even wrong behavior — so the suite stays green and any fix must consciously flip an assertion, documenting the change. | Lesson 00 |
| hexadecimal | Base-16 numbers (digits 0–9 then a–f); the format of the code after `@` in a default `toString`. | Lesson 00 |
