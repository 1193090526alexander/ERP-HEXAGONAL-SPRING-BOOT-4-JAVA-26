package com.develmer.erp_lite.domain.product;

/**
 * Product name, between 3 and 200 characters.
 */
public record ProductName(String value) {

    private static final int MIN_LENGTH = 3;
    private static final int MAX_LENGTH = 200;

    public ProductName {
        if (value == null) {
            throw new IllegalArgumentException("ProductName must not be null");
        }
        value = value.strip();
        if (value.length() < MIN_LENGTH || value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException(
                    "ProductName length must be between " + MIN_LENGTH + " and " + MAX_LENGTH
                            + " characters, got: " + value.length());
        }
    }

    public static ProductName of(String value) {
        return new ProductName(value);
    }
}
