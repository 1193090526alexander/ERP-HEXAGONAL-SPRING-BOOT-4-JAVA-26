package com.develmer.erp_lite.domain.order;

import com.develmer.erp_lite.domain.common.Entity;
import com.develmer.erp_lite.domain.product.Product;
import com.develmer.erp_lite.domain.product.ProductId;
import com.develmer.erp_lite.domain.shared.Money;
import com.develmer.erp_lite.domain.shared.Quantity;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Order line. Product name and unit price are snapshots taken at creation time;
 * subtotal is always quantity * unitPrice. Immutable.
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class OrderItem extends Entity<OrderItemId> {

    private final OrderItemId id;
    private final ProductId productReference;
    private final String productName;
    private final Quantity quantity;
    private final Money unitPrice;
    private final Money subtotal;

    /**
     * Creates an item snapshotting the product's current name and price.
     * This is the only way to build an item, so its invariants are checked here.
     */
    public static OrderItem from(Product product, Quantity quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Product must not be null");
        }
        if (quantity == null) {
            throw new IllegalArgumentException("Quantity must not be null");
        }
        if (!product.isActive()) {
            throw new IllegalArgumentException("Cannot order inactive product: " + product.getSku().value());
        }
        Money unitPrice = product.getPrice();
        if (unitPrice == null || !unitPrice.isPositive()) {
            throw new IllegalArgumentException("OrderItem unitPrice must be > 0");
        }
        String productName = product.getName().value();
        if (productName.isBlank()) {
            throw new IllegalArgumentException("OrderItem productName must not be blank");
        }
        return new OrderItem(OrderItemId.generate(), product.getId(), productName, quantity,
                unitPrice, unitPrice.multiply(quantity));
    }

    public Money calculateSubtotal() {
        return unitPrice.multiply(quantity);
    }
}
