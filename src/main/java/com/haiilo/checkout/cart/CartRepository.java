package com.haiilo.checkout.cart;

public interface CartRepository {

    Cart getOrCreate(String sessionId);
}
