package com.haiilo.checkout.offer;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

@Getter
@Entity
@Table(name = "offers")
public class OfferEntity {

    @Id
    private String sku;

    @Column(nullable = false)
    private String type;

    @Column(nullable = false)
    private int qty;

    @Column(nullable = false)
    private int price;

    protected OfferEntity() {
        // for JPA
    }

    public OfferEntity(String sku, String type, int qty, int price) {
        this.sku = sku;
        this.type = type;
        this.qty = qty;
        this.price = price;
    }
}
