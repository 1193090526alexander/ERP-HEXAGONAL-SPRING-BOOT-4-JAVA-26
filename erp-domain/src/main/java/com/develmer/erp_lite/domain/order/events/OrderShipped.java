package com.develmer.erp_lite.domain.order.events;

import com.develmer.erp_lite.domain.common.DomainEvent;
import com.develmer.erp_lite.domain.order.OrderId;

import java.time.Instant;

/**
 * Emitted when an order transitions CONFIRMED -> SHIPPED.
 */
public record OrderShipped(OrderId orderId, Instant timestamp) implements DomainEvent {
}
