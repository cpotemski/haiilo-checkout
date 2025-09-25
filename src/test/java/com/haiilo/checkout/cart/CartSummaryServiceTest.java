package com.haiilo.checkout.cart;

import com.haiilo.checkout.offer.OfferService;
import com.haiilo.checkout.offer.OfferType;
import com.haiilo.checkout.product.ProductService;
import com.haiilo.checkout.product.UnknownProductException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CartSummaryServiceTest {

    @Mock
    private ProductService productService;

    @Mock
    private OfferService offerService;

    private CartSummaryService cartSummaryService;

    @BeforeEach
    void setUp() {
        cartSummaryService = new CartSummaryService(productService, offerService);
    }

    @Test
    void summarizeReturnsEmptySummaryForEmptyCart() {
        Cart cart = new Cart("session");

        CartSummaryResult result = cartSummaryService.summarize(cart);

        assertThat(result.items()).isEmpty();
        assertThat(result.total()).isZero();
    }

    @Test
    void summarizeCalculatesTotalsWithoutOffers() {
        Cart cart = new Cart("session");
        cart.addItem("APPLE", 2);

        when(productService.getProducts(any())).thenReturn(
                Map.of("APPLE", new ProductService.Product("APPLE", "Apple", 30))
        );
        when(offerService.getOffers(any())).thenReturn(Map.of());

        CartSummaryResult result = cartSummaryService.summarize(cart);

        assertThat(result.total()).isEqualTo(60);
        assertThat(result.items()).singleElement()
                .satisfies(item -> {
                    assertThat(item.sku()).isEqualTo("APPLE");
                    assertThat(item.name()).isEqualTo("Apple");
                    assertThat(item.quantity()).isEqualTo(2);
                    assertThat(item.unitPrice()).isEqualTo(30);
                    assertThat(item.lineTotal()).isEqualTo(60);
                    assertThat(item.savings()).isZero();
                });
    }

    @Test
    void summarizeThrowsWhenCatalogMissingSku() {
        Cart cart = new Cart("session");
        cart.addItem("MISSING", 1);

        when(productService.getProducts(any())).thenReturn(Map.of());
        when(offerService.getOffers(any())).thenReturn(Map.of());

        assertThatThrownBy(() -> cartSummaryService.summarize(cart))
                .isInstanceOf(UnknownProductException.class)
                .hasMessageContaining("MISSING");
    }

    @Test
    void summarizeAppliesMultiBuyOffer() {
        Cart cart = new Cart("session");
        cart.addItem("APPLE", 5);

        when(productService.getProducts(any())).thenReturn(
                Map.of("APPLE", new ProductService.Product("APPLE", "Apple", 30))
        );
        when(offerService.getOffers(any())).thenReturn(
                Map.of("APPLE", new OfferService.Offer("APPLE", OfferType.MULTI_BUY, 2, 45))
        );

        CartSummaryResult result = cartSummaryService.summarize(cart);

        assertThat(result.total()).isEqualTo(120);
        assertThat(result.items()).singleElement()
                .satisfies(item -> {
                    assertThat(item.lineTotal()).isEqualTo(120);
                    assertThat(item.savings()).isEqualTo((30 * 5) - 120);
                    assertThat(item.offer()).isNotNull();
                    assertThat(item.offer().type()).isEqualTo(OfferType.MULTI_BUY);
                });
    }
}
