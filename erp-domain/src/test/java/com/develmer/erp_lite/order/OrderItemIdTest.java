package com.develmer.erp_lite.order;

import com.develmer.erp_lite.domain.order.OrderItemId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("OrderItemId Domain Test")
public class OrderItemIdTest {

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Value Is Null")
    void shouldThrowIllegalArgumentExceptionWhenValueIsNull() {
        final String msgEx = "OrderItemId must not be null";
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    OrderItemId.of(null);
                });

        assertEquals(msgEx, targetEx.getMessage());
    }

    @Test
    @DisplayName("should Create Order Item Id From Value")
    void shouldCreateOrderItemIdFromValue() {
        final UUID value = UUID.randomUUID();
        OrderItemId target = OrderItemId.of(value);

        assertEquals(value, target.value());
    }

    @Test
    @DisplayName("should Generate Different Order Item Ids")
    void shouldGenerateDifferentOrderItemIds() {
        OrderItemId target = OrderItemId.generate();

        assertNotNull(target.value());
        assertNotEquals(target, OrderItemId.generate());
    }
}
