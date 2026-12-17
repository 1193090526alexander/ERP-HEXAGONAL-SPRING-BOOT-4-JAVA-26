package com.develmer.erp_lite.customer;

import com.develmer.erp_lite.domain.customer.CustomerInfo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CustomerInfo Domain Test")
public class CustomerInfoTest {

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Id Is Null")
    void shouldThrowIllegalArgumentExceptionWhenIdIsNull() {
        final String msgEx = "id is null";
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    new CustomerInfo(null, "Ana", "ana@example.com", "555-1234",
                            "Calle 1", "Bogotá", "110111", "Develmer");
                });

        assertEquals(msgEx, targetEx.getMessage());
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Name Is Empty Or Null")
    void shouldThrowIllegalArgumentExceptionWhenNameIsEmptyOrNull() {
        final String msgEx = "name is null or empty";
        IllegalArgumentException targetExForNull = assertThrows(IllegalArgumentException.class,
                () -> {
                    new CustomerInfo(1L, null, "ana@example.com", "555-1234",
                            "Calle 1", "Bogotá", "110111", "Develmer");
                });
        assertEquals(msgEx, targetExForNull.getMessage());

        IllegalArgumentException targetExForEmpty = assertThrows(IllegalArgumentException.class,
                () -> {
                    new CustomerInfo(1L, "", "ana@example.com", "555-1234",
                            "Calle 1", "Bogotá", "110111", "Develmer");
                });
        assertEquals(msgEx, targetExForEmpty.getMessage());
    }

    @Test
    @DisplayName("should Create Customer Info With All Fields When Data Is Valid")
    void shouldCreateCustomerInfoWithAllFieldsWhenDataIsValid() {
        CustomerInfo target = new CustomerInfo(1L, "Ana", "ana@example.com", "555-1234",
                "Calle 1", "Bogotá", "110111", "Develmer");

        assertEquals(1L, target.id());
        assertEquals("Ana", target.name());
        assertEquals("ana@example.com", target.email());
        assertEquals("555-1234", target.phone());
        assertEquals("Calle 1", target.addres());
        assertEquals("Bogotá", target.city());
        assertEquals("110111", target.zipcode());
        assertEquals("Develmer", target.companyName());
    }

    /*
     * Hoy el constructor no valida el email (el if está vacío): se acepta nulo o vacío.
     * Si agregas la validación, cambia este test para que espere la excepción.
     */
    @Test
    @DisplayName("should Accept Null Or Empty Email Because It Is Not Validated Yet")
    void shouldAcceptNullOrEmptyEmailBecauseItIsNotValidatedYet() {
        CustomerInfo targetWithNullEmail = new CustomerInfo(1L, "Ana", null, "555-1234",
                "Calle 1", "Bogotá", "110111", "Develmer");
        CustomerInfo targetWithEmptyEmail = new CustomerInfo(1L, "Ana", "", "555-1234",
                "Calle 1", "Bogotá", "110111", "Develmer");

        assertNull(targetWithNullEmail.email());
        assertEquals("", targetWithEmptyEmail.email());
    }
}
