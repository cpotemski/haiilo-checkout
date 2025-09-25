package com.haiilo.checkout.cart;

import com.haiilo.checkout.common.error.InvalidQuantityException;
import com.haiilo.checkout.common.error.SkuRequiredException;

import static com.haiilo.checkout.common.validation.Preconditions.requireGreaterZero;
import static com.haiilo.checkout.common.validation.Preconditions.requireHasText;

/**
 * Immutable value describing a single line in a cart for a given SKU.
 */
public record CartLine(String sku, int quantity) {

    public CartLine(String sku, int quantity) {
        this.sku = requireHasText(sku, SkuRequiredException::new);
        this.quantity = requireGreaterZero(quantity, () -> new InvalidQuantityException(quantity));
    }

    CartLine incrementedBy(int delta) {
        requireGreaterZero(delta, () -> new InvalidQuantityException(delta));
        return new CartLine(sku, quantity + delta);
    }

}
