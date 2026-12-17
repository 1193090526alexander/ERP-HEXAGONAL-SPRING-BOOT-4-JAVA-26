package com.develmer.erp_lite.domain.product;

import java.util.regex.Pattern;

/**
 * Stock Keeping Unit. Unique and immutable after product creation. Pattern: LAPTOP-001.
 */
public record SKU(String value) {

    private static final Pattern SKU_PATTERN = Pattern.compile("^[A-Z]+-\\d{3}$");

    public SKU {
        if (value == null) {
            throw new IllegalArgumentException("SKU must not be null");
        }
        if (!SKU_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException(
                    "SKU must match pattern [A-Z]+-NNN (e.g. LAPTOP-001), got: " + value);
        }
    }

    public static SKU of(String value) {
        return new SKU(value);
    }
}
