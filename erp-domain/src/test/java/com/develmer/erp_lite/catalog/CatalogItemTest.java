package com.develmer.erp_lite.catalog;

import com.develmer.erp_lite.domain.catalog.CatalogItem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;


import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CatalogItem Domain Test")
public class CatalogItemTest {

    @Test
    @DisplayName("should Throw Illegal Argument Exception WhenCatalog Type Is Blank Or Null")
    void shouldThrowIllegalArgumentExceptionWhenCatalogTypeIsBlankOrNull() {
        final String msgEx = "code cannot be null or empty";
        IllegalArgumentException targeExForNull = assertThrows(IllegalArgumentException.class,
                () -> {
                    new CatalogItem(
                            UUID.randomUUID().toString(),
                            null,
                            "some value",
                            "this product es a test",
                            1,
                            Map.of("vale display", "test")
                            );
                });

        assertEquals(msgEx,  targeExForNull.getMessage());

        IllegalArgumentException targeExForEmpty = assertThrows(IllegalArgumentException.class,
                () -> {
                    new CatalogItem(
                            UUID.randomUUID().toString(),
                            "",
                            "some value",
                            "this product es a test",
                            1,
                            Map.of("vale display", "test")
                    );
                });
        assertEquals(msgEx,  targeExForEmpty.getMessage());
    }

    @Test
    @DisplayName("should Create Catalog Item With All Fields When Data Is Valid")
    void shouldCreateCatalogItemWithAllFieldsWhenDataIsValid() {
        final String id = UUID.randomUUID().toString();
        CatalogItem target = new CatalogItem(
                id,
                "ELECTRONICS",
                "Electronics",
                "this product es a test",
                1,
                Map.of("vale display", "test")
        );

        assertEquals(id, target.getId());
        assertEquals("ELECTRONICS", target.getCode());
        assertEquals("Electronics", target.getValue());
        assertEquals("this product es a test", target.getDescription());
        assertEquals(1, target.getDisplayOrder());
        assertEquals(Map.of("vale display", "test"), target.getMetadata());
        assertTrue(target.isActive());
    }

    @Test
    @DisplayName("should Use Empty Metadata When Metadata Is Null")
    void shouldUseEmptyMetadataWhenMetadataIsNull() {
        CatalogItem target = new CatalogItem(
                UUID.randomUUID().toString(),
                "ELECTRONICS",
                "Electronics",
                "this product es a test",
                1,
                null
        );

        assertNotNull(target.getMetadata());
        assertTrue(target.getMetadata().isEmpty());
    }

    @Test
    @DisplayName("should Copy Metadata So External Changes Do Not Affect Catalog Item")
    void shouldCopyMetadataSoExternalChangesDoNotAffectCatalogItem() {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("vale display", "test");

        CatalogItem target = new CatalogItem(
                UUID.randomUUID().toString(),
                "ELECTRONICS",
                "Electronics",
                "this product es a test",
                1,
                metadata
        );
        metadata.put("new key", "new value");

        assertFalse(target.hasMetadata("new key"));
        assertThrows(UnsupportedOperationException.class,
                () -> {
                    target.getMetadata().put("other key", "other value");
                });
    }

    @Test
    @DisplayName("should Turn Off And Turn On Status")
    void shouldTurnOffAndTurnOnStatus() {
        CatalogItem target = new CatalogItem(
                UUID.randomUUID().toString(),
                "ELECTRONICS",
                "Electronics",
                "this product es a test",
                1,
                Map.of("vale display", "test")
        );

        target.turnOffStatus();
        assertFalse(target.isActive());

        target.turnOnStatus();
        assertTrue(target.isActive());
    }

    @Test
    @DisplayName("should Return Metadata Value When Key Exists And Null When Key Does Not Exist")
    void shouldReturnMetadataValueWhenKeyExistsAndNullWhenKeyDoesNotExist() {
        CatalogItem target = new CatalogItem(
                UUID.randomUUID().toString(),
                "ELECTRONICS",
                "Electronics",
                "this product es a test",
                1,
                Map.of("vale display", "test")
        );

        assertEquals("test", target.getMetadata("vale display"));
        assertNull(target.getMetadata("missing key"));
    }

    @Test
    @DisplayName("should Return True When Has Metadata Key And False When Not")
    void shouldReturnTrueWhenHasMetadataKeyAndFalseWhenNot() {
        CatalogItem target = new CatalogItem(
                UUID.randomUUID().toString(),
                "ELECTRONICS",
                "Electronics",
                "this product es a test",
                1,
                Map.of("vale display", "test")
        );

        assertTrue(target.hasMetadata("vale display"));
        assertFalse(target.hasMetadata("missing key"));
    }
}
