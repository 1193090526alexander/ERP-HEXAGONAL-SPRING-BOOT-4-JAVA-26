package com.develmer.erp_lite.product;

import com.develmer.erp_lite.domain.product.ProductId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ProductId Domain Test")
public class ProductIdTest {

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Value Is Null")
    void shouldThrowIllegalArgumentExceptionWhenValueIsNull() {
        final String msgEx = "ProductId must not be null";
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    ProductId.of(null);
                });

        assertEquals(msgEx, targetEx.getMessage());
    }

    @Test
    @DisplayName("should Create Product Id From Value")
    void shouldCreateProductIdFromValue() {
        final UUID value = UUID.randomUUID();
        ProductId target = ProductId.of(value);

        assertEquals(value, target.value());
    }

    @Test
    @DisplayName("should Generate Different Product Ids")
    void shouldGenerateDifferentProductIds() {
        ProductId target = ProductId.generate();

        assertNotNull(target.value());
        assertNotEquals(target, ProductId.generate());
    }
}
