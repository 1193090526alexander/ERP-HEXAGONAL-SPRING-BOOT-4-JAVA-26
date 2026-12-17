package com.develmer.erp_lite.order;

import com.develmer.erp_lite.domain.order.OrderNumber;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Year;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("OrderNumber Domain Test")
public class OrderNumberTest {

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Value Is Null")
    void shouldThrowIllegalArgumentExceptionWhenValueIsNull() {
        final String msgEx = "OrderNumber must not be null";
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    OrderNumber.of(null);
                });

        assertEquals(msgEx, targetEx.getMessage());
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Value Does Not Match Pattern")
    void shouldThrowIllegalArgumentExceptionWhenValueDoesNotMatchPattern() {
        final String msgEx = "OrderNumber must match pattern ORD-YYYY-NNN (e.g. ORD-2025-001), got: ORD-26-1";
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    OrderNumber.of("ORD-26-1");
                });

        assertEquals(msgEx, targetEx.getMessage());
    }

    @Test
    @DisplayName("should Create Order Number When Value Matches Pattern")
    void shouldCreateOrderNumberWhenValueMatchesPattern() {
        OrderNumber target = OrderNumber.of("ORD-2026-001");

        assertEquals("ORD-2026-001", target.value());
    }

    @Test
    @DisplayName("should Generate Order Number For Current Year")
    void shouldGenerateOrderNumberForCurrentYear() {
        OrderNumber target = OrderNumber.generate();

        assertTrue(target.value().matches("^ORD-\\d{4}-\\d{3}$"));
        assertTrue(target.value().startsWith("ORD-" + Year.now().getValue() + "-"));
    }
}
