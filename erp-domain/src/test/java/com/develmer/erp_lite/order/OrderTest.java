package com.develmer.erp_lite.order;

import com.develmer.erp_lite.domain.common.DomainEvent;
import com.develmer.erp_lite.domain.order.Customer;
import com.develmer.erp_lite.domain.order.Order;
import com.develmer.erp_lite.domain.order.OrderItem;
import com.develmer.erp_lite.domain.order.OrderNumber;
import com.develmer.erp_lite.domain.order.OrderStatus;
import com.develmer.erp_lite.domain.order.events.OrderCancelled;
import com.develmer.erp_lite.domain.order.events.OrderConfirmed;
import com.develmer.erp_lite.domain.order.events.OrderCreated;
import com.develmer.erp_lite.domain.order.events.OrderDelivered;
import com.develmer.erp_lite.domain.order.events.OrderShipped;
import com.develmer.erp_lite.domain.product.CategoryReference;
import com.develmer.erp_lite.domain.product.Product;
import com.develmer.erp_lite.domain.product.ProductName;
import com.develmer.erp_lite.domain.product.SKU;
import com.develmer.erp_lite.domain.product.Stock;
import com.develmer.erp_lite.domain.shared.CustomerId;
import com.develmer.erp_lite.domain.shared.Money;
import com.develmer.erp_lite.domain.shared.Quantity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Currency;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Order Domain Test")
public class OrderTest {

    private static final Currency USD = Currency.getInstance("USD");
    private static final Currency EUR = Currency.getInstance("EUR");
    private static final Customer ANA = Customer.of(CustomerId.of(1L), "Ana");

    private OrderItem newItem(double price, Currency currency, int quantity) {
        Product product = Product.create(
                SKU.of("TEC-001"),
                ProductName.of("Teclado"),
                "Teclado mecánico",
                Money.of(price, currency),
                Stock.of(10),
                CategoryReference.of("cat-electronics"),
                null,
                "admin"
        );
        return OrderItem.from(product, Quantity.of(quantity));
    }

    private Order newOrder() {
        Order order = Order.create(OrderNumber.of("ORD-2026-001"), ANA, List.of(newItem(50, USD, 2)), "ana");
        order.clearDomainEvents();
        return order;
    }

    @Test
    @DisplayName("should Create Order Pending With Total And Order Created Event")
    void shouldCreateOrderPendingWithTotalAndOrderCreatedEvent() {
        OrderItem keyboard = newItem(50, USD, 2);
        OrderItem mouse = newItem(25, USD, 1);
        Order target = Order.create(OrderNumber.of("ORD-2026-001"), ANA, List.of(keyboard, mouse), "ana");

        assertNotNull(target.getId());
        assertEquals(OrderNumber.of("ORD-2026-001"), target.getOrderNumber());
        assertEquals(ANA, target.getCustomer());
        assertEquals(OrderStatus.pending(), target.getStatus());
        assertEquals(List.of(keyboard, mouse), target.getItems());
        assertEquals(Money.of(125, USD), target.getTotalAmount());
        assertEquals("ana", target.getAuditInfo().createdBy());

        List<DomainEvent> events = target.pullDomainEvents();
        assertEquals(1, events.size());
        OrderCreated event = assertInstanceOf(OrderCreated.class, events.getFirst());
        assertEquals(target.getId(), event.orderId());
        assertEquals(ANA.customerId(), event.customerId());
        assertEquals("Ana", event.customerName());
        assertEquals(Money.of(125, USD), event.totalAmount());
        assertEquals(target.getAuditInfo().createdAt(), event.timestamp());
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Required Fields Are Null")
    void shouldThrowIllegalArgumentExceptionWhenRequiredFieldsAreNull() {
        IllegalArgumentException targetExForNumber = assertThrows(IllegalArgumentException.class,
                () -> {
                    Order.create(null, ANA, List.of(newItem(50, USD, 1)), "ana");
                });
        assertEquals("Order orderNumber must not be null", targetExForNumber.getMessage());

        IllegalArgumentException targetExForCustomer = assertThrows(IllegalArgumentException.class,
                () -> {
                    Order.create(OrderNumber.of("ORD-2026-001"), null, List.of(newItem(50, USD, 1)), "ana");
                });
        assertEquals("Order customer must not be null", targetExForCustomer.getMessage());

        IllegalArgumentException targetExForItems = assertThrows(IllegalArgumentException.class,
                () -> {
                    Order.create(OrderNumber.of("ORD-2026-001"), ANA, null, "ana");
                });
        assertEquals("Order items must not be null", targetExForItems.getMessage());
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Items Are Empty Or Contain Null")
    void shouldThrowIllegalArgumentExceptionWhenItemsAreEmptyOrContainNull() {
        IllegalArgumentException targetExForEmpty = assertThrows(IllegalArgumentException.class,
                () -> {
                    Order.create(OrderNumber.of("ORD-2026-001"), ANA, List.of(), "ana");
                });
        assertEquals("Order must contain at least one item", targetExForEmpty.getMessage());

        IllegalArgumentException targetExForNull = assertThrows(IllegalArgumentException.class,
                () -> {
                    Order.create(OrderNumber.of("ORD-2026-001"), ANA,
                            Arrays.asList(newItem(50, USD, 1), null), "ana");
                });
        assertEquals("Order items must not contain null", targetExForNull.getMessage());
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Items Are Duplicated")
    void shouldThrowIllegalArgumentExceptionWhenItemsAreDuplicated() {
        OrderItem item = newItem(50, USD, 1);
        final String msgEx = "Duplicate order item: " + item.getId().value();
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    Order.create(OrderNumber.of("ORD-2026-001"), ANA, List.of(item, item), "ana");
                });

        assertEquals(msgEx, targetEx.getMessage());
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Items Use Different Currencies")
    void shouldThrowIllegalArgumentExceptionWhenItemsUseDifferentCurrencies() {
        final String msgEx = "All order items must use the same currency: USD vs EUR";
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    Order.create(OrderNumber.of("ORD-2026-001"), ANA,
                            List.of(newItem(50, USD, 1), newItem(40, EUR, 1)), "ana");
                });

        assertEquals(msgEx, targetEx.getMessage());
    }

