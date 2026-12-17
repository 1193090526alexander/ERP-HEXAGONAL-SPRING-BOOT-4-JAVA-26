package com.develmer.erp_lite.domain.common;

import java.time.Instant;

/**
 * Marker interface for domain events. Every event records the instant it occurred.
 */
public interface DomainEvent {

    Instant timestamp();
}
