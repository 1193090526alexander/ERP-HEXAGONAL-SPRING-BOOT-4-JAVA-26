package com.develmer.erp_lite.shared;

import com.develmer.erp_lite.domain.shared.CustomerId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CustomerId Domain Test")
public class CustomerIdTest {

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Value Is Null")
    void shouldThrowIllegalArgumentExceptionWhenValueIsNull() {
        final String msgEx = "CustomerId must not be null";
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    CustomerId.of(null);
                });

        assertEquals(msgEx, targetEx.getMessage());
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Value Is Zero Or Negative")
    void shouldThrowIllegalArgumentExceptionWhenValueIsZeroOrNegative() {
        IllegalArgumentException targetExForZero = assertThrows(IllegalArgumentException.class,
                () -> {
                    CustomerId.of(0L);
                });
        assertEquals("CustomerId must be > 0, got: 0", targetExForZero.getMessage());

        IllegalArgumentException targetExForNegative = assertThrows(IllegalArgumentException.class,
                () -> {
                    CustomerId.of(-1L);
                });
        assertEquals("CustomerId must be > 0, got: -1", targetExForNegative.getMessage());
    }

    @Test
    @DisplayName("should Create Customer Id When Value Is Positive")
    void shouldCreateCustomerIdWhenValueIsPositive() {
        CustomerId target = CustomerId.of(1L);

        assertEquals(1L, target.value());
    }
}
