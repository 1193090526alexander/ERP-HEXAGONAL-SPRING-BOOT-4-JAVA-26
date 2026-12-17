package com.develmer.erp_lite.shared;

import com.develmer.erp_lite.domain.shared.Money;
import com.develmer.erp_lite.domain.shared.Quantity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Money Domain Test")
public class MoneyTest {

    private static final Currency USD = Currency.getInstance("USD");
    private static final Currency EUR = Currency.getInstance("EUR");

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Amount Is Null")
    void shouldThrowIllegalArgumentExceptionWhenAmountIsNull() {
        final String msgEx = "Money amount must not be null";
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    Money.of((BigDecimal) null, USD);
                });

        assertEquals(msgEx, targetEx.getMessage());
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Currency Is Null")
    void shouldThrowIllegalArgumentExceptionWhenCurrencyIsNull() {
        final String msgEx = "Money currency must not be null";
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    Money.of(BigDecimal.TEN, null);
                });

        assertEquals(msgEx, targetEx.getMessage());
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Amount Is Negative")
    void shouldThrowIllegalArgumentExceptionWhenAmountIsNegative() {
        final String msgEx = "Money amount must be >= 0, got: -1.0";
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    Money.of(-1.0, USD);
                });

        assertEquals(msgEx, targetEx.getMessage());
    }

    @Test
    @DisplayName("should Normalize Amount To Currency Fraction Digits")
    void shouldNormalizeAmountToCurrencyFractionDigits() {
        Money target = Money.of(10.5, USD);

        assertEquals(new BigDecimal("10.50"), target.amount());
        assertEquals(USD, target.currency());
        assertEquals(Money.of(new BigDecimal("10.500"), USD), target);
    }

    @Test
    @DisplayName("should Strip Trailing Zeros When Currency Has No Fraction Digits Defined")
    void shouldStripTrailingZerosWhenCurrencyHasNoFractionDigitsDefined() {
        final Currency noCurrency = Currency.getInstance("XXX");
        Money target = Money.of(new BigDecimal("10.500"), noCurrency);

        assertEquals(new BigDecimal("10.5"), target.amount());
    }

    @Test
    @DisplayName("should Create Zero Money")
    void shouldCreateZeroMoney() {
        Money target = Money.zero(USD);

        assertTrue(target.isZero());
        assertFalse(target.isPositive());
        assertFalse(Money.of(1, USD).isZero());
        assertTrue(Money.of(1, USD).isPositive());
    }

    @Test
    @DisplayName("should Add Money When Currencies Are Equal")
    void shouldAddMoneyWhenCurrenciesAreEqual() {
        Money target = Money.of(10, USD).add(Money.of(5.25, USD));

        assertEquals(Money.of(15.25, USD), target);
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Adding Different Currency Or Null")
    void shouldThrowIllegalArgumentExceptionWhenAddingDifferentCurrencyOrNull() {
        IllegalArgumentException targetExForCurrency = assertThrows(IllegalArgumentException.class,
                () -> {
                    Money.of(10, USD).add(Money.of(5, EUR));
                });
        assertEquals("Currency mismatch: USD vs EUR", targetExForCurrency.getMessage());

        IllegalArgumentException targetExForNull = assertThrows(IllegalArgumentException.class,
                () -> {
                    Money.of(10, USD).add(null);
                });
        assertEquals("Money must not be null", targetExForNull.getMessage());
    }

    @Test
    @DisplayName("should Subtract Money When Result Is Not Negative")
    void shouldSubtractMoneyWhenResultIsNotNegative() {
        Money target = Money.of(10, USD).subtract(Money.of(4, USD));

        assertEquals(Money.of(6, USD), target);
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Subtraction Result Is Negative")
    void shouldThrowIllegalArgumentExceptionWhenSubtractionResultIsNegative() {
        final String msgEx = "Subtraction result cannot be negative: 10.00 - 20.00";
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    Money.of(10, USD).subtract(Money.of(20, USD));
                });

        assertEquals(msgEx, targetEx.getMessage());
    }

    @Test
    @DisplayName("should Multiply Money By Integer And By Quantity")
    void shouldMultiplyMoneyByIntegerAndByQuantity() {
        assertEquals(Money.of(30, USD), Money.of(10, USD).multiply(3));
        assertEquals(Money.of(20, USD), Money.of(10, USD).multiply(Quantity.of(2)));
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Multiplier Is Negative Or Quantity Is Null")
    void shouldThrowIllegalArgumentExceptionWhenMultiplierIsNegativeOrQuantityIsNull() {
        IllegalArgumentException targetExForNegative = assertThrows(IllegalArgumentException.class,
                () -> {
                    Money.of(10, USD).multiply(-1);
                });
        assertEquals("Multiplier must be >= 0, got: -1", targetExForNegative.getMessage());

        IllegalArgumentException targetExForNull = assertThrows(IllegalArgumentException.class,
                () -> {
                    Money.of(10, USD).multiply((Quantity) null);
                });
        assertEquals("Quantity must not be null", targetExForNull.getMessage());
    }

    @Test
    @DisplayName("should Check If It Has Same Currency")
    void shouldCheckIfItHasSameCurrency() {
        Money target = Money.of(10, USD);

        assertTrue(target.hasSameCurrency(Money.of(1, USD)));
        assertFalse(target.hasSameCurrency(Money.of(1, EUR)));
        assertFalse(target.hasSameCurrency(null));
    }
}
