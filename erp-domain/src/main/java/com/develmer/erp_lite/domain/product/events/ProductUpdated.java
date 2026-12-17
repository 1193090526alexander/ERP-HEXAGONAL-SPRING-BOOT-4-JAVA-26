package com.develmer.erp_lite.domain.product.events;

import com.develmer.erp_lite.domain.common.DomainEvent;
import com.develmer.erp_lite.domain.product.ProductId;

import java.time.Instant;

/**
 * Emitted when product info is updated. Triggers sync to MongoDB.
 */
public record ProductUpdated(ProductId productId, Instant timestamp) implements DomainEvent {
}
