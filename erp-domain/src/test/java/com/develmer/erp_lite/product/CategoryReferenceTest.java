package com.develmer.erp_lite.product;

import com.develmer.erp_lite.domain.product.CategoryReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CategoryReference Domain Test")
public class CategoryReferenceTest {

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Category Id Is Blank Or Null")
    void shouldThrowIllegalArgumentExceptionWhenCategoryIdIsBlankOrNull() {
        final String msgEx = "CategoryReference categoryId must not be blank";
        IllegalArgumentException targetExForNull = assertThrows(IllegalArgumentException.class,
                () -> {
                    CategoryReference.of(null);
                });
        assertEquals(msgEx, targetExForNull.getMessage());

        IllegalArgumentException targetExForBlank = assertThrows(IllegalArgumentException.class,
                () -> {
                    CategoryReference.of("   ");
                });
        assertEquals(msgEx, targetExForBlank.getMessage());
    }

    @Test
    @DisplayName("should Create Category Reference When Category Id Is Valid")
    void shouldCreateCategoryReferenceWhenCategoryIdIsValid() {
        CategoryReference target = CategoryReference.of("cat-electronics");

        assertEquals("cat-electronics", target.categoryId());
    }
}
