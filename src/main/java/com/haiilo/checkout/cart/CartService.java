package com.haiilo.checkout.cart;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class CartService {

    private final CartRepository cartRepository;

    public CartService(CartRepository cartRepository) {
        this.cartRepository = cartRepository;
    }

    public Cart addItem(String sessionId, String sku, int quantity) {
        if (!StringUtils.hasText(sessionId)) {
            throw new IllegalArgumentException("Session id must not be blank");
        }
        if (!StringUtils.hasText(sku)) {
            throw new IllegalArgumentException("SKU must not be blank");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        Cart cart = cartRepository.getOrCreate(sessionId);
        cart.addItem(sku, quantity);
        return cart;
    }
}
