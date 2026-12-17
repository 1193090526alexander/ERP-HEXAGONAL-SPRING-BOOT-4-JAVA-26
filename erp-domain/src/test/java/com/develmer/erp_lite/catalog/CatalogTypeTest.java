package com.develmer.erp_lite.catalog;

import com.develmer.erp_lite.domain.catalog.CatalogType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CatalogType Domain Test")
public class CatalogTypeTest {

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Code Is Blank Or Null")
    void shouldThrowIllegalArgumentExceptionWhenCodeIsBlankOrNull() {
        final String msgEx = "Catalog type code cannot be null or empty";
        IllegalArgumentException targetExForNull = assertThrows(IllegalArgumentException.class,
                () -> {
                    CatalogType.fromCode(null);
                });
        assertEquals(msgEx, targetExForNull.getMessage());

        IllegalArgumentException targetExForBlank = assertThrows(IllegalArgumentException.class,
                () -> {
                    CatalogType.fromCode("   ");
                });
        assertEquals(msgEx, targetExForBlank.getMessage());
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Code Is Invalid")
    void shouldThrowIllegalArgumentExceptionWhenCodeIsInvalid() {
        final String msgEx = "Invalid catalog type code: 'UNKNOWN'. "
                + "Valid values are: PRODUCT_CATEGORIES, ORDER_STATUSES, "
                + "PAYMENT_METHODS, SHIPPING_METHODS, COUNTRIES, CURRENCIES";
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    CatalogType.fromCode("UNKNOWN");
                });

        assertEquals(msgEx, targetEx.getMessage());
    }

    @Test
    @DisplayName("should Return Catalog Type When Code Is Valid")
    void shouldReturnCatalogTypeWhenCodeIsValid() {
        for (CatalogType type : CatalogType.values()) {
            assertEquals(type, CatalogType.fromCode(type.getCode()));
        }
        assertEquals("Product Categories", CatalogType.PRODUCT_CATEGORIES.getDisplayName());
    }

    @Test
    @DisplayName("should Return True When Code Is Valid And False When Not")
    void shouldReturnTrueWhenCodeIsValidAndFalseWhenNot() {
        assertTrue(CatalogType.isValid("CURRENCIES"));
        assertFalse(CatalogType.isValid("currencies"));
        assertFalse(CatalogType.isValid(null));
    }
}
