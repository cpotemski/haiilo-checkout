package com.haiilo.checkout.offer;

import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OfferService {

    private final OfferRepository offerRepository;

    public OfferService(OfferRepository offerRepository) {
        this.offerRepository = offerRepository;
    }

    public Map<String, Offer> getOffers(Collection<String> skus) {
        if (skus == null || skus.isEmpty()) {
            return Map.of();
        }

        List<String> distinctSkus = skus.stream()
                .filter(value -> value != null && !value.isBlank())
                .distinct()
                .collect(Collectors.toList());

        if (distinctSkus.isEmpty()) {
            return Map.of();
        }

        List<OfferEntity> entities = offerRepository.findAllById(distinctSkus);
        Map<String, Offer> offers = new HashMap<>(entities.size());
        for (OfferEntity entity : entities) {
            offers.put(entity.getSku(), toOffer(entity));
        }
        return offers;
    }

    private Offer toOffer(OfferEntity entity) {
        return new Offer(
                entity.getSku(),
                OfferType.fromDatabaseValue(entity.getType()),
                entity.getQty(),
                entity.getPrice()
        );
    }

    public record Offer(String sku, OfferType type, int quantity, int price) {
    }
}
