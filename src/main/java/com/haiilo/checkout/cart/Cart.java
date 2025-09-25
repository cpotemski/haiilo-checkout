package com.haiilo.checkout.cart;

import com.haiilo.checkout.common.error.SkuRequiredException;
import lombok.Getter;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Represents the mutable state of a session cart. Mutation methods are package-private so that
 * only components within the cart package can change the aggregation.
 */
public class Cart {

    @Getter
    private final String sessionId;
    private final Map<String, CartLine> lines = new LinkedHashMap<>();

    Cart(String sessionId) {
        this.sessionId = validateSessionId(sessionId);
    }

    private String validateSessionId(String sessionId) {
        Objects.requireNonNull(sessionId, "sessionId");
        if (sessionId.isBlank()) {
            throw new IllegalArgumentException("Session id must not be blank");
        }
        return sessionId;
    }

    synchronized void addItem(String sku, int quantity) {
        requireSku(sku);
        lines.merge(sku,
                new CartLine(sku, quantity),
                (existing, added) -> existing.incrementedBy(added.quantity()));
    }

    public synchronized List<CartLine> getItems() {
        return List.copyOf(lines.values());
    }

    private void requireSku(String sku) {
        if (sku == null || sku.isBlank()) {
            throw new SkuRequiredException();
        }
    }
}
