package com.develmer.erp_lite.domain.order.events;

import com.develmer.erp_lite.domain.common.DomainEvent;
import com.develmer.erp_lite.domain.order.OrderId;

import java.time.Instant;

/**
 * Emitted when an order transitions PENDING -> CONFIRMED. Triggers stock decrement.
 */
public record OrderConfirmed(OrderId orderId, Instant timestamp) implements DomainEvent {
}
