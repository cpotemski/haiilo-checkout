package com.haiilo.checkout.session;

import org.springframework.http.HttpStatus;

/**
 * Raised when a cart request references a session identifier that has not been issued.
 */
public class SessionNotFoundException extends RuntimeException {

    private final String sessionId;

    public SessionNotFoundException(String sessionId) {
        super("Session '%s' not found".formatted(sessionId));
        this.sessionId = sessionId;
    }

    public HttpStatus status() {
        return HttpStatus.UNAUTHORIZED;
    }

    public String sessionId() {
        return sessionId;
    }
}
