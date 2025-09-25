package com.haiilo.checkout.product;

import com.haiilo.checkout.common.error.SkuRequiredException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product getProduct(String sku) {
        if (!StringUtils.hasText(sku)) {
            throw new SkuRequiredException();
        }
        return productRepository.findById(sku)
                .map(this::toProduct)
                .orElseThrow(() -> new UnknownProductException(sku));
    }

    public Map<String, Product> getProducts(Collection<String> skus) {
        if (skus == null || skus.isEmpty()) {
            return Map.of();
        }
        List<String> distinctSkus = skus.stream()
                .filter(StringUtils::hasText)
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
