package com.develmer.erp_lite.domain.product;

/**
 * Product stock quantity. Cannot be negative.
 */
public record Stock(Integer value) {

    public Stock {
        if (value == null) {
            throw new IllegalArgumentException("Stock must not be null");
        }
        if (value < 0) {
            throw new IllegalArgumentException("Stock must be >= 0, got: " + value);
        }
    }

    public static Stock of(int value) {
        return new Stock(value);
    }

    public static Stock zero() {
        return new Stock(0);
    }

    public Stock increment(int quantity) {
        requirePositive(quantity);
        return new Stock(Math.addExact(value, quantity));
    }

    public Stock decrement(int quantity) {
        requirePositive(quantity);
        if (!hasAvailable(quantity)) {
            throw new IllegalArgumentException(
                    "Insufficient stock: available " + value + ", requested " + quantity);
        }
        return new Stock(value - quantity);
    }

    public boolean hasAvailable(int required) {
        if (required < 0) {
            throw new IllegalArgumentException("Required quantity must be >= 0, got: " + required);
        }
        return value >= required;
    }

    private static void requirePositive(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Stock change quantity must be > 0, got: " + quantity);
        }
    }
}
