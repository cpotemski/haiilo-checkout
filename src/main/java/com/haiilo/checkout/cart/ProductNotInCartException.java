package com.haiilo.checkout.cart;

import org.springframework.http.HttpStatus;

/**
 * Raised when attempting to mutate a cart line that does not exist in the session cart.
 */
public class ProductNotInCartException extends RuntimeException {

    private final String sku;

    public ProductNotInCartException(String sku) {
        super("Product '%s' is not present in the cart".formatted(sku));
        this.sku = sku;
    }

    public String sku() {
        return sku;
    }

    public HttpStatus status() {
        return HttpStatus.NOT_FOUND;
    }
}
