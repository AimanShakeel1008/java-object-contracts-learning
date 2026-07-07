# Almanac — Course 03: Object Contracts

The living cheat-sheet: every rule of thumb, contract, gotcha, and decision rule this course produces, appended lesson by lesson. Reread this before interviews and real work.

---

## Lesson 00 — Kickoff

**The four-contract map.** Every object answers four questions, and each has a method and a consumer that trusts it:

| Question | Method | Who relies on it |
| --- | --- | --- |
| "Am I equal to you?" | `equals` | `HashSet`/`HashMap` dedup & lookup, `List.contains`, `remove` |
| "Summarize yourself as a number" | `hashCode` | Hash-based collections' bucket placement (lesson 02) |
| "Who comes first?" | `compareTo` (via `Comparable`) | Sorting, `TreeSet`/`TreeMap` (lesson 03) |
| "Describe yourself as text" | `toString` | Logs, debuggers, string concatenation (lesson 04) |

**Rule: contract bugs are silent.** Broken `equals`/`hashCode` never fails compilation and almost never throws — it produces quietly wrong data. When a collection misbehaves (duplicates survive, elements vanish, `contains` lies), suspect the element class's contracts *first*, not the collection.

**Rule: collections delegate everything.** `HashSet` does not look at your fields. It knows exactly and only what your `equals` and `hashCode` tell it. "Duplicate" means whatever your class says it means.

**Rule: defaults answer the identity question.** Inherited `equals` compares memory addresses; inherited `hashCode` derives from identity; inherited `toString` prints `ClassName@hex`. Right for "same object?", wrong for "same data?".

**Toolchain pins (this course):** Java 21 (LTS), JUnit 5.13.4, Surefire 3.5.2 (older Surefire can silently run 0 tests and still report BUILD SUCCESS — `Tests run: 0` is a failure in disguise).
