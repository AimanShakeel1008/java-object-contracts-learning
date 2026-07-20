# dedup-engine — Core Java Course 03: Object Contracts

Course 03 of 20 in the Core Java In-Depth series. Topic: the contracts every Java object silently signs — `equals`, `hashCode`, `Comparable`, `toString` — and what breaks in collections when they are violated.

## The project

**dedup-engine** deduplicates and sorts customer records. It is deliberately built to be at the mercy of object contracts: it starts *broken* (duplicates slip through a `HashSet`, printed records are unreadable), and each lesson fixes one contract until it works. The tests pin down the current behavior at every step, so the suite is always green and every fix shows up as a consciously flipped assertion in git history.

**Current state (after Lesson 00):** the "before" photo. `CustomerRecord` uses all inherited defaults, so `DedupApp` loads 3 records (2 describing the same customer) and fails to deduplicate them — 3 come out, not 2.

## Requirements

* Java 21 (LTS)
* Maven 3.x

## How to run

```bash
cd dedup-engine

# run all tests (the course's one-command truth check)
mvn test

# run the app (main class is preconfigured in pom.xml)
mvn compile exec:java
```

## How to read the lessons

The lessons are **standalone HTML pages** — open them by double-clicking; no server, no build step, no internet connection needed.

**Start here: [`lessons/index.html`](lessons/index.html)** — the course map, with a "you are here" roadmap and every lesson linked.

Each page carries hand-drawn SVG diagrams, hover-to-define glossary terms, hidden-answer challenges, "check your understanding" prompts, and occasionally a small interactive simulation. Everything adapts to your system's light or dark theme, and every page prints cleanly to PDF (Ctrl+P) with the navigation chrome stripped out.

## Repository layout

* `dedup-engine/` — the Maven project (JUnit 5.13.4 pinned)
* `lessons/` — one standalone HTML page per lesson, plus `index.html` (the course map)
* `lessons/assets/lesson.css` — the single shared stylesheet every lesson links to
* `glossary.md` — every term the course introduces, in plain language
* `almanac.md` — rules of thumb, contracts, and gotchas, lesson by lesson
* `troubleshooting.md` — decodes the errors you're likely to hit
