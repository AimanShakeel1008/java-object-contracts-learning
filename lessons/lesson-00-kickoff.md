# Lesson 00 — Kickoff: The Contracts Every Object Silently Signs

**Position in course:** Lesson 00 of 05 (the kickoff) — Core Java Course 03: Object Contracts: equals, hashCode & Comparable
**Project files created:** `dedup-engine/pom.xml`, `dedup-engine/src/main/java/com/corejava/dedup/CustomerRecord.java`, `dedup-engine/src/main/java/com/corejava/dedup/DedupApp.java`, `dedup-engine/src/test/java/com/corejava/dedup/DedupEngineSmokeTest.java`
**Course files created:** `glossary.md`, `almanac.md`, `README.md`, `troubleshooting.md`
**Prerequisites:** Course 01 (JVM Internals & Memory Management — especially: objects live on the heap, variables hold references) and Course 02 (OOP In Depth — especially: inheritance, `Object` as the root class, method overriding).

---

## SECTION 1 — THE PAIN

Picture this. You work at a company that collects customer sign-ups from three different sources: the website, a mobile app, and a partner's spreadsheet. Every night, a job merges them into one list. Naturally, the same person sometimes appears twice — Asha signed up on the website in January and again through the app in March. Marketing wants each customer emailed **once**. So a developer writes the obvious code: pour all the records into a `HashSet` — Java's built-in "no duplicates allowed" collection — and email whoever is left. Simple, clean, ships on Friday.

Monday morning: Asha got the email twice. So did four thousand other people. Nothing crashed. No error appeared in any log. The code compiled perfectly, ran perfectly, and produced quietly wrong results — the most dangerous kind of bug, because nobody is alerted to go looking for it. The developer stares at the code for an hour: the records for Asha are *character-for-character identical*. Same id. Same name. Same email. And `HashSet` — whose one job is removing duplicates — kept both.

Here is the uncomfortable truth this course is built on: `HashSet` did nothing wrong. It asked Asha's two records a question — "are you two equal?" — and the records answered **no**. They answered no because nobody taught them how to answer, so they fell back on a default answer inherited from the dawn of their class hierarchy, and that default is almost never what you mean. This course is about that question, the handful of others like it ("what is your hash code?", "which of you comes first?", "how do you describe yourself in text?"), and what happens to real programs when the answers are wrong. Every lesson first breaks something in front of you, then repairs it.

## SECTION 2 — REAL WORLD ANALOGY

Think about what happens when you rent an apartment. You sign a lease — an agreement that says: you promise to pay rent and not wreck the place, and in exchange the landlord promises you a working home. Crucially, the building's whole system *relies* on everyone honoring their lease without checking daily: the electricity company bills the unit, the mail carrier delivers to the box, the super fixes what breaks. If you quietly stop honoring your side, things don't explode instantly — mail piles up, bills misroute, and weeks later something important is simply *wrong*, and tracing it back to the broken agreement takes forever.

Now map that onto Java:

| Apartment world | Java world |
| --- | --- |
| The lease you signed | The promises attached to methods like `equals` and `hashCode` |
| You, the tenant | Your class (for us: `CustomerRecord`) |
| The building's systems (mail, billing, repairs) that trust the lease | The JDK's collections (`HashSet`, `HashMap`, `TreeSet`, sorting) that trust those methods |
| "I never actually signed anything!" | You never wrote `equals` — but your class inherited a default one, so as far as Java is concerned, you signed |
| Mail silently piling up weeks later | Duplicates surviving, records vanishing, sorted sets disagreeing — with no exception thrown |

The sharpest part of the analogy: **you cannot decline the lease.** Every class you write automatically inherits `equals`, `hashCode`, and `toString` from its ultimate ancestor. The only choice you get is whether the promises those methods make match what your class actually means. This course teaches you to make them match.

## SECTION 3 — THE CONCEPT EXPLAINED

### 3.1 What "contract" means here

In everyday life, an agreement where each side makes promises the other side relies on is a contract. In programming, the word means the same thing, minus the lawyers: a **contract** is a set of promises about how a method behaves — promises that *other code you didn't write* depends on to work correctly. The promise is not enforced by the compiler; the code compiles fine whether you keep it or not. It is enforced by *consequences*: break it, and the code that trusted you misbehaves. That is why contract bugs are silent — no referee blows a whistle.

