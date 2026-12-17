package com.develmer.erp_lite.domain.shared;

/**
 * Reference to a customer in the external customer system (JSONPlaceholder).
 */
public record CustomerId(Long value) {

    public CustomerId {
        if (value == null) {
            throw new IllegalArgumentException("CustomerId must not be null");
        }
        if (value <= 0) {
            throw new IllegalArgumentException("CustomerId must be > 0, got: " + value);
        }
    }

    public static CustomerId of(Long value) {
        return new CustomerId(value);
    }
}
