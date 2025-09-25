package com.haiilo.checkout.common.error;

/**
 * Raised when the domain receives a request referencing an absent or blank SKU.
 */
public class SkuRequiredException extends CheckoutDomainException {

    public SkuRequiredException() {
        super(CheckoutErrorCode.SKU_REQUIRED, "SKU must not be blank");
    }
}
