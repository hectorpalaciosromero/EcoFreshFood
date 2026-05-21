package com.ecofreshfood.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Feign Client for product-service.
 * Enables synchronous HTTP communication between order-service and product-service.
 * Protected by Resilience4j Circuit Breaker.
 */
@FeignClient(
    name = "product-service",
    fallbackFactory = ProductClientFallback.class
)
public interface ProductClient {

    @GetMapping("/api/products/{id}")
    ProductDto findById(@PathVariable("id") Long id);

    @PatchMapping("/api/products/{id}/decrease-stock")
    void decreaseStock(@PathVariable("id") Long id, @RequestParam("quantity") int quantity);

    record ProductDto(
        Long id,
        String name,
        java.math.BigDecimal price,
        Integer stockQuantity,
        String status
    ) {}
}
