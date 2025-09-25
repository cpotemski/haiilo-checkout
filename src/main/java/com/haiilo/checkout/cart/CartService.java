package com.haiilo.checkout.cart;

import com.haiilo.checkout.product.ProductService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final ProductService productService;

    public CartService(CartRepository cartRepository, ProductService productService) {
        this.cartRepository = cartRepository;
        this.productService = productService;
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

        productService.getProduct(sku);

        Cart cart = cartRepository.getOrCreate(sessionId);
        cart.addItem(sku, quantity);
        return cart;
    }

    public Cart getCart(String sessionId) {
        if (!StringUtils.hasText(sessionId)) {
            throw new IllegalArgumentException("Session id must not be blank");
        }
        return cartRepository.getOrCreate(sessionId);
    }
}
