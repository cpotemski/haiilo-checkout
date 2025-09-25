package com.haiilo.checkout.cart;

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

    public CartSummaryService(ProductService productService) {
        this.productService = productService;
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

        List<CartSummaryItem> items = new ArrayList<>(lines.size());
        int total = 0;

        for (CartLine line : lines) {
            ProductService.Product product = requireNonNull(
                    products.get(line.sku()),
                    () -> new UnknownProductException(line.sku())
            );

            int unitPrice = product.unitPrice();
            int quantity = line.quantity();
            int lineTotal = Math.multiplyExact(unitPrice, quantity);

            total = Math.addExact(total, lineTotal);

            items.add(new CartSummaryItem(
                    line.sku(),
                    product.name(),
                    quantity,
                    unitPrice,
                    lineTotal,
                    0
            ));
        }

        return new CartSummaryResult(items, total);
    }
}
