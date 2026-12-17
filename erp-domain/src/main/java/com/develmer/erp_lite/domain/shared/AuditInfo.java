package com.develmer.erp_lite.domain.shared;

import java.time.Instant;

/**
 * Audit information for aggregates.
 */
public record AuditInfo(String createdBy, Instant createdAt, Instant updatedAt) {

    public AuditInfo {
        if (createdBy == null || createdBy.isBlank()) {
            throw new IllegalArgumentException("AuditInfo createdBy must not be blank");
        }
        if (createdAt == null) {
            throw new IllegalArgumentException("AuditInfo createdAt must not be null");
        }
        if (updatedAt == null) {
            throw new IllegalArgumentException("AuditInfo updatedAt must not be null");
        }
        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("AuditInfo updatedAt must not be before createdAt");
        }
    }

    public static AuditInfo create(String createdBy, Instant timestamp) {
        return new AuditInfo(createdBy, timestamp, timestamp);
    }

    public AuditInfo updateTimestamp() {
        Instant now = Instant.now();
        return new AuditInfo(createdBy, createdAt, now.isBefore(createdAt) ? createdAt : now);
    }
}
