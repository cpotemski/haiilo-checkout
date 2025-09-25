package com.haiilo.checkout.product;

import com.haiilo.checkout.common.error.CheckoutDomainException;
import com.haiilo.checkout.common.error.CheckoutErrorCode;

public class UnknownProductException extends CheckoutDomainException {

    public UnknownProductException(String sku) {
        super(CheckoutErrorCode.UNKNOWN_PRODUCT, "Unknown product with SKU '%s'".formatted(sku));
    }
}
