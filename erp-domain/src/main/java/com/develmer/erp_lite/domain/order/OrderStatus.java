package com.develmer.erp_lite.domain.order;

import java.util.Locale;
import java.util.Set;

/**
 * Order status with valid transitions:
 * <pre>
 *   PENDING   -> CONFIRMED | CANCELLED
 *   CONFIRMED -> SHIPPED | CANCELLED
 *   SHIPPED   -> DELIVERED
 *   DELIVERED, CANCELLED -> final states
 * </pre>
 */
public record OrderStatus(String value) {

    private static final String PENDING = "PENDING";
    private static final String CONFIRMED = "CONFIRMED";
    private static final String SHIPPED = "SHIPPED";
    private static final String DELIVERED = "DELIVERED";
    private static final String CANCELLED = "CANCELLED";

    private static final Set<String> VALID_VALUES = Set.of(PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED);

    public OrderStatus {
        if (value == null) {
            throw new IllegalArgumentException("OrderStatus must not be null");
        }
        value = value.strip().toUpperCase(Locale.ROOT);
        if (!VALID_VALUES.contains(value)) {
            throw new IllegalArgumentException(
                    "OrderStatus must be one of " + VALID_VALUES + ", got: " + value);
        }
    }

    public static OrderStatus of(String value) {
        return new OrderStatus(value);
    }

    public static OrderStatus pending() {
        return new OrderStatus(PENDING);
    }

    public static OrderStatus confirmed() {
        return new OrderStatus(CONFIRMED);
    }

    public static OrderStatus shipped() {
        return new OrderStatus(SHIPPED);
    }

    public static OrderStatus delivered() {
        return new OrderStatus(DELIVERED);
    }

    public static OrderStatus cancelled() {
        return new OrderStatus(CANCELLED);
    }

    public boolean canTransitionTo(OrderStatus nextStatus) {
        if (nextStatus == null) {
            throw new IllegalArgumentException("Next OrderStatus must not be null");
        }
        return switch (value) {
            case PENDING -> nextStatus.isConfirmed() || nextStatus.isCancelled();
            case CONFIRMED -> nextStatus.isShipped() || nextStatus.isCancelled();
            case SHIPPED -> nextStatus.isDelivered();
            default -> false;
        };
    }

    public boolean isPending() {
        return PENDING.equals(value);
    }
    public boolean isConfirmed() {
        return CONFIRMED.equals(value);
    }
    public boolean isShipped() {
        return SHIPPED.equals(value);
    }
    public boolean isDelivered() {
        return DELIVERED.equals(value);
    }
    public boolean isCancelled() {
        return CANCELLED.equals(value);
    }
    public boolean isFinalState() {
        return isDelivered() || isCancelled();
    }
}
