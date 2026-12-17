package com.develmer.erp_lite.domain.shared;

/**
 * Quantity of items in an order. Must be greater than 0.
 */
public record Quantity(Integer value) {

    public Quantity {
        if (value == null) {
            throw new IllegalArgumentException("Quantity must not be null");
        }
        if (value <= 0) {
            throw new IllegalArgumentException("Quantity must be > 0, got: " + value);
        }
    }

    public static Quantity of(int value) {
        return new Quantity(value);
    }
}
