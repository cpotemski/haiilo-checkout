package com.haiilo.checkout.cart;

import java.util.List;

public record CartSummaryResult(List<CartSummaryItem> items, int total) {
}
