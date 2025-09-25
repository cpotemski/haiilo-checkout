package com.haiilo.checkout.cart;

import com.haiilo.checkout.common.error.InvalidQuantityException;
import com.haiilo.checkout.common.error.SkuRequiredException;

/**
 * Immutable value describing a single line in a cart for a given SKU.
 */
public record CartLine(String sku, int quantity) {

    public CartLine(String sku, int quantity) {
        this.sku = validateSku(sku);
        this.quantity = validateQuantity(quantity);
    }

    private String validateSku(String sku) {
        if (sku == null || sku.isBlank()) {
            throw new SkuRequiredException();
        }
        return sku;
    }

    private int validateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new InvalidQuantityException(quantity);
        }
        return quantity;
    }

    CartLine incrementedBy(int delta) {
        if (delta <= 0) {
            throw new InvalidQuantityException(delta);
        }
        return new CartLine(sku, quantity + delta);
    }

}
