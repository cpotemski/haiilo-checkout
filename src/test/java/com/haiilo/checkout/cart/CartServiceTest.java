package com.haiilo.checkout.cart;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class CartServiceTest {

    private CartService cartService;

    @BeforeEach
    void setUp() {
        cartService = new CartService(new InMemoryCartRepository());
    }

    @Test
    void addItemCreatesNewCartLine() {
        Cart cart = cartService.addItem("session-1", "APPLE", 2);

        assertThat(cart.getItems())
                .singleElement()
                .satisfies(line -> {
                    assertThat(line.sku()).isEqualTo("APPLE");
                    assertThat(line.quantity()).isEqualTo(2);
                });
    }

    @Test
    void addItemAccumulatesQuantityForExistingLine() {
        cartService.addItem("session-1", "APPLE", 2);
        Cart cart = cartService.addItem("session-1", "APPLE", 3);

        assertThat(cart.getItems())
                .singleElement()
                .extracting(CartLine::quantity)
                .isEqualTo(5);
    }

    @Test
    void addItemRejectsBlankSessionId() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> cartService.addItem("", "APPLE", 1));
    }

    @Test
    void addItemRejectsBlankSku() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> cartService.addItem("session-1", " ", 1));
    }

    @Test
    void addItemRejectsNonPositiveQuantity() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> cartService.addItem("session-1", "APPLE", 0));
    }
}
