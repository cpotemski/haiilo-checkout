package com.haiilo.checkout.cart;

import com.haiilo.checkout.common.error.InvalidQuantityException;
import com.haiilo.checkout.product.ProductService;
import com.haiilo.checkout.product.UnknownProductException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private ProductService productService;

    private CartService cartService;

    @BeforeEach
    void setUp() {
        cartService = new CartService(cartRepository, productService);
    }

    @Test
    void addItemStoresLineWhenProductExists() {
        Cart cart = new Cart("session");
        when(cartRepository.getOrCreate("session")).thenReturn(cart);
        when(productService.getProduct("APPLE"))
                .thenReturn(new ProductService.Product("APPLE", "Apple", 30));

        Cart updated = cartService.addItem("session", "APPLE", 2);

        assertThat(updated.getItems()).singleElement()
                .satisfies(line -> {
                    assertThat(line.sku()).isEqualTo("APPLE");
                    assertThat(line.quantity()).isEqualTo(2);
                });
        verify(productService).getProduct("APPLE");
    }

    @Test
    void addItemRejectsUnknownProduct() {
        when(productService.getProduct(anyString())).thenThrow(new UnknownProductException("BAD"));

        assertThatThrownBy(() -> cartService.addItem("session", "BAD", 1))
                .isInstanceOf(UnknownProductException.class);
    }

    @Test
    void addItemRejectsInvalidQuantity() {
        assertThatThrownBy(() -> cartService.addItem("session", "APPLE", 0))
                .isInstanceOf(InvalidQuantityException.class);
    }

    @Test
    void getCartReturnsExistingCart() {
        Cart cart = new Cart("session");
        when(cartRepository.getOrCreate("session")).thenReturn(cart);

        Cart result = cartService.getCart("session");

        assertThat(result).isSameAs(cart);
    }
}
