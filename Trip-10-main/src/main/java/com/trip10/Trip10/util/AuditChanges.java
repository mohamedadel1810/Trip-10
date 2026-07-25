package com.trip10.Trip10.util;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Accumulates only the fields that actually changed, so an update that touches
 * one field out of six records one entry rather than six.
 */
public class AuditChanges {

    private final Map<String, Map<String, Object>> changes = new LinkedHashMap<>();

    public static AuditChanges create() {
        return new AuditChanges();
    }

    public AuditChanges put(String field, Object before, Object after) {
        if (Objects.equals(before, after)) return this;

        Map<String, Object> delta = new LinkedHashMap<>();
        delta.put("before", before);
        delta.put("after", after);
        changes.put(field, delta);
        return this;
    }

    /**
     * Records that a secret changed without ever storing its value — keeping
     * old password hashes in an audit table would be a security problem in
     * itself.
     */
    public AuditChanges putRedacted(String field) {
        Map<String, Object> delta = new LinkedHashMap<>();
        delta.put("before", "***");
        delta.put("after", "***changed***");
        changes.put(field, delta);
        return this;
    }

    /** Snapshot of a newly created record (no "before" side). */
    public AuditChanges putInitial(String field, Object value) {
        if (value == null) return this;

        Map<String, Object> delta = new LinkedHashMap<>();
        delta.put("after", value);
        changes.put(field, delta);
        return this;
    }

    public boolean isEmpty() {
        return changes.isEmpty();
    }

    public Map<String, Map<String, Object>> asMap() {
        return changes;
    }
}
