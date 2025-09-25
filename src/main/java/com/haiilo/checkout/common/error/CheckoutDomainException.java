package com.haiilo.checkout.common.error;

/**
 * Shared base class for domain-level errors so the API layer can translate them uniformly.
 */
public abstract class CheckoutDomainException extends RuntimeException {

    private final CheckoutErrorCode errorCode;

    protected CheckoutDomainException(CheckoutErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public CheckoutErrorCode errorCode() {
        return errorCode;
    }

    public String code() {
        return errorCode.code();
    }
}