### 3.2 Where the contracts come from: class `Object`

From course 02 you know that every class in Java, whether you say so or not, ultimately extends one root class. That root class is called `Object`, and it lives in the JDK (`java.lang.Object`). Because everything extends it, every object in every Java program — yours, the JDK's, a library's — carries the methods `Object` defines. Four of them matter enormously for everyday code:

```text
java.lang.Object
 ├── equals(Object other)   -> boolean   "Am I equal to that object?"
 ├── hashCode()             -> int       "Give me a number summarizing yourself" (lesson 02 explains why)
 ├── toString()             -> String    "Describe yourself as text"
 └── (via the Comparable interface, opt-in) compareTo(T other) -> int  "Do I come before or after that object?"
```

Each of these comes with a documented contract in the JDK — real paragraphs in the official documentation of `Object` spelling out promises like "if a.equals(b) is true, then b.equals(a) must be true." The collections in `java.util` are written assuming every object keeps those promises.

### 3.3 What the *default* versions actually do

Since you inherit these methods, you always have them — but the inherited bodies are primitive:

* **Default `equals`:** returns true only if the two references point at *the exact same object in memory*. From course 01, you know a variable holds a reference — essentially the address of an object on the heap. Default `equals` compares addresses. Two `CustomerRecord` objects built from identical data live at two different addresses, so default `equals` says: not equal. Asha ≠ Asha.
* **Default `hashCode`:** returns a number derived from the object's identity (typically related to its memory address — the exact scheme varies by JVM), so two identical-data objects get *different* numbers. Lesson 02 shows why that makes records vanish inside hash-based collections.
* **Default `toString`:** returns the class name, an `@` sign, and the hash code in hexadecimal (base-16 digits, 0–9 then a–f) — something like `com.corejava.dedup.CustomerRecord@1b6d3586`. Technically honest, humanly useless.
* **`compareTo`:** doesn't exist at all by default. Ordering is opt-in — you must declare your class implements the `Comparable` interface. Until you do, asking Java to sort your objects without help throws an exception. Lesson 03 covers it.

There is a name for the distinction the default `equals` gets wrong. Asking "are these two references pointing at the very same object?" is called **reference equality** (or identity) — Java's `==` operator asks exactly this. Asking "do these two objects *mean* the same thing, even if they are separate objects?" is called **logical equality** — what `equals` is *supposed* to answer for data-carrying classes. Lesson 01 is devoted to this pair; for now, hold onto the headline: **the default `equals` answers the identity question when you almost always need the meaning question.**

### 3.4 The tool words you'll see today

This lesson also scaffolds the project — "to scaffold" just means to put up the supporting structure before the real building starts, like the temporary framework around a construction site. Four tool terms, each explained once, here:

1. **Maven.** When a project grows past one file, someone must compile the code in the right order, fetch the libraries it uses, run the tests, and package the result. Doing that by hand with `javac` gets miserable fast. A program that automates all of it from one recipe file is called a *build tool*, and **Maven** is the standard one in the Java world (you installed it in course 01). One command — `mvn test` — compiles everything and runs every test.
2. **`pom.xml`.** Maven's recipe file, one per project, written in XML. POM stands for *Project Object Model* — Maven's description of your project: its name, its Java version, its libraries, its plugins. Ours pins Java 21 (an **LTS** release — Long-Term Support, a version the vendor promises to maintain for years, which is why companies standardize on it).
3. **Dependency.** A library your project uses but doesn't contain — code someone else wrote, fetched by Maven from a central online repository. You declare it in `pom.xml` ("I depend on JUnit"), and Maven downloads it the first time it needs it.
4. **JUnit and unit tests.** A **unit test** is a small program whose only job is to check that another piece of your code behaves as expected — it states a fact ("adding a duplicate to the set leaves size at 2") and fails loudly if the fact is false. The statement itself is called an **assertion** (from "to assert": to state firmly). **JUnit 5** is the standard Java library for writing and running such tests. The value for this course specifically: because every lesson's claims become assertions, `mvn test` turns the whole course into something *you can verify on your machine* at any moment. We pin JUnit **5.13.4** for the whole course (a JUnit 6 exists as of 2026, but the curriculum pins the 5.x line; version current at setup — verify against the JUnit site if downloads fail).

