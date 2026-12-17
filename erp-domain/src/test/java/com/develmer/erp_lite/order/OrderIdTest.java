package com.develmer.erp_lite.order;

import com.develmer.erp_lite.domain.order.OrderId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("OrderId Domain Test")
public class OrderIdTest {

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Value Is Null")
    void shouldThrowIllegalArgumentExceptionWhenValueIsNull() {
        final String msgEx = "OrderId must not be null";
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    OrderId.of(null);
                });

        assertEquals(msgEx, targetEx.getMessage());
    }

    @Test
    @DisplayName("should Create Order Id From Value")
    void shouldCreateOrderIdFromValue() {
        final UUID value = UUID.randomUUID();
        OrderId target = OrderId.of(value);

        assertEquals(value, target.value());
    }

    @Test
    @DisplayName("should Generate Different Order Ids")
    void shouldGenerateDifferentOrderIds() {
        OrderId target = OrderId.generate();

        assertNotNull(target.value());
        assertNotEquals(target, OrderId.generate());
    }
}
