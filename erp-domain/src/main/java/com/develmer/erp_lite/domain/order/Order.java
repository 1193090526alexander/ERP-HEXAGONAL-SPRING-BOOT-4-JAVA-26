package com.develmer.erp_lite.domain.order;

import com.develmer.erp_lite.domain.common.AggregateRoot;
import com.develmer.erp_lite.domain.order.events.OrderCancelled;
import com.develmer.erp_lite.domain.order.events.OrderConfirmed;
import com.develmer.erp_lite.domain.order.events.OrderCreated;
import com.develmer.erp_lite.domain.order.events.OrderDelivered;
import com.develmer.erp_lite.domain.order.events.OrderShipped;
import com.develmer.erp_lite.domain.shared.AuditInfo;
import com.develmer.erp_lite.domain.shared.Money;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Order aggregate root.
 * <p>
 * Invariants: at least one item, all amounts in the same currency,
 * totalAmount always equals the sum of item subtotals, and status changes
 * follow {@link OrderStatus#canTransitionTo(OrderStatus)}. Items can only be
 * added or removed while the order is PENDING.
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
public class Order extends AggregateRoot<OrderId> {

    private final OrderId id;
    private final OrderNumber orderNumber;
    private final Customer customer;
    private OrderStatus status;
    @Getter(AccessLevel.NONE)
    private final List<OrderItem> items;
    private Money totalAmount;
    private AuditInfo auditInfo;

    Order(OrderId id, OrderNumber orderNumber, Customer customer, OrderStatus status,
          List<OrderItem> items, AuditInfo auditInfo) {
        requireNonNull(id, "Order id");
        requireNonNull(orderNumber, "Order orderNumber");
        requireNonNull(customer, "Order customer");
        requireNonNull(status, "Order status");
        requireNonNull(items, "Order items");
        requireNonNull(auditInfo, "Order auditInfo");
        this.id = id;
        this.orderNumber = orderNumber;
        this.customer = customer;
        this.status = status;
        this.items = new ArrayList<>(items);
        this.auditInfo = auditInfo;
        validateItems();
        this.totalAmount = calculateTotal();
    }

    public static Order create(OrderNumber orderNumber, Customer customer, List<OrderItem> items, String createdBy) {
        Instant now = Instant.now();
        Order order = new Order(OrderId.generate(), orderNumber, customer, OrderStatus.pending(),
                items, AuditInfo.create(createdBy, now));
        order.registerEvent(new OrderCreated(order.id, customer.customerId(), customer.customerName(),
                order.totalAmount, now));
        return order;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public void confirm() {
        transitionTo(OrderStatus.confirmed());
        registerEvent(new OrderConfirmed(id, auditInfo.updatedAt()));
    }

    public void ship() {
        transitionTo(OrderStatus.shipped());
        registerEvent(new OrderShipped(id, auditInfo.updatedAt()));
    }

    public void deliver() {
        transitionTo(OrderStatus.delivered());
        registerEvent(new OrderDelivered(id, auditInfo.updatedAt()));
    }

    /**
     * Cancels the order. If it was CONFIRMED, consumers of {@link OrderCancelled}
     * must release the reserved stock.
     */
    public void cancel(String reason) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Cancellation reason must not be blank");
        }
        transitionTo(OrderStatus.cancelled());
        registerEvent(new OrderCancelled(id, reason, auditInfo.updatedAt()));
    }

    public void addItem(OrderItem item) {
        requirePending("add items");
        requireNonNull(item, "Order item");
        items.add(item);
        try {
            validateItems();
        } catch (IllegalArgumentException e) {
            items.remove(items.size() - 1);
            throw e;
        }
        this.totalAmount = calculateTotal();
        touch();
    }

    public void removeItem(OrderItem item) {
        requirePending("remove items");
        requireNonNull(item, "Order item");
        if (!items.contains(item)) {
            throw new IllegalArgumentException("Item " + item.getId().value() + " does not belong to this order");
        }
        if (items.size() == 1) {
            throw new IllegalStateException("Order must contain at least one item");
        }
        items.remove(item);
        this.totalAmount = calculateTotal();
        touch();
    }

    /**
     * Sum of all item subtotals.
     */
    public Money calculateTotal() {
        Money total = Money.zero(items.getFirst().getSubtotal().currency());
        for (OrderItem item : items) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    private void validateItems() {
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }
        Set<OrderItemId> ids = new HashSet<>();
        Money reference = null;
        for (OrderItem item : items) {
            if (item == null) {
                throw new IllegalArgumentException("Order items must not contain null");
            }
            if (!ids.add(item.getId())) {
                throw new IllegalArgumentException("Duplicate order item: " + item.getId().value());
            }
            if (reference == null) {
                reference = item.getSubtotal();
            } else if (!reference.hasSameCurrency(item.getSubtotal())) {
                throw new IllegalArgumentException("All order items must use the same currency: "
                        + reference.currency() + " vs " + item.getSubtotal().currency());
            }
        }
    }

    private void validateTransition(OrderStatus nextStatus) {
        if (!status.canTransitionTo(nextStatus)) {
            throw new IllegalStateException(
                    "Invalid order status transition: " + status.value() + " -> " + nextStatus.value());
        }
    }

    private void transitionTo(OrderStatus nextStatus) {
        validateTransition(nextStatus);
        this.status = nextStatus;
        touch();
    }

    private void requirePending(String action) {
        if (!status.isPending()) {
            throw new IllegalStateException("Cannot " + action + " when order is " + status.value());
        }
    }

    private void touch() {
        this.auditInfo = auditInfo.updateTimestamp();
    }

    private static void requireNonNull(Object value, String field) {
        if (value == null) {
            throw new IllegalArgumentException(field + " must not be null");
        }
    }
}