One more collection word used today, at preview depth only: **`HashSet`** is Java's standard implementation of a *set* — a collection that stores each distinct element once, rejecting duplicates. *How* it decides "duplicate" (the hashing machinery) is exactly lessons 01–02, and the deep tour of its internals belongs to course 04. Today we only use its public promise: no duplicates — *if* your objects keep their contracts.

### 3.5 The shape of the whole course

```text
Lesson 01  equals        "Am I equal to you?"          -> duplicates finally detected
Lesson 02  hashCode      "Summarize yourself"          -> HashSet dedup actually works
Lesson 03  Comparable    "Who comes first?"            -> records sort; TreeSet vs HashSet truce
Lesson 04  toString      "Describe yourself"           -> readable logs; Objects utilities
Lesson 05  record        all four contracts, generated -> the modern ending
```

## SECTION 4 — THE WRONG WAY

**WRONG APPROACH** — and this time, the wrong way *is the project's starting state*. `CustomerRecord` below defines no `equals`, no `hashCode`, no `toString`. That's not an oversight for us to tut at; it is exactly what every Java class looks like the moment it's written, which is why this bug is everywhere.

The full commented code is on disk (paths in the header block); here is the essence of what makes it wrong:

```java
public class CustomerRecord {
    private final String id;      // identity data...
    private final String name;    // ...that the class stores...
    private final String email;   // ...but never uses to answer "am I equal to you?"
    // constructor + getters only. equals/hashCode/toString: inherited defaults.
}
```

And `DedupApp` trusts `HashSet` to deduplicate three records, two of which are Asha twice.

**PREDICTED SYMPTOM (prediction — run it and let the machine be the judge):**

```text
Loaded 3 records; 2 of them describe the same customer (C-001).
first.equals(duplicateOfFirst) = false
Records after deduplication: 3 (expected: 2)
What a record looks like when printed: com.corejava.dedup.CustomerRecord@1b6d3586
```

Three failures in four lines: identical records claim to be unequal, the "dedup engine" deduplicates nothing, and the printed record is gibberish. (The hex code after `@` will differ on your machine — it derives from object identity, which varies run to run.)

## SECTION 5 — THE RIGHT WAY

The right way is the next five lessons — a kickoff has no fix to show yet, and pretending otherwise would skip the pain that makes the fix stick. What this lesson *does* build correctly is the harness that will judge every future fix: the Maven project and the smoke test.

`DedupEngineSmokeTest` (full commented source on disk) pins down today's broken reality as three executable facts:

1. `toolchainRunsTests` — asserts `1 + 1 == 2`. If this passes, JDK 21 + Maven + JUnit + Surefire are all correctly wired. If it can't even run, the problem is setup, not Java (see `troubleshooting.md`).
2. `identicalRecordsAreNotEqualYet` — asserts that two identical-data records are **not** equal. Passes today *because the code is broken*; lesson 01 flips it.
3. `hashSetCannotDeduplicateYet` — asserts the set holds **3** records, not 2. Passes today for the same sad reason; lesson 02 flips it.

Writing tests that assert the *current wrong* behavior is a real professional technique (often called characterization or pinning tests): the test suite stays green at every commit, and fixing the code forces you to consciously flip the assertion — the diff itself documents the repair.

**Runtime walkthrough of `mvn test`:**

1. Maven reads `pom.xml`, sees Java 21 and the JUnit 5.13.4 dependency; on first run it downloads JUnit (and its own plugins) from the central repository — expect a wall of `Downloading...` lines once, then never again.
2. Maven compiles `CustomerRecord` and `DedupApp` from `src/main/java`, then the test class from `src/test/java`.
3. Surefire (the test-running plugin) finds `DedupEngineSmokeTest` and runs its three `@Test` methods in no guaranteed order.
4. Each assertion is checked; all three hold; JUnit reports 3 run, 0 failures.
5. Maven prints `BUILD SUCCESS`.

**PREDICTED TEST OUTPUT (prediction — the tail of it, your exact lines will vary):**

```text
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running com.corejava.dedup.DedupEngineSmokeTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
```

**Run it yourself, in this order:**

