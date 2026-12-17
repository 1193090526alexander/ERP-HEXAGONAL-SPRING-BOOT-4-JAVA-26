package com.develmer.erp_lite.product;

import com.develmer.erp_lite.domain.product.ProductName;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ProductName Domain Test")
public class ProductNameTest {

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Value Is Null")
    void shouldThrowIllegalArgumentExceptionWhenValueIsNull() {
        final String msgEx = "ProductName must not be null";
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    ProductName.of(null);
                });

        assertEquals(msgEx, targetEx.getMessage());
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Length Is Too Short Or Too Long")
    void shouldThrowIllegalArgumentExceptionWhenLengthIsTooShortOrTooLong() {
        IllegalArgumentException targetExForShort = assertThrows(IllegalArgumentException.class,
                () -> {
                    ProductName.of("  ab  ");
                });
        assertEquals("ProductName length must be between 3 and 200 characters, got: 2",
                targetExForShort.getMessage());

        IllegalArgumentException targetExForLong = assertThrows(IllegalArgumentException.class,
                () -> {
                    ProductName.of("a".repeat(201));
                });
        assertEquals("ProductName length must be between 3 and 200 characters, got: 201",
                targetExForLong.getMessage());
    }

    @Test
    @DisplayName("should Create Product Name And Strip Spaces When Length Is Valid")
    void shouldCreateProductNameAndStripSpacesWhenLengthIsValid() {
        assertEquals("Teclado", ProductName.of("  Teclado  ").value());
        assertEquals(200, ProductName.of("a".repeat(200)).value().length());
    }
}
