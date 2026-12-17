package com.develmer.erp_lite.order;

import com.develmer.erp_lite.domain.order.OrderStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("OrderStatus Domain Test")
public class OrderStatusTest {

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Value Is Null")
    void shouldThrowIllegalArgumentExceptionWhenValueIsNull() {
        final String msgEx = "OrderStatus must not be null";
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    OrderStatus.of(null);
                });

        assertEquals(msgEx, targetEx.getMessage());
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Value Is Invalid")
    void shouldThrowIllegalArgumentExceptionWhenValueIsInvalid() {
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    OrderStatus.of("unknown");
                });

        assertTrue(targetEx.getMessage().startsWith("OrderStatus must be one of "));
        assertTrue(targetEx.getMessage().endsWith(", got: UNKNOWN"));
    }

    @Test
    @DisplayName("should Normalize Value To Upper Case Without Spaces")
    void shouldNormalizeValueToUpperCaseWithoutSpaces() {
        OrderStatus target = OrderStatus.of("  pending ");

        assertEquals("PENDING", target.value());
        assertEquals(OrderStatus.pending(), target);
    }

    @Test
    @DisplayName("should Create Every Status With Its Factory Method")
    void shouldCreateEveryStatusWithItsFactoryMethod() {
        assertTrue(OrderStatus.pending().isPending());
        assertTrue(OrderStatus.confirmed().isConfirmed());
        assertTrue(OrderStatus.shipped().isShipped());
        assertTrue(OrderStatus.delivered().isDelivered());
        assertTrue(OrderStatus.cancelled().isCancelled());

        assertFalse(OrderStatus.confirmed().isPending());
        assertFalse(OrderStatus.pending().isConfirmed());
        assertFalse(OrderStatus.pending().isShipped());
        assertFalse(OrderStatus.pending().isDelivered());
        assertFalse(OrderStatus.pending().isCancelled());
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Next Status Is Null")
    void shouldThrowIllegalArgumentExceptionWhenNextStatusIsNull() {
        final String msgEx = "Next OrderStatus must not be null";
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    OrderStatus.pending().canTransitionTo(null);
                });

        assertEquals(msgEx, targetEx.getMessage());
    }

    @Test
    @DisplayName("should Allow Pending To Confirmed Or Cancelled Only")
    void shouldAllowPendingToConfirmedOrCancelledOnly() {
        OrderStatus target = OrderStatus.pending();

        assertTrue(target.canTransitionTo(OrderStatus.confirmed()));
        assertTrue(target.canTransitionTo(OrderStatus.cancelled()));
        assertFalse(target.canTransitionTo(OrderStatus.shipped()));
    }

    @Test
    @DisplayName("should Allow Confirmed To Shipped Or Cancelled Only")
    void shouldAllowConfirmedToShippedOrCancelledOnly() {
        OrderStatus target = OrderStatus.confirmed();

        assertTrue(target.canTransitionTo(OrderStatus.shipped()));
        assertTrue(target.canTransitionTo(OrderStatus.cancelled()));
        assertFalse(target.canTransitionTo(OrderStatus.delivered()));
    }

    @Test
    @DisplayName("should Allow Shipped To Delivered Only")
    void shouldAllowShippedToDeliveredOnly() {
        OrderStatus target = OrderStatus.shipped();

        assertTrue(target.canTransitionTo(OrderStatus.delivered()));
        assertFalse(target.canTransitionTo(OrderStatus.cancelled()));
    }

    @Test
    @DisplayName("should Not Allow Transitions From Final States")
    void shouldNotAllowTransitionsFromFinalStates() {
        assertFalse(OrderStatus.delivered().canTransitionTo(OrderStatus.pending()));
        assertFalse(OrderStatus.cancelled().canTransitionTo(OrderStatus.pending()));
    }

    @Test
    @DisplayName("should Identify Final States")
    void shouldIdentifyFinalStates() {
        assertTrue(OrderStatus.delivered().isFinalState());
        assertTrue(OrderStatus.cancelled().isFinalState());
        assertFalse(OrderStatus.pending().isFinalState());
    }
}
