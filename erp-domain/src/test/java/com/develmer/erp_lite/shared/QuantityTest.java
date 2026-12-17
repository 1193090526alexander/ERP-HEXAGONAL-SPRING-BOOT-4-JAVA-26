package com.develmer.erp_lite.shared;

import com.develmer.erp_lite.domain.shared.Quantity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Quantity Domain Test")
public class QuantityTest {

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Value Is Null")
    void shouldThrowIllegalArgumentExceptionWhenValueIsNull() {
        final String msgEx = "Quantity must not be null";
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    new Quantity(null);
                });

        assertEquals(msgEx, targetEx.getMessage());
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Value Is Zero Or Negative")
    void shouldThrowIllegalArgumentExceptionWhenValueIsZeroOrNegative() {
        IllegalArgumentException targetExForZero = assertThrows(IllegalArgumentException.class,
                () -> {
                    Quantity.of(0);
                });
        assertEquals("Quantity must be > 0, got: 0", targetExForZero.getMessage());

        IllegalArgumentException targetExForNegative = assertThrows(IllegalArgumentException.class,
                () -> {
                    Quantity.of(-3);
                });
        assertEquals("Quantity must be > 0, got: -3", targetExForNegative.getMessage());
    }

    @Test
    @DisplayName("should Create Quantity When Value Is Positive")
    void shouldCreateQuantityWhenValueIsPositive() {
        Quantity target = Quantity.of(5);

        assertEquals(5, target.value());
    }
}
