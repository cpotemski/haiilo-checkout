package com.haiilo.checkout.offer;

import java.util.Locale;

/**
 * Supported offer types for checkout pricing rules.
 */
public enum OfferType {
    MULTI_BUY;

    public static OfferType fromDatabaseValue(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Offer type must not be blank");
        }
        return OfferType.valueOf(value.toUpperCase(Locale.ROOT));
    }
}
