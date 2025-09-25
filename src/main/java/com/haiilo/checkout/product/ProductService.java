package com.haiilo.checkout.product;

import com.haiilo.checkout.common.error.SkuRequiredException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.haiilo.checkout.common.validation.Preconditions.requireHasText;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product getProduct(String sku) {
        requireHasText(sku, SkuRequiredException::new);
        return productRepository.findById(sku)
                .map(this::toProduct)
                .orElseThrow(() -> new UnknownProductException(sku));
    }

    public Map<String, Product> getProducts(Collection<String> skus) {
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

        List<ProductEntity> entities = productRepository.findAllById(distinctSkus);
        Map<String, Product> products = new HashMap<>(entities.size());
        for (ProductEntity entity : entities) {
            products.put(entity.getSku(), toProduct(entity));
        }
        return products;
    }

    private Product toProduct(ProductEntity entity) {
        return new Product(entity.getSku(), entity.getName(), entity.getUnitPrice());
    }

    public record Product(String sku, String name, int unitPrice) {
    }
}
