// Package declaration: puts this class in our project's namespace so its full name
// (com.corejava.dedup.CustomerRecord) can never clash with someone else's CustomerRecord.
package com.corejava.dedup;

/**
 * One customer record - the data object at the heart of dedup-engine.
 *
 * DELIBERATELY NAIVE (Lesson 00 state): this class defines NO equals, NO hashCode,
 * NO toString, NO compareTo. It silently inherits the defaults from Object, and the
 * whole course is about watching those defaults fail and then fixing them one by one:
 *   - Lesson 01 adds a correct equals
 *   - Lesson 02 adds the matching hashCode
 *   - Lesson 03 adds ordering (Comparable / Comparator)
 *   - Lesson 04 adds a readable toString
 *   - Lesson 05 rewrites the class as a record
 */
public class CustomerRecord {

    // The customer's unique id as our source system assigns it (e.g. "C-001").
    // 'final' because a record's identity data should never change after creation -
    // mutable identity fields are a famous source of collection bugs (lesson 02 shows why).
    private final String id;

    // The customer's display name; final for the same immutability reason.
    private final String name;

    // The customer's email; final for the same immutability reason.
    private final String email;

    // The only way to create a record: supply all three fields up front,
    // so a CustomerRecord can never exist half-filled.
    public CustomerRecord(String id, String name, String email) {
        // Store the caller's id into this object's own id field.
        this.id = id;
        // Store the caller's name.
        this.name = name;
        // Store the caller's email.
        this.email = email;
    }

    // Read-only accessor for id: outsiders may look at the field but never change it.
    public String getId() {
        // Hand back the stored value.
        return id;
    }

    // Read-only accessor for name.
    public String getName() {
        // Hand back the stored value.
        return name;
    }

    // Read-only accessor for email.
    public String getEmail() {
        // Hand back the stored value.
        return email;
    }

    // NOTE: no equals / hashCode / toString here ON PURPOSE - Java is silently using
    // Object's defaults right now, and DedupApp makes the resulting bugs visible.
}
