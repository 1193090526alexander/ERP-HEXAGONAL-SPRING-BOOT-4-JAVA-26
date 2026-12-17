package com.develmer.erp_lite.shared;

import com.develmer.erp_lite.domain.shared.AuditInfo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("AuditInfo Domain Test")
public class AuditInfoTest {

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Created By Is Blank Or Null")
    void shouldThrowIllegalArgumentExceptionWhenCreatedByIsBlankOrNull() {
        final String msgEx = "AuditInfo createdBy must not be blank";
        final Instant now = Instant.now();
        IllegalArgumentException targetExForNull = assertThrows(IllegalArgumentException.class,
                () -> {
                    new AuditInfo(null, now, now);
                });
        assertEquals(msgEx, targetExForNull.getMessage());

        IllegalArgumentException targetExForBlank = assertThrows(IllegalArgumentException.class,
                () -> {
                    new AuditInfo("   ", now, now);
                });
        assertEquals(msgEx, targetExForBlank.getMessage());
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Dates Are Null")
    void shouldThrowIllegalArgumentExceptionWhenDatesAreNull() {
        final Instant now = Instant.now();
        IllegalArgumentException targetExForCreatedAt = assertThrows(IllegalArgumentException.class,
                () -> {
                    new AuditInfo("admin", null, now);
                });
        assertEquals("AuditInfo createdAt must not be null", targetExForCreatedAt.getMessage());

        IllegalArgumentException targetExForUpdatedAt = assertThrows(IllegalArgumentException.class,
                () -> {
                    new AuditInfo("admin", now, null);
                });
        assertEquals("AuditInfo updatedAt must not be null", targetExForUpdatedAt.getMessage());
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Updated At Is Before Created At")
    void shouldThrowIllegalArgumentExceptionWhenUpdatedAtIsBeforeCreatedAt() {
        final String msgEx = "AuditInfo updatedAt must not be before createdAt";
        final Instant now = Instant.now();
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    new AuditInfo("admin", now, now.minusSeconds(1));
                });

        assertEquals(msgEx, targetEx.getMessage());
    }

    @Test
    @DisplayName("should Create Audit Info With Same Created And Updated Dates")
    void shouldCreateAuditInfoWithSameCreatedAndUpdatedDates() {
        final Instant now = Instant.now();
        AuditInfo target = AuditInfo.create("admin", now);

        assertEquals("admin", target.createdBy());
        assertEquals(now, target.createdAt());
        assertEquals(now, target.updatedAt());
    }

    @Test
    @DisplayName("should Update Timestamp Keeping Creation Data")
    void shouldUpdateTimestampKeepingCreationData() {
        final Instant past = Instant.now().minus(1, ChronoUnit.DAYS);
        AuditInfo target = AuditInfo.create("admin", past).updateTimestamp();

        assertEquals("admin", target.createdBy());
        assertEquals(past, target.createdAt());
        assertTrue(target.updatedAt().isAfter(past));
    }

    @Test
    @DisplayName("should Keep Created At As Updated At When Created At Is In The Future")
    void shouldKeepCreatedAtAsUpdatedAtWhenCreatedAtIsInTheFuture() {
        final Instant future = Instant.now().plus(1, ChronoUnit.DAYS);
        AuditInfo target = AuditInfo.create("admin", future).updateTimestamp();

        assertEquals(future, target.updatedAt());
    }
}
