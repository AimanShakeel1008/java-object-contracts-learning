# Troubleshooting — Course 03

Decodes the errors you are most likely to hit, lesson by lesson. When something here doesn't cover your error, copy the full message into the chat.

## Lesson 00 — setup and first build

**`'mvn' is not recognized as an internal or external command`**
Maven isn't on your PATH in this terminal. Close and reopen the terminal (PATH changes need a fresh shell); if it persists, re-check the Maven installation from course 01's Lesson 00 and confirm `mvn -version` works.

**`error: release version 21 not supported`** (or `invalid target release: 21`)
Maven is running with an older JDK than 21. Run `mvn -version` and look at the "Java version" line — that's the JDK Maven actually uses, controlled by `JAVA_HOME`, not by what `java -version` says. Point `JAVA_HOME` at your JDK 21 install folder and reopen the terminal.

**First `mvn test` prints hundreds of `Downloading...` lines**
Normal. Maven fetches JUnit, its own plugins, and their dependencies into a local cache (`~/.m2/repository`) on first use. Subsequent runs are quiet and fast. It needs internet access this one time.

**`Could not resolve dependencies` / `Could not find artifact org.junit.jupiter...`**
Either no internet at download time, or the pinned version number doesn't exist. Check you're online; if it persists, verify the JUnit version in `pom.xml` against https://junit.org and the Surefire/exec plugin versions against https://maven.apache.org/plugins — the pins were current at course setup but are marked to verify.

**`Tests run: 0` with BUILD SUCCESS**
A trap, not a success: the test runner found no tests. Usually the Surefire version is too old for JUnit 5, the test class isn't under `src/test/java`, or the test methods lack `@Test`. Our `pom.xml` pins Surefire 3.5.2 precisely to avoid this — check the pin is intact.

**`mvn exec:java` fails but `mvn compile exec:java` works**
`exec:java` runs already-compiled classes; without `compile` first there may be no fresh classes to run. Always use the two-goal form.

**PowerShell: `mvn ... -Dexec.mainClass=com.x.Y` errors before Maven even starts**
PowerShell parses `-D` flags containing dots itself. Wrap the whole flag in quotes: `mvn compile exec:java "-Dexec.mainClass=com.x.Y"`. For the main app you don't need the flag at all — `mainClass` is preconfigured in `pom.xml`.

**Output shows `CustomerRecord@` followed by different characters than the lesson predicted**
Not an error. The hex code after `@` derives from object identity and varies per run and per machine. Only the *shape* of the line matters.
