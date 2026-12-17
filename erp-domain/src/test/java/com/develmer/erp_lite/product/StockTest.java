package com.develmer.erp_lite.product;

import com.develmer.erp_lite.domain.product.Stock;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Stock Domain Test")
public class StockTest {

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Value Is Null Or Negative")
    void shouldThrowIllegalArgumentExceptionWhenValueIsNullOrNegative() {
        IllegalArgumentException targetExForNull = assertThrows(IllegalArgumentException.class,
                () -> {
                    new Stock(null);
                });
        assertEquals("Stock must not be null", targetExForNull.getMessage());

        IllegalArgumentException targetExForNegative = assertThrows(IllegalArgumentException.class,
                () -> {
                    Stock.of(-1);
                });
        assertEquals("Stock must be >= 0, got: -1", targetExForNegative.getMessage());
    }

    @Test
    @DisplayName("should Create Stock With Value And Zero")
    void shouldCreateStockWithValueAndZero() {
        assertEquals(10, Stock.of(10).value());
        assertEquals(0, Stock.zero().value());
    }

    @Test
    @DisplayName("should Increment And Decrement Stock")
    void shouldIncrementAndDecrementStock() {
        Stock target = Stock.of(10);

        assertEquals(Stock.of(15), target.increment(5));
        assertEquals(Stock.of(7), target.decrement(3));
        assertEquals(Stock.zero(), target.decrement(10));
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Change Quantity Is Zero Or Negative")
    void shouldThrowIllegalArgumentExceptionWhenChangeQuantityIsZeroOrNegative() {
        Stock target = Stock.of(10);
        IllegalArgumentException targetExForIncrement = assertThrows(IllegalArgumentException.class,
                () -> {
                    target.increment(0);
                });
        assertEquals("Stock change quantity must be > 0, got: 0", targetExForIncrement.getMessage());

        IllegalArgumentException targetExForDecrement = assertThrows(IllegalArgumentException.class,
                () -> {
                    target.decrement(-2);
                });
        assertEquals("Stock change quantity must be > 0, got: -2", targetExForDecrement.getMessage());
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Stock Is Insufficient")
    void shouldThrowIllegalArgumentExceptionWhenStockIsInsufficient() {
        final String msgEx = "Insufficient stock: available 5, requested 10";
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    Stock.of(5).decrement(10);
                });

        assertEquals(msgEx, targetEx.getMessage());
    }

    @Test
    @DisplayName("should Check Available Stock")
    void shouldCheckAvailableStock() {
        Stock target = Stock.of(5);

        assertTrue(target.hasAvailable(5));
        assertFalse(target.hasAvailable(6));

        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    target.hasAvailable(-1);
                });
        assertEquals("Required quantity must be >= 0, got: -1", targetEx.getMessage());
    }
}