    @Test
    @DisplayName("should Return Unmodifiable Items")
    void shouldReturnUnmodifiableItems() {
        Order target = newOrder();

        assertThrows(UnsupportedOperationException.class,
                () -> {
                    target.getItems().add(newItem(10, USD, 1));
                });
    }

    @Test
    @DisplayName("should Confirm Ship And Deliver Order Registering Events")
    void shouldConfirmShipAndDeliverOrderRegisteringEvents() {
        Order target = newOrder();

        target.confirm();
        assertEquals(OrderStatus.confirmed(), target.getStatus());
        target.ship();
        assertEquals(OrderStatus.shipped(), target.getStatus());
        target.deliver();
        assertEquals(OrderStatus.delivered(), target.getStatus());

        List<DomainEvent> events = target.pullDomainEvents();
        assertEquals(3, events.size());
        OrderConfirmed confirmed = assertInstanceOf(OrderConfirmed.class, events.get(0));
        OrderShipped shipped = assertInstanceOf(OrderShipped.class, events.get(1));
        OrderDelivered delivered = assertInstanceOf(OrderDelivered.class, events.get(2));
        assertEquals(target.getId(), confirmed.orderId());
        assertEquals(target.getId(), shipped.orderId());
        assertEquals(target.getId(), delivered.orderId());
        assertNotNull(confirmed.timestamp());
        assertNotNull(shipped.timestamp());
        assertEquals(target.getAuditInfo().updatedAt(), delivered.timestamp());
    }

    @Test
    @DisplayName("should Throw Illegal State Exception When Transition Is Invalid")
    void shouldThrowIllegalStateExceptionWhenTransitionIsInvalid() {
        final String msgEx = "Invalid order status transition: PENDING -> SHIPPED";
        Order target = newOrder();
        IllegalStateException targetEx = assertThrows(IllegalStateException.class,
                () -> {
                    target.ship();
                });

        assertEquals(msgEx, targetEx.getMessage());
        assertEquals(OrderStatus.pending(), target.getStatus());
        assertTrue(target.getDomainEvents().isEmpty());
    }

