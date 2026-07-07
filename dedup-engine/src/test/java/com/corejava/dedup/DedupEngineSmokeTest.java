// Test classes live in the SAME package as the code they test (but under src/test),
// so they could touch package-private members if they ever needed to.
package com.corejava.dedup;

// The @Test annotation marks a method as a test JUnit should run.
import org.junit.jupiter.api.Test;

// Static imports let us write assertEquals(...) instead of Assertions.assertEquals(...).
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

// HashSet/Set again - the tests pin down the same behavior DedupApp prints.
import java.util.HashSet;
import java.util.Set;

/**
 * Lesson 00 smoke test: proves the toolchain works AND documents, as executable
 * facts, the broken starting state of CustomerRecord. These tests assert the
 * CURRENT (wrong-for-us) behavior on purpose; lessons 01-02 will flip them to
 * assert the fixed behavior, and git history will show the journey.
 */
class DedupEngineSmokeTest {

    // Test 1: the simplest possible assertion - if this passes, JDK + Maven +
    // JUnit + Surefire are all wired correctly. Pure toolchain check.
    @Test
    void toolchainRunsTests() {
        // assertEquals(expected, actual): the test fails loudly if they differ.
        assertEquals(2, 1 + 1);
    }

    // Test 2: documents that two records with IDENTICAL data are NOT equal today,
    // because CustomerRecord still uses Object's default equals (address comparison).
    @Test
    void identicalRecordsAreNotEqualYet() {
        // Two records built from the exact same data...
        CustomerRecord a = new CustomerRecord("C-001", "Asha Rao", "asha@example.com");
        // ...living at two different memory addresses.
        CustomerRecord b = new CustomerRecord("C-001", "Asha Rao", "asha@example.com");
        // Default equals compares addresses, so this is false - Lesson 01 fixes it,
        // and this assertion will then be flipped to assertTrue.
        assertFalse(a.equals(b));
    }

    // Test 3: documents the headline bug - HashSet fails to deduplicate because
    // it relies on the equals/hashCode contract CustomerRecord has not signed yet.
    @Test
    void hashSetCannotDeduplicateYet() {
        // The same three records DedupApp uses: two distinct customers, one duplicate.
        CustomerRecord first = new CustomerRecord("C-001", "Asha Rao", "asha@example.com");
        // The genuinely different second customer.
        CustomerRecord second = new CustomerRecord("C-002", "Ben Cole", "ben@example.com");
        // The duplicate of the first customer.
        CustomerRecord duplicateOfFirst = new CustomerRecord("C-001", "Asha Rao", "asha@example.com");

        // Fresh set for the experiment.
        Set<CustomerRecord> set = new HashSet<>();
        // Add all three, exactly as DedupApp does.
        set.add(first);
        // Second customer goes in.
        set.add(second);
        // The duplicate SHOULD be rejected by a working dedup engine...
        set.add(duplicateOfFirst);

        // ...but today it is kept: size is 3, not 2. Lesson 02 makes this become 2,
        // and this assertion will be flipped then.
        assertEquals(3, set.size());
    }
}
