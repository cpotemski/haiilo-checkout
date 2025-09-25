package com.haiilo.checkout.session;

import com.haiilo.checkout.common.error.CheckoutDomainException;
import com.haiilo.checkout.common.error.CheckoutErrorCode;

/**
 * Raised when a cart request references a session identifier that has not been issued.
 */
public class SessionNotFoundException extends CheckoutDomainException {

    private final String sessionId;

    public SessionNotFoundException(String sessionId) {
        super(CheckoutErrorCode.SESSION_NOT_FOUND, "Session '%s' not found".formatted(sessionId));
        this.sessionId = sessionId;
    }

    public String sessionId() {
        return sessionId;
    }
}