    @Test
    @DisplayName("should Cancel Order And Register Order Cancelled Event")
    void shouldCancelOrderAndRegisterOrderCancelledEvent() {
        Order target = newOrder();

        target.cancel("cliente se arrepintió");

        assertEquals(OrderStatus.cancelled(), target.getStatus());
        OrderCancelled event = assertInstanceOf(OrderCancelled.class, target.pullDomainEvents().getFirst());
        assertEquals(target.getId(), event.orderId());
        assertEquals("cliente se arrepintió", event.reason());
        assertEquals(target.getAuditInfo().updatedAt(), event.timestamp());
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Cancellation Reason Is Blank Or Null")
    void shouldThrowIllegalArgumentExceptionWhenCancellationReasonIsBlankOrNull() {
        final String msgEx = "Cancellation reason must not be blank";
        Order target = newOrder();

        IllegalArgumentException targetExForNull = assertThrows(IllegalArgumentException.class,
                () -> {
                    target.cancel(null);
                });
        assertEquals(msgEx, targetExForNull.getMessage());

        IllegalArgumentException targetExForBlank = assertThrows(IllegalArgumentException.class,
                () -> {
                    target.cancel("   ");
                });
        assertEquals(msgEx, targetExForBlank.getMessage());
        assertEquals(OrderStatus.pending(), target.getStatus());
    }

    @Test
    @DisplayName("should Add Item And Recalculate Total When Order Is Pending")
    void shouldAddItemAndRecalculateTotalWhenOrderIsPending() {
        Order target = newOrder();

        target.addItem(newItem(25, USD, 2));

        assertEquals(2, target.getItems().size());
        assertEquals(Money.of(150, USD), target.getTotalAmount());
        assertEquals(Money.of(150, USD), target.calculateTotal());
    }

    @Test
    @DisplayName("should Not Keep Item When Added Item Breaks Order Rules")
    void shouldNotKeepItemWhenAddedItemBreaksOrderRules() {
        final String msgEx = "All order items must use the same currency: USD vs EUR";
        Order target = newOrder();
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    target.addItem(newItem(40, EUR, 1));
                });

        assertEquals(msgEx, targetEx.getMessage());
        assertEquals(1, target.getItems().size());
        assertEquals(Money.of(100, USD), target.getTotalAmount());
    }

    @Test
    @DisplayName("should Throw Exception When Adding Null Item Or Order Is Not Pending")
    void shouldThrowExceptionWhenAddingNullItemOrOrderIsNotPending() {
        Order target = newOrder();

        IllegalArgumentException targetExForNull = assertThrows(IllegalArgumentException.class,
                () -> {
                    target.addItem(null);
                });
        assertEquals("Order item must not be null", targetExForNull.getMessage());

        target.confirm();
        IllegalStateException targetExForStatus = assertThrows(IllegalStateException.class,
                () -> {
                    target.addItem(newItem(25, USD, 1));
                });
        assertEquals("Cannot add items when order is CONFIRMED", targetExForStatus.getMessage());
    }

    @Test
    @DisplayName("should Remove Item And Recalculate Total When Order Is Pending")
    void shouldRemoveItemAndRecalculateTotalWhenOrderIsPending() {
        OrderItem keyboard = newItem(50, USD, 2);
        OrderItem mouse = newItem(25, USD, 1);
        Order target = Order.create(OrderNumber.of("ORD-2026-001"), ANA,
                new ArrayList<>(List.of(keyboard, mouse)), "ana");

        target.removeItem(mouse);

        assertEquals(List.of(keyboard), target.getItems());
        assertEquals(Money.of(100, USD), target.getTotalAmount());
    }

    @Test
    @DisplayName("should Throw Exception When Removing Invalid Item")
    void shouldThrowExceptionWhenRemovingInvalidItem() {
        Order target = newOrder();
        OrderItem foreign = newItem(25, USD, 1);

        IllegalArgumentException targetExForNull = assertThrows(IllegalArgumentException.class,
                () -> {
                    target.removeItem(null);
                });
        assertEquals("Order item must not be null", targetExForNull.getMessage());

        IllegalArgumentException targetExForForeign = assertThrows(IllegalArgumentException.class,
                () -> {
                    target.removeItem(foreign);
                });
        assertEquals("Item " + foreign.getId().value() + " does not belong to this order",
                targetExForForeign.getMessage());

        IllegalStateException targetExForLast = assertThrows(IllegalStateException.class,
                () -> {
                    target.removeItem(target.getItems().getFirst());
                });
        assertEquals("Order must contain at least one item", targetExForLast.getMessage());
    }

    @Test
    @DisplayName("should Throw Illegal State Exception When Removing Item And Order Is Not Pending")
    void shouldThrowIllegalStateExceptionWhenRemovingItemAndOrderIsNotPending() {
        final String msgEx = "Cannot remove items when order is CANCELLED";
        Order target = newOrder();
        target.cancel("sin stock");
        IllegalStateException targetEx = assertThrows(IllegalStateException.class,
                () -> {
                    target.removeItem(target.getItems().getFirst());
                });

        assertEquals(msgEx, targetEx.getMessage());
    }
}
