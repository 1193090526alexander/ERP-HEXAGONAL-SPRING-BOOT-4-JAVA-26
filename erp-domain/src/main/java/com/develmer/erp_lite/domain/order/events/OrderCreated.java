package com.develmer.erp_lite.domain.order.events;

import com.develmer.erp_lite.domain.common.DomainEvent;
import com.develmer.erp_lite.domain.order.OrderId;
import com.develmer.erp_lite.domain.shared.CustomerId;
import com.develmer.erp_lite.domain.shared.Money;

import java.time.Instant;

/**
 * Emitted when a new order is created. Does NOT decrement stock.
 */
public record OrderCreated(
        OrderId orderId,
        CustomerId customerId,
        String customerName,
        Money totalAmount,
        Instant timestamp
) implements DomainEvent {
}
