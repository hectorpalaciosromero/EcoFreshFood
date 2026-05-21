package com.ecofreshfood.report.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;

/**
 * Feign clients for report-service to consume data from other microservices.
 * This is the primary Feign Client integration for analytics and reporting.
 */
public class ReportClients {

    @FeignClient(name = "order-service")
    public interface OrderClient {
        @GetMapping("/api/orders")
        List<OrderSummary> findAllOrders();

        record OrderSummary(
            Long id,
            String orderNumber,
            String customerEmail,
            String status,
            BigDecimal totalAmount,
            String createdAt
        ) {}
    }

    @FeignClient(name = "quality-service")
    public interface QualityClient {
        @GetMapping("/api/quality")
        List<QualitySummary> findAllAudits();

        @GetMapping("/api/quality/stats")
        QualityStats getStats();

        record QualitySummary(
            Long id,
            String batchCode,
            String productName,
            String result,
            String createdAt
        ) {}

        record QualityStats(
            long totalAudits,
            long approved,
            long rejected,
            long pending,
            double approvalRate
        ) {}
    }

    @FeignClient(name = "product-service")
    public interface ProductClient {
        @GetMapping("/api/products/all")
        List<ProductSummary> findAllProducts();

        record ProductSummary(
            Long id,
            String name,
            String status,
            Integer stockQuantity,
            java.math.BigDecimal price,
            String supplierName
        ) {}
    }
}
