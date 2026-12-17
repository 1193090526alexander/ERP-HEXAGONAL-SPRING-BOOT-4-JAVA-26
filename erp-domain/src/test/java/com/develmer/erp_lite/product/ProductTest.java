package com.develmer.erp_lite.product;

import com.develmer.erp_lite.domain.common.DomainEvent;
import com.develmer.erp_lite.domain.product.CategoryReference;
import com.develmer.erp_lite.domain.product.Product;
import com.develmer.erp_lite.domain.product.ProductImage;
import com.develmer.erp_lite.domain.product.ProductName;
import com.develmer.erp_lite.domain.product.SKU;
import com.develmer.erp_lite.domain.product.Stock;
import com.develmer.erp_lite.domain.product.events.ProductCreated;
import com.develmer.erp_lite.domain.product.events.ProductDeactivated;
import com.develmer.erp_lite.domain.product.events.ProductUpdated;
import com.develmer.erp_lite.domain.product.events.StockChanged;
import com.develmer.erp_lite.domain.shared.Money;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Currency;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Product Domain Test")
public class ProductTest {

    private static final Currency USD = Currency.getInstance("USD");

    private Product newProduct() {
        Product product = Product.create(
                SKU.of("TEC-001"),
                ProductName.of("Teclado"),
                "Teclado mecánico",
                Money.of(50, USD),
                Stock.of(10),
                CategoryReference.of("cat-electronics"),
                ProductImage.of("https://cdn.com/teclado.png"),
                "admin"
        );
        product.clearDomainEvents();
        return product;
    }

