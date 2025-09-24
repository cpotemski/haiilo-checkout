package com.haiilo.checkout.cart;

import java.util.Objects;

/**
 * Immutable value describing a single line in a cart for a given SKU.
 */
public record CartLine(String sku, int quantity) {

    public CartLine(String sku, int quantity) {
        this.sku = validateSku(sku);
        this.quantity = validateQuantity(quantity);
    }

    private String validateSku(String sku) {
        Objects.requireNonNull(sku, "sku");
        if (sku.isBlank()) {
            throw new IllegalArgumentException("SKU must not be blank");
        }
        return sku;
    }

    private int validateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        return quantity;
    }

    CartLine incrementedBy(int delta) {
        if (delta <= 0) {
            throw new IllegalArgumentException("Delta quantity must be greater than zero");
        }
        return new CartLine(sku, quantity + delta);
    }

}
