package com.develmer.erp_lite.product;

import com.develmer.erp_lite.domain.product.SKU;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SKU Domain Test")
public class SKUTest {

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Value Is Null")
    void shouldThrowIllegalArgumentExceptionWhenValueIsNull() {
        final String msgEx = "SKU must not be null";
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    SKU.of(null);
                });

        assertEquals(msgEx, targetEx.getMessage());
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Value Does Not Match Pattern")
    void shouldThrowIllegalArgumentExceptionWhenValueDoesNotMatchPattern() {
        final String msgEx = "SKU must match pattern [A-Z]+-NNN (e.g. LAPTOP-001), got: tec-1";
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    SKU.of("tec-1");
                });

        assertEquals(msgEx, targetEx.getMessage());
    }

    @Test
    @DisplayName("should Create SKU When Value Matches Pattern")
    void shouldCreateSkuWhenValueMatchesPattern() {
        SKU target = SKU.of("LAPTOP-001");

        assertEquals("LAPTOP-001", target.value());
    }
}
