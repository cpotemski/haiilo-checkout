package com.haiilo.checkout.cart;

public record CartSummaryItem(
        String sku,
        String name,
        int quantity,
        int unitPrice,
        int lineTotal,
        int savings
) {
}
