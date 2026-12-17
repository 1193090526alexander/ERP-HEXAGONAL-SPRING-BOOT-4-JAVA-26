package com.develmer.erp_lite.domain.product;

/**
 * Reference to a catalog category stored in MongoDB. Example: cat-electronics.
 */
public record CategoryReference(String categoryId) {

    public CategoryReference {
        if (categoryId == null || categoryId.isBlank()) {
            throw new IllegalArgumentException("CategoryReference categoryId must not be blank");
        }
    }

    public static CategoryReference of(String categoryId) {
        return new CategoryReference(categoryId);
    }
}