```bash
# 0) prerequisites check (from anywhere) - expect java 21.x and Maven 3.x
java -version
mvn -version

# 1) from the repository root, enter the project
cd dedup-engine

# 2) run the tests
mvn test

# 3) run the app itself (mainClass is preconfigured in pom.xml)
mvn compile exec:java
```

Compare what you see against both predictions above (Section 4's app output, this section's test output). If anything differs, the machine is right — copy me what you saw and we will work out why. First `mvn test` ever on a machine downloads a lot; that's normal.

## SECTION 6 — APPLIED TO DEDUP ENGINE

This lesson *created* the engine, so "applied" means "born":

* **`dedup-engine/pom.xml`** — Maven recipe: Java 21 pinned via `maven.compiler.release`, JUnit pinned at 5.13.4, Surefire 3.5.2 (old Surefire versions silently ignore JUnit 5 tests — a trap worth pinning against), exec plugin preconfigured with our main class.
* **`CustomerRecord.java`** — the naive data class: three final `String` fields (`id`, `name`, `email`), constructor, getters, and deliberately nothing else.
* **`DedupApp.java`** — builds Asha, Ben, and Asha-again; asks `equals`; pours them into a `HashSet`; prints the failed dedup and the gibberish `toString`.
* **`DedupEngineSmokeTest.java`** — the three pinning tests described in Section 5.

**What this adds:** a compiling, green, runnable project that *visibly exhibits* every disease this course will cure, plus the test harness that will prove each cure. The project compiles and all tests pass (predicted — confirm with `mvn test`).

**Numbered trace of the project as it stands:** (1) JVM enters `DedupApp.main`; (2) three `CustomerRecord` objects are allocated on the heap at three distinct addresses; (3) `first.equals(duplicateOfFirst)` runs `Object`'s default equals, compares two different addresses, returns `false`; (4) the `HashSet` accepts all three elements because, by its rules (full mechanics in lesson 02), none of them equals any other; (5) `size()` returns 3; (6) printing `first` calls default `toString`, producing `ClassName@hex`; (7) program exits.

## SECTION 7 — IN THE WILD

Open the JDK's own `String` class (in your IDE: Ctrl+click on the word `String` in any of our files) and you'll find it overrides all of today's cast: `equals` (character-by-character comparison), `hashCode` (a formula over the characters — lesson 02 shows the actual math), `toString` (returns itself), and `compareTo` (alphabetical-ish ordering; it declares `implements Comparable<String>` right in its class header). `String` is the JDK's model citizen of object contracts — which is precisely *why* strings behave so pleasantly in sets, as map keys, and in sorted lists, and why your own classes feel broken next to them until you do what `String` did.

## SECTION 8 — GOTCHAS AND COMMON MISTAKES

* **"It compiles and runs, so it's correct."** Contract bugs never fail the compile and rarely throw. People trust the absence of errors; with collections, trust the *output* instead — count what came out.
* **Assuming `HashSet` compares field-by-field.** It feels like a duplicate-detector should look at the data. It looks at nothing except what your `equals`/`hashCode` tell it. It delegates 100% of "what counts as duplicate" to your class.
* **Old Surefire silently running 0 tests.** With an ancient Surefire, `mvn test` can print `Tests run: 0` and still say BUILD SUCCESS — green with nothing checked. We pinned Surefire 3.5.2 to avoid it; if you ever see `Tests run: 0`, treat it as a failure and check the pin.
* **PowerShell eating `-D` flags.** On Windows PowerShell, `mvn exec:java -Dexec.mainClass=com.x.Y` can fail because PowerShell parses the dot-containing flag; quote it (`"-Dexec.mainClass=com.x.Y"`). We sidestepped this by putting `mainClass` in the pom so plain `mvn compile exec:java` works.
* **Expecting the `@1b6d3586` part to match mine.** That number comes from object identity and differs per run and per machine. If yours differs, nothing is wrong — that variability is itself a lesson-02 topic.

## SECTION 9 — TRADEOFFS AND WHEN NOT TO USE THIS

