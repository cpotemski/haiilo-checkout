package com.haiilo.checkout.common.error;

import org.springframework.http.HttpStatus;

/**
 * Enumeration of domain error codes exposed through the API layer.
 */
public enum CheckoutErrorCode {

    UNKNOWN_PRODUCT("UNKNOWN_PRODUCT", HttpStatus.NOT_FOUND),
    SESSION_NOT_FOUND("SESSION_NOT_FOUND", HttpStatus.UNAUTHORIZED),
    INVALID_QUANTITY("INVALID_QUANTITY", HttpStatus.BAD_REQUEST),
    SKU_REQUIRED("SKU_REQUIRED", HttpStatus.BAD_REQUEST);

    private final String code;
    private final HttpStatus status;

    CheckoutErrorCode(String code, HttpStatus status) {
        this.code = code;
        this.status = status;
    }

    public String code() {
        return code;
    }

    public HttpStatus status() {
        return status;
    }
}
