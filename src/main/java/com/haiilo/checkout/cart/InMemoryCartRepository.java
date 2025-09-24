package com.haiilo.checkout.cart;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class InMemoryCartRepository implements CartRepository {

    private final ConcurrentMap<String, Cart> carts = new ConcurrentHashMap<>();

    @Override
    public Cart getOrCreate(String sessionId) {
        return carts.computeIfAbsent(sessionId, Cart::new);
    }
}
