// Same package as CustomerRecord so the two classes see each other without imports.
package com.corejava.dedup;

// HashSet is the JDK's "no duplicates allowed" collection - the star witness of this course.
import java.util.HashSet;
// Set is the interface (the general contract "a collection with no duplicates");
// we program against the interface, HashSet is the concrete implementation we chose.
import java.util.Set;

/**
 * The dedup-engine entry point, Lesson 00 state.
 *
 * Loads three records - two of which describe the SAME customer - and asks a
 * HashSet to deduplicate them. Because CustomerRecord has not signed its object
 * contracts yet (no equals/hashCode), the dedup visibly FAILS. This class is the
 * course's "before" photo; each lesson improves it.
 */
public class DedupApp {

    // main is where the JVM starts executing when we run the program.
    public static void main(String[] args) {
        // A real record for customer C-001, as if loaded from a data file.
        CustomerRecord first = new CustomerRecord("C-001", "Asha Rao", "asha@example.com");
        // A different customer entirely - C-002 - so we can see non-duplicates survive.
        CustomerRecord second = new CustomerRecord("C-002", "Ben Cole", "ben@example.com");
        // The SAME customer as 'first' (identical id, name, email), created a second
        // time - exactly what happens when the same person appears twice in a file.
        CustomerRecord duplicateOfFirst = new CustomerRecord("C-001", "Asha Rao", "asha@example.com");

        // Announce what we loaded, so the console output tells a readable story.
        System.out.println("Loaded 3 records; 2 of them describe the same customer (C-001).");

        // Ask Java directly: does the object think 'first' equals its duplicate?
        // With Object's default equals this compares memory addresses, not data.
        System.out.println("first.equals(duplicateOfFirst) = " + first.equals(duplicateOfFirst));

        // A HashSet promises to keep only one copy of each distinct element...
        Set<CustomerRecord> deduplicated = new HashSet<>();
        // ...so we add all three records and let it (try to) collapse the duplicate.
        deduplicated.add(first);
        // Adding the second (genuinely different) customer.
        deduplicated.add(second);
        // Adding the duplicate - a correct dedup engine would reject this one.
        deduplicated.add(duplicateOfFirst);

        // The moment of truth: a working dedup engine prints 2 here. Ours will not.
        System.out.println("Records after deduplication: " + deduplicated.size() + " (expected: 2)");

        // Bonus pain: printing a record uses Object's default toString -
        // a class name plus a hex code, useless to any human reading a log.
        System.out.println("What a record looks like when printed: " + first);
    }
}
