package com.develmer.erp_lite.domain.product;

import com.develmer.erp_lite.domain.common.AggregateRoot;
import com.develmer.erp_lite.domain.product.events.ProductCreated;
import com.develmer.erp_lite.domain.product.events.ProductDeactivated;
import com.develmer.erp_lite.domain.product.events.ProductUpdated;
import com.develmer.erp_lite.domain.product.events.StockChanged;
import com.develmer.erp_lite.domain.shared.AuditInfo;
import com.develmer.erp_lite.domain.shared.Money;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Product aggregate root.
 * <p>
 * Invariants: price &gt; 0, stock &gt;= 0, SKU immutable after creation.
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
public class Product extends AggregateRoot<ProductId> {

    private final ProductId id;
    private final SKU sku;
    private ProductName name;
    private String description;
    private Money price;
    private Stock stock;
    private CategoryReference category;
    private ProductImage image;
    private boolean active;
    private AuditInfo auditInfo;

    Product(ProductId id, SKU sku, ProductName name, String description, Money price, Stock stock,
            CategoryReference category, ProductImage image, boolean active, AuditInfo auditInfo) {
        requireNonNull(id, "Product id");
        requireNonNull(sku, "Product SKU");
        requireNonNull(name, "Product name");
        validatePrice(price);
        requireNonNull(stock, "Product stock");
        requireNonNull(category, "Product category");
        requireNonNull(auditInfo, "Product auditInfo");
        this.id = id;
        this.sku = sku;
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.category = category;
        this.image = image;
        this.active = active;
        this.auditInfo = auditInfo;
    }

    public static Product create(SKU sku, ProductName name, String description, Money price, Stock stock,
                                 CategoryReference category, ProductImage image, String createdBy) {
        Instant now = Instant.now();
        Product product = new Product(ProductId.generate(), sku, name, description, price, stock,
                category, image, true, AuditInfo.create(createdBy, now));
        product.registerEvent(new ProductCreated(product.id, product.sku, product.name, product.price, now));
        return product;
    }

    public void update(ProductName name, String description, Money price,
                       CategoryReference category, ProductImage image) {
        requireNonNull(name, "Product name");
        validatePrice(price);
        requireNonNull(category, "Product category");
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.image = image;
        touch();
        registerEvent(new ProductUpdated(id, auditInfo.updatedAt()));
    }

    public void incrementStock(int quantity, String reason) {
        requireReason(reason);
        int oldStock = stock.value();
        this.stock = stock.increment(quantity);
        touch();
        registerEvent(new StockChanged(id, oldStock, stock.value(), reason, auditInfo.updatedAt()));
    }

    public void decrementStock(int quantity, String reason) {
        requireReason(reason);
        int oldStock = stock.value();
        this.stock = stock.decrement(quantity);
        touch();
        registerEvent(new StockChanged(id, oldStock, stock.value(), reason, auditInfo.updatedAt()));
    }

    public void changePrice(Money newPrice) {
        validatePrice(newPrice);
        this.price = newPrice;
        touch();
        registerEvent(new ProductUpdated(id, auditInfo.updatedAt()));
    }

    public void deactivate() {
        if (!active) {
            return;
        }
        this.active = false;
        touch();
        registerEvent(new ProductDeactivated(id, auditInfo.updatedAt()));
    }

    public void activate() {
        if (active) {
            return;
        }
        this.active = true;
        touch();
        registerEvent(new ProductUpdated(id, auditInfo.updatedAt()));
    }

    public boolean hasAvailableStock(int requiredQuantity) {
        return stock.hasAvailable(requiredQuantity);
    }

    private void touch() {
        this.auditInfo = auditInfo.updateTimestamp();
    }

    private static void validatePrice(Money price) {
        requireNonNull(price, "Product price");
        if (!price.isPositive()) {
            throw new IllegalArgumentException("Product price must be > 0, got: " + price.amount());
        }
    }

    private static void requireReason(String reason) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Stock change reason must not be blank");
        }
    }

    private static void requireNonNull(Object value, String field) {
        if (value == null) {
            throw new IllegalArgumentException(field + " must not be null");
        }
    }
}
