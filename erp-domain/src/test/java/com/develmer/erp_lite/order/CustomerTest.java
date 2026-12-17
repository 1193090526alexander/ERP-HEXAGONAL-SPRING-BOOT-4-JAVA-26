package com.develmer.erp_lite.order;

import com.develmer.erp_lite.domain.order.Customer;
import com.develmer.erp_lite.domain.shared.CustomerId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Customer Domain Test")
public class CustomerTest {

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Customer Id Is Null")
    void shouldThrowIllegalArgumentExceptionWhenCustomerIdIsNull() {
        final String msgEx = "Customer customerId must not be null";
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    Customer.of(null, "Ana");
                });

        assertEquals(msgEx, targetEx.getMessage());
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Customer Name Is Blank Or Null")
    void shouldThrowIllegalArgumentExceptionWhenCustomerNameIsBlankOrNull() {
        final String msgEx = "Customer customerName must not be blank";
        IllegalArgumentException targetExForNull = assertThrows(IllegalArgumentException.class,
                () -> {
                    Customer.of(CustomerId.of(1L), null);
                });
        assertEquals(msgEx, targetExForNull.getMessage());

        IllegalArgumentException targetExForBlank = assertThrows(IllegalArgumentException.class,
                () -> {
                    Customer.of(CustomerId.of(1L), "   ");
                });
        assertEquals(msgEx, targetExForBlank.getMessage());
    }

    @Test
    @DisplayName("should Create Customer When Data Is Valid")
    void shouldCreateCustomerWhenDataIsValid() {
        Customer target = Customer.of(CustomerId.of(1L), "Ana");

        assertEquals(CustomerId.of(1L), target.customerId());
        assertEquals("Ana", target.customerName());
    }
}