Honest limits of this course's subject matter itself: you do **not** need to hand-write these contracts for every class. Classes you never compare, never put in sets, never use as map keys, and never sort can live on defaults forever — a short-lived helper object loses nothing. And since Java 16, the `record` keyword generates correct `equals`/`hashCode`/`toString` for pure data carriers automatically (lesson 05) — in modern codebases *that* is the default answer, and hand-writing is the exception for classes that can't be records. So why spend four lessons on the manual craft? Because (a) millions of existing classes predate records and you will read and fix them, (b) records only help when you know what the generated code promises, and (c) when a class *can't* be a record (mutable, inheriting, JPA-style frameworks), you're back to hand-writing with no safety net.

## SECTION 10 — KEY TAKEAWAYS

* Every Java class inherits `equals`, `hashCode`, and `toString` from `Object`, so every object carries these contracts whether or not you ever think about them.
* The inherited defaults answer the identity question — "are we the very same object in memory?" — while data-carrying classes almost always need the meaning question, "do we represent the same thing?".
* Collections like `HashSet` delegate all duplicate-detection to your objects' `equals` and `hashCode`, so when the contracts are wrong the collection is wrong, silently, with no exception to alert you.
* This course's project, dedup-engine, currently fails to deduplicate on purpose: three records go into the set and three come out, and the tests pin that broken behavior down so each future fix must consciously flip an assertion.
* The toolchain is pinned — Java 21, JUnit 5.13.4, Surefire 3.5.2 — so `mvn test` is a one-command truth check you can run after every lesson.

## SECTION 11 — CHALLENGE WITH HIDDEN ANSWER

Without changing `CustomerRecord`, predict the output of this experiment — then reason about *why* line by line:

```java
CustomerRecord a = new CustomerRecord("C-007", "Mira Sen", "mira@example.com");
CustomerRecord b = a;                                                    // note: no 'new'
CustomerRecord c = new CustomerRecord("C-007", "Mira Sen", "mira@example.com");

System.out.println(a.equals(b));   // line 1
System.out.println(a == b);        // line 2
System.out.println(a.equals(c));   // line 3
Set<CustomerRecord> set = new HashSet<>();
set.add(a); set.add(b); set.add(c);
System.out.println(set.size());    // line 4
```

<details>
<summary>Click to reveal the answer</summary>

**PREDICTED OUTPUT (prediction):**

```text
true
true
false
2
```

**Why:** `b = a` copies the *reference*, not the object — after that line there is still only one Mira object, with two variables pointing at it. Default `equals` compares addresses, and `a` and `b` hold the same address, so line 1 is `true` — the default isn't *always* wrong, it's right exactly when the two references are the same object. Line 2 (`==`) asks the identity question directly and agrees: `true`. `c` is a genuinely separate object (`new` allocated fresh heap space) with identical data, so default `equals` compares two different addresses: `false`. For the set: `a` goes in; `b` is the same object as `a`, and even default equals detects that, so `b` is rejected as a duplicate; `c` looks distinct, so it's admitted. Size: **2**. The set *did* deduplicate — but only the same-object kind of duplicate, never the same-data kind. That gap is the entire course.

To try it for real: drop the snippet into a `main` method in a throwaway class (e.g. `dedup-engine/src/main/java/com/corejava/dedup/experiments/ChallengeL00.java`, package `com.corejava.dedup.experiments`), run `mvn compile exec:java "-Dexec.mainClass=com.corejava.dedup.experiments.ChallengeL00"` from `dedup-engine/`, and compare — the machine wins.

</details>

## SECTION 12 — ALMANAC UPDATE

Added to `almanac.md` this lesson: the four-contract map (which method answers which question), the "silent failure" rule (contract bugs never throw — count your collection's output), the delegation rule (`HashSet` knows nothing about your data; it only knows what `equals`/`hashCode` say), and the pinned toolchain (Java 21, JUnit 5.13.4, Surefire 3.5.2).

## SECTION 13 — WHAT IS NEXT

Lesson 01 takes the single most-asked question in Java interviews — `==` versus `equals` — and goes to the bottom of it: reference versus logical equality, the string-pool surprise that makes `==` *sometimes* work on strings (the cruelest kind of sometimes), the five rules of the `equals` contract with each one violated before your eyes, and finally a correct `equals` for `CustomerRecord`, including the honest `getClass`-versus-`instanceof` debate most tutorials skip.

---

*Lesson 00 of 05 — Core Java Course 03: Object Contracts: equals, hashCode & Comparable*
