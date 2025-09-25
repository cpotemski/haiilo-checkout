package com.haiilo.checkout.cart;

import com.haiilo.checkout.common.error.InvalidQuantityException;
import com.haiilo.checkout.common.error.SkuRequiredException;
import com.haiilo.checkout.product.ProductService;
import org.springframework.stereotype.Service;

import static com.haiilo.checkout.common.validation.Preconditions.requireGreaterZero;
import static com.haiilo.checkout.common.validation.Preconditions.requireHasText;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final ProductService productService;

    public CartService(CartRepository cartRepository, ProductService productService) {
        this.cartRepository = cartRepository;
        this.productService = productService;
    }

    public Cart addItem(String sessionId, String sku, int quantity) {
        requireHasText(sku, SkuRequiredException::new);
        requireGreaterZero(quantity, () -> new InvalidQuantityException(quantity));

        productService.getProduct(sku);

        Cart cart = cartRepository.getOrCreate(sessionId);
        cart.addItem(sku, quantity);
        return cart;
    }

    public Cart getCart(String sessionId) {
        return cartRepository.getOrCreate(sessionId);
    }
}
