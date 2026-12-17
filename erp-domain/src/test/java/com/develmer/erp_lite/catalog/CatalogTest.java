package com.develmer.erp_lite.catalog;

import com.develmer.erp_lite.domain.catalog.Catalog;
import com.develmer.erp_lite.domain.catalog.CatalogItem;
import com.develmer.erp_lite.domain.catalog.CatalogType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Catalog Domain Test")
public class CatalogTest {

    private CatalogItem newItem(String code) {
        return new CatalogItem(
                UUID.randomUUID().toString(),
                code,
                "some value",
                "this product es a test",
                1,
                Map.of("vale display", "test")
        );
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Catalog Type Is Null")
    void shouldThrowIllegalArgumentExceptionWhenCatalogTypeIsNull() {
        final String msgEx = "catalogType cannot be null";
        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    new Catalog(
                            UUID.randomUUID().toString(),
                            null,
                            "Categories",
                            "Product categories",
                            List.of(newItem("ELECTRONICS")),
                            true
                    );
                });

        assertEquals(msgEx, targetEx.getMessage());
    }

    @Test
    @DisplayName("should Create Catalog With All Fields When Data Is Valid")
    void shouldCreateCatalogWithAllFieldsWhenDataIsValid() {
        final String id = UUID.randomUUID().toString();
        CatalogItem item = newItem("ELECTRONICS");
        Catalog target = new Catalog(
                id,
                CatalogType.PRODUCT_CATEGORIES,
                "Categories",
                "Product categories",
                List.of(item),
                true
        );

        assertEquals(id, target.getId());
        assertEquals(CatalogType.PRODUCT_CATEGORIES, target.getCatalogType());
        assertEquals("Categories", target.getName());
        assertEquals("Product categories", target.getDescription());
        assertEquals(List.of(item), target.getItems());
        assertTrue(target.isActive());
    }

    @Test
    @DisplayName("should Use Empty Items When Items Are Null")
    void shouldUseEmptyItemsWhenItemsAreNull() {
        Catalog target = new Catalog(
                UUID.randomUUID().toString(),
                CatalogType.COUNTRIES,
                "Countries",
                "Country list",
                null,
                false
        );

        assertTrue(target.findAllItems().isEmpty());
        assertFalse(target.isActive());
    }

    @Test
    @DisplayName("should Copy Items So External Changes Do Not Affect Catalog")
    void shouldCopyItemsSoExternalChangesDoNotAffectCatalog() {
        List<CatalogItem> items = new ArrayList<>();
        items.add(newItem("ELECTRONICS"));
        Catalog target = new Catalog(
                UUID.randomUUID().toString(),
                CatalogType.PRODUCT_CATEGORIES,
                "Categories",
                "Product categories",
                items,
                true
        );
        items.add(newItem("TOYS"));

        assertEquals(1, target.findAllItems().size());
        assertThrows(UnsupportedOperationException.class,
                () -> {
                    target.findAllItems().add(newItem("BOOKS"));
                });
    }

    @Test
    @DisplayName("should Find Item By Code And Check If It Contains Item")
    void shouldFindItemByCodeAndCheckIfItContainsItem() {
        CatalogItem electronics = newItem("ELECTRONICS");
        Catalog target = new Catalog(
                UUID.randomUUID().toString(),
                CatalogType.PRODUCT_CATEGORIES,
                "Categories",
                "Product categories",
                List.of(electronics, newItem("TOYS")),
                true
        );

        assertEquals(electronics, target.findItemByCode("ELECTRONICS").orElseThrow());
        assertTrue(target.findItemByCode("BOOKS").isEmpty());
        assertTrue(target.containsItem("TOYS"));
        assertFalse(target.containsItem("BOOKS"));
    }

    @Test
    @DisplayName("should Find Only Active Items")
    void shouldFindOnlyActiveItems() {
        CatalogItem active = newItem("ELECTRONICS");
        CatalogItem inactive = newItem("TOYS");
        inactive.turnOffStatus();
        Catalog target = new Catalog(
                UUID.randomUUID().toString(),
                CatalogType.PRODUCT_CATEGORIES,
                "Categories",
                "Product categories",
                List.of(active, inactive),
                true
        );

        assertEquals(List.of(active), target.findItemsActive());
        assertEquals(List.of(active, inactive), target.findAllItems());
    }
}
