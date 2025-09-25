package com.haiilo.checkout.common.error;

/**
 * Indicates that a quantity or delta broke the domain's quantity constraints.
 */
public class InvalidQuantityException extends CheckoutDomainException {

    public InvalidQuantityException(int quantity) {
        super(CheckoutErrorCode.INVALID_QUANTITY, "Quantity must be greater than zero but was %d".formatted(quantity));
    }
}
