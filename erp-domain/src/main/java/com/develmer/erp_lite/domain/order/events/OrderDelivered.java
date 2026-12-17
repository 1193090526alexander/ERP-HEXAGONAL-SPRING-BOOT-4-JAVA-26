package com.develmer.erp_lite.domain.order.events;

import com.develmer.erp_lite.domain.common.DomainEvent;
import com.develmer.erp_lite.domain.order.OrderId;

import java.time.Instant;

/**
 * Emitted when an order transitions SHIPPED -> DELIVERED. Final state.
 */
public record OrderDelivered(OrderId orderId, Instant timestamp) implements DomainEvent {
}
