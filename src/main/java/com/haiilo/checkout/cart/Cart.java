package com.haiilo.checkout.cart;

import com.haiilo.checkout.common.error.SkuRequiredException;
import lombok.Getter;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.haiilo.checkout.common.validation.Preconditions.requireHasText;

/**
 * Represents the mutable state of a session cart. Mutation methods are package-private so that
 * only components within the cart package can change the aggregation.
 */
public class Cart {

    @Getter
    private final String sessionId;
    private final Map<String, CartLine> lines = new LinkedHashMap<>();

    Cart(String sessionId) {

        this.sessionId = requireHasText(sessionId, () -> new IllegalArgumentException("Session id must not be blank"));
    }

    synchronized void addItem(String sku, int quantity) {
        requireHasText(sku, SkuRequiredException::new);
        lines.merge(sku,
                new CartLine(sku, quantity),
                (existing, added) -> existing.incrementedBy(added.quantity()));
    }

    public synchronized List<CartLine> getItems() {
        return List.copyOf(lines.values());
    }
}
