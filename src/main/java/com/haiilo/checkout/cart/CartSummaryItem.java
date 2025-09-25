package com.haiilo.checkout.cart;

import com.haiilo.checkout.offer.OfferType;

public record CartSummaryItem(
        String sku,
        String name,
        int quantity,
        int unitPrice,
        int lineTotal,
        int savings,
        CartSummaryOffer offer
) {

    public record CartSummaryOffer(String sku, OfferType type, int quantity, int price) {
    }
}
