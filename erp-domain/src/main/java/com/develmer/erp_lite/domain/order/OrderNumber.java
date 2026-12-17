package com.develmer.erp_lite.domain.order;

import java.time.Year;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;

/**
 * Order number. Pattern: ORD-2025-001.
 * <p>
 * Uniqueness across orders must be enforced by the persistence layer.
 */
public record OrderNumber(String value) {

    private static final Pattern ORDER_NUMBER_PATTERN = Pattern.compile("^ORD-\\d{4}-\\d{3}$");

    public OrderNumber {
        if (value == null) {
            throw new IllegalArgumentException("OrderNumber must not be null");
        }
        if (!ORDER_NUMBER_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException(
                    "OrderNumber must match pattern ORD-YYYY-NNN (e.g. ORD-2025-001), got: " + value);
        }
    }

    public static OrderNumber of(String value) {
        return new OrderNumber(value);
    }

    /**
     * Generates a number for the current year with a random sequence (001-999).
     */
    public static OrderNumber generate() {
        int sequence = ThreadLocalRandom.current().nextInt(1, 1000);
        return new OrderNumber(String.format("ORD-%04d-%03d", Year.now().getValue(), sequence));
    }
}
