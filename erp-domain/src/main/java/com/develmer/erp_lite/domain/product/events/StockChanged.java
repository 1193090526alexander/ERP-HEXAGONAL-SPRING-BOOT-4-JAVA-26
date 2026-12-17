package com.develmer.erp_lite.domain.product.events;

import com.develmer.erp_lite.domain.common.DomainEvent;
import com.develmer.erp_lite.domain.product.ProductId;

import java.time.Instant;

/**
 * Emitted when stock changes (increment or decrement). Triggers sync to MongoDB.
 */
public record StockChanged(
        ProductId productId,
        Integer oldStock,
        Integer newStock,
        String reason,
        Instant timestamp
) implements DomainEvent {
}
