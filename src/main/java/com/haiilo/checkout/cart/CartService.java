package com.haiilo.checkout.cart;

import com.haiilo.checkout.common.error.InvalidQuantityException;
import com.haiilo.checkout.common.error.SkuRequiredException;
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
        requireSku(sku);
        if (quantity <= 0) {
            throw new InvalidQuantityException(quantity);
        }

        productService.getProduct(sku);

        Cart cart = cartRepository.getOrCreate(sessionId);
        cart.addItem(sku, quantity);
        return cart;
    }

    public Cart getCart(String sessionId) {
        return cartRepository.getOrCreate(sessionId);
    }

    private void requireSku(String sku) {
        if (!StringUtils.hasText(sku)) {
            throw new SkuRequiredException();
        }
    }
}