    @Test
    @DisplayName("should Create Product With All Fields And Product Created Event")
    void shouldCreateProductWithAllFieldsAndProductCreatedEvent() {
        Product target = Product.create(
                SKU.of("TEC-001"),
                ProductName.of("Teclado"),
                "Teclado mecánico",
                Money.of(50, USD),
                Stock.of(10),
                CategoryReference.of("cat-electronics"),
                ProductImage.of("https://cdn.com/teclado.png"),
                "admin"
        );

        assertNotNull(target.getId());
        assertEquals(SKU.of("TEC-001"), target.getSku());
        assertEquals(ProductName.of("Teclado"), target.getName());
        assertEquals("Teclado mecánico", target.getDescription());
        assertEquals(Money.of(50, USD), target.getPrice());
        assertEquals(Stock.of(10), target.getStock());
        assertEquals(CategoryReference.of("cat-electronics"), target.getCategory());
        assertEquals(ProductImage.of("https://cdn.com/teclado.png"), target.getImage());
        assertTrue(target.isActive());
        assertEquals("admin", target.getAuditInfo().createdBy());

        List<DomainEvent> events = target.pullDomainEvents();
        assertEquals(1, events.size());
        ProductCreated event = assertInstanceOf(ProductCreated.class, events.getFirst());
        assertEquals(target.getId(), event.productId());
        assertEquals(target.getSku(), event.sku());
        assertEquals(target.getName(), event.name());
        assertEquals(target.getPrice(), event.price());
        assertEquals(target.getAuditInfo().createdAt(), event.timestamp());
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Required Fields Are Null")
    void shouldThrowIllegalArgumentExceptionWhenRequiredFieldsAreNull() {
        IllegalArgumentException targetExForSku = assertThrows(IllegalArgumentException.class,
                () -> {
                    Product.create(null, ProductName.of("Teclado"), "desc", Money.of(50, USD),
                            Stock.of(10), CategoryReference.of("cat-electronics"), null, "admin");
                });
        assertEquals("Product SKU must not be null", targetExForSku.getMessage());

        IllegalArgumentException targetExForName = assertThrows(IllegalArgumentException.class,
                () -> {
                    Product.create(SKU.of("TEC-001"), null, "desc", Money.of(50, USD),
                            Stock.of(10), CategoryReference.of("cat-electronics"), null, "admin");
                });
        assertEquals("Product name must not be null", targetExForName.getMessage());

        IllegalArgumentException targetExForStock = assertThrows(IllegalArgumentException.class,
                () -> {
                    Product.create(SKU.of("TEC-001"), ProductName.of("Teclado"), "desc", Money.of(50, USD),
                            null, CategoryReference.of("cat-electronics"), null, "admin");
                });
        assertEquals("Product stock must not be null", targetExForStock.getMessage());

        IllegalArgumentException targetExForCategory = assertThrows(IllegalArgumentException.class,
                () -> {
                    Product.create(SKU.of("TEC-001"), ProductName.of("Teclado"), "desc", Money.of(50, USD),
                            Stock.of(10), null, null, "admin");
                });
        assertEquals("Product category must not be null", targetExForCategory.getMessage());
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Price Is Null Or Not Positive")
    void shouldThrowIllegalArgumentExceptionWhenPriceIsNullOrNotPositive() {
        IllegalArgumentException targetExForNull = assertThrows(IllegalArgumentException.class,
                () -> {
                    Product.create(SKU.of("TEC-001"), ProductName.of("Teclado"), "desc", null,
                            Stock.of(10), CategoryReference.of("cat-electronics"), null, "admin");
                });
        assertEquals("Product price must not be null", targetExForNull.getMessage());

        IllegalArgumentException targetExForZero = assertThrows(IllegalArgumentException.class,
                () -> {
                    Product.create(SKU.of("TEC-001"), ProductName.of("Teclado"), "desc", Money.zero(USD),
                            Stock.of(10), CategoryReference.of("cat-electronics"), null, "admin");
                });
        assertEquals("Product price must be > 0, got: 0.00", targetExForZero.getMessage());
    }

    @Test
    @DisplayName("should Update Product And Register Product Updated Event")
    void shouldUpdateProductAndRegisterProductUpdatedEvent() {
        Product target = newProduct();

        target.update(ProductName.of("Teclado Pro"), "Nueva descripción", Money.of(80, USD),
                CategoryReference.of("cat-gaming"), null);

        assertEquals(ProductName.of("Teclado Pro"), target.getName());
        assertEquals("Nueva descripción", target.getDescription());
        assertEquals(Money.of(80, USD), target.getPrice());
        assertEquals(CategoryReference.of("cat-gaming"), target.getCategory());
        assertNull(target.getImage());

        ProductUpdated event = assertInstanceOf(ProductUpdated.class, target.pullDomainEvents().getFirst());
        assertEquals(target.getId(), event.productId());
        assertEquals(target.getAuditInfo().updatedAt(), event.timestamp());
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Update Data Is Invalid")
    void shouldThrowIllegalArgumentExceptionWhenUpdateDataIsInvalid() {
        Product target = newProduct();

        IllegalArgumentException targetExForName = assertThrows(IllegalArgumentException.class,
                () -> {
                    target.update(null, "desc", Money.of(80, USD), CategoryReference.of("cat-gaming"), null);
                });
        assertEquals("Product name must not be null", targetExForName.getMessage());

        IllegalArgumentException targetExForPrice = assertThrows(IllegalArgumentException.class,
                () -> {
                    target.update(ProductName.of("Teclado"), "desc", null, CategoryReference.of("cat-gaming"), null);
                });
        assertEquals("Product price must not be null", targetExForPrice.getMessage());

        IllegalArgumentException targetExForCategory = assertThrows(IllegalArgumentException.class,
                () -> {
                    target.update(ProductName.of("Teclado"), "desc", Money.of(80, USD), null, null);
                });
        assertEquals("Product category must not be null", targetExForCategory.getMessage());
        assertTrue(target.getDomainEvents().isEmpty());
    }

    @Test
    @DisplayName("should Increment Stock And Register Stock Changed Event")
    void shouldIncrementStockAndRegisterStockChangedEvent() {
        Product target = newProduct();

        target.incrementStock(5, "compra a proveedor");

        assertEquals(Stock.of(15), target.getStock());
        StockChanged event = assertInstanceOf(StockChanged.class, target.pullDomainEvents().getFirst());
        assertEquals(target.getId(), event.productId());
        assertEquals(10, event.oldStock());
        assertEquals(15, event.newStock());
        assertEquals("compra a proveedor", event.reason());
        assertEquals(target.getAuditInfo().updatedAt(), event.timestamp());
    }

    @Test
    @DisplayName("should Decrement Stock And Register Stock Changed Event")
    void shouldDecrementStockAndRegisterStockChangedEvent() {
        Product target = newProduct();

        target.decrementStock(3, "orden ORD-2026-001");

        assertEquals(Stock.of(7), target.getStock());
        StockChanged event = assertInstanceOf(StockChanged.class, target.pullDomainEvents().getFirst());
        assertEquals(10, event.oldStock());
        assertEquals(7, event.newStock());
    }

    @Test
    @DisplayName("should Throw Illegal Argument Exception When Stock Change Reason Is Blank Or Null")
    void shouldThrowIllegalArgumentExceptionWhenStockChangeReasonIsBlankOrNull() {
        final String msgEx = "Stock change reason must not be blank";
        Product target = newProduct();

        IllegalArgumentException targetExForNull = assertThrows(IllegalArgumentException.class,
                () -> {
                    target.incrementStock(5, null);
                });
        assertEquals(msgEx, targetExForNull.getMessage());

        IllegalArgumentException targetExForBlank = assertThrows(IllegalArgumentException.class,
                () -> {
                    target.decrementStock(5, "   ");
                });
        assertEquals(msgEx, targetExForBlank.getMessage());
        assertEquals(Stock.of(10), target.getStock());
    }

    @Test
    @DisplayName("should Change Price And Register Product Updated Event")
    void shouldChangePriceAndRegisterProductUpdatedEvent() {
        Product target = newProduct();

        target.changePrice(Money.of(65, USD));

        assertEquals(Money.of(65, USD), target.getPrice());
        assertInstanceOf(ProductUpdated.class, target.pullDomainEvents().getFirst());

        IllegalArgumentException targetEx = assertThrows(IllegalArgumentException.class,
                () -> {
                    target.changePrice(Money.zero(USD));
                });
        assertEquals("Product price must be > 0, got: 0.00", targetEx.getMessage());
    }

    @Test
    @DisplayName("should Deactivate Product Only Once")
    void shouldDeactivateProductOnlyOnce() {
        Product target = newProduct();

        target.deactivate();
        target.deactivate();

        assertFalse(target.isActive());
        List<DomainEvent> events = target.pullDomainEvents();
        assertEquals(1, events.size());
        ProductDeactivated event = assertInstanceOf(ProductDeactivated.class, events.getFirst());
        assertEquals(target.getId(), event.productId());
        assertEquals(target.getAuditInfo().updatedAt(), event.timestamp());
    }

    @Test
    @DisplayName("should Activate Product Only When It Is Inactive")
    void shouldActivateProductOnlyWhenItIsInactive() {
        Product target = newProduct();

        target.activate();
        assertTrue(target.getDomainEvents().isEmpty());

        target.deactivate();
        target.clearDomainEvents();
        target.activate();

        assertTrue(target.isActive());
        assertInstanceOf(ProductUpdated.class, target.pullDomainEvents().getFirst());
    }

    @Test
    @DisplayName("should Check Available Stock")
    void shouldCheckAvailableStock() {
        Product target = newProduct();

        assertTrue(target.hasAvailableStock(10));
        assertFalse(target.hasAvailableStock(11));
    }
}
