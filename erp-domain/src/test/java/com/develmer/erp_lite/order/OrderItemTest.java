package com.develmer.erp_lite.order;

import com.develmer.erp_lite.domain.order.OrderItem;
import com.develmer.erp_lite.domain.product.CategoryReference;
import com.develmer.erp_lite.domain.product.Product;
import com.develmer.erp_lite.domain.product.ProductName;
import com.develmer.erp_lite.domain.product.SKU;
import com.develmer.erp_lite.domain.product.Stock;
import com.develmer.erp_lite.domain.shared.Money;
import com.develmer.erp_lite.domain.shared.Quantity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Currency;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("OrderItem Domain Test")
public class OrderItemTest {

    private static final Currency USD = Currency.getInstance("USD");

    private Product newProduct() {
        return Product.create(
                SKU.of("TEC-001"),
                ProductName.of("Teclado"),
                "Teclado mecánico",
                Money.of(50, USD),
                Stock.of(10),
                CategoryReference.of("cat-electronics"),
                null,
                "admin"
        );
    }

    @Test
    @DisplayName("should Create Order Item Taking A Snapshot Of The Product")
    void shouldCreateOrderItemTakingASnapshotOfTheProduct() {
        Product product = newProduct();
        OrderItem target = OrderItem.from(product, Quantity.of(2));

        assertNotNull(target.getId());
        assertEquals(product.getId(), target.getProductReference());
        assertEquals("Teclado", target.getProductName());
        assertEquals(Quantity.of(2), target.getQuantity());
        assertEquals(Money.of(50, USD), target.getUnitPrice());
        assertEquals(Money.of(100, USD), target.getSubtotal());
        assertEquals(Money.of(100, USD), target.calculateSubtotal());

        product.changePrice(Money.of(70, USD));
        assertEquals(Money.of(50, USD), target.getUnitPrice());
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Product Or Quantity Is Null")
    void shouldThrowIllegalArgumentExceptionWhenProductOrQuantityIsNull() {
        IllegalArgumentException targetExForProduct = assertThrows(IllegalArgumentException.class,
                () -> {
                    OrderItem.from(null, Quantity.of(2));
                });
        assertEquals("Product must not be null", targetExForProduct.getMessage());

        IllegalArgumentException targetExForQuantity = assertThrows(IllegalArgumentException.class,
                () -> {
                    OrderItem.from(newProduct(), null);
                });
        assertEquals("Quantity must not be null", targetExForQuantity.getMessage());
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Product Is Inactive")
    void shouldThrowIllegalArgumentExceptionWhenProductIsInactive() {
        final String msgEx = "Cannot order inactive product: TEC-001";
        Product product = newProduct();
        product.deactivate();
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    OrderItem.from(product, Quantity.of(2));
                });

        assertEquals(msgEx, targetEx.getMessage());
    }

    /*
     * Un Product real nunca tiene precio nulo o cero ni nombre vacío (Product y ProductName
     * ya lo impiden). Estas validaciones defensivas solo se alcanzan con un Product simulado.
     */
    @Test
    @DisplayName("should Throw Illegal Argument Exception When Unit Price Is Null Or Not Positive")
    void shouldThrowIllegalArgumentExceptionWhenUnitPriceIsNullOrNotPositive() {
        final String msgEx = "OrderItem unitPrice must be > 0";
        Product product = mock(Product.class);
        when(product.isActive()).thenReturn(true);

        when(product.getPrice()).thenReturn(null);
        IllegalArgumentException targetExForNull = assertThrows(IllegalArgumentException.class,
                () -> {
                    OrderItem.from(product, Quantity.of(2));
                });
        assertEquals(msgEx, targetExForNull.getMessage());

        when(product.getPrice()).thenReturn(Money.zero(USD));
        IllegalArgumentException targetExForZero = assertThrows(IllegalArgumentException.class,
                () -> {
                    OrderItem.from(product, Quantity.of(2));
                });
        assertEquals(msgEx, targetExForZero.getMessage());
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Product Name Is Blank")
    void shouldThrowIllegalArgumentExceptionWhenProductNameIsBlank() {
        final String msgEx = "OrderItem productName must not be blank";
        ProductName blankName = mock(ProductName.class);
        when(blankName.value()).thenReturn("   ");
        Product product = mock(Product.class);
        when(product.isActive()).thenReturn(true);
        when(product.getPrice()).thenReturn(Money.of(50, USD));
        when(product.getName()).thenReturn(blankName);

        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    OrderItem.from(product, Quantity.of(2));
                });

        assertEquals(msgEx, targetEx.getMessage());
    }
}
