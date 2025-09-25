package com.haiilo.checkout.cart;

import com.haiilo.checkout.offer.OfferService;
import com.haiilo.checkout.product.ProductService;
import com.haiilo.checkout.product.UnknownProductException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.haiilo.checkout.common.validation.Preconditions.requireNonNull;

@Service
public class CartSummaryService {

    private final ProductService productService;
    private final OfferService offerService;

    public CartSummaryService(ProductService productService, OfferService offerService) {
        this.productService = productService;
        this.offerService = offerService;
    }

    public CartSummaryResult summarize(Cart cart) {
        List<CartLine> lines = cart.getItems();
        if (lines.isEmpty()) {
            return new CartSummaryResult(List.of(), 0);
        }

        Set<String> skus = lines.stream()
                .map(CartLine::sku)
                .collect(Collectors.toSet());

        Map<String, ProductService.Product> products = productService.getProducts(skus);
        Map<String, OfferService.Offer> offers = offerService.getOffers(skus);

        List<CartSummaryItem> items = new ArrayList<>(lines.size());
        int total = 0;

        for (CartLine line : lines) {
            ProductService.Product product = requireNonNull(
                    products.get(line.sku()),
                    () -> new UnknownProductException(line.sku())
            );

            int unitPrice = product.unitPrice();
            int quantity = line.quantity();

            OfferService.Offer offer = offers.get(line.sku());
            PricingResult pricing = calculatePricing(unitPrice, quantity, offer);

            total = Math.addExact(total, pricing.lineTotal());

            CartSummaryItem.CartSummaryOffer summaryOffer = offer != null
                    ? new CartSummaryItem.CartSummaryOffer(
                    offer.sku(),
                    offer.type(),
                    offer.quantity(),
                    offer.price()
            )
                    : null;

            items.add(new CartSummaryItem(
                    line.sku(),
                    product.name(),
                    quantity,
                    unitPrice,
                    pricing.lineTotal(),
                    pricing.savings(),
                    summaryOffer
            ));
        }

        return new CartSummaryResult(items, total);
    }

    private PricingResult calculatePricing(int unitPrice, int quantity, OfferService.Offer offer) {
        int baseTotal = Math.multiplyExact(unitPrice, quantity);

        if (offer == null) {
            return new PricingResult(baseTotal, 0);
        }

        if (offer.type() == null || offer.quantity() <= 0) {
            return new PricingResult(baseTotal, 0);
        }

        return switch (offer.type()) {
            case MULTI_BUY -> applyMultiBuyOffer(unitPrice, quantity, baseTotal, offer);
        };
    }

    private PricingResult applyMultiBuyOffer(int unitPrice, int quantity, int baseTotal, OfferService.Offer offer) {
        int bundleSize = offer.quantity();
        if (bundleSize <= 0) {
            return new PricingResult(baseTotal, 0);
        }

        int bundleCount = quantity / bundleSize;
        if (bundleCount <= 0) {
            return new PricingResult(baseTotal, 0);
        }

        int remainder = quantity % bundleSize;
        int discountedBundles = Math.multiplyExact(bundleCount, offer.price());
        int remainderTotal = Math.multiplyExact(remainder, unitPrice);
        int discountedTotal = Math.addExact(discountedBundles, remainderTotal);

        if (discountedTotal >= baseTotal) {
            return new PricingResult(baseTotal, 0);
        }

        int savings = baseTotal - discountedTotal;
        return new PricingResult(discountedTotal, savings);
    }

    private record PricingResult(int lineTotal, int savings) {
    }
}
