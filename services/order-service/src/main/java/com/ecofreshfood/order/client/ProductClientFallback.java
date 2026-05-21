package com.ecofreshfood.order.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * Fallback factory for ProductClient.
 * Returns safe default responses when product-service is unavailable.
 * This is the Resilience4j Circuit Breaker fallback pattern.
 */
@Component
@Slf4j
public class ProductClientFallback implements FallbackFactory<ProductClient> {

    @Override
    public ProductClient create(Throwable cause) {
        return new ProductClient() {
            @Override
            public ProductDto findById(Long id) {
                log.warn("ProductClient.findById fallback triggered for id={}: {}", id, cause.getMessage());
                throw new RuntimeException("Product service is temporarily unavailable. Please try again later.");
            }

            @Override
            public void decreaseStock(Long id, int quantity) {
                log.error("ProductClient.decreaseStock fallback triggered for id={}: {}", id, cause.getMessage());
                throw new RuntimeException("Could not update product stock. Please contact support.");
            }
        };
    }
}
